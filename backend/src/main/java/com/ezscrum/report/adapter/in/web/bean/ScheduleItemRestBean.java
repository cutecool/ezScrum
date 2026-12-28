package com.ezscrum.report.adapter.in.web.bean;

import com.fasterxml.jackson.annotation.JsonProperty;

import com.ezscrum.report.application.service.ReportService.ScheduleItemDto;

public record ScheduleItemRestBean(
        @JsonProperty("Id") long id,
        @JsonProperty("ViewId") long viewId,
        @JsonProperty("Type") String type,
        @JsonProperty("Name") String name,
        @JsonProperty("Status") String status,
        @JsonProperty("HandlerName") String handlerName,
        @JsonProperty("Estimate") double estimate,
        @JsonProperty("Remains") double remains,
        @JsonProperty("CreateTime") long createTime,
        @JsonProperty("UpdateTime") long updateTime
) {
    public static ScheduleItemRestBean from(ScheduleItemDto dto) {
        return new ScheduleItemRestBean(
                dto.id(), dto.viewId(), dto.type(), dto.name(), dto.status(),
                dto.handlerName(), dto.estimate(), dto.remains(), dto.createTime(), dto.updateTime()
        );
    }
}