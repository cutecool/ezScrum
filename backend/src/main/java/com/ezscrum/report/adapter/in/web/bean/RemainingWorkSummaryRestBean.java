package com.ezscrum.report.adapter.in.web.bean;

import com.ezscrum.report.application.service.ReportService.RemainingWorkSummaryDto;

public record RemainingWorkSummaryRestBean(
        long sprintId,
        long sprintViewId,
        String category,
        int totalCount,
        int nonAssignCount,
        int assignedCount,
        int doneCount,
        double remainingWork
) {
    public static RemainingWorkSummaryRestBean from(RemainingWorkSummaryDto dto) {
        return new RemainingWorkSummaryRestBean(
                dto.sprintId(), dto.sprintViewId(), dto.category(),
                dto.totalCount(), dto.nonAssignCount(), dto.assignedCount(),
                dto.doneCount(), dto.remainingWork()
        );
    }
}