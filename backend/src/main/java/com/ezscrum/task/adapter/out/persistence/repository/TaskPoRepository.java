package com.ezscrum.task.adapter.out.persistence.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ezscrum.task.adapter.out.persistence.entity.TaskEntity;

public interface TaskPoRepository extends JpaRepository<TaskEntity, Long> {

    List<TaskEntity> findByStoryIdOrderByIdAsc(long storyId);

    List<TaskEntity> findByProjectIdAndStoryIdIsNullOrderByIdAsc(long projectId);
}
