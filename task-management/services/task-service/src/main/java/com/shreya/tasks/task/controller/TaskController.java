package com.shreya.tasks.task.controller;

import com.shreya.tasks.task.dto.TaskDtos;
import com.shreya.tasks.task.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @PostMapping
    public ResponseEntity<TaskDtos.TaskResponse> create(
            @Valid @RequestBody TaskDtos.CreateRequest req,
            @RequestHeader("X-User-Id")   String userId,
            @RequestHeader("X-User-Name") String userName) {
        return ResponseEntity.status(201)
                .body(taskService.create(req, UUID.fromString(userId), userName));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskDtos.TaskResponse> get(@PathVariable UUID id) {
        return ResponseEntity.ok(taskService.getById(id));
    }

    @GetMapping
    public ResponseEntity<List<TaskDtos.TaskResponse>> list(
            @RequestParam(required = false) String assigneeId,
            @RequestParam(required = false) String status) {
        return ResponseEntity.ok(taskService.getAll(assigneeId, status));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TaskDtos.TaskResponse> update(
            @PathVariable UUID id,
            @RequestBody TaskDtos.UpdateRequest req) {
        return ResponseEntity.ok(taskService.update(id, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        taskService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP", "service", "task-service"));
    }
}
