package com.example.assesmentfinal.application.service;

import com.example.assesmentfinal.domain.model.Project;
import com.example.assesmentfinal.domain.model.ProjectStatus;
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
class ProjectServiceTest {

    @Mock
    private ProjectRepositoryPort projectRepository;
    @Mock
    private TaskRepositoryPort taskRepository;
    @Mock
    private CurrentUserPort currentUserPort;
    @Mock
    private AuditLogPort auditLogPort;
    @Mock
    private NotificationPort notificationPort;

    private ProjectService projectService;

    @BeforeEach
    void setUp() {
        projectService = new ProjectService(projectRepository, taskRepository, currentUserPort, auditLogPort, notificationPort);
    }

    @Test
    void ActivateProject_WithTasks_ShouldSucceed() {
        UUID projectId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        Project project = new Project(projectId, ownerId, "Test Project", ProjectStatus.DRAFT, false);

        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(currentUserPort.getCurrentUserId()).thenReturn(ownerId);
        when(taskRepository.countActiveTasksByProjectId(projectId)).thenReturn(1);
        when(projectRepository.save(any(Project.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Project activatedProject = projectService.activateProject(projectId);

        assertEquals(ProjectStatus.ACTIVE, activatedProject.getStatus());
        verify(auditLogPort).register("ACTIVATE_PROJECT", projectId);
        verify(notificationPort).notify(anyString());
    }

    @Test
    void ActivateProject_WithoutTasks_ShouldFail() {
        UUID projectId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        Project project = new Project(projectId, ownerId, "Test Project", ProjectStatus.DRAFT, false);

        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(currentUserPort.getCurrentUserId()).thenReturn(ownerId);
        when(taskRepository.countActiveTasksByProjectId(projectId)).thenReturn(0);

        assertThrows(RuntimeException.class, () -> projectService.activateProject(projectId));
        verify(projectRepository, never()).save(any());
    }

    @Test
    void ActivateProject_ByNonOwner_ShouldFail() {
        UUID projectId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        UUID otherUserId = UUID.randomUUID();
        Project project = new Project(projectId, ownerId, "Test Project", ProjectStatus.DRAFT, false);

        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(currentUserPort.getCurrentUserId()).thenReturn(otherUserId);

        assertThrows(RuntimeException.class, () -> projectService.activateProject(projectId));
    }
}
