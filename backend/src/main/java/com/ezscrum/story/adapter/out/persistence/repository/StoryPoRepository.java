package com.ezscrum.story.adapter.out.persistence.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ezscrum.story.adapter.out.persistence.entity.StoryEntity;

public interface StoryPoRepository extends JpaRepository<StoryEntity, Long> {

    List<StoryEntity> findBySprintIdOrderByIdAsc(long sprintId);

    List<StoryEntity> findByProjectIdAndSprintIdIsNullOrderByIdAsc(long projectId);

    List<StoryEntity> findByProjectIdOrderByIdAsc(long projectId);
}
