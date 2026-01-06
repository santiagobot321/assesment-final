package com.example.assesmentfinal.domain.port.in;

import com.example.assesmentfinal.domain.model.Task;
import java.util.UUID;

public interface CompleteTaskUseCase {
    Task completeTask(UUID taskId);
}
