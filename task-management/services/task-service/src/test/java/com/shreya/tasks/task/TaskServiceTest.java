package com.shreya.tasks.task;

import com.shreya.tasks.task.dto.TaskDtos;
import com.shreya.tasks.task.model.Task;
import com.shreya.tasks.task.repository.TaskRepository;
import com.shreya.tasks.task.service.TaskService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock TaskRepository repo;
    @Mock RabbitTemplate rabbit;
    @InjectMocks TaskService taskService;

    @org.junit.jupiter.api.BeforeEach
    void setup() {
        ReflectionTestUtils.setField(taskService, "exchange", "tasks.exchange");
        ReflectionTestUtils.setField(taskService, "routingKey", "task.event");
    }

    @Test
    void create_noAssignee_publishesCreatedOnly() {
        var req = new TaskDtos.CreateRequest("Fix login bug", null, Task.Priority.HIGH, null, null, null);
        UUID creatorId = UUID.randomUUID();

        Task saved = Task.builder().id(UUID.randomUUID()).title("Fix login bug")
                .status(Task.TaskStatus.TODO).priority(Task.Priority.HIGH)
                .creatorId(creatorId).creatorName("Alice").build();
        when(repo.save(any())).thenReturn(saved);

        TaskDtos.TaskResponse res = taskService.create(req, creatorId, "Alice");

        assertThat(res.getTitle()).isEqualTo("Fix login bug");
        assertThat(res.getStatus()).isEqualTo("TODO");
        verify(rabbit, times(1)).convertAndSend(anyString(), anyString(), any(TaskDtos.TaskEvent.class));
    }

    @Test
    void create_withAssignee_publishesCreatedAndAssigned() {
        UUID assigneeId = UUID.randomUUID();
        var req = new TaskDtos.CreateRequest("Deploy service", null, Task.Priority.MEDIUM, assigneeId, "Bob", null);

        Task saved = Task.builder().id(UUID.randomUUID()).title("Deploy service")
                .status(Task.TaskStatus.TODO).priority(Task.Priority.MEDIUM)
                .assigneeId(assigneeId).assigneeName("Bob")
                .creatorId(UUID.randomUUID()).creatorName("Alice").build();
        when(repo.save(any())).thenReturn(saved);

        taskService.create(req, UUID.randomUUID(), "Alice");

        // CREATED + ASSIGNED = 2 events
        verify(rabbit, times(2)).convertAndSend(anyString(), anyString(), any(TaskDtos.TaskEvent.class));
    }

    @Test
    void getAll_noFilter_returnsAllTasks() {
        List<Task> tasks = List.of(
                Task.builder().id(UUID.randomUUID()).title("Task A").status(Task.TaskStatus.TODO)
                        .priority(Task.Priority.LOW).creatorId(UUID.randomUUID()).build(),
                Task.builder().id(UUID.randomUUID()).title("Task B").status(Task.TaskStatus.DONE)
                        .priority(Task.Priority.HIGH).creatorId(UUID.randomUUID()).build()
        );
        when(repo.findAllByOrderByCreatedAtDesc()).thenReturn(tasks);

        List<TaskDtos.TaskResponse> result = taskService.getAll(null, null);
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getTitle()).isEqualTo("Task A");
    }

    @Test
    void update_statusChange_publishesStatusChangedEvent() {
        UUID taskId = UUID.randomUUID();
        Task existing = Task.builder().id(taskId).title("Old title")
                .status(Task.TaskStatus.TODO).priority(Task.Priority.LOW)
                .creatorId(UUID.randomUUID()).build();
        when(repo.findById(taskId)).thenReturn(Optional.of(existing));
        when(repo.save(any())).thenReturn(existing);

        var req = new TaskDtos.UpdateRequest(null, null, Task.TaskStatus.IN_PROGRESS, null, null, null, null);
        taskService.update(taskId, req);

        verify(rabbit).convertAndSend(anyString(), anyString(), any(TaskDtos.TaskEvent.class));
    }

    @Test
    void delete_notFound_throws() {
        UUID id = UUID.randomUUID();
        when(repo.existsById(id)).thenReturn(false);
        assertThatThrownBy(() -> taskService.delete(id))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("not found");
    }
}
