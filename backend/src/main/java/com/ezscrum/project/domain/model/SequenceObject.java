package com.ezscrum.project.domain.model;

public class SequenceObject {

    private long projectId;
    private long releaseIndex;
    private long sprintIndex;
    private long issueIndex;
    private long tagIndex;
    private long increment;

    public long getProjectId() {
        return projectId;
    }

    public void setProjectId(long projectId) {
        this.projectId = projectId;
    }

    public long getReleaseIndex() {
        return releaseIndex;
    }

    public void setReleaseIndex(long releaseIndex) {
        this.releaseIndex = releaseIndex;
    }

    public long getSprintIndex() {
        return sprintIndex;
    }

    public void setSprintIndex(long sprintIndex) {
        this.sprintIndex = sprintIndex;
    }

    public long getIssueIndex() {
        return issueIndex;
    }

    public void setIssueIndex(long issueIndex) {
        this.issueIndex = issueIndex;
    }

    public long getTagIndex() {
        return tagIndex;
    }

    public void setTagIndex(long tagIndex) {
        this.tagIndex = tagIndex;
    }

    public long getIncrement() {
        return increment;
    }

    public void setIncrement(long increment) {
        this.increment = increment;
    }
}
