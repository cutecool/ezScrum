package com.ezscrum.persistence.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ezscrum.persistence.entity.TagEntity;

public interface TagJpaRepository extends JpaRepository<TagEntity, Long> {

    Optional<TagEntity> findByProjectIdAndName(long projectId, String name);

    List<TagEntity> findByProjectIdOrderByObjectIdAsc(long projectId);

    @Query("SELECT t FROM TagEntity t, StoryTagRelationEntity r "
            + "WHERE r.storyObjectId = :storyObjectId AND r.tagObjectId = t.objectId "
            + "ORDER BY t.objectId ASC")
    List<TagEntity> findTagsByStoryObjectId(@Param("storyObjectId") long storyObjectId);

    @Query("SELECT r.storyObjectId, t FROM TagEntity t, StoryTagRelationEntity r "
            + "WHERE r.tagObjectId = t.objectId AND t.projectId = :projectId "
            + "ORDER BY r.storyObjectId ASC, t.objectId ASC")
    List<Object[]> findTagsGroupedByStoryId(@Param("projectId") long projectId);
}
