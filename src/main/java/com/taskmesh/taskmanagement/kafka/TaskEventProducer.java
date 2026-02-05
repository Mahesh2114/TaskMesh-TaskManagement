package com.taskmesh.taskmanagement.kafka;

import com.taskmesh.taskmanagement.entity.Task;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.databind.ObjectMapper;


import java.util.HashMap;
import java.util.Map;

@Component
public class TaskEventProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper mapper = new ObjectMapper();

    public TaskEventProducer(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void taskCreated(Task task) {
        send("TASK_CREATED", task);
    }

    public void taskStatusUpdated(Task task) {
        send("TASK_STATUS_UPDATED", task);
    }

    private void send(String type, Task task) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("type", type);
            event.put("taskId", task.getId());
            event.put("projectId", task.getProjectId());
            event.put("status", task.getStatus());

            kafkaTemplate.send("task-events", mapper.writeValueAsString(event));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
