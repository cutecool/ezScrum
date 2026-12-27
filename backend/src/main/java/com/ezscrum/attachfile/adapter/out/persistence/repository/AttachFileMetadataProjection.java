package com.ezscrum.attachfile.adapter.out.persistence.repository;

/**
 * Lightweight projection for {@code attach_file} metadata queries.
 * Excludes the {@code LONGBLOB content} column to prevent loading attachment payloads into memory during list views.
 */
public interface AttachFileMetadataProjection {
    Long getId();
    long getProjectId();
    long getIssueId();
    int getIssueType();
    String getFileName();
    String getDiskFile();
    long getFileSize();
    String getContentType();
    long getCreateTime();
}
