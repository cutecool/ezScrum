package com.ezscrum.history.adapter.out.persistence.repository;

import com.ezscrum.shared.domain.enums.IssueType;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ezscrum.history.adapter.out.persistence.entity.HistoryEntity;

public interface HistoryPoRepository extends JpaRepository<HistoryEntity, Long> {

    List<HistoryEntity> findByIssueObjectIdAndIssueTypeOrderByCreateTimeAsc(long issueObjectId, int issueType);

    long deleteByIssueObjectIdAndIssueType(long issueObjectId, int issueType);
}
