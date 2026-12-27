package com.ezscrum.sprint.domain.model;

import java.util.Date;

import com.ezscrum.infrastructure.util.DateUtil;

public class SprintObject {

    private long id;
    private long sprintId;
    private long projectId;
    private int interval = 0;
    private int members = 0;
    private int availableHours = 0;
    private int focusFactor = 0;
    private String goal = "";
    private Date startDate = new Date();
    private Date demoDate = new Date();
    private Date endDate = new Date();
    private String demoPlace = "";
    private String dailyInfo = "";
    private long createTime = 0;
    private long updateTime = 0;

    public SprintObject() {
    }

    public SprintObject(long projectId) {
        this.projectId = projectId;
    }

    public SprintObject setId(long id) {
        this.id = id;
        return this;
    }

    public SprintObject setSprintId(long sprintId) {
        this.sprintId = sprintId;
        return this;
    }

    public SprintObject setProjectId(long projectId) {
        this.projectId = projectId;
        return this;
    }

    public SprintObject setInterval(int interval) {
        this.interval = interval;
        return this;
    }

    public SprintObject setMembers(int members) {
        this.members = members;
        return this;
    }

    public SprintObject setAvailableHours(int availableHours) {
        this.availableHours = availableHours;
        return this;
    }

    public SprintObject setFocusFactor(int focusFactor) {
        this.focusFactor = focusFactor;
        return this;
    }

    public SprintObject setGoal(String goal) {
        this.goal = goal;
        return this;
    }

    public SprintObject setStartDate(Date startDate) {
        this.startDate = startDate;
        return this;
    }

    public SprintObject setEndDate(Date endDate) {
        this.endDate = endDate;
        return this;
    }

    public SprintObject setDemoDate(Date demoDate) {
        this.demoDate = demoDate;
        return this;
    }

    public SprintObject setDemoPlace(String demoPlace) {
        this.demoPlace = demoPlace;
        return this;
    }

    public SprintObject setDailyInfo(String dailyInfo) {
        this.dailyInfo = dailyInfo;
        return this;
    }

    public SprintObject setCreateTime(long createTime) {
        this.createTime = createTime;
        return this;
    }

    public SprintObject setUpdateTime(long updateTime) {
        this.updateTime = updateTime;
        return this;
    }

    public long getId() {
        return id;
    }

    public long getSprintId() {
        return sprintId;
    }

    public long getProjectId() {
        return projectId;
    }

    public int getInterval() {
        return interval;
    }

    public int getMembers() {
        return members;
    }

    public int getAvailableHours() {
        return availableHours;
    }

    public int getFocusFactor() {
        return focusFactor;
    }

    public String getGoal() {
        return goal;
    }

    public Date getStartDate() {
        return startDate;
    }

    public Date getEndDate() {
        return endDate;
    }

    public Date getDemoDate() {
        return demoDate;
    }

    public String getStartDateString() {
        return DateUtil.dateToString(startDate);
    }

    public String getEndDateString() {
        return DateUtil.dateToString(endDate);
    }

    public String getDemoDateString() {
        return DateUtil.dateToString(demoDate);
    }

    public String getDemoPlace() {
        return demoPlace;
    }

    public String getDailyInfo() {
        return dailyInfo;
    }

    public long getCreateTime() {
        return createTime;
    }

    public long getUpdateTime() {
        return updateTime;
    }
}
