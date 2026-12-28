package com.ezscrum.task.adapter.in.web.bean;

import java.util.List;

import com.ezscrum.task.application.service.TaskService.TaskDto;
import com.ezscrum.task.domain.enums.TaskStatus;

public record TaskRestBean(
        long id,
        long taskId,
        long projectId,
        Long storyId,
        String name,
        TaskStatus status,
        String statusLabel,
        long handlerId,
        String handlerName,
        List<PartnerRestBean> partners,
        double estimate,
        double remains,
        double actual,
        String notes,
        long createTime,
        long updateTime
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