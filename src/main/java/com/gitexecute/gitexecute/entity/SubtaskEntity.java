package com.gitexecute.gitexecute.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.gitexecute.gitexecute.domain.enums.SubtaskStatus;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "subtask",
        uniqueConstraints = @UniqueConstraint(columnNames = {"task_id", "number"})
)
public class SubtaskEntity {

    @Id
    @GeneratedValue
    private UUID id;


    private Integer number;

    private String title;

    @Enumerated(EnumType.STRING)
    private SubtaskStatus status;

    private LocalDateTime createdAt;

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

    public SubtaskStatus getStatus() { return status; }
    public void setStatus(SubtaskStatus status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public TaskEntity getTask() { return task; }
    public void setTask(TaskEntity task) { this.task = task; }
}
