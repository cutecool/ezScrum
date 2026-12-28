package com.ezscrum.unplanned.adapter.in.web.bean;

import java.util.List;

import com.ezscrum.task.adapter.in.web.bean.PartnerRestBean;
import com.ezscrum.unplanned.application.service.UnplannedService.UnplannedDto;
import com.ezscrum.unplanned.domain.enums.UnplannedStatus;

public record UnplannedRestBean(
        long id,
        long unplannedId,
        long projectId,
        long sprintId,
        String name,
        UnplannedStatus status,
        String statusLabel,
        long handlerId,
        String handlerName,
        List<PartnerRestBean> partners,
        int estimation,
        int actual,
        String notes,
        long createTime,
        long updateTime
) {
    public static UnplannedRestBean from(UnplannedDto dto) {
        return new UnplannedRestBean(
                dto.id(), dto.unplannedId(), dto.projectId(), dto.sprintId(), dto.name(),
                dto.status(), dto.statusLabel(), dto.handlerId(), dto.handlerName(),
                dto.partners().stream().map(PartnerRestBean::from).toList(),
                dto.estimation(), dto.actual(), dto.notes(), dto.createTime(), dto.updateTime()
        );
    }
}