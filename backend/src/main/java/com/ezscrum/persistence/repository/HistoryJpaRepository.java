package com.ezscrum.persistence.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ezscrum.persistence.entity.HistoryEntity;

public interface HistoryJpaRepository extends JpaRepository<HistoryEntity, Long> {

    List<HistoryEntity> findByIssueObjectIdAndIssueTypeOrderByCreateTimeAsc(long issueObjectId, int issueType);

    long deleteByIssueObjectIdAndIssueType(long issueObjectId, int issueType);
}
