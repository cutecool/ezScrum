package com.ezscrum.project.adapter.out.persistence.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ezscrum.project.adapter.out.persistence.entity.ScrumRoleEntity;

public interface ScrumRolePoRepository extends JpaRepository<ScrumRoleEntity, Long> {

    Optional<ScrumRoleEntity> findByProjectIdAndRole(long projectId, int role);

    void deleteByProjectId(long projectId);
}
