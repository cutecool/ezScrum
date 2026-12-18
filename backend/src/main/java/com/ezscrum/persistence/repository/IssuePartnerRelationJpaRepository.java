package com.ezscrum.persistence.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ezscrum.persistence.entity.IssuePartnerRelationEntity;

public interface IssuePartnerRelationJpaRepository extends JpaRepository<IssuePartnerRelationEntity, Long> {

    List<IssuePartnerRelationEntity> findByIssueIdAndIssueTypeOrderByIdAsc(long issueId, int issueType);

    boolean existsByIssueTypeAndIssueIdAndAccountIdAndProjectId(int issueType, long issueId, long accountId, long projectId);

    long deleteByIssueIdAndAccountIdAndIssueType(long issueId, long accountId, int issueType);
}
