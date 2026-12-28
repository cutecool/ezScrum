package com.ezscrum.task.adapter.in.web.bean;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

import com.ezscrum.task.application.service.TaskService.TaskDto;
import com.ezscrum.task.domain.enums.TaskStatus;

public record TaskRestBean(
        @JsonProperty("Id") long id,
        @JsonProperty("TaskId") long taskId,
        @JsonProperty("ProjectId") long projectId,
        @JsonProperty("StoryId") Long storyId,
        @JsonProperty("Name") String name,
        @JsonProperty("Status") TaskStatus status,
        @JsonProperty("StatusLabel") String statusLabel,
        @JsonProperty("HandlerId") long handlerId,
        @JsonProperty("HandlerName") String handlerName,
        @JsonProperty("Partners") List<PartnerRestBean> partners,
        @JsonProperty("Estimate") double estimate,
        @JsonProperty("Remains") double remains,
        @JsonProperty("Actual") double actual,
        @JsonProperty("Notes") String notes,
        @JsonProperty("CreateTime") long createTime,
        @JsonProperty("UpdateTime") long updateTime
) {
    public static TaskRestBean from(TaskDto dto) {
        return new TaskRestBean(
                dto.id(), dto.taskId(), dto.projectId(), dto.storyId(), dto.name(),
                dto.status(), dto.statusLabel(), dto.handlerId(), dto.handlerName(),
                dto.partners().stream().map(PartnerRestBean::from).toList(),
                dto.estimate(), dto.remains(), dto.actual(), dto.notes(),
                dto.createTime(), dto.updateTime()
        );
    }
}