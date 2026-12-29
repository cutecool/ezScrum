package com.ezscrum.unplanned.application.dto;

import java.util.List;

import com.ezscrum.task.application.dto.PartnerDto;
import com.ezscrum.unplanned.domain.enums.UnplannedStatus;

public record UnplannedDto(
        long id,
        long unplannedId,
        long projectId,
        long sprintId,
        String name,
        UnplannedStatus status,
        String statusLabel,
        long handlerId,
        String handlerName,
        List<PartnerDto> partners,
        int estimation,
        int actual,
        String notes,
        long createTime,
        long updateTime
) {
}