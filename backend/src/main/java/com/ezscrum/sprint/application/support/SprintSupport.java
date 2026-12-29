package com.ezscrum.sprint.application.support;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import com.ezscrum.release.adapter.out.persistence.ReleaseGateway;
import com.ezscrum.release.domain.model.ReleaseObject;
import com.ezscrum.shared.domain.exception.GatewayCheckException;
import com.ezscrum.shared.domain.exception.ResourceNotFoundException;
import com.ezscrum.sprint.adapter.out.persistence.SprintGateway;
import com.ezscrum.sprint.application.dto.SprintDto;
import com.ezscrum.sprint.domain.model.SprintObject;
import com.ezscrum.story.adapter.out.persistence.StoryGateway;
import com.ezscrum.story.domain.model.StoryObject;
import com.ezscrum.task.adapter.out.persistence.TaskGateway;
import com.ezscrum.task.domain.enums.TaskStatus;
import com.ezscrum.task.domain.model.TaskObject;

public final class SprintSupport {

    private SprintSupport() {
    }

    public static SprintObject requireSprint(SprintGateway sprintGateway, long projectId, long sprintId) {
        try {
            SprintObject sprint = sprintGateway.get(sprintId);
            if (sprint == null || sprint.getProjectId() != projectId) {
                throw new ResourceNotFoundException("Sprint not found: " + sprintId);
            }
            return sprint;
        } catch (GatewayCheckException e) {
            throw new IllegalStateException("Failed to load sprint: " + e.getMessage(), e);
        }
    }

    public static SprintObject resolveCurrentOrLatestSprint(SprintGateway sprintGateway, long projectId) {
        try {
            SprintObject current = sprintGateway.getCurrentSprintByProjectId(projectId, new Date());
            if (current != null) {
                return current;
            }
            return sprintGateway.getLatestSprintByProjectId(projectId);
        } catch (GatewayCheckException e) {
            throw new IllegalStateException("Failed to resolve current sprint: " + e.getMessage(), e);
        }
    }

    public static long resolveReleaseIdForSprint(SprintObject sprint, List<ReleaseObject> releases) {
        if (sprint == null || sprint.getStartDate() == null || releases == null) {
            return 0L;
        }
        long sStart = sprint.getStartDate().getTime();
        long sEnd = sprint.getEndDate() != null ? sprint.getEndDate().getTime() : sStart;
        for (ReleaseObject r : releases) {
            if (r.getStartDate() == null || r.getDueDate() == null) {
                continue;
            }
            long rStart = r.getStartDate().getTime();
            long rDue = r.getDueDate().getTime();
            if (sStart >= rStart && sEnd <= rDue) {
                return r.getReleaseId();
            }
        }
        return 0L;
    }

    public static SprintDto toDetailedDto(long projectId, SprintObject sprint,
                                          ReleaseGateway releaseGateway, StoryGateway storyGateway, TaskGateway taskGateway) {
        try {
            List<ReleaseObject> releases = releaseGateway.getReleasesByProjectId(projectId);
            return toSummaryDto(sprint, releases, storyGateway, taskGateway, true);
        } catch (GatewayCheckException e) {
            throw new IllegalStateException("Failed to load sprint details: " + e.getMessage(), e);
        }
    }

    public static SprintDto toSummaryDto(SprintObject s, List<ReleaseObject> releases,
                                         StoryGateway storyGateway, TaskGateway taskGateway, boolean includeMetrics) {
        int totalStoryPoints = 0;
        int remainingStoryPoints = 0;
        double totalTaskHours = 0.0;
        double remainingTaskHours = 0.0;

        if (includeMetrics) {
            try {
                List<StoryObject> stories = storyGateway.getStoriesBySprintId(s.getId());
                for (StoryObject story : stories) {
                    totalStoryPoints += story.getEstimate();
                    if (story.getStatus() != StoryObject.STATUS_DONE) {
                        remainingStoryPoints += story.getEstimate();
                    }
                    List<TaskObject> tasks = taskGateway.getTasksByStoryId(story.getId());
                    for (TaskObject t : tasks) {
                        totalTaskHours += t.getEstimate();
                        if (t.getStatus() != TaskStatus.DONE) {
                            double effRemains = (t.getRemains() == 0.0 && t.getEstimate() > 0.0)
                                    ? t.getEstimate()
                                    : t.getRemains();
                            remainingTaskHours += effRemains;
                        }
                    }
                }
            } catch (GatewayCheckException e) {
                throw new IllegalStateException("Failed to compute sprint metrics: " + e.getMessage(), e);
            }
        }

        return new SprintDto(
                s.getId(),
                s.getSprintId(),
                s.getProjectId(),
                s.getGoal(),
                s.getInterval(),
                s.getMembers(),
                s.getAvailableHours(),
                s.getFocusFactor(),
                s.getStartDateString(),
                s.getEndDateString(),
                s.getDemoDateString(),
                s.getDemoPlace(),
                s.getDailyInfo(),
                resolveReleaseIdForSprint(s, releases),
                totalStoryPoints,
                remainingStoryPoints,
                totalTaskHours,
                remainingTaskHours,
                s.getCreateTime(),
                s.getUpdateTime()
        );
    }

    public static Date parseDateOrDefault(String raw, Date fallback) {
        if (raw == null || raw.isBlank()) {
            return fallback;
        }
        String trimmed = raw.trim();
        for (String pattern : List.of("yyyy/MM/dd", "yyyy-MM-dd")) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat(pattern);
                sdf.setLenient(false);
                return sdf.parse(trimmed);
            } catch (ParseException ignored) {
            }
        }
        throw new IllegalArgumentException("Invalid date format (expected yyyy-MM-dd or yyyy/MM/dd): " + raw);
    }
}