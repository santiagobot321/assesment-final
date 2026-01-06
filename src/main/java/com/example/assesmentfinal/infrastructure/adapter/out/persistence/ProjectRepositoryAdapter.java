package com.example.assesmentfinal.infrastructure.adapter.out.persistence;

import com.example.assesmentfinal.domain.model.Project;
import com.example.assesmentfinal.domain.port.out.ProjectRepositoryPort;
import com.example.assesmentfinal.infrastructure.adapter.out.persistence.entity.ProjectEntity;
import com.example.assesmentfinal.infrastructure.adapter.out.persistence.repository.JpaProjectRepository;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class ProjectRepositoryAdapter implements ProjectRepositoryPort {

    private final JpaProjectRepository jpaProjectRepository;

    public ProjectRepositoryAdapter(JpaProjectRepository jpaProjectRepository) {
        this.jpaProjectRepository = jpaProjectRepository;
    }

    @Override
    public Project save(Project project) {
        ProjectEntity entity = new ProjectEntity(
                project.getId(),
                project.getOwnerId(),
                project.getName(),
                project.getStatus(),
                project.isDeleted()
        );
        ProjectEntity savedEntity = jpaProjectRepository.save(entity);
        return mapToDomain(savedEntity);
    }

    @Override
    public Optional<Project> findById(UUID id) {
        return jpaProjectRepository.findById(id).map(this::mapToDomain);
    }

    @Override
    public List<Project> findByOwnerId(UUID ownerId) {
        return jpaProjectRepository.findByOwnerId(ownerId).stream()
                .map(this::mapToDomain)
                .collect(Collectors.toList());
    }

    private Project mapToDomain(ProjectEntity entity) {
        return new Project(
                entity.getId(),
                entity.getOwnerId(),
                entity.getName(),
                entity.getStatus(),
                entity.isDeleted()
        );
    }
}
