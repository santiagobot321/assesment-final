package com.example.assesmentfinal.domain.port.in;

import com.example.assesmentfinal.domain.model.Project;
import java.util.UUID;

public interface ActivateProjectUseCase {
    Project activateProject(UUID projectId);
}
