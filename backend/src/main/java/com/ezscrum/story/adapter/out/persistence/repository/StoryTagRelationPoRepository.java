package com.ezscrum.story.adapter.out.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ezscrum.story.adapter.out.persistence.entity.StoryTagRelationEntity;

public interface StoryTagRelationPoRepository extends JpaRepository<StoryTagRelationEntity, Long> {

    long deleteByStoryObjectIdAndTagObjectId(long storyObjectId, long tagObjectId);
}
