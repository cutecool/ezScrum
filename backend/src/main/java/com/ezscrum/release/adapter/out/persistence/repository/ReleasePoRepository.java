package com.ezscrum.release.adapter.out.persistence.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ezscrum.release.adapter.out.persistence.entity.ReleaseEntity;

public interface ReleasePoRepository extends JpaRepository<ReleaseEntity, Long> {

    List<ReleaseEntity> findByProjectIdOrderByIdAsc(long projectId);
}
