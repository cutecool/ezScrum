package com.ezscrum.persistence.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ezscrum.persistence.entity.TaskEntity;

public interface TaskJpaRepository extends JpaRepository<TaskEntity, Long> {

    List<TaskEntity> findByStoryIdOrderByIdAsc(long storyId);

    List<TaskEntity> findByProjectIdAndStoryIdIsNullOrderByIdAsc(long projectId);
}
