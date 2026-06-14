package com.shreya.tasks.task.service;

import com.shreya.tasks.task.dto.TaskDtos;
import com.shreya.tasks.task.model.Task;
import com.shreya.tasks.task.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TaskService {

    private final TaskRepository repo;
    private final RabbitTemplate rabbit;

    @Value("${app.rabbitmq.exchange:tasks.exchange}")
    private String exchange;

    @Value("${app.rabbitmq.routing-key:task.event}")
    private String routingKey;

    @Transactional
    public TaskDtos.TaskResponse create(TaskDtos.CreateRequest req, UUID creatorId, String creatorName) {
        Task task = repo.save(Task.builder()
                .title(req.getTitle())
                .description(req.getDescription())
                .priority(req.getPriority() != null ? req.getPriority() : Task.Priority.MEDIUM)
                .assigneeId(req.getAssigneeId())
                .assigneeName(req.getAssigneeName())
                .creatorId(creatorId)
                .creatorName(creatorName)
                .dueDate(req.getDueDate())
                .build());

        publish("CREATED", task);
        if (task.getAssigneeId() != null) publish("ASSIGNED", task);
        return toResponse(task);
    }

    public TaskDtos.TaskResponse getById(UUID id) {
        return toResponse(repo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Task not found: " + id)));
    }

    public List<TaskDtos.TaskResponse> getAll(String assigneeId, String status) {
        List<Task> tasks;
        if (assigneeId != null)
            tasks = repo.findByAssigneeIdOrderByCreatedAtDesc(UUID.fromString(assigneeId));
        else if (status != null)
            tasks = repo.findByStatusOrderByUpdatedAtDesc(Task.TaskStatus.valueOf(status));
        else
            tasks = repo.findAllByOrderByCreatedAtDesc();

        return tasks.stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional
    public TaskDtos.TaskResponse update(UUID id, TaskDtos.UpdateRequest req) {
        Task task = repo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Task not found: " + id));

        boolean statusChanged   = req.getStatus()     != null && req.getStatus() != task.getStatus();
        boolean assigneeChanged = req.getAssigneeId() != null && !req.getAssigneeId().equals(task.getAssigneeId());

        if (req.getTitle()       != null) task.setTitle(req.getTitle());
        if (req.getDescription() != null) task.setDescription(req.getDescription());
        if (req.getStatus()      != null) task.setStatus(req.getStatus());
        if (req.getPriority()    != null) task.setPriority(req.getPriority());
        if (req.getDueDate()     != null) task.setDueDate(req.getDueDate());
        if (req.getAssigneeId()  != null) {
            task.setAssigneeId(req.getAssigneeId());
            task.setAssigneeName(req.getAssigneeName());
        }
        task.setUpdatedAt(Instant.now());
        task = repo.save(task);

        if (statusChanged)   publish("STATUS_CHANGED", task);
        if (assigneeChanged) publish("ASSIGNED", task);
        return toResponse(task);
    }

    @Transactional
    public void delete(UUID id) {
        if (!repo.existsById(id)) throw new IllegalArgumentException("Task not found: " + id);
        repo.deleteById(id);
    }

    @Scheduled(cron = "0 0 8 * * *")
    public void deadlineAlerts() {
        List<Task> due = repo.findDueTomorrow(LocalDate.now().plusDays(1));
        due.forEach(t -> publish("DEADLINE_APPROACHING", t));
        if (!due.isEmpty()) log.info("Sent deadline alerts for {} tasks", due.size());
    }

    // ── helpers ──────────────────────────────────────────

    private void publish(String type, Task task) {
        try {
            rabbit.convertAndSend(exchange, routingKey, TaskDtos.TaskEvent.builder()
                    .eventType(type)
                    .taskId(task.getId())
                    .taskTitle(task.getTitle())
                    .assigneeId(task.getAssigneeId())
                    .assigneeName(task.getAssigneeName())
                    .newStatus(task.getStatus().name())
                    .occurredAt(Instant.now())
                    .build());
        } catch (Exception e) {
            log.warn("Failed to publish {} event: {}", type, e.getMessage());
        }
    }

    private TaskDtos.TaskResponse toResponse(Task t) {
        return TaskDtos.TaskResponse.builder()
                .id(t.getId()).title(t.getTitle()).description(t.getDescription())
                .status(t.getStatus().name()).priority(t.getPriority().name())
                .assigneeId(t.getAssigneeId()).assigneeName(t.getAssigneeName())
                .creatorId(t.getCreatorId()).creatorName(t.getCreatorName())
                .dueDate(t.getDueDate()).createdAt(t.getCreatedAt()).updatedAt(t.getUpdatedAt())
                .build();
    }
}
