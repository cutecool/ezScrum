package com.ezscrum.unplanned.adapter.out.persistence.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ezscrum.unplanned.adapter.out.persistence.entity.UnplannedEntity;

public interface UnplannedPoRepository extends JpaRepository<UnplannedEntity, Long> {

    List<UnplannedEntity> findBySprintIdOrderByIdAsc(long sprintId);

    List<UnplannedEntity> findByProjectIdOrderByIdAsc(long projectId);
}
