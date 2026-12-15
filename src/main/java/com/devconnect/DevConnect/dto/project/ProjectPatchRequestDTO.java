package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectStatus;
import com.fasterxml.jackson.annotation.JsonSetter;

public class ProjectPatchRequestDTO {

    private String title;
    private boolean titleProvided;

    private String description;
    private boolean descriptionProvided;

    private ProjectStatus status;
    private boolean statusProvided;

    private Long ownerId;
    private boolean ownerIdProvided;

    public String getTitle() {
        return title;
    }

    @JsonSetter("title")
    public void setTitle(String title) {
        this.title = title;
        this.titleProvided = true;
    }

    public boolean hasTitle() {
        return titleProvided;
    }

    public String getDescription() {
        return description;
    }

    @JsonSetter("description")
    public void setDescription(String description) {
        this.description = description;
        this.descriptionProvided = true;
    }

    public boolean hasDescription() {
        return descriptionProvided;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    @JsonSetter("status")
    public void setStatus(ProjectStatus status) {
        this.status = status;
        this.statusProvided = true;
    }

    public boolean hasStatus() {
        return statusProvided;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    @JsonSetter("ownerId")
    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
        this.ownerIdProvided = true;
    }

    public boolean hasOwnerId() {
        return ownerIdProvided;
    }
}
