package com.example.task_manager.repository;

import com.example.task_manager.model.Task;
import com.example.task_manager.model.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface TaskRepository extends JpaRepository<Task, UUID>, JpaSpecificationExecutor<Task> {

    List<Task> findByTaskListId(UUID taskListId);

    Page<Task> findByTaskListBoardId(UUID boardId, Pageable pageable);

    // Analytics: Find completed tasks by user
    @Query("SELECT t FROM Task t WHERE t.assignedTo.id = :userId AND t.status = 'DONE'")
    List<Task> findCompletedTasksByUserId(@Param("userId") UUID userId);

    // Analytics: Count total tasks by user
    @Query("SELECT COUNT(t) FROM Task t WHERE t.assignedTo.id = :userId")
    Long countTasksByUserId(@Param("userId") UUID userId);

    // Analytics: Find overdue tasks by workspace
    @Query("SELECT t FROM Task t " +
           "JOIN t.taskList tl " +
           "JOIN tl.board b " +
           "WHERE b.workspace.id = :workspaceId " +
           "AND t.dueDate < :currentDate " +
           "AND t.status != 'DONE'")
    List<Task> findOverdueTasksByWorkspaceId(@Param("workspaceId") UUID workspaceId,
                                              @Param("currentDate") LocalDate currentDate);

    // Analytics: Count tasks by status
    @Query("SELECT t.status, COUNT(t) FROM Task t " +
           "JOIN t.taskList tl " +
           "JOIN tl.board b " +
           "WHERE b.workspace.id = :workspaceId " +
           "GROUP BY t.status")
    List<Object[]> countTasksByStatusGrouped(@Param("workspaceId") UUID workspaceId);
}
