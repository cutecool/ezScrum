package com.ezscrum.task.application.dto;

import java.util.List;

import com.ezscrum.task.domain.enums.TaskStatus;

public record TaskDto(
        long id,
        long taskId,
        long projectId,
        Long storyId,
        String name,
        TaskStatus status,
        String statusLabel,
        long handlerId,
        String handlerName,
        List<PartnerDto> partners,
        double estimate,
        double remains,
        double actual,
        String notes,
        long createTime,
        long updateTime
) {
}