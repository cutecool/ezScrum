package com.ezscrum.attachfile.adapter.in.web.bean;

import com.ezscrum.attachfile.application.service.AttachFileService.AttachFileDto;
import com.ezscrum.shared.domain.enums.IssueType;

public record AttachFileRestBean(
        long id,
        long projectId,
        long issueId,
        IssueType issueType,
        String fileName,
        long fileSize,
        String contentType,
        long createTime
) {
    public static AttachFileRestBean from(AttachFileDto dto) {
        return new AttachFileRestBean(
                dto.id(), dto.projectId(), dto.issueId(), dto.issueType(),
                dto.fileName(), dto.fileSize(), dto.contentType(), dto.createTime()
        );
    }
}