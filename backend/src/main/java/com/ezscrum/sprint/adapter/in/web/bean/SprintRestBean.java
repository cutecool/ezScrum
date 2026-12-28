package com.ezscrum.sprint.adapter.in.web.bean;

import com.fasterxml.jackson.annotation.JsonProperty;

import com.ezscrum.sprint.application.service.SprintService.SprintDto;

public record SprintRestBean(
        @JsonProperty("Id") long id,
        @JsonProperty("SprintId") long sprintId,
        @JsonProperty("ProjectId") long projectId,
        @JsonProperty("Goal") String goal,
        @JsonProperty("Interval") int interval,
        @JsonProperty("Members") int members,
        @JsonProperty("AvailableHours") int availableHours,
        @JsonProperty("FocusFactor") int focusFactor,
        @JsonProperty("StartDate") String startDate,
        @JsonProperty("EndDate") String endDate,
        @JsonProperty("DemoDate") String demoDate,
        @JsonProperty("DemoPlace") String demoPlace,
        @JsonProperty("DailyInfo") String dailyInfo,
        @JsonProperty("ReleaseId") long releaseId,
        @JsonProperty("TotalStoryPoints") int totalStoryPoints,
        @JsonProperty("RemainingStoryPoints") int remainingStoryPoints,
        @JsonProperty("TotalTaskHours") double totalTaskHours,
        @JsonProperty("RemainingTaskHours") double remainingTaskHours,
        @JsonProperty("CreateTime") long createTime,
        @JsonProperty("UpdateTime") long updateTime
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