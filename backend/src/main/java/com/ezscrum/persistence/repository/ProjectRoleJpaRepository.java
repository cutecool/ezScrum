package com.ezscrum.persistence.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ezscrum.persistence.entity.ProjectRoleEntity;

public interface ProjectRoleJpaRepository extends JpaRepository<ProjectRoleEntity, Long> {

    List<ProjectRoleEntity> findByAccountIdOrderByIdAsc(long accountId);

    long deleteByProjectIdAndAccountIdAndRole(long projectId, long accountId, int role);

    void deleteByAccountId(long accountId);

    void deleteByProjectId(long projectId);
}
