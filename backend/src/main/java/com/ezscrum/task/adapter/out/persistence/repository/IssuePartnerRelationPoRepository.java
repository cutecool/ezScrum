package com.ezscrum.task.adapter.out.persistence.repository;

import com.ezscrum.shared.domain.enums.IssueType;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ezscrum.task.adapter.out.persistence.entity.IssuePartnerRelationEntity;

public interface IssuePartnerRelationPoRepository extends JpaRepository<IssuePartnerRelationEntity, Long> {

    List<IssuePartnerRelationEntity> findByIssueIdAndIssueTypeOrderByIdAsc(long issueId, int issueType);

    boolean existsByIssueTypeAndIssueIdAndAccountIdAndProjectId(int issueType, long issueId, long accountId, long projectId);

    long deleteByIssueIdAndAccountIdAndIssueType(long issueId, long accountId, int issueType);
}
