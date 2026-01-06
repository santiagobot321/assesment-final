package com.example.assesmentfinal.infrastructure.adapter.out.persistence.repository;

import com.example.assesmentfinal.infrastructure.adapter.out.persistence.entity.TaskEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.UUID;

public interface JpaTaskRepository extends JpaRepository<TaskEntity, UUID> {
    List<TaskEntity> findByProjectId(UUID projectId);
    
    @Query("SELECT COUNT(t) FROM TaskEntity t WHERE t.projectId = :projectId AND t.completed = false AND t.deleted = false")
    int countActiveTasksByProjectId(UUID projectId);
}
