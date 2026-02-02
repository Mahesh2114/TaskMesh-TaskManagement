package com.taskmesh.taskmanagement.service;

import com.taskmesh.taskmanagement.client.ProjectClient;
import com.taskmesh.taskmanagement.dto.CreateTask;
import com.taskmesh.taskmanagement.entity.Task;
import com.taskmesh.taskmanagement.entity.TaskStatus;
import com.taskmesh.taskmanagement.kafka.TaskEventProducer;
import com.taskmesh.taskmanagement.repo.TaskRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class TaskService {

    private final TaskRepo taskRepository;
    private final ProjectClient projectClient;
    private final TaskEventProducer producer;

    public TaskService(TaskRepo taskRepository, ProjectClient projectClient, TaskEventProducer producer) {
        this.taskRepository = taskRepository;
        this.projectClient = projectClient;
        this.producer = producer;
    }

    public Task createTask(CreateTask req, Long creatorId, String token) {

        projectClient.verifyManager(req.getProjectId(), token);
        projectClient.verifyMember(req.getProjectId(), req.getAssignedUserId(), token);

        Task task = new Task();
        task.setTitle(req.getTitle());
        task.setDescription(req.getDescription());
        task.setProjectId(req.getProjectId());
        task.setAssignedUserId(req.getAssignedUserId());
        task.setPriority(req.getPriority());
        task.setDueDate(req.getDueDate());
        task.setStatus(TaskStatus.TODO);
        task.setCreatedAt(LocalDateTime.now());

        Task saved = taskRepository.save(task);
        producer.taskCreated(saved);

        return saved;
    }

    public Task updateStatus(Long taskId, TaskStatus status, Long userId) {

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        if (!task.getAssignedUserId().equals(userId)) {
            throw new AccessDeniedException("Not assigned user");
        }

        if (task.getStatus() == TaskStatus.TODO && status != TaskStatus.IN_PROGRESS ||
                task.getStatus() == TaskStatus.IN_PROGRESS && status != TaskStatus.DONE) {
            throw new IllegalStateException("Invalid status transition");
        }

        task.setStatus(status);
        Task updated = taskRepository.save(task);
        producer.taskStatusUpdated(updated);

        return updated;
    }

    public Page<Task> getTasks(Long projectId, Pageable pageable, String token, Long userId) {

        projectClient.verifyMember(projectId, userId, token);
        return taskRepository.findByProjectId(projectId, pageable);
    }
}
