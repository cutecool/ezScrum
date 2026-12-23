package com.ezscrum.adapter.out.persistence.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ezscrum.adapter.out.persistence.entity.SystemRoleEntity;

public interface SystemRolePoRepository extends JpaRepository<SystemRoleEntity, Long> {

    Optional<SystemRoleEntity> findByAccountId(long accountId);

    long deleteByAccountId(long accountId);
}
