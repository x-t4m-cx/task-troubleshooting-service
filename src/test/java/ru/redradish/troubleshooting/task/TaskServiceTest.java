package ru.redradish.troubleshooting.task;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.redradish.troubleshooting.exception.NotFoundException;
import ru.redradish.troubleshooting.dto.TaskRequest;
import ru.redradish.troubleshooting.dto.TaskResponse;
import ru.redradish.troubleshooting.repository.TaskRepository;
import ru.redradish.troubleshooting.service.TaskService;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskService taskService;

    private TaskRequest request;

    @BeforeEach
    void setUp() {
        request = new TaskRequest("Task title", "Task description", TaskStatus.TODO);
    }

    @Test
    void createShouldSaveEntity() {
        TaskEntity entity = new TaskEntity();
        entity.setId(1L);
        entity.setTitle(request.title());
        entity.setDescription(request.description());
        entity.setStatus(request.status());
        when(taskRepository.save(any(TaskEntity.class))).thenReturn(entity);

        TaskResponse response = taskService.create(request);

        assertEquals(1L, response.id());
        assertEquals("Task title", response.title());
    }

    @Test
    void getByIdShouldThrowWhenTaskMissing() {
        when(taskRepository.findById(77L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> taskService.getById(77L));
    }

    @Test
    void simulateLoadShouldReturnPositiveChecksum() {
        long checksum = taskService.simulateCpuLoad(1);
        assertTrue(checksum > 0);
    }
}
