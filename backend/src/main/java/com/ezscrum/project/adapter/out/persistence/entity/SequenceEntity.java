package com.ezscrum.project.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "sequence")
public class SequenceEntity {

    @Id
    @Column(name = "project_id")
    private Long projectId;

    @Column(name = "release_idx", nullable = false)
    private long releaseIdx;

    @Column(name = "sprint_idx", nullable = false)
    private long sprintIdx;

    @Column(name = "issue_idx", nullable = false)
    private long issueIdx;

    @Column(name = "tag_idx", nullable = false)
    private long tagIdx;

    @Column(name = "increment", nullable = false)
    private long increment;

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public long getReleaseIdx() {
        return releaseIdx;
    }

    public void setReleaseIdx(long releaseIdx) {
        this.releaseIdx = releaseIdx;
    }

    public long getSprintIdx() {
        return sprintIdx;
    }

    public void setSprintIdx(long sprintIdx) {
        this.sprintIdx = sprintIdx;
    }

    public long getIssueIdx() {
        return issueIdx;
    }

    public void setIssueIdx(long issueIdx) {
        this.issueIdx = issueIdx;
    }

    public long getTagIdx() {
        return tagIdx;
    }

    public void setTagIdx(long tagIdx) {
        this.tagIdx = tagIdx;
    }

    public long getIncrement() {
        return increment;
    }

    public void setIncrement(long increment) {
        this.increment = increment;
    }
}
