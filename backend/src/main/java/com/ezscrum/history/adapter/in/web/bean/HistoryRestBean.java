package com.ezscrum.history.adapter.in.web.bean;

import com.fasterxml.jackson.annotation.JsonProperty;

import com.ezscrum.history.application.service.HistoryService.HistoryDto;
import com.ezscrum.history.domain.enums.HistoryType;
import com.ezscrum.shared.domain.enums.IssueType;

public record HistoryRestBean(
        @JsonProperty("Id") long id,
        @JsonProperty("IssueId") long issueId,
        @JsonProperty("IssueType") IssueType issueType,
        @JsonProperty("HistoryType") HistoryType historyType,
        @JsonProperty("HistoryTypeLabel") String historyTypeLabel,
        @JsonProperty("Description") String description,
        @JsonProperty("RawValue") String rawValue,
        @JsonProperty("AccountId") long accountId,
        @JsonProperty("CreateTime") long createTime
) {
    public static HistoryRestBean from(HistoryDto dto) {
        return new HistoryRestBean(
                dto.id(), dto.issueId(), dto.issueType(), dto.historyType(),
                dto.historyTypeLabel(), dto.description(), dto.rawValue(),
                dto.accountId(), dto.createTime()
        );
    }
}