package com.ezscrum.report.application.dto;

public record ScheduleItemDto(
        long id,
        long viewId,
        String type,
        String name,
        String status,
        String handlerName,
        double estimate,
        double remains,
        long createTime,
        long updateTime
) {
}