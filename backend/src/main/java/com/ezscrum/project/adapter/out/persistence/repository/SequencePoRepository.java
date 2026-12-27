package com.ezscrum.project.adapter.out.persistence.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ezscrum.project.adapter.out.persistence.entity.SequenceEntity;

public interface SequencePoRepository extends JpaRepository<SequenceEntity, Long> {

    @Query(value = "SELECT * FROM `sequence` WHERE `project_id` = :projectId FOR UPDATE", nativeQuery = true)
    Optional<SequenceEntity> findByProjectIdForUpdate(@Param("projectId") long projectId);

    void deleteByProjectId(long projectId);
}
