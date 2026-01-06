package com.example.assesmentfinal.domain.port.in;

import com.example.assesmentfinal.domain.model.Project;
import java.util.List;

public interface GetProjectsUseCase {
    List<Project> getMyProjects();
}
