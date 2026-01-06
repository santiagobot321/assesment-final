package com.example.assesmentfinal.infrastructure.adapter.out.persistence;

import com.example.assesmentfinal.domain.model.Task;
import com.example.assesmentfinal.domain.port.out.TaskRepositoryPort;
import com.example.assesmentfinal.infrastructure.adapter.out.persistence.entity.TaskEntity;
import com.example.assesmentfinal.infrastructure.adapter.out.persistence.repository.JpaTaskRepository;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class TaskRepositoryAdapter implements TaskRepositoryPort {

    private final JpaTaskRepository jpaTaskRepository;

    public TaskRepositoryAdapter(JpaTaskRepository jpaTaskRepository) {
        this.jpaTaskRepository = jpaTaskRepository;
    }

    @Override
    public Task save(Task task) {
        TaskEntity entity = new TaskEntity(
                task.getId(),
                task.getProjectId(),
                task.getTitle(),
                task.isCompleted(),
                task.isDeleted()
        );
        TaskEntity savedEntity = jpaTaskRepository.save(entity);
        return mapToDomain(savedEntity);
    }

    @Override
    public Optional<Task> findById(UUID id) {
        return jpaTaskRepository.findById(id).map(this::mapToDomain);
    }

    @Override
    public List<Task> findByProjectId(UUID projectId) {
        return jpaTaskRepository.findByProjectId(projectId).stream()
                .map(this::mapToDomain)
                .collect(Collectors.toList());
    }

    @Override
    public int countActiveTasksByProjectId(UUID projectId) {
        return jpaTaskRepository.countActiveTasksByProjectId(projectId);
    }

    private Task mapToDomain(TaskEntity entity) {
        return new Task(
                entity.getId(),
                entity.getProjectId(),
                entity.getTitle(),
                entity.isCompleted(),
                entity.isDeleted()
        );
    }
}
