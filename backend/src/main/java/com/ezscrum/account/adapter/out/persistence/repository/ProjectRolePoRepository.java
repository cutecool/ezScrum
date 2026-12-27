package com.ezscrum.account.adapter.out.persistence.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ezscrum.account.adapter.out.persistence.entity.ProjectRoleEntity;

public interface ProjectRolePoRepository extends JpaRepository<ProjectRoleEntity, Long> {

    List<ProjectRoleEntity> findByAccountIdOrderByIdAsc(long accountId);

    long deleteByProjectIdAndAccountIdAndRole(long projectId, long accountId, int role);

    void deleteByAccountId(long accountId);

    void deleteByProjectId(long projectId);
}
