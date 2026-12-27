package com.ezscrum.tag.domain.model;

public class TagObject {

    private long objectId;
    private long viewId;
    private String name;
    private long projectId;
    private long createTime;
    private long updateTime;

    public long getObjectId() {
        return objectId;
    }

    public TagObject setObjectId(long id) {
        this.objectId = id;
        return this;
    }

    public long getViewId() {
        return viewId;
    }

    public TagObject setViewId(long viewId) {
        this.viewId = viewId;
        return this;
    }

    public long getProjectId() {
        return projectId;
    }

    public TagObject setProjectId(long projectId) {
        this.projectId = projectId;
        return this;
    }

    public String getName() {
        return name;
    }

    public TagObject setName(String tagName) {
        this.name = tagName;
        return this;
    }

    public long getCreateTime() {
        return createTime;
    }

    public TagObject setCreateTime(long createTime) {
        this.createTime = createTime;
        return this;
    }

    public long getUpdateTime() {
        return updateTime;
    }

    public TagObject setUpdateTime(long updateTime) {
        this.updateTime = updateTime;
        return this;
    }
}
