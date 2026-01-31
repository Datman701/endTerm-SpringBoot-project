# Task Manager API

A comprehensive RESTful API for managing tasks, boards, and workspaces. Built with Spring Boot, this application features secure authentication, data caching, and email notifications.

## 🛠️ Tech Stack

- **Java**: 17
- **Framework**: Spring Boot 4.0.2
- **Database**: PostgreSQL
- **Cache**: Redis
- **Email Testing**: MailHog
- **Build Tool**: Maven

## 📋 Prerequisites

Ensure you have the following installed:
- [Docker & Docker Compose](https://www.docker.com/)
- [Java Development Kit (JDK) 17+](https://adoptium.net/)

## 🚀 Getting Started

### 1. Start Infrastructure
Use Docker Compose to spin up the database, cache, and email server.

```bash
docker-compose up -d
```

This will run:
- **Postgres**: Port `5432`
- **Redis**: Port `6379`
- **MailHog**: Port `8025` (UI) & `1025` (SMTP)

### 2. Run the Application
Start the Spring Boot application using the Maven wrapper:

```bash
./mvnw spring-boot:run
```
The API will be available at `http://localhost:8080`.

## 🧪 API Testing (Postman)

A complete Postman collection is included for testing all endpoints in sequence.

1. **Import Files**:
   - Collection: `postman/task_manager_complete_collection.json`
   - Environment: `postman/task_manager_environment.json`

2. **Configuration**:
   - Select the **"Task Manager Env"** environment in Postman.
   - The environment is pre-configured to work with `localhost:8080`.

3. **Running Tests**:
   - It is recommended to run the collection using the **Collection Runner**.
   - The collection uses scripts to automatically capture IDs and Tokens from responses and save them to the environment variables for subsequent requests.

## 📧 Email Notifications

Email sending is simulated using **MailHog**.
- User registrations and task assignments trigger emails.
- View sent emails by navigating to: [http://localhost:8025](http://localhost:8025)

## 🗂️ Project Structure

- `src/main/java`: Application source code.
- `src/main/resources`: Configuration (`application.yaml`) and templates.
- `postman/`: Postman collections and environment files.
