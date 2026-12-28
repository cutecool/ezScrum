package com.ezscrum.report.adapter.in.web.bean;

import com.fasterxml.jackson.annotation.JsonProperty;

import com.ezscrum.report.application.service.ReportService.BurndownPoint;

public record BurndownPointRestBean(
        @JsonProperty("Date") String date,
        @JsonProperty("IdealPoint") double idealPoint,
        @JsonProperty("RealPoint") Double realPoint
) {
    public static BurndownPointRestBean from(BurndownPoint p) {
        return new BurndownPointRestBean(p.date(), p.idealPoint(), p.realPoint());
    }
}