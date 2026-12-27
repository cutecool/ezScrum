package com.ezscrum.project.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "scrum_role")
public class ScrumRoleEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "access_productBacklog", nullable = false)
    private boolean accessProductBacklog;

    @Column(name = "access_sprintPlan", nullable = false)
    private boolean accessSprintPlan;

    @Column(name = "access_taskboard", nullable = false)
    private boolean accessTaskboard;

    @Column(name = "access_sprintBacklog", nullable = false)
    private boolean accessSprintBacklog;

    @Column(name = "access_releasePlan", nullable = false)
    private boolean accessReleasePlan;

    @Column(name = "access_retrospective", nullable = false)
    private boolean accessRetrospective;

    @Column(name = "access_unplanned", nullable = false)
    private boolean accessUnplanned;

    @Column(name = "access_report", nullable = false)
    private boolean accessReport;

    @Column(name = "access_editProject", nullable = false)
    private boolean accessEditProject;

    @Column(name = "project_id", nullable = false)
    private long projectId;

    @Column(name = "role", nullable = false)
    private int role;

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

    public boolean isAccessProductBacklog() {
        return accessProductBacklog;
    }

    public void setAccessProductBacklog(boolean accessProductBacklog) {
        this.accessProductBacklog = accessProductBacklog;
    }

    public boolean isAccessSprintPlan() {
        return accessSprintPlan;
    }

    public void setAccessSprintPlan(boolean accessSprintPlan) {
        this.accessSprintPlan = accessSprintPlan;
    }

    public boolean isAccessTaskboard() {
        return accessTaskboard;
    }

    public void setAccessTaskboard(boolean accessTaskboard) {
        this.accessTaskboard = accessTaskboard;
    }

    public boolean isAccessSprintBacklog() {
        return accessSprintBacklog;
    }

    public void setAccessSprintBacklog(boolean accessSprintBacklog) {
        this.accessSprintBacklog = accessSprintBacklog;
    }

    public boolean isAccessReleasePlan() {
        return accessReleasePlan;
    }

    public void setAccessReleasePlan(boolean accessReleasePlan) {
        this.accessReleasePlan = accessReleasePlan;
    }

    public boolean isAccessRetrospective() {
        return accessRetrospective;
    }

    public void setAccessRetrospective(boolean accessRetrospective) {
        this.accessRetrospective = accessRetrospective;
    }

    public boolean isAccessUnplanned() {
        return accessUnplanned;
    }

    public void setAccessUnplanned(boolean accessUnplanned) {
        this.accessUnplanned = accessUnplanned;
    }

    public boolean isAccessReport() {
        return accessReport;
    }

    public void setAccessReport(boolean accessReport) {
        this.accessReport = accessReport;
    }

    public boolean isAccessEditProject() {
        return accessEditProject;
    }

    public void setAccessEditProject(boolean accessEditProject) {
        this.accessEditProject = accessEditProject;
    }

    public long getProjectId() {
        return projectId;
    }

    public void setProjectId(long projectId) {
        this.projectId = projectId;
    }

    public int getRole() {
        return role;
    }

    public void setRole(int role) {
        this.role = role;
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
