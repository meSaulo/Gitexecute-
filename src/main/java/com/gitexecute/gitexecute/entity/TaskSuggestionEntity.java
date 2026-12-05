package com.gitexecute.gitexecute.entity;

import com.gitexecute.gitexecute.domain.enums.TaskType;

import com.gitexecute.gitexecute.domain.enums.TaskStatus;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "task_suggestions")
public class TaskSuggestionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String suggestedTitle;

    @Enumerated(EnumType.STRING)
    private TaskType suggestedType;

    @Enumerated(EnumType.STRING)
    private TaskStatus status;

    @ManyToOne
    @JoinColumn(name = "repository_id")
    private RepositoryEntity repository;


    @ManyToOne
    @JoinColumn(name = "branch_id")
    private BranchEntity branch;

    private LocalDateTime createdAt;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getSuggestedTitle() {
        return suggestedTitle;
    }

    public void setSuggestedTitle(String suggestedTitle) {
        this.suggestedTitle = suggestedTitle;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }

    public RepositoryEntity getRepository() {
        return repository;
    }

    public void setRepository(RepositoryEntity repository) {
        this.repository = repository;
    }

    public BranchEntity getBranch() {
        return branch;
    }

    public void setBranch(BranchEntity branch) {
        this.branch = branch;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public TaskType getSuggestedType() {
        if (suggestedType != null) return suggestedType;
        return branch != null ? TaskType.fromBranch(branch.getName()) : TaskType.OTHER;
    }

    public void setSuggestedType(TaskType suggestedType) {
        this.suggestedType = suggestedType;
    }
}
