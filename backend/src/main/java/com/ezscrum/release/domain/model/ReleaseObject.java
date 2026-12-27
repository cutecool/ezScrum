package com.ezscrum.release.domain.model;

import java.util.Date;

import com.ezscrum.infrastructure.util.DateUtil;

public class ReleaseObject {

    private static final int DEFAULT_VALUE = -1;

    private long id = DEFAULT_VALUE;
    private long releaseId;
    private long projectId = DEFAULT_VALUE;
    private String name = "";
    private String description = "";
    private Date startDate = new Date();
    private Date endDate = new Date();
    private long createTime = 0;
    private long updateTime = 0;

    public ReleaseObject() {
    }

    public ReleaseObject(long projectId) {
        this.projectId = projectId;
    }

    public ReleaseObject setId(long id) {
        this.id = id;
        return this;
    }

    public ReleaseObject setReleaseId(long releaseId) {
        this.releaseId = releaseId;
        return this;
    }

    public ReleaseObject setProjectId(long projectId) {
        this.projectId = projectId;
        return this;
    }

    public ReleaseObject setName(String name) {
        this.name = name;
        return this;
    }

    public ReleaseObject setDescription(String description) {
        this.description = description;
        return this;
    }

    public ReleaseObject setStartDate(String startDateString) {
        this.startDate = DateUtil.dayFilter(startDateString);
        return this;
    }

    public ReleaseObject setDueDate(String dueDateString) {
        this.endDate = DateUtil.dayFilter(dueDateString);
        return this;
    }

    public ReleaseObject setCreateTime(long createTime) {
        this.createTime = createTime;
        return this;
    }

    public ReleaseObject setUpdateTime(long updateTime) {
        this.updateTime = updateTime;
        return this;
    }

    public long getId() {
        return id;
    }

    public long getReleaseId() {
        return releaseId;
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

    public Date getStartDate() {
        return startDate;
    }

    public Date getDueDate() {
        return endDate;
    }

    public String getStartDateString() {
        return DateUtil.dateToString(startDate);
    }

    public String getEndDateString() {
        return DateUtil.dateToString(endDate);
    }

    public long getCreateTime() {
        return createTime;
    }

    public long getUpdateTime() {
        return updateTime;
    }
}
