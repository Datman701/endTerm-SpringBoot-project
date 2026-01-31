package com.example.task_manager.service;

import com.example.task_manager.dto.task.CreateTaskRequest;
import com.example.task_manager.dto.task.TaskResponse;
import com.example.task_manager.dto.task.UpdateTaskRequest;
import com.example.task_manager.exception.ResourceNotFoundException;
import com.example.task_manager.model.*;
import com.example.task_manager.repository.ActivityLogRepository;
import com.example.task_manager.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private TaskListService taskListService;

    @Mock
    private UserService userService;

    @Mock
    private WorkspaceService workspaceService;

    @Mock
    private ActivityLogRepository activityLogRepository;

    @Mock
    private NotificationService notificationService;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private TaskService taskService;

    private Task testTask;
    private TaskList testTaskList;
    private Board testBoard;
    private Workspace testWorkspace;
    private User testUser;
    private UUID userId;
    private UUID taskListId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        taskListId = UUID.randomUUID();

        testUser = new User();
        testUser.setId(userId);
        testUser.setName("Test User");
        testUser.setEmail("test@example.com");

        testWorkspace = new Workspace();
        testWorkspace.setId(UUID.randomUUID());
        testWorkspace.setName("Test Workspace");
        testWorkspace.setOwner(testUser);

        testBoard = new Board();
        testBoard.setId(UUID.randomUUID());
        testBoard.setName("Test Board");
        testBoard.setWorkspace(testWorkspace);

        testTaskList = new TaskList();
        testTaskList.setId(taskListId);
        testTaskList.setName("Test Task List");
        testTaskList.setBoard(testBoard);

        testTask = new Task();
        testTask.setId(UUID.randomUUID());
        testTask.setTitle("Test Task");
        testTask.setDescription("Test Description");
        testTask.setTaskList(testTaskList);
        testTask.setStatus(TaskStatus.TODO);
        testTask.setPriority(Priority.MEDIUM);
        testTask.setCreatedBy(testUser);
    }

    @Test
    void createTask_Success() {
        // Arrange
        CreateTaskRequest request = new CreateTaskRequest();
        request.setTitle("New Task");
        request.setDescription("New Description");
        request.setTaskListId(taskListId.toString());

        when(taskListService.findById(taskListId)).thenReturn(testTaskList);
        when(userService.findById(userId)).thenReturn(testUser);
        when(taskRepository.save(any(Task.class))).thenReturn(testTask);
        doNothing().when(workspaceService).validateWorkspaceAccess(any(), any());

        // Act
        TaskResponse response = taskService.createTask(request, userId);

        // Assert
        assertNotNull(response);
        assertEquals(testTask.getTitle(), response.getTitle());
        verify(taskRepository, times(1)).save(any(Task.class));
        verify(activityLogRepository, times(1)).save(any(ActivityLog.class));
    }

    @Test
    void getTaskById_Success() {
        // Arrange
        UUID taskId = testTask.getId();
        when(taskRepository.findById(taskId)).thenReturn(Optional.of(testTask));
        doNothing().when(workspaceService).validateWorkspaceAccess(any(), any());

        // Act
        TaskResponse response = taskService.getTaskById(taskId, userId);

        // Assert
        assertNotNull(response);
        assertEquals(testTask.getTitle(), response.getTitle());
    }

    @Test
    void getTaskById_NotFound_ThrowsResourceNotFoundException() {
        // Arrange
        UUID taskId = UUID.randomUUID();
        when(taskRepository.findById(taskId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> taskService.getTaskById(taskId, userId));
    }

    @Test
    void updateTask_Success() {
        // Arrange
        UUID taskId = testTask.getId();
        UpdateTaskRequest request = new UpdateTaskRequest();
        request.setTitle("Updated Task");
        request.setStatus(TaskStatus.IN_PROGRESS);

        when(taskRepository.findById(taskId)).thenReturn(Optional.of(testTask));
        when(userService.findById(userId)).thenReturn(testUser);
        when(taskRepository.save(any(Task.class))).thenReturn(testTask);
        doNothing().when(workspaceService).validateWorkspaceAccess(any(), any());

        // Act
        TaskResponse response = taskService.updateTask(taskId, request, userId);

        // Assert
        assertNotNull(response);
        verify(taskRepository, times(1)).save(any(Task.class));
    }

    @Test
    void deleteTask_Success() {
        // Arrange
        UUID taskId = testTask.getId();
        when(taskRepository.findById(taskId)).thenReturn(Optional.of(testTask));
        doNothing().when(workspaceService).validateWorkspaceAccess(any(), any());

        // Act
        taskService.deleteTask(taskId, userId);

        // Assert
        verify(taskRepository, times(1)).delete(testTask);
    }
}
