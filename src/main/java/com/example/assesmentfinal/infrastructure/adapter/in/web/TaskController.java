package com.example.assesmentfinal.infrastructure.adapter.in.web;

import com.example.assesmentfinal.domain.model.Task;
import com.example.assesmentfinal.domain.port.in.CompleteTaskUseCase;
import com.example.assesmentfinal.domain.port.in.CreateTaskUseCase;
import com.example.assesmentfinal.domain.port.in.GetTasksUseCase;
import com.example.assesmentfinal.infrastructure.adapter.in.web.dto.CreateTaskRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class TaskController {

    private final CreateTaskUseCase createTaskUseCase;
    private final CompleteTaskUseCase completeTaskUseCase;
    private final GetTasksUseCase getTasksUseCase;

    public TaskController(CreateTaskUseCase createTaskUseCase, CompleteTaskUseCase completeTaskUseCase, GetTasksUseCase getTasksUseCase) {
        this.createTaskUseCase = createTaskUseCase;
        this.completeTaskUseCase = completeTaskUseCase;
        this.getTasksUseCase = getTasksUseCase;
    }

    @PostMapping("/projects/{projectId}/tasks")
    public ResponseEntity<Task> createTask(@PathVariable UUID projectId, @RequestBody CreateTaskRequest request) {
        return ResponseEntity.ok(createTaskUseCase.createTask(projectId, request.getTitle()));
    }

    @PatchMapping("/tasks/{id}/complete")
    public ResponseEntity<Task> completeTask(@PathVariable UUID id) {
        return ResponseEntity.ok(completeTaskUseCase.completeTask(id));
    }
    
    @GetMapping("/projects/{projectId}/tasks")
    public ResponseEntity<List<Task>> getTasks(@PathVariable UUID projectId) {
        return ResponseEntity.ok(getTasksUseCase.getTasksByProject(projectId));
    }
}
