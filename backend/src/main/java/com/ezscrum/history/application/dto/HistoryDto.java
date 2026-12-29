package com.ezscrum.history.application.dto;

import com.ezscrum.history.domain.enums.HistoryType;
import com.ezscrum.shared.domain.enums.IssueType;

public record HistoryDto(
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
}