package com.ezscrum.retrospective.adapter.out.persistence.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ezscrum.retrospective.adapter.out.persistence.entity.RetrospectiveEntity;

public interface RetrospectivePoRepository extends JpaRepository<RetrospectiveEntity, Long> {

    List<RetrospectiveEntity> findBySprintIdOrderByIdAsc(long sprintId);

    List<RetrospectiveEntity> findByProjectIdOrderBySprintIdDesc(long projectId);
}
