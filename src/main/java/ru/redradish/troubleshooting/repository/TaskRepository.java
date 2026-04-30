package ru.redradish.troubleshooting.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.redradish.troubleshooting.task.TaskEntity;

public interface TaskRepository extends JpaRepository<TaskEntity, Long> {
}
