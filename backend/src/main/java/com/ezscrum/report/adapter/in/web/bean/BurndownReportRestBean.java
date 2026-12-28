package com.ezscrum.report.adapter.in.web.bean;

import java.util.List;

import com.ezscrum.report.application.service.ReportService.BurndownReportDto;

public record BurndownReportRestBean(
        long sprintId,
        long sprintViewId,
        String type,
        String startDate,
        String endDate,
        double totalInitialPoints,
        List<BurndownPointRestBean> points
) {
    public static BurndownReportRestBean from(BurndownReportDto dto) {
        return new BurndownReportRestBean(
                dto.sprintId(), dto.sprintViewId(), dto.type(), dto.startDate(), dto.endDate(),
                dto.totalInitialPoints(), dto.points().stream().map(BurndownPointRestBean::from).toList()
        );
    }
}