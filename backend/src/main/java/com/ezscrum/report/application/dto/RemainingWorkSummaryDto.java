package com.ezscrum.report.application.dto;

public record RemainingWorkSummaryDto(
        long sprintId,
        long sprintViewId,
        String category,
        int totalCount,
        int nonAssignCount,
        int assignedCount,
        int doneCount,
        double remainingWork
) {
}