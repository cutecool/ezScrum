package com.ezscrum.unplanned.adapter.in.web.bean;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

import com.ezscrum.task.adapter.in.web.bean.PartnerRestBean;
import com.ezscrum.unplanned.application.service.UnplannedService.UnplannedDto;
import com.ezscrum.unplanned.domain.enums.UnplannedStatus;

public record UnplannedRestBean(
        @JsonProperty("Id") long id,
        @JsonProperty("UnplannedId") long unplannedId,
        @JsonProperty("ProjectId") long projectId,
        @JsonProperty("SprintId") long sprintId,
        @JsonProperty("Name") String name,
        @JsonProperty("Status") UnplannedStatus status,
        @JsonProperty("StatusLabel") String statusLabel,
        @JsonProperty("HandlerId") long handlerId,
        @JsonProperty("HandlerName") String handlerName,
        @JsonProperty("Partners") List<PartnerRestBean> partners,
        @JsonProperty("Estimation") int estimation,
        @JsonProperty("Actual") int actual,
        @JsonProperty("Notes") String notes,
        @JsonProperty("CreateTime") long createTime,
        @JsonProperty("UpdateTime") long updateTime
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