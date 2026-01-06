package com.example.assesmentfinal.infrastructure.config;

import com.example.assesmentfinal.application.service.ProjectService;
import com.example.assesmentfinal.application.service.TaskService;
import com.example.assesmentfinal.domain.port.out.AuditLogPort;
import com.example.assesmentfinal.domain.port.out.CurrentUserPort;
import com.example.assesmentfinal.domain.port.out.NotificationPort;
import com.example.assesmentfinal.domain.port.out.ProjectRepositoryPort;
import com.example.assesmentfinal.domain.port.out.TaskRepositoryPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfiguration {

    @Bean
    public ProjectService projectService(ProjectRepositoryPort projectRepository,
                                         TaskRepositoryPort taskRepository,
                                         CurrentUserPort currentUserPort,
                                         AuditLogPort auditLogPort,
                                         NotificationPort notificationPort) {
        return new ProjectService(projectRepository, taskRepository, currentUserPort, auditLogPort, notificationPort);
    }

    @Bean
    public TaskService taskService(TaskRepositoryPort taskRepository,
                                   ProjectRepositoryPort projectRepository,
                                   CurrentUserPort currentUserPort,
                                   AuditLogPort auditLogPort,
                                   NotificationPort notificationPort) {
        return new TaskService(taskRepository, projectRepository, currentUserPort, auditLogPort, notificationPort);
    }
}
