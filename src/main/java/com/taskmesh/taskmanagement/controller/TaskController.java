package com.taskmesh.taskmanagement.controller;

import com.taskmesh.taskmanagement.dto.CreateTask;
import com.taskmesh.taskmanagement.dto.UpdateTask;
import com.taskmesh.taskmanagement.entity.Task;
import com.taskmesh.taskmanagement.service.TaskService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<Task> create(
            @RequestBody CreateTask req,
            @RequestHeader("Authorization") String token,
            Authentication auth) {

        Long userId = Long.parseLong(auth.getName());
        return ResponseEntity.ok(taskService.createTask(req, userId, token));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Task> updateStatus(
            @PathVariable Long id,
            @RequestBody UpdateTask req,
            Authentication auth) {

        Long userId = Long.parseLong(auth.getName());
        return ResponseEntity.ok(taskService.updateStatus(id, req.getStatus(), userId));
    }

    @GetMapping("/project/{projectId}")
    public ResponseEntity<Page<Task>> getTasks(
            @PathVariable Long projectId,
            Pageable pageable,
            @RequestHeader("Authorization") String token,
            Authentication auth) {

        Long userId = Long.parseLong(auth.getName());
        return ResponseEntity.ok(taskService.getTasks(projectId, pageable, token, userId));
    }

}
