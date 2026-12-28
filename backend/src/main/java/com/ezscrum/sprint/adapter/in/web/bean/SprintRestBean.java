package com.ezscrum.sprint.adapter.in.web.bean;

import com.ezscrum.sprint.application.service.SprintService.SprintDto;

public record SprintRestBean(
        long id,
        long sprintId,
        long projectId,
        String goal,
        int interval,
        int members,
        int availableHours,
        int focusFactor,
        String startDate,
        String endDate,
        String demoDate,
        String demoPlace,
        String dailyInfo,
        long releaseId,
        int totalStoryPoints,
        int remainingStoryPoints,
        double totalTaskHours,
        double remainingTaskHours,
        long createTime,
        long updateTime
) {
    public static SprintRestBean from(SprintDto dto) {
        return new SprintRestBean(
                dto.id(), dto.sprintId(), dto.projectId(), dto.goal(), dto.interval(),
                dto.members(), dto.availableHours(), dto.focusFactor(),
                dto.startDate(), dto.endDate(), dto.demoDate(), dto.demoPlace(), dto.dailyInfo(),
                dto.releaseId(), dto.totalStoryPoints(), dto.remainingStoryPoints(),
                dto.totalTaskHours(), dto.remainingTaskHours(), dto.createTime(), dto.updateTime()
        );
    }
}