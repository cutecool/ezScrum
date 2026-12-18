package com.ezscrum.persistence.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ezscrum.persistence.entity.ScrumRoleEntity;

public interface ScrumRoleJpaRepository extends JpaRepository<ScrumRoleEntity, Long> {

    Optional<ScrumRoleEntity> findByProjectIdAndRole(long projectId, int role);

    void deleteByProjectId(long projectId);
}
