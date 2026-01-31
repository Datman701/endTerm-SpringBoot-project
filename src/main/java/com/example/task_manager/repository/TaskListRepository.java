package com.example.task_manager.repository;

import com.example.task_manager.model.TaskList;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface TaskListRepository extends JpaRepository<TaskList, UUID> {

    List<TaskList> findByBoardIdOrderByPosition(UUID boardId);
}
