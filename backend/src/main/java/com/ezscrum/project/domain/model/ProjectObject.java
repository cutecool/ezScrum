package com.ezscrum.project.domain.model;

public class ProjectObject {

    private static final int DEFAULT_VALUE = -1;
    private static final int DEFAULT_FILE_SIZE = 2;

    private long id = DEFAULT_VALUE;
    private String name = "";
    private String comment = "";
    private String manager = "";
    private long attachFileSize = DEFAULT_FILE_SIZE;
    private long createTime = DEFAULT_VALUE;
    private long updateTime = DEFAULT_VALUE;

    public ProjectObject() {
    }

    public ProjectObject(String name) {
        this.name = name;
    }

    public ProjectObject setName(String name) {
        this.name = name;
        return this;
    }

    public String getName() {
        return name;
    }

    public ProjectObject setComment(String comment) {
        this.comment = comment;
        return this;
    }

    public String getComment() {
        return comment;
    }

    public ProjectObject setManager(String manager) {
        this.manager = manager;
        return this;
    }

    public String getManager() {
        return manager;
    }

    public ProjectObject setAttachFileSize(long attachFileSize) {
        this.attachFileSize = attachFileSize;
        return this;
    }

    public long getAttachFileSize() {
        return attachFileSize;
    }

    public ProjectObject setId(long id) {
        this.id = id;
        return this;
    }

    public long getId() {
        return id;
    }

    public long getCreateTime() {
        return createTime;
    }

    public ProjectObject setCreateTime(long createTime) {
        this.createTime = createTime;
        return this;
    }

    public long getUpdateTime() {
        return updateTime;
    }

    public ProjectObject setUpdateTime(long updateTime) {
        this.updateTime = updateTime;
        return this;
    }
}
