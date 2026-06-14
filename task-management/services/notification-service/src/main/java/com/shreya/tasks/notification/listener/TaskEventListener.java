package com.shreya.tasks.notification.listener;

import com.shreya.tasks.notification.model.TaskEvent;
import com.shreya.tasks.notification.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class TaskEventListener {

    private final EmailService emailService;

    @RabbitListener(queues = "${app.rabbitmq.queue:task.events}")
    public void onEvent(TaskEvent event) {
        log.info("Received event: type={} taskId={}", event.getEventType(), event.getTaskId());
        try {
            emailService.send(event);
        } catch (Exception e) {
            log.error("Event processing failed (not re-queued): {}", e.getMessage());
        }
    }
}
