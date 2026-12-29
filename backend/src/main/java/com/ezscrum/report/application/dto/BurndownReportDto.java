package com.ezscrum.report.application.dto;

import java.util.List;

public record BurndownReportDto(
        long sprintId,
        long sprintViewId,
        String type,
        String startDate,
        String endDate,
        double totalInitialPoints,
        List<BurndownPoint> points
) {
}