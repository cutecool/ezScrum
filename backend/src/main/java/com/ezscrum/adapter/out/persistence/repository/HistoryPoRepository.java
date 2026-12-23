package com.ezscrum.adapter.out.persistence.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ezscrum.adapter.out.persistence.entity.HistoryEntity;

public interface HistoryPoRepository extends JpaRepository<HistoryEntity, Long> {

    List<HistoryEntity> findByIssueObjectIdAndIssueTypeOrderByCreateTimeAsc(long issueObjectId, int issueType);

    long deleteByIssueObjectIdAndIssueType(long issueObjectId, int issueType);
}
