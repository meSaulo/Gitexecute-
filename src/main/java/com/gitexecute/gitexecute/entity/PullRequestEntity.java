package com.gitexecute.gitexecute.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.gitexecute.gitexecute.domain.enums.ReviewState;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "pull_request")
public class PullRequestEntity {

    @Id
    @GeneratedValue
    private UUID id;


    private Integer number;

    private String title;


    private String status;

    private String url;

    private Boolean merged;

    private Boolean draft;

    @Enumerated(EnumType.STRING)
    private ReviewState reviewState;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "task_id")
    private TaskEntity task;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public Integer getNumber() { return number; }
    public void setNumber(Integer number) { this.number = number; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }


    public boolean isMerged() { return Boolean.TRUE.equals(merged); }
    public void setMerged(boolean merged) { this.merged = merged; }

    public boolean isDraft() { return Boolean.TRUE.equals(draft); }
    public void setDraft(boolean draft) { this.draft = draft; }

    public ReviewState getReviewState() {
        return reviewState == null ? ReviewState.NONE : reviewState;
    }
    public void setReviewState(ReviewState reviewState) { this.reviewState = reviewState; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public TaskEntity getTask() { return task; }
    public void setTask(TaskEntity task) { this.task = task; }

    public LocalDateTime getUpdatedAt() {
        return updatedAt != null ? updatedAt : createdAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
