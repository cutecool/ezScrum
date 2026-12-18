package com.ezscrum.persistence.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ezscrum.persistence.entity.StoryEntity;

public interface StoryJpaRepository extends JpaRepository<StoryEntity, Long> {

    List<StoryEntity> findBySprintIdOrderByIdAsc(long sprintId);

    List<StoryEntity> findByProjectIdAndSprintIdIsNullOrderByIdAsc(long projectId);

    List<StoryEntity> findByProjectIdOrderByIdAsc(long projectId);
}
