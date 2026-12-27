package com.ezscrum.retrospective.domain.model;

public class RetrospectiveObject {

    public static final String TYPE_GOOD = "Good";
    public static final String TYPE_IMPROVEMENT = "Improvement";
    public static final String STATUS_NEW = "new";
    public static final String STATUS_CLOSED = "closed";
    public static final String STATUS_RESOLVED = "resolved";
    public static final String STATUS_ASSIGNED = "assigned";

    private long id;
    private long viewId;
    private long projectId;
    private long sprintId;
    private String name = "";
    private String description = "";
    private String type = "";
    private String status = "";
    private long createTime = 0;
    private long updateTime = 0;

    public RetrospectiveObject() {
    }

    public RetrospectiveObject(long projectId) {
        this.projectId = projectId;
    }

    public RetrospectiveObject(long id, Long serialId, long projectId) {
        this.id = id;
        this.viewId = serialId != null ? serialId : 0L;
        this.projectId = projectId;
    }

    public RetrospectiveObject setId(long id) {
        this.id = id;
        return this;
    }

    public RetrospectiveObject setRetrospectiveId(long retrospectiveId) {
        this.viewId = retrospectiveId;
        return this;
    }

    public RetrospectiveObject setName(String name) {
        this.name = name;
        return this;
    }

    public RetrospectiveObject setDescription(String description) {
        this.description = description;
        return this;
    }

    public RetrospectiveObject setType(String typeString) {
        this.type = typeString;
        return this;
    }

    public RetrospectiveObject setStatus(String statusString) {
        this.status = statusString;
        return this;
    }

    public RetrospectiveObject setSprintId(long sprintId) {
        this.sprintId = sprintId;
        return this;
    }

    public RetrospectiveObject setProjectId(Long projectId) {
        this.projectId = projectId != null ? projectId : 0L;
        return this;
    }

    public RetrospectiveObject setCreateTime(long createTime) {
        this.createTime = createTime;
        return this;
    }

    public RetrospectiveObject setUpdateTime(long updateTime) {
        this.updateTime = updateTime;
        return this;
    }

    public long getId() {
        return id;
    }

    public long getRetrospectiveId() {
        return viewId;
    }

    public long getProjectId() {
        return projectId;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getType() {
        return type;
    }

    public String getStatus() {
        return status;
    }

    public long getSprintId() {
        return sprintId;
    }

    public long getCreateTime() {
        return createTime;
    }

    public long getUpdateTime() {
        return updateTime;
    }
}
