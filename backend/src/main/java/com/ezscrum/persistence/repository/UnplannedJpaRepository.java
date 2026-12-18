package com.ezscrum.persistence.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ezscrum.persistence.entity.UnplannedEntity;

public interface UnplannedJpaRepository extends JpaRepository<UnplannedEntity, Long> {

    List<UnplannedEntity> findBySprintIdOrderByIdAsc(long sprintId);

    List<UnplannedEntity> findByProjectIdOrderByIdAsc(long projectId);
}
