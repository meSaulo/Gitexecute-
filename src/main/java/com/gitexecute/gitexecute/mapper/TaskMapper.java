package com.gitexecute.gitexecute.mapper;

import com.gitexecute.gitexecute.domain.model.Task;
import com.gitexecute.gitexecute.entity.BranchEntity;
import com.gitexecute.gitexecute.entity.TaskEntity;
import com.gitexecute.gitexecute.entity.UserEntity;

import java.time.LocalDateTime;

public class TaskMapper {

    public static TaskEntity toEntity(Task task, BranchEntity branch, UserEntity user) {

        TaskEntity entity = new TaskEntity();

        entity.setTitle(task.getTitle());
        entity.setDescription(task.getDescription());
        entity.setStatus(task.getStatus());
        entity.setBranch(branch);
        entity.setUser(user);
        entity.setCreatedAt(LocalDateTime.now());

        return entity;
    }
}