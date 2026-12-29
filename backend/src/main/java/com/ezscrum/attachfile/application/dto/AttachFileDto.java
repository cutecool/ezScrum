package com.ezscrum.attachfile.application.dto;

import com.ezscrum.attachfile.domain.model.AttachFileObject;
import com.ezscrum.shared.domain.enums.IssueType;

public record AttachFileDto(
        long id,
        long projectId,
        long issueId,
        IssueType issueType,
        String fileName,
        long fileSize,
        String contentType,
        long createTime
) {
    public static AttachFileDto from(AttachFileObject af) {
        return new AttachFileDto(
                af.getId(),
                af.getProjectId(),
                af.getIssueId(),
                af.getIssueType(),
                af.getFileName(),
                af.getFileSize(),
                af.getContentType(),
                af.getCreateTime()
        );
    }
}