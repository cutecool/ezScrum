package com.ezscrum.attachfile.adapter.in.web.bean;

import com.fasterxml.jackson.annotation.JsonProperty;

import com.ezscrum.attachfile.application.service.AttachFileService.AttachFileDto;
import com.ezscrum.shared.domain.enums.IssueType;

public record AttachFileRestBean(
        @JsonProperty("Id") long id,
        @JsonProperty("ProjectId") long projectId,
        @JsonProperty("IssueId") long issueId,
        @JsonProperty("IssueType") IssueType issueType,
        @JsonProperty("FileName") String fileName,
        @JsonProperty("FileSize") long fileSize,
        @JsonProperty("ContentType") String contentType,
        @JsonProperty("CreateTime") long createTime
) {
    public static AttachFileRestBean from(AttachFileDto dto) {
        return new AttachFileRestBean(
                dto.id(), dto.projectId(), dto.issueId(), dto.issueType(),
                dto.fileName(), dto.fileSize(), dto.contentType(), dto.createTime()
        );
    }
}