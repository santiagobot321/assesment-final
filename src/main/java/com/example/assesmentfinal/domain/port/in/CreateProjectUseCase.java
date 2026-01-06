package com.example.assesmentfinal.domain.port.in;

import com.example.assesmentfinal.domain.model.Project;

public interface CreateProjectUseCase {
    Project createProject(String name);
}
