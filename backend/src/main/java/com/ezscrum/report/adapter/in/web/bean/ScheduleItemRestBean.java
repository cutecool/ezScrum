package com.ezscrum.report.adapter.in.web.bean;

import com.ezscrum.report.application.service.ReportService.ScheduleItemDto;

public record ScheduleItemRestBean(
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
    public static ScheduleItemRestBean from(ScheduleItemDto dto) {
        return new ScheduleItemRestBean(
                dto.id(), dto.viewId(), dto.type(), dto.name(), dto.status(),
                dto.handlerName(), dto.estimate(), dto.remains(), dto.createTime(), dto.updateTime()
        );
    }
}