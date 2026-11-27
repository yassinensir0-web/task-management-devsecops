package com.devsecops.taskmanager.service;

import com.devsecops.taskmanager.entity.Task;
import com.devsecops.taskmanager.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskService taskService;

    private Task task;

    @BeforeEach
    void setUp() {
        task = new Task(
                1L,
                "Complete DevOps project",
                "Finish Spring Boot application",
                false
        );
    }

    @Test
    void testGetAllTasks() {
        when(taskRepository.findAll()).thenReturn(List.of(task));

        List<Task> result = taskService.getAllTasks();

        assertEquals(1, result.size());
        assertEquals("Complete DevOps project", result.get(0).getTitle());
        verify(taskRepository).findAll();
    }

    @Test
    void testCreateTask() {
        when(taskRepository.save(task)).thenReturn(task);

        Task result = taskService.createTask(task);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        verify(taskRepository).save(task);
    }

    @Test
    void testUpdateTask() {
        Task updatedTask = new Task(
                null,
                "Updated project",
                "Build Docker image",
                true
        );

        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        Optional<Task> result =
                taskService.updateTask(1L, updatedTask);

        assertTrue(result.isPresent());
        assertEquals("Updated project", result.get().getTitle());
        assertEquals("Build Docker image", result.get().getDescription());
        assertTrue(result.get().isCompleted());
    }

    @Test
    void testDeleteTask() {
        when(taskRepository.deleteById(1L)).thenReturn(true);

        boolean result = taskService.deleteTask(1L);

        assertTrue(result);
        verify(taskRepository).deleteById(1L);
    }
}
