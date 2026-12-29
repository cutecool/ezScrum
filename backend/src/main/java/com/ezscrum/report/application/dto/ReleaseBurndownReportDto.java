package com.ezscrum.report.application.dto;

import java.util.List;

public record ReleaseBurndownReportDto(
        long releaseId,
        long releaseViewId,
        String releaseName,
        String startDate,
        String dueDate,
        double totalStoryPoints,
        List<ReleaseBurndownPoint> points
) {
}