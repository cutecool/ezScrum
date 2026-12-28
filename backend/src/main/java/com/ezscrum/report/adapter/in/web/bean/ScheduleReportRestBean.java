package com.ezscrum.report.adapter.in.web.bean;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

import com.ezscrum.report.application.service.ReportService.ScheduleReportDto;

public record ScheduleReportRestBean(
        @JsonProperty("SprintId") long sprintId,
        @JsonProperty("SprintViewId") long sprintViewId,
        @JsonProperty("Goal") String goal,
        @JsonProperty("StartDate") String startDate,
        @JsonProperty("EndDate") String endDate,
        @JsonProperty("Items") List<ScheduleItemRestBean> items
) {
    public static ScheduleReportRestBean from(ScheduleReportDto dto) {
        return new ScheduleReportRestBean(
                dto.sprintId(), dto.sprintViewId(), dto.goal(), dto.startDate(), dto.endDate(),
                dto.items().stream().map(ScheduleItemRestBean::from).toList()
        );
    }
}