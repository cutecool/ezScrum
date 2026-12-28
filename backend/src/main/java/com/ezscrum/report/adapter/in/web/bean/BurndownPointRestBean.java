package com.ezscrum.report.adapter.in.web.bean;

import com.ezscrum.report.application.service.ReportService.BurndownPoint;

public record BurndownPointRestBean(String date, double idealPoint, Double realPoint) {
    public static BurndownPointRestBean from(BurndownPoint p) {
        return new BurndownPointRestBean(p.date(), p.idealPoint(), p.realPoint());
    }
}