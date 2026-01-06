package com.example.assesmentfinal.application.service;

import com.example.assesmentfinal.domain.model.Project;
import com.example.assesmentfinal.domain.model.ProjectStatus;
import com.example.assesmentfinal.domain.port.in.ActivateProjectUseCase;
import com.example.assesmentfinal.domain.port.in.CreateProjectUseCase;
import com.example.assesmentfinal.domain.port.in.GetProjectsUseCase;
import com.example.assesmentfinal.domain.port.out.AuditLogPort;
import com.example.assesmentfinal.domain.port.out.CurrentUserPort;
import com.example.assesmentfinal.domain.port.out.NotificationPort;
import com.example.assesmentfinal.domain.port.out.ProjectRepositoryPort;
import com.example.assesmentfinal.domain.port.out.TaskRepositoryPort;
import java.util.List;
import java.util.UUID;

public class ProjectService implements CreateProjectUseCase, ActivateProjectUseCase, GetProjectsUseCase {

    private final ProjectRepositoryPort projectRepository;
    private final TaskRepositoryPort taskRepository;
    private final CurrentUserPort currentUserPort;
    private final AuditLogPort auditLogPort;
    private final NotificationPort notificationPort;

    public ProjectService(ProjectRepositoryPort projectRepository, TaskRepositoryPort taskRepository,
                          CurrentUserPort currentUserPort, AuditLogPort auditLogPort, NotificationPort notificationPort) {
        this.projectRepository = projectRepository;
        this.taskRepository = taskRepository;
        this.currentUserPort = currentUserPort;
        this.auditLogPort = auditLogPort;
        this.notificationPort = notificationPort;
    }

    @Override
    public Project createProject(String name) {
        UUID ownerId = currentUserPort.getCurrentUserId();
        Project project = new Project(UUID.randomUUID(), ownerId, name, ProjectStatus.DRAFT, false);
        return projectRepository.save(project);
    }

    @Override
    public Project activateProject(UUID projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));

        UUID currentUserId = currentUserPort.getCurrentUserId();
        if (!project.getOwnerId().equals(currentUserId)) {
            throw new RuntimeException("Unauthorized: Only owner can activate project");
        }

        int activeTasks = taskRepository.countActiveTasksByProjectId(projectId);
        if (activeTasks == 0) {
            throw new RuntimeException("Project must have at least one active task to be activated");
        }

        project.setStatus(ProjectStatus.ACTIVE);
        Project savedProject = projectRepository.save(project);

        auditLogPort.register("ACTIVATE_PROJECT", projectId);
        notificationPort.notify("Project activated: " + projectId);

        return savedProject;
    }

    @Override
    public List<Project> getMyProjects() {
        UUID ownerId = currentUserPort.getCurrentUserId();
        return projectRepository.findByOwnerId(ownerId);
    }
}
