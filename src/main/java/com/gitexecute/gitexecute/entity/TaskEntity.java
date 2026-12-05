package com.gitexecute.gitexecute.entity;

import com.gitexecute.gitexecute.domain.enums.TaskType;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.gitexecute.gitexecute.domain.enums.TaskStatus;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "tasks")
public class TaskEntity {

    @Id
    @GeneratedValue
    private UUID id;

    private String title;

    private String description;

    @Enumerated(EnumType.STRING)
    private TaskStatus status;


    @Enumerated(EnumType.STRING)
    private TaskType type;


    private LocalDateTime updatedAt;

    private LocalDateTime createdAt;

    @ManyToOne
    @JoinColumn(name = "branch_id")
    private BranchEntity branch;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private UserEntity user;


    @JsonIgnore
    @OneToMany(mappedBy = "task", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("number ASC")
    private List<SubtaskEntity> subtasks = new ArrayList<>();

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }


    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public BranchEntity getBranch() {
        return branch;
    }

    public void setBranch(BranchEntity branch) {
        this.branch = branch;
    }

    public List<SubtaskEntity> getSubtasks() {
        return subtasks;
    }

    public UserEntity getUser() {
        return user;
    }

    public void setUser(UserEntity user) {
        this.user = user;
    }

    public TaskType getType() {
        if (type != null) return type;
        return branch != null ? TaskType.fromBranch(branch.getName()) : TaskType.OTHER;
    }

    public void setType(TaskType type) {
        this.type = type;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt != null ? updatedAt : createdAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
