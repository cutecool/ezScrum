package com.ezscrum.history.adapter.out.persistence.entity;

import com.ezscrum.history.domain.enums.HistoryType;
import com.ezscrum.shared.domain.enums.IssueType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "history")
public class HistoryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "object_id")
    private Long objectId;

    @Column(name = "issue_object_id", nullable = false)
    private long issueObjectId;

    @Column(name = "issue_type", nullable = false)
    private int issueType;

    @Column(name = "history_type", nullable = false)
    private int historyType;

    @Column(name = "new_value")
    private String newValue;

    @Column(name = "project_object_id", nullable = false)
    private long projectObjectId;

    @Column(name = "account_object_id", nullable = false)
    private long accountObjectId;

    @Column(name = "create_time", nullable = false)
    private long createTime;

    public Long getObjectId() {
        return objectId;
    }

    public void setObjectId(Long objectId) {
        this.objectId = objectId;
    }

    public long getIssueObjectId() {
        return issueObjectId;
    }

    public void setIssueObjectId(long issueObjectId) {
        this.issueObjectId = issueObjectId;
    }

    public int getIssueType() {
        return issueType;
    }

    public void setIssueType(int issueType) {
        this.issueType = issueType;
    }

    public int getHistoryType() {
        return historyType;
    }

    public void setHistoryType(int historyType) {
        this.historyType = historyType;
    }

    public String getNewValue() {
        return newValue;
    }

    public void setNewValue(String newValue) {
        this.newValue = newValue;
    }

    public long getProjectObjectId() {
        return projectObjectId;
    }

    public void setProjectObjectId(long projectObjectId) {
        this.projectObjectId = projectObjectId;
    }

    public long getAccountObjectId() {
        return accountObjectId;
    }

    public void setAccountObjectId(long accountObjectId) {
        this.accountObjectId = accountObjectId;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }
}
