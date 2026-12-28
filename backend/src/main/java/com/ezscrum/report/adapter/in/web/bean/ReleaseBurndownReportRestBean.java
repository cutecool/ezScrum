package com.ezscrum.report.adapter.in.web.bean;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

import com.ezscrum.report.application.service.ReportService.ReleaseBurndownReportDto;

public record ReleaseBurndownReportRestBean(
        @JsonProperty("ReleaseId") long releaseId,
        @JsonProperty("ReleaseViewId") long releaseViewId,
        @JsonProperty("ReleaseName") String releaseName,
        @JsonProperty("StartDate") String startDate,
        @JsonProperty("DueDate") String dueDate,
        @JsonProperty("TotalStoryPoints") double totalStoryPoints,
        @JsonProperty("Points") List<ReleaseBurndownPointRestBean> points
) {
    public static ReleaseBurndownReportRestBean from(ReleaseBurndownReportDto dto) {
        return new ReleaseBurndownReportRestBean(
                dto.releaseId(), dto.releaseViewId(), dto.releaseName(), dto.startDate(), dto.dueDate(),
                dto.totalStoryPoints(), dto.points().stream().map(ReleaseBurndownPointRestBean::from).toList()
        );
    }
}