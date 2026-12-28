package com.ezscrum.report.adapter.in.web.bean;

import java.util.List;

import com.ezscrum.report.application.service.ReportService.ReleaseBurndownReportDto;

public record ReleaseBurndownReportRestBean(
        long releaseId,
        long releaseViewId,
        String releaseName,
        String startDate,
        String dueDate,
        double totalStoryPoints,
        List<ReleaseBurndownPointRestBean> points
) {
    public static ReleaseBurndownReportRestBean from(ReleaseBurndownReportDto dto) {
        return new ReleaseBurndownReportRestBean(
                dto.releaseId(), dto.releaseViewId(), dto.releaseName(), dto.startDate(), dto.dueDate(),
                dto.totalStoryPoints(), dto.points().stream().map(ReleaseBurndownPointRestBean::from).toList()
        );
    }
}