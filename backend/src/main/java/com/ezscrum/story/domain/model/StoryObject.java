package com.ezscrum.story.domain.model;

public class StoryObject {

    public static final int STATUS_UNCHECK = 0;
    public static final int STATUS_DONE = 1;
    public static final int NO_PARENT = -1;
    public static final int DEFAULT_VALUE = -1;

    private long storyObjectId = DEFAULT_VALUE;
    private long storyId = DEFAULT_VALUE;
    private long projectId = DEFAULT_VALUE;
    private Long sprintId;
    private String name = "";
    private String notes = "";
    private String howToDemo = "";
    private int importance = 0;
    private int value = 0;
    private int estimate = 0;
    private int status = STATUS_UNCHECK;
    private long createTime = 0;
    private long updateTime = 0;

    public StoryObject() {
    }

    public StoryObject(long projectId) {
        this.projectId = projectId;
    }

    public StoryObject setId(long id) {
        this.storyObjectId = id;
        return this;
    }

    public StoryObject setStoryId(long storyId) {
        this.storyId = storyId;
        return this;
    }

    public StoryObject setProjectId(long projectId) {
        this.projectId = projectId;
        return this;
    }

    public StoryObject setName(String name) {
        this.name = name;
        return this;
    }

    public StoryObject setNotes(String notes) {
        this.notes = notes;
        return this;
    }

    public StoryObject setHowToDemo(String howToDemo) {
        this.howToDemo = howToDemo;
        return this;
    }

    public StoryObject setImportance(int importance) {
        this.importance = importance;
        return this;
    }

    public StoryObject setValue(int value) {
        this.value = value;
        return this;
    }

    public StoryObject setEstimate(int estimate) {
        this.estimate = estimate;
        return this;
    }

    public StoryObject setStatus(int status) {
        this.status = status;
        return this;
    }

    public StoryObject setSprintId(Long sprintId) {
        this.sprintId = sprintId;
        return this;
    }

    public StoryObject setCreateTime(long createTime) {
        this.createTime = createTime;
        return this;
    }

    public StoryObject setUpdateTime(long updateTime) {
        this.updateTime = updateTime;
        return this;
    }

    public long getId() {
        return storyObjectId;
    }

    public long getProjectId() {
        return projectId;
    }

    public long getStoryId() {
        return storyId;
    }

    public String getName() {
        return name;
    }

    public String getNotes() {
        return notes;
    }

    public String getHowToDemo() {
        return howToDemo;
    }

    public int getImportance() {
        return importance;
    }

    public int getEstimate() {
        return estimate;
    }

    public int getValue() {
        return value;
    }

    public int getStatus() {
        return status;
    }

    public String getStatusString() {
        return status == STATUS_UNCHECK ? "new" : "closed";
    }

    public Long getSprintId() {
        return sprintId;
    }

    public long getCreateTime() {
        return createTime;
    }

    public long getUpdateTime() {
        return updateTime;
    }
}
