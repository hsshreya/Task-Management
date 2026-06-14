package com.shreya.tasks.notification;

import com.shreya.tasks.notification.model.TaskEvent;
import com.shreya.tasks.notification.service.EmailService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmailServiceTest {

    @Mock JavaMailSender mailSender;
    @InjectMocks EmailService emailService;

    @org.junit.jupiter.api.BeforeEach
    void setup() { ReflectionTestUtils.setField(emailService, "from", "test@taskapp.dev"); }

    @Test
    void send_withAssignee_sendsEmail() {
        emailService.send(TaskEvent.builder().eventType("ASSIGNED").taskId(UUID.randomUUID())
                .taskTitle("Fix login").assigneeName("Alice Johnson").occurredAt(Instant.now()).build());
        verify(mailSender).send(any(SimpleMailMessage.class));
    }

    @Test
    void send_noAssignee_skipsEmail() {
        emailService.send(TaskEvent.builder().eventType("CREATED").taskId(UUID.randomUUID())
                .taskTitle("Unassigned task").occurredAt(Instant.now()).build());
        verify(mailSender, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void send_deadlineApproaching_sendsWarning() {
        emailService.send(TaskEvent.builder().eventType("DEADLINE_APPROACHING").taskId(UUID.randomUUID())
                .taskTitle("Deploy prod").assigneeName("Bob Smith").occurredAt(Instant.now()).build());
        verify(mailSender).send(any(SimpleMailMessage.class));
    }

    @Test
    void send_mailError_doesNotThrow() {
        doThrow(new RuntimeException("SMTP down")).when(mailSender).send(any(SimpleMailMessage.class));
        emailService.send(TaskEvent.builder().eventType("ASSIGNED").taskId(UUID.randomUUID())
                .taskTitle("Task").assigneeName("Carol White").occurredAt(Instant.now()).build());
        // No exception propagated — task operations must not fail due to email
    }
}
