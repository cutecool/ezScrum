package com.ezscrum.persistence.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ezscrum.persistence.entity.ReleaseEntity;

public interface ReleaseJpaRepository extends JpaRepository<ReleaseEntity, Long> {

    List<ReleaseEntity> findByProjectIdOrderByIdAsc(long projectId);
}
