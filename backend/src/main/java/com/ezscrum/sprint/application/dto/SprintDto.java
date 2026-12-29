package com.ezscrum.sprint.application.dto;

public record SprintDto(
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
}