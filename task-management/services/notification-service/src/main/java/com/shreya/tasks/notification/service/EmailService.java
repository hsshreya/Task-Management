package com.shreya.tasks.notification.service;

import com.shreya.tasks.notification.model.TaskEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.mail.from:notifications@taskapp.dev}")
    private String from;

    public void send(TaskEvent event) {
        if (event.getAssigneeName() == null) {
            log.debug("Skipping notification — no assignee for task {}", event.getTaskId());
            return;
        }

        String to      = toEmail(event.getAssigneeName());
        String subject = buildSubject(event);
        String body    = buildBody(event);

        log.info("📧 Sending '{}' email to {} for task '{}'",
                event.getEventType(), to, event.getTaskTitle());

        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setFrom(from);
            msg.setTo(to);
            msg.setSubject(subject);
            msg.setText(body);
            mailSender.send(msg);
        } catch (Exception e) {
            // Never propagate — email failure must not affect task operations
            log.warn("Email send failed (non-fatal): {}", e.getMessage());
        }
    }

    private String toEmail(String fullName) {
        return fullName.toLowerCase().replace(" ", ".") + "@example.com";
    }

    private String buildSubject(TaskEvent e) {
        return switch (e.getEventType()) {
            case "CREATED"              -> "[TaskApp] New task assigned: "     + e.getTaskTitle();
            case "ASSIGNED"             -> "[TaskApp] You've been assigned: "  + e.getTaskTitle();
            case "STATUS_CHANGED"       -> "[TaskApp] Task updated → "         + e.getNewStatus() + ": " + e.getTaskTitle();
            case "DEADLINE_APPROACHING" -> "[TaskApp] ⚠️ Due tomorrow: "       + e.getTaskTitle();
            default                     -> "[TaskApp] Task update: "           + e.getTaskTitle();
        };
    }

    private String buildBody(TaskEvent e) {
        String name = e.getAssigneeName();
        return switch (e.getEventType()) {
            case "CREATED" -> String.format(
                    "Hi %s,\n\nA new task has been assigned to you.\n\nTask: %s\nID: %s\n\nPlease log in to view details.\n\n— Task App",
                    name, e.getTaskTitle(), e.getTaskId());
            case "ASSIGNED" -> String.format(
                    "Hi %s,\n\nYou have been assigned to: %s\n\nLog in to get started.\n\n— Task App",
                    name, e.getTaskTitle());
            case "STATUS_CHANGED" -> String.format(
                    "Hi %s,\n\nTask '%s' status changed to: %s\n\n— Task App",
                    name, e.getTaskTitle(), e.getNewStatus());
            case "DEADLINE_APPROACHING" -> String.format(
                    "Hi %s,\n\nReminder: '%s' is due tomorrow. Please make sure it's completed.\n\n— Task App",
                    name, e.getTaskTitle());
            default -> "Task notification for: " + e.getTaskTitle();
        };
    }
}
