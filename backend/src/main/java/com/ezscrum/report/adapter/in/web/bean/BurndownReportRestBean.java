package com.ezscrum.report.adapter.in.web.bean;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

import com.ezscrum.report.application.service.ReportService.BurndownReportDto;

public record BurndownReportRestBean(
        @JsonProperty("SprintId") long sprintId,
        @JsonProperty("SprintViewId") long sprintViewId,
        @JsonProperty("Type") String type,
        @JsonProperty("StartDate") String startDate,
        @JsonProperty("EndDate") String endDate,
        @JsonProperty("TotalInitialPoints") double totalInitialPoints,
        @JsonProperty("Points") List<BurndownPointRestBean> points
) {
    public static BurndownReportRestBean from(BurndownReportDto dto) {
        return new BurndownReportRestBean(
                dto.sprintId(), dto.sprintViewId(), dto.type(), dto.startDate(), dto.endDate(),
                dto.totalInitialPoints(), dto.points().stream().map(BurndownPointRestBean::from).toList()
        );
    }
}