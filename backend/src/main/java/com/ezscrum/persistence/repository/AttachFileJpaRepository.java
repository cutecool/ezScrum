package com.ezscrum.persistence.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ezscrum.persistence.entity.AttachFileEntity;

public interface AttachFileJpaRepository extends JpaRepository<AttachFileEntity, Long> {

    Optional<AttachFileMetadataProjection> findProjectedById(long id);

    List<AttachFileMetadataProjection> findProjectedByIssueIdAndIssueTypeOrderByCreateTimeAsc(long issueId, int issueType);

    List<AttachFileMetadataProjection> findProjectedByProjectIdAndIssueTypeOrderByIssueIdAscCreateTimeAsc(long projectId, int issueType);

    Optional<AttachFileContentProjection> findContentProjectedById(long id);
}
