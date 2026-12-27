package com.ezscrum.account.domain.model;

import com.ezscrum.project.domain.model.ProjectObject;
import com.ezscrum.project.domain.model.ScrumRole;

import com.ezscrum.account.domain.enums.RoleEnum;

public class ProjectRole {

    private long id;
    private long projectId;
    private long accountId;
    private RoleEnum role;
    private long createTime;
    private long updateTime;
    private ProjectObject project;
    private ScrumRole scrumRole;

    public ProjectRole() {
    }

    public ProjectRole(ProjectObject project, ScrumRole scrumRole) {
        this.project = project;
        this.scrumRole = scrumRole;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getProjectId() {
        return projectId;
    }

    public void setProjectId(long projectId) {
        this.projectId = projectId;
    }

    public long getAccountId() {
        return accountId;
    }

    public void setAccountId(long accountId) {
        this.accountId = accountId;
    }

    public RoleEnum getRole() {
        return role;
    }

    public void setRole(RoleEnum role) {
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

    public ProjectObject getProject() {
        return project;
    }

    public void setProject(ProjectObject project) {
        this.project = project;
    }

    public ScrumRole getScrumRole() {
        return scrumRole;
    }

    public void setScrumRole(ScrumRole scrumRole) {
        this.scrumRole = scrumRole;
    }
}
