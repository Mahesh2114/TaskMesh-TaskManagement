package com.taskmesh.taskmanagement.repo;

import com.taskmesh.taskmanagement.entity.Task;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TaskRepo extends JpaRepository<Task,Long> {
    Page<Task> findByProjectId(Long projectId, Pageable pageable);
}
