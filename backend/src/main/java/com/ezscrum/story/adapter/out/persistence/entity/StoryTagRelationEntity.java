package com.ezscrum.story.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "story_tag_relation")
public class StoryTagRelationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "tag_object_id", nullable = false)
    private long tagObjectId;

    @Column(name = "story_object_id", nullable = false)
    private long storyObjectId;

    @Column(name = "project_object_id", nullable = false)
    private long projectObjectId;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public long getTagObjectId() {
        return tagObjectId;
    }

    public void setTagObjectId(long tagObjectId) {
        this.tagObjectId = tagObjectId;
    }

    public long getStoryObjectId() {
        return storyObjectId;
    }

    public void setStoryObjectId(long storyObjectId) {
        this.storyObjectId = storyObjectId;
    }

    public long getProjectObjectId() {
        return projectObjectId;
    }

    public void setProjectObjectId(long projectObjectId) {
        this.projectObjectId = projectObjectId;
    }
}
