package com.ezscrum.persistence.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ezscrum.persistence.entity.SystemRoleEntity;

public interface SystemRoleJpaRepository extends JpaRepository<SystemRoleEntity, Long> {

    Optional<SystemRoleEntity> findByAccountId(long accountId);

    long deleteByAccountId(long accountId);
}
