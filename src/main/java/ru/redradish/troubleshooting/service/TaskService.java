package ru.redradish.troubleshooting.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ru.redradish.troubleshooting.exception.NotFoundException;
import ru.redradish.troubleshooting.dto.TaskRequest;
import ru.redradish.troubleshooting.dto.TaskResponse;
import ru.redradish.troubleshooting.repository.TaskRepository;
import ru.redradish.troubleshooting.task.TaskEntity;

import java.util.List;

@Service
public class TaskService {
    private static final Logger log = LoggerFactory.getLogger(TaskService.class);
    private static final long LOAD_LOOP_BASE = 5_000_000L;

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public TaskResponse create(TaskRequest request) {
        log.info("Creating task with title='{}'", request.title());
        TaskEntity entity = toEntity(request);
        TaskEntity saved = taskRepository.save(entity);
        log.debug("Task created with id={}", saved.getId());
        return toResponse(saved);
    }

    public List<TaskResponse> getAll() {
        log.debug("Fetching all tasks");
        return taskRepository.findAll().stream().map(this::toResponse).toList();
    }

    public TaskResponse getById(Long id) {
        log.debug("Fetching task by id={}", id);
        TaskEntity entity = taskRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Task with id=" + id + " not found"));
        return toResponse(entity);
    }

    public TaskResponse update(Long id, TaskRequest request) {
        log.info("Updating task id={}", id);
        TaskEntity entity = taskRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Task with id=" + id + " not found"));
        entity.setTitle(request.title());
        entity.setDescription(request.description());
        entity.setStatus(request.status());
        TaskEntity updated = taskRepository.save(entity);
        log.debug("Task id={} has been updated", id);
        return toResponse(updated);
    }

    public void delete(Long id) {
        if (!taskRepository.existsById(id)) {
            throw new NotFoundException("Task with id=" + id + " not found");
        }
        taskRepository.deleteById(id);
        log.info("Task id={} has been deleted", id);
    }

    public long simulateCpuLoad(int multiplier) {
        int normalized = Math.max(multiplier, 1);
        long iterations = LOAD_LOOP_BASE * normalized;
        log.warn("CPU load simulation started, iterations={}", iterations);

        long checksum = 0;
        for (long i = 1; i <= iterations; i++) {
            checksum += (i * 31) % 17;
            if (i % 2_000_000 == 0) {
                log.trace("Load loop progress: {} / {}", i, iterations);
            }
        }

        log.error("CPU load simulation finished, checksum={}", checksum);
        return checksum;
    }

    private TaskEntity toEntity(TaskRequest request) {
        TaskEntity entity = new TaskEntity();
        entity.setTitle(request.title());
        entity.setDescription(request.description());
        entity.setStatus(request.status());
        return entity;
    }

    private TaskResponse toResponse(TaskEntity entity) {
        return new TaskResponse(
                entity.getId(),
                entity.getTitle(),
                entity.getDescription(),
                entity.getStatus(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
