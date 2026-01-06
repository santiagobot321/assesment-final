package com.example.assesmentfinal.infrastructure.adapter.in.web;

import com.example.assesmentfinal.domain.model.Project;
import com.example.assesmentfinal.domain.port.in.ActivateProjectUseCase;
import com.example.assesmentfinal.domain.port.in.CreateProjectUseCase;
import com.example.assesmentfinal.domain.port.in.GetProjectsUseCase;
import com.example.assesmentfinal.infrastructure.adapter.in.web.dto.CreateProjectRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final CreateProjectUseCase createProjectUseCase;
    private final ActivateProjectUseCase activateProjectUseCase;
    private final GetProjectsUseCase getProjectsUseCase;

    public ProjectController(CreateProjectUseCase createProjectUseCase, ActivateProjectUseCase activateProjectUseCase, GetProjectsUseCase getProjectsUseCase) {
        this.createProjectUseCase = createProjectUseCase;
        this.activateProjectUseCase = activateProjectUseCase;
        this.getProjectsUseCase = getProjectsUseCase;
    }

    @PostMapping
    public ResponseEntity<Project> createProject(@RequestBody CreateProjectRequest request) {
        return ResponseEntity.ok(createProjectUseCase.createProject(request.getName()));
    }

    @GetMapping
    public ResponseEntity<List<Project>> getProjects() {
        return ResponseEntity.ok(getProjectsUseCase.getMyProjects());
    }

    @PatchMapping("/{id}/activate")
    public ResponseEntity<Project> activateProject(@PathVariable UUID id) {
        return ResponseEntity.ok(activateProjectUseCase.activateProject(id));
    }
}
