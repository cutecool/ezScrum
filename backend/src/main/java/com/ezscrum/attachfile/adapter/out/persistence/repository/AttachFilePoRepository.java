package com.ezscrum.attachfile.adapter.out.persistence.repository;

import com.ezscrum.shared.domain.enums.IssueType;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ezscrum.attachfile.adapter.out.persistence.entity.AttachFileEntity;

public interface AttachFilePoRepository extends JpaRepository<AttachFileEntity, Long> {

    Optional<AttachFileMetadataProjection> findProjectedById(long id);

    List<AttachFileMetadataProjection> findProjectedByIssueIdAndIssueTypeOrderByCreateTimeAsc(long issueId, int issueType);

    List<AttachFileMetadataProjection> findProjectedByProjectIdAndIssueTypeOrderByIssueIdAscCreateTimeAsc(long projectId, int issueType);

    Optional<AttachFileContentProjection> findContentProjectedById(long id);
}
