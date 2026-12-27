package com.ezscrum.account.adapter.out.persistence.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ezscrum.account.adapter.out.persistence.entity.TokenEntity;

public interface TokenPoRepository extends JpaRepository<TokenEntity, Long> {

    List<TokenEntity> findByAccountObjectIdOrderByObjectIdAsc(long accountObjectId);

    Optional<TokenEntity> findByAccountObjectIdAndPlatformType(long accountObjectId, String platformType);

    void deleteByAccountObjectId(long accountObjectId);
}
