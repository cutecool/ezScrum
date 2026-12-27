package com.ezscrum.task.domain.model;

import com.ezscrum.task.domain.enums.TaskStatus;

public class TaskObject {

    private long objectId;
    private long viewId;
    private long projectId;
    private Long storyId;
    private long handlerId;
    private String name = "";
    private String notes = "";
    private double estimation = 0;
    private double remains = 0;
    private double actual = 0;
    private TaskStatus status = TaskStatus.UNCHECK;
    private long createTime;
    private long updateTime;

    public TaskObject() {
    }

    public TaskObject(long projectId) {
        this.projectId = projectId;
    }

    public TaskObject setId(long id) {
        this.objectId = id;
        return this;
    }

    public TaskObject setTaskId(long taskId) {
        this.viewId = taskId;
        return this;
    }

    public TaskObject setProjectId(long projectId) {
        this.projectId = projectId;
        return this;
    }

    public TaskObject setName(String name) {
        this.name = handleSpecialChar(name);
        return this;
    }

    public TaskObject setHandlerId(long handlerId) {
        this.handlerId = handlerId;
        return this;
    }

    public TaskObject setEstimate(double estimate) {
        this.estimation = estimate;
        return this;
    }

    public TaskObject setRemains(double remains) {
        this.remains = remains;
        return this;
    }

    public TaskObject setActual(double actual) {
        this.actual = actual;
        return this;
    }

    public TaskObject setNotes(String notes) {
        this.notes = handleSpecialChar(notes);
        return this;
    }

    public TaskObject setStatus(TaskStatus status) {
        this.status = status;
        return this;
    }

    public TaskObject setStoryId(Long storyId) {
        this.storyId = storyId;
        return this;
    }

    public TaskObject setCreateTime(long createTime) {
        this.createTime = createTime;
        return this;
    }

    public TaskObject setUpdateTime(long updateTime) {
        this.updateTime = updateTime;
        return this;
    }

    public long getId() {
        return objectId;
    }

    public long getTaskId() {
        return viewId;
    }

    public String getName() {
        return name;
    }

    public long getHandlerId() {
        return handlerId;
    }

    public double getEstimate() {
        return estimation;
    }

    public double getRemains() {
        return remains;
    }

    public double getActual() {
        return actual;
    }

    public String getNotes() {
        return notes;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public String getStatusString() {
        return status != null ? status.getName() : TaskStatus.UNCHECK.getName();
    }

    public long getProjectId() {
        return projectId;
    }

    public Long getStoryId() {
        return storyId;
    }

    public long getCreateTime() {
        return createTime;
    }

    public long getUpdateTime() {
        return updateTime;
    }

    private String handleSpecialChar(String str) {
        if (str == null) {
            return "";
        }
        if (str.contains(System.lineSeparator())) {
            return str.replace(System.lineSeparator(), "<br/>");
        }
        return str;
    }
}
