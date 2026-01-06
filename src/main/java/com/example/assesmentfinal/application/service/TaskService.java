package com.example.assesmentfinal.application.service;

import com.example.assesmentfinal.domain.model.Project;
import com.example.assesmentfinal.domain.model.Task;
import com.example.assesmentfinal.domain.port.in.CompleteTaskUseCase;
import com.example.assesmentfinal.domain.port.in.CreateTaskUseCase;
import com.example.assesmentfinal.domain.port.in.GetTasksUseCase;
import com.example.assesmentfinal.domain.port.out.AuditLogPort;
import com.example.assesmentfinal.domain.port.out.CurrentUserPort;
import com.example.assesmentfinal.domain.port.out.NotificationPort;
import com.example.assesmentfinal.domain.port.out.ProjectRepositoryPort;
import com.example.assesmentfinal.domain.port.out.TaskRepositoryPort;
import java.util.List;
import java.util.UUID;

public class TaskService implements CreateTaskUseCase, CompleteTaskUseCase, GetTasksUseCase {

    private final TaskRepositoryPort taskRepository;
    private final ProjectRepositoryPort projectRepository;
    private final CurrentUserPort currentUserPort;
    private final AuditLogPort auditLogPort;
    private final NotificationPort notificationPort;

    public TaskService(TaskRepositoryPort taskRepository, ProjectRepositoryPort projectRepository,
                       CurrentUserPort currentUserPort, AuditLogPort auditLogPort, NotificationPort notificationPort) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
        this.currentUserPort = currentUserPort;
        this.auditLogPort = auditLogPort;
        this.notificationPort = notificationPort;
    }

    @Override
    public Task createTask(UUID projectId, String title) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));

        UUID currentUserId = currentUserPort.getCurrentUserId();
        if (!project.getOwnerId().equals(currentUserId)) {
            throw new RuntimeException("Unauthorized: Only owner can create tasks");
        }

        Task task = new Task(UUID.randomUUID(), projectId, title, false, false);
        return taskRepository.save(task);
    }

    @Override
    public Task completeTask(UUID taskId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        Project project = projectRepository.findById(task.getProjectId())
                .orElseThrow(() -> new RuntimeException("Project not found"));

        UUID currentUserId = currentUserPort.getCurrentUserId();
        if (!project.getOwnerId().equals(currentUserId)) {
            throw new RuntimeException("Unauthorized: Only owner can complete tasks");
        }

        if (task.isCompleted()) {
            throw new RuntimeException("Task already completed");
        }

        task.setCompleted(true);
        Task savedTask = taskRepository.save(task);

        auditLogPort.register("COMPLETE_TASK", taskId);
        notificationPort.notify("Task completed: " + taskId);

        return savedTask;
    }

    @Override
    public List<Task> getTasksByProject(UUID projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));
        
        // Optional: Check if user has access to view tasks (assuming owner only for now based on requirements)
        UUID currentUserId = currentUserPort.getCurrentUserId();
        if (!project.getOwnerId().equals(currentUserId)) {
             throw new RuntimeException("Unauthorized: Only owner can view tasks");
        }

        return taskRepository.findByProjectId(projectId);
    }
}
