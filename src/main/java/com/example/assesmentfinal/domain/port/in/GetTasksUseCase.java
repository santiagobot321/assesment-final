package com.example.assesmentfinal.domain.port.in;

import com.example.assesmentfinal.domain.model.Task;
import java.util.List;
import java.util.UUID;

public interface GetTasksUseCase {
    List<Task> getTasksByProject(UUID projectId);
}
