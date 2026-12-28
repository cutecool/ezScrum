package com.ezscrum.report.adapter.in.web.bean;

import com.fasterxml.jackson.annotation.JsonProperty;

import com.ezscrum.report.application.service.ReportService.ReleaseBurndownPoint;

public record ReleaseBurndownPointRestBean(
        @JsonProperty("Label") String label,
        @JsonProperty("SprintId") long sprintId,
        @JsonProperty("IdealPoint") double idealPoint,
        @JsonProperty("RealPoint") Double realPoint
) {
    public static ReleaseBurndownPointRestBean from(ReleaseBurndownPoint p) {
        return new ReleaseBurndownPointRestBean(p.label(), p.sprintId(), p.idealPoint(), p.realPoint());
    }
}