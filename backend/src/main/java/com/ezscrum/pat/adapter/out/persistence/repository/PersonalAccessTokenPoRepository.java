package com.ezscrum.pat.adapter.out.persistence.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ezscrum.pat.adapter.out.persistence.entity.PersonalAccessTokenPo;

public interface PersonalAccessTokenPoRepository extends JpaRepository<PersonalAccessTokenPo, Long> {

    Optional<PersonalAccessTokenPo> findByTokenHash(String tokenHash);

    List<PersonalAccessTokenPo> findByAccountIdOrderByCreateTimeDesc(long accountId);
}