package com.shreya.tasks.task.dto;

import com.shreya.tasks.task.model.Task;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public class TaskDtos {

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class CreateRequest {
        @NotBlank private String title;
        private String description;
        private Task.Priority priority;
        private UUID assigneeId;
        private String assigneeName;
        private LocalDate dueDate;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class UpdateRequest {
        private String title;
        private String description;
        private Task.TaskStatus status;
        private Task.Priority priority;
        private UUID assigneeId;
        private String assigneeName;
        private LocalDate dueDate;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class TaskResponse {
        private UUID id;
        private String title;
        private String description;
        private String status;
        private String priority;
        private UUID assigneeId;
        private String assigneeName;
        private UUID creatorId;
        private String creatorName;
        private LocalDate dueDate;
        private Instant createdAt;
        private Instant updatedAt;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class TaskEvent {
        private String eventType;
        private UUID taskId;
        private String taskTitle;
        private UUID assigneeId;
        private String assigneeName;
        private String newStatus;
        private Instant occurredAt;
    }
}
