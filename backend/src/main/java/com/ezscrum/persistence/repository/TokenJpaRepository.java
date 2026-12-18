package com.ezscrum.persistence.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ezscrum.persistence.entity.TokenEntity;

public interface TokenJpaRepository extends JpaRepository<TokenEntity, Long> {

    List<TokenEntity> findByAccountObjectIdOrderByObjectIdAsc(long accountObjectId);

    Optional<TokenEntity> findByAccountObjectIdAndPlatformType(long accountObjectId, String platformType);

    void deleteByAccountObjectId(long accountObjectId);
}
