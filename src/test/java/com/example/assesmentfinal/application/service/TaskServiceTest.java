package com.example.assesmentfinal.application.service;

import com.example.assesmentfinal.domain.model.Project;
import com.example.assesmentfinal.domain.model.ProjectStatus;
import com.example.assesmentfinal.domain.model.Task;
import com.example.assesmentfinal.domain.port.out.AuditLogPort;
import com.example.assesmentfinal.domain.port.out.CurrentUserPort;
import com.example.assesmentfinal.domain.port.out.NotificationPort;
import com.example.assesmentfinal.domain.port.out.ProjectRepositoryPort;
import com.example.assesmentfinal.domain.port.out.TaskRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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
    private TaskRepositoryPort taskRepository;
    @Mock
    private ProjectRepositoryPort projectRepository;
    @Mock
    private CurrentUserPort currentUserPort;
    @Mock
    private AuditLogPort auditLogPort;
    @Mock
    private NotificationPort notificationPort;

    private TaskService taskService;

    @BeforeEach
    void setUp() {
        taskService = new TaskService(taskRepository, projectRepository, currentUserPort, auditLogPort, notificationPort);
    }

    @Test
    void CompleteTask_AlreadyCompleted_ShouldFail() {
        UUID taskId = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        Task task = new Task(taskId, projectId, "Test Task", true, false);
        Project project = new Project(projectId, ownerId, "Test Project", ProjectStatus.ACTIVE, false);

        when(taskRepository.findById(taskId)).thenReturn(Optional.of(task));
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(currentUserPort.getCurrentUserId()).thenReturn(ownerId);

        assertThrows(RuntimeException.class, () -> taskService.completeTask(taskId));
    }

    @Test
    void CompleteTask_ShouldGenerateAuditAndNotification() {
        UUID taskId = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        Task task = new Task(taskId, projectId, "Test Task", false, false);
        Project project = new Project(projectId, ownerId, "Test Project", ProjectStatus.ACTIVE, false);

        when(taskRepository.findById(taskId)).thenReturn(Optional.of(task));
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(currentUserPort.getCurrentUserId()).thenReturn(ownerId);
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Task completedTask = taskService.completeTask(taskId);

        assertTrue(completedTask.isCompleted());
        verify(auditLogPort).register("COMPLETE_TASK", taskId);
        verify(notificationPort).notify(anyString());
    }
}
