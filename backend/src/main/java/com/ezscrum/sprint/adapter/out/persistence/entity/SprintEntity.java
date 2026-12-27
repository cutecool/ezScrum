package com.ezscrum.sprint.adapter.out.persistence.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "sprint")
public class SprintEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "sprint_id", nullable = false)
    private long sprintId;

    @Column(name = "goal", nullable = false)
    private String goal;

    @Column(name = "interval", nullable = false)
    private int interval;

    @Column(name = "members", nullable = false)
    private int members;

    @Column(name = "available_hours", nullable = false)
    private int availableHours;

    @Column(name = "focus_factor", nullable = false)
    private int focusFactor;

    @Column(name = "start_date", nullable = false)
    private LocalDateTime startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDateTime endDate;

    @Column(name = "demo_date")
    private LocalDateTime demoDate;

    @Column(name = "demo_place")
    private String demoPlace;

    @Column(name = "daily_info")
    private String dailyInfo;

    @Column(name = "project_id", nullable = false)
    private long projectId;

    @Column(name = "create_time", nullable = false)
    private long createTime;

    @Column(name = "update_time", nullable = false)
    private long updateTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public long getSprintId() {
        return sprintId;
    }

    public void setSprintId(long sprintId) {
        this.sprintId = sprintId;
    }

    public String getGoal() {
        return goal;
    }

    public void setGoal(String goal) {
        this.goal = goal;
    }

    public int getInterval() {
        return interval;
    }

    public void setInterval(int interval) {
        this.interval = interval;
    }

    public int getMembers() {
        return members;
    }

    public void setMembers(int members) {
        this.members = members;
    }

    public int getAvailableHours() {
        return availableHours;
    }

    public void setAvailableHours(int availableHours) {
        this.availableHours = availableHours;
    }

    public int getFocusFactor() {
        return focusFactor;
    }

    public void setFocusFactor(int focusFactor) {
        this.focusFactor = focusFactor;
    }

    public LocalDateTime getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDateTime startDate) {
        this.startDate = startDate;
    }

    public LocalDateTime getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDateTime endDate) {
        this.endDate = endDate;
    }

    public LocalDateTime getDemoDate() {
        return demoDate;
    }

    public void setDemoDate(LocalDateTime demoDate) {
        this.demoDate = demoDate;
    }

    public String getDemoPlace() {
        return demoPlace;
    }

    public void setDemoPlace(String demoPlace) {
        this.demoPlace = demoPlace;
    }

    public String getDailyInfo() {
        return dailyInfo;
    }

    public void setDailyInfo(String dailyInfo) {
        this.dailyInfo = dailyInfo;
    }

    public long getProjectId() {
        return projectId;
    }

    public void setProjectId(long projectId) {
        this.projectId = projectId;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public long getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(long updateTime) {
        this.updateTime = updateTime;
    }
}
