package com.shreya.tasks.notification.model;

import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class TaskEvent {
    private String  eventType;
    private UUID    taskId;
    private String  taskTitle;
    private UUID    assigneeId;
    private String  assigneeName;
    private String  newStatus;
    private Instant occurredAt;
}
