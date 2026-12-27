package com.ezscrum.history.domain.model;

import com.ezscrum.history.domain.enums.HistoryType;
import com.ezscrum.shared.domain.enums.IssueType;
import com.ezscrum.infrastructure.util.DateUtil;

public class HistoryObject {

    private long objectId;
    private long issueObjectId;
    private long accountObjectId;
    private long projectObjectId;
    private String fieldName;
    private String newValue;
    private IssueType issueType;
    private HistoryType historyType;
    private long createTime;
    private String oldValue = "";

    public HistoryObject setObjectId(long objectId) {
        this.objectId = objectId;
        return this;
    }

    public HistoryObject setIssueObjectId(long issueObjectId) {
        this.issueObjectId = issueObjectId;
        return this;
    }

    public HistoryObject setAccountObjectId(long accountObjectId) {
        this.accountObjectId = accountObjectId;
        return this;
    }

    public HistoryObject setFieldName(String fieldName) {
        this.fieldName = fieldName;
        return this;
    }

    public HistoryObject setIssueType(IssueType issueType) {
        this.issueType = issueType;
        return this;
    }

    public HistoryObject setHistoryType(HistoryType historyType) {
        this.historyType = historyType;
        return this;
    }

    public HistoryObject setOldValue(String oldValue) {
        this.oldValue = oldValue;
        return this;
    }

    public HistoryObject setNewValue(long newValue) {
        this.newValue = String.valueOf(newValue);
        return this;
    }

    public HistoryObject setNewValue(String newValue) {
        this.newValue = newValue;
        return this;
    }

    public HistoryObject setProjectObjectId(long projectObjectId) {
        this.projectObjectId = projectObjectId;
        return this;
    }

    public HistoryObject setCreateTime(long createTime) {
        this.createTime = createTime;
        return this;
    }

    public long getObjectId() {
        return objectId;
    }

    public long getIssueObjectId() {
        return issueObjectId;
    }

    public long getAccountObjectId() {
        return accountObjectId;
    }

    public String getFieldName() {
        return fieldName;
    }

    public IssueType getIssueType() {
        return issueType;
    }

    public HistoryType getHistoryType() {
        return historyType;
    }

    public String getOldValue() {
        return oldValue;
    }

    public String getNewValue() {
        return newValue;
    }

    public long getProjectObjectId() {
        return projectObjectId;
    }

    public long getCreateTime() {
        return createTime;
    }

    public String getFormattedModifiedTime() {
        return DateUtil.format(createTime, DateUtil._16DIGIT_DATE_TIME);
    }
}
