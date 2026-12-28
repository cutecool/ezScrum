package com.ezscrum.history.adapter.in.web.bean;

import com.ezscrum.history.application.service.HistoryService.HistoryDto;
import com.ezscrum.history.domain.enums.HistoryType;
import com.ezscrum.shared.domain.enums.IssueType;

public record HistoryRestBean(
        long id,
        long issueId,
        IssueType issueType,
        HistoryType historyType,
        String historyTypeLabel,
        String description,
        String rawValue,
        long accountId,
        long createTime
) {
    public static HistoryRestBean from(HistoryDto dto) {
        return new HistoryRestBean(
                dto.id(), dto.issueId(), dto.issueType(), dto.historyType(),
                dto.historyTypeLabel(), dto.description(), dto.rawValue(),
                dto.accountId(), dto.createTime()
        );
    }
}