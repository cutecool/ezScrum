package com.ezscrum.unplanned.domain.model;

import com.ezscrum.unplanned.domain.enums.UnplannedStatus;

public class UnplannedObject {

    private long objectId;
    private long viewId;
    private long projectObjectId;
    private long sprintObjectId;
    private long handlerId;
    private String name;
    private String notes;
    private int estimation;
    private int actual;
    private UnplannedStatus status = UnplannedStatus.NEW;
    private long createTime;
    private long updateTime;

    public UnplannedObject setObjectId(long objectId) {
        this.objectId = objectId;
        return this;
    }

    public UnplannedObject setViewId(long viewId) {
        this.viewId = viewId;
        return this;
    }

    public UnplannedObject setProjectObjectId(long projectObjectId) {
        this.projectObjectId = projectObjectId;
        return this;
    }

    public UnplannedObject setName(String name) {
        this.name = name;
        return this;
    }

    public UnplannedObject setHandlerId(long handlerId) {
        this.handlerId = handlerId;
        return this;
    }

    public UnplannedObject setEstimation(int estimation) {
        this.estimation = estimation;
        return this;
    }

    public UnplannedObject setActual(int actual) {
        this.actual = actual;
        return this;
    }

    public UnplannedObject setNotes(String notes) {
        this.notes = notes;
        return this;
    }

    public UnplannedObject setStatus(UnplannedStatus status) {
        this.status = status;
        return this;
    }

    public UnplannedObject setSprintObjectId(long sprintObjectId) {
        this.sprintObjectId = sprintObjectId;
        return this;
    }

    public UnplannedObject setCreateTime(long createTime) {
        this.createTime = createTime;
        return this;
    }

    public UnplannedObject setUpdateTime(long updateTime) {
        this.updateTime = updateTime;
        return this;
    }

    public long getObjectId() {
        return objectId;
    }

    public long getViewId() {
        return viewId;
    }

    public String getName() {
        return name;
    }

    public long getHandlerId() {
        return handlerId;
    }

    public int getEstimation() {
        return estimation;
    }

    public int getActual() {
        return actual;
    }

    public String getNotes() {
        return notes;
    }

    public UnplannedStatus getStatus() {
        return status;
    }

    public long getProjectObjectId() {
        return projectObjectId;
    }

    public long getSprintObjectId() {
        return sprintObjectId;
    }

    public long getCreateTime() {
        return createTime;
    }

    public long getUpdateTime() {
        return updateTime;
    }
}
