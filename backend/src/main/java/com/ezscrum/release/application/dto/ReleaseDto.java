package com.ezscrum.release.application.dto;

import java.util.List;

public record ReleaseDto(
        long id,
        long releaseId,
        long projectId,
        String name,
        String description,
        String startDate,
        String dueDate,
        List<Long> sprintIds,
        long createTime,
        long updateTime
) {
}