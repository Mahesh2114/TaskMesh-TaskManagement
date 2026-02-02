package com.taskmesh.taskmanagement.dto;

import com.taskmesh.taskmanagement.entity.TaskStatus;
import lombok.Data;

@Data
public class UpdateTask {
    private TaskStatus status;

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }
}
