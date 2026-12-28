package com.ezscrum.report.adapter.in.web.bean;

import com.fasterxml.jackson.annotation.JsonProperty;

import com.ezscrum.report.application.service.ReportService.RemainingWorkSummaryDto;

public record RemainingWorkSummaryRestBean(
        @JsonProperty("SprintId") long sprintId,
        @JsonProperty("SprintViewId") long sprintViewId,
        @JsonProperty("Category") String category,
        @JsonProperty("TotalCount") int totalCount,
        @JsonProperty("NonAssignCount") int nonAssignCount,
        @JsonProperty("AssignedCount") int assignedCount,
        @JsonProperty("DoneCount") int doneCount,
        @JsonProperty("RemainingWork") double remainingWork
) {
    public static RemainingWorkSummaryRestBean from(RemainingWorkSummaryDto dto) {
        return new RemainingWorkSummaryRestBean(
                dto.sprintId(), dto.sprintViewId(), dto.category(),
                dto.totalCount(), dto.nonAssignCount(), dto.assignedCount(),
                dto.doneCount(), dto.remainingWork()
        );
    }
}