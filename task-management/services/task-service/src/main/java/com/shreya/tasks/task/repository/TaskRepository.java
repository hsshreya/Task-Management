package com.shreya.tasks.task.repository;

import com.shreya.tasks.task.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface TaskRepository extends JpaRepository<Task, UUID> {
    List<Task> findByAssigneeIdOrderByCreatedAtDesc(UUID assigneeId);
    List<Task> findByStatusOrderByUpdatedAtDesc(Task.TaskStatus status);
    List<Task> findAllByOrderByCreatedAtDesc();

    @Query("SELECT t FROM Task t WHERE t.dueDate = :date AND t.status NOT IN ('DONE','CANCELLED')")
    List<Task> findDueTomorrow(@Param("date") LocalDate date);
}
