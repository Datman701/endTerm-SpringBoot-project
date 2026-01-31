package com.example.task_manager.config;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;

import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Configuration
@Slf4j
public class RateLimitConfig {

    private final Map<String, Bucket> cache = new ConcurrentHashMap<>();

    @Bean
    public FilterRegistrationBean<RateLimitFilter> loginRateLimitFilter() {
        FilterRegistrationBean<RateLimitFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(new RateLimitFilter("/api/auth/login", 5, Duration.ofMinutes(1)));
        registrationBean.addUrlPatterns("/api/auth/login");
        registrationBean.setOrder(1);
        return registrationBean;
    }

    @Bean
    public FilterRegistrationBean<RateLimitFilter> taskCreationRateLimitFilter() {
        FilterRegistrationBean<RateLimitFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(new RateLimitFilter("/api/tasks", 20, Duration.ofMinutes(1)));
        registrationBean.addUrlPatterns("/api/tasks");
        registrationBean.setOrder(2);
        return registrationBean;
    }

    @Slf4j
    public static class RateLimitFilter implements Filter {

        private final String path;
        private final int capacity;
        private final Duration refillDuration;
        private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

        public RateLimitFilter(String path, int capacity, Duration refillDuration) {
            this.path = path;
            this.capacity = capacity;
            this.refillDuration = refillDuration;
        }

        @Override
        public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
                throws IOException, ServletException {

            HttpServletRequest httpRequest = (HttpServletRequest) request;
            HttpServletResponse httpResponse = (HttpServletResponse) response;

            // Only apply rate limiting to POST requests for task creation
            if (path.equals("/api/tasks") && !"POST".equalsIgnoreCase(httpRequest.getMethod())) {
                chain.doFilter(request, response);
                return;
            }

            String key = httpRequest.getRemoteAddr();
            Bucket bucket = resolveBucket(key);

            if (bucket.tryConsume(1)) {
                chain.doFilter(request, response);
            } else {
                log.warn("Rate limit exceeded for IP: {} on path: {}", key, path);
                httpResponse.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                httpResponse.setContentType("application/json");
                httpResponse.getWriter().write("{\"error\":\"Too many requests. Please try again later.\"}");
            }
        }

        private Bucket resolveBucket(String key) {
            return buckets.computeIfAbsent(key, k -> createNewBucket());
        }

        private Bucket createNewBucket() {
            Bandwidth limit = Bandwidth.classic(capacity, Refill.intervally(capacity, refillDuration));
            return Bucket.builder()
                    .addLimit(limit)
                    .build();
        }
    }
}
