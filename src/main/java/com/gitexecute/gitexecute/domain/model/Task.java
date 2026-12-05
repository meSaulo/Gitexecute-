package com.gitexecute.gitexecute.domain.model;

import com.gitexecute.gitexecute.domain.enums.TaskStatus;

public class Task {

    private String title;
    private String description;
    private TaskStatus status;

    public void validate() {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Título obrigatório");
        }
    }

    public void start() {
        this.status = TaskStatus.IN_PROGRESS;
    }

    public void finish() {
        this.status = TaskStatus.DONE;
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
}