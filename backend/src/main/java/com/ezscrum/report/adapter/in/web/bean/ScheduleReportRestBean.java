package com.ezscrum.report.adapter.in.web.bean;

import java.util.List;

import com.ezscrum.report.application.service.ReportService.ScheduleReportDto;

public record ScheduleReportRestBean(
        long sprintId,
        long sprintViewId,
        String goal,
        String startDate,
        String endDate,
        List<ScheduleItemRestBean> items
) {
    public static ScheduleReportRestBean from(ScheduleReportDto dto) {
        return new ScheduleReportRestBean(
                dto.sprintId(), dto.sprintViewId(), dto.goal(), dto.startDate(), dto.endDate(),
                dto.items().stream().map(ScheduleItemRestBean::from).toList()
        );
    }
}