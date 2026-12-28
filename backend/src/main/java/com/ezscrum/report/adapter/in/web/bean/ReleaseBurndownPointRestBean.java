package com.ezscrum.report.adapter.in.web.bean;

import com.ezscrum.report.application.service.ReportService.ReleaseBurndownPoint;

public record ReleaseBurndownPointRestBean(String label, long sprintId, double idealPoint, Double realPoint) {
    public static ReleaseBurndownPointRestBean from(ReleaseBurndownPoint p) {
        return new ReleaseBurndownPointRestBean(p.label(), p.sprintId(), p.idealPoint(), p.realPoint());
    }
}