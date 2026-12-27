package com.ezscrum.account.adapter.out.persistence.repository;

import com.ezscrum.account.adapter.out.persistence.entity.ProjectRoleEntity;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ezscrum.account.adapter.out.persistence.entity.AccountEntity;

public interface AccountPoRepository extends JpaRepository<AccountEntity, Long> {

    Optional<AccountEntity> findByAccount(String account);

    Optional<AccountEntity> findByNickName(String nickName);

    Optional<AccountEntity> findByAccountAndEnableTrue(String account);

    @Query("SELECT a FROM AccountEntity a, ProjectRoleEntity pr "
            + "WHERE pr.projectId = :projectId AND pr.accountId = a.id AND a.enable = true "
            + "ORDER BY pr.id ASC")
    List<AccountEntity> findEnabledProjectMembers(@Param("projectId") long projectId);

    @Query("SELECT a FROM AccountEntity a, ProjectRoleEntity pr "
            + "WHERE pr.projectId = :projectId AND pr.accountId = a.id AND pr.role IN :roles "
            + "ORDER BY pr.id ASC")
    List<AccountEntity> findProjectWorkers(@Param("projectId") long projectId,
                                           @Param("roles") Collection<Integer> roles);
}
