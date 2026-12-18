package com.ezscrum.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ezscrum.persistence.entity.StoryTagRelationEntity;

public interface StoryTagRelationJpaRepository extends JpaRepository<StoryTagRelationEntity, Long> {

    long deleteByStoryObjectIdAndTagObjectId(long storyObjectId, long tagObjectId);
}
