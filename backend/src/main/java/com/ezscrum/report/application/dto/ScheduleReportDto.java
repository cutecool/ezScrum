package com.ezscrum.report.application.dto;

import java.util.List;

public record ScheduleReportDto(
        long sprintId,
        long sprintViewId,
        String goal,
        String startDate,
        String endDate,
        List<ScheduleItemDto> items
) {
}