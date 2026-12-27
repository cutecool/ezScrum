package com.ezscrum.sprint.application.service;

import com.ezscrum.project.application.service.ProjectService;
import com.ezscrum.story.application.service.StoryService;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.release.adapter.out.persistence.ReleaseDao;
import com.ezscrum.sprint.adapter.out.persistence.SprintDao;
import com.ezscrum.story.adapter.out.persistence.StoryDao;
import com.ezscrum.task.adapter.out.persistence.TaskDao;
import com.ezscrum.task.domain.enums.TaskStatus;
import com.ezscrum.shared.domain.exception.DaoCheckException;
import com.ezscrum.release.domain.model.ReleaseObject;
import com.ezscrum.sprint.domain.model.SprintObject;
import com.ezscrum.story.domain.model.StoryObject;
import com.ezscrum.task.domain.model.TaskObject;
import com.ezscrum.shared.domain.exception.ResourceNotFoundException;

@Service
public class SprintService {

    private final SprintDao sprintDao;
    private final StoryDao storyDao;
    private final TaskDao taskDao;
    private final ReleaseDao releaseDao;
    private final ProjectService projectService;
    private final StoryService storyService;

    public SprintService(SprintDao sprintDao,
                         StoryDao storyDao,
                         TaskDao taskDao,
                         ReleaseDao releaseDao,
                         ProjectService projectService,
                         StoryService storyService) {
        this.sprintDao = sprintDao;
        this.storyDao = storyDao;
        this.taskDao = taskDao;
        this.releaseDao = releaseDao;
        this.projectService = projectService;
        this.storyService = storyService;
    }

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

    @Transactional(readOnly = true)
    public List<SprintDto> listSprints(long projectId) {
        projectService.requireProject(projectId);
        try {
            List<ReleaseObject> releases = releaseDao.getReleasesByProjectId(projectId);
            return sprintDao.getSprintsByProjectId(projectId).stream()
                    .sorted(Comparator.comparingLong(SprintObject::getSprintId).reversed()
                            .thenComparing(Comparator.comparingLong(SprintObject::getId).reversed()))
                    .map(s -> toSummaryDto(s, releases, false))
                    .toList();
        } catch (DaoCheckException e) {
            throw new IllegalStateException("Failed to list sprints: " + e.getMessage(), e);
        }
    }

    @Transactional(readOnly = true)
    public SprintDto getCurrentOrLatestSprint(long projectId) {
        projectService.requireProject(projectId);
        SprintObject sprint = resolveCurrentOrLatestSprint(projectId);
        if (sprint == null) {
            throw new ResourceNotFoundException("No sprints found for project: " + projectId);
        }
        return toDetailedDto(projectId, sprint);
    }

    @Transactional(readOnly = true)
    public SprintDto getSprint(long projectId, long sprintId) {
        SprintObject sprint = requireSprint(projectId, sprintId);
        return toDetailedDto(projectId, sprint);
    }

    @Transactional
    public SprintDto createSprint(long projectId, String goal, Integer interval, Integer members,
                                  Integer availableHours, Integer focusFactor,
                                  String startDate, String endDate, String demoDate,
                                  String demoPlace, String dailyInfo) {
        projectService.requireProject(projectId);
        Date start = parseDateOrDefault(startDate, new Date());
        int resolvedInterval = interval != null && interval > 0 ? interval : 2;
        Date end = parseDateOrDefault(endDate, new Date(start.getTime() + resolvedInterval * 7L * 24L * 3600_000L));
        Date demo = parseDateOrDefault(demoDate, end);

        SprintObject sprint = new SprintObject(projectId)
                .setGoal(goal != null ? goal.trim() : "")
                .setInterval(resolvedInterval)
                .setMembers(members != null ? members : 0)
                .setAvailableHours(availableHours != null ? availableHours : 0)
                .setFocusFactor(focusFactor != null ? focusFactor : 100)
                .setStartDate(start)
                .setEndDate(end)
                .setDemoDate(demo)
                .setDemoPlace(demoPlace != null ? demoPlace.trim() : "")
                .setDailyInfo(dailyInfo != null ? dailyInfo.trim() : "");
        try {
            long id = sprintDao.create(sprint);
            return getSprint(projectId, id);
        } catch (DaoCheckException e) {
            throw new IllegalStateException("Failed to create sprint: " + e.getMessage(), e);
        }
    }

    @Transactional
    public SprintDto updateSprint(long projectId, long sprintId, String goal, Integer interval, Integer members,
                                  Integer availableHours, Integer focusFactor,
                                  String startDate, String endDate, String demoDate,
                                  String demoPlace, String dailyInfo) {
        SprintObject existing = requireSprint(projectId, sprintId);
        if (goal != null) {
            existing.setGoal(goal.trim());
        }
        if (interval != null) {
            existing.setInterval(interval);
        }
        if (members != null) {
            existing.setMembers(members);
        }
        if (availableHours != null) {
            existing.setAvailableHours(availableHours);
        }
        if (focusFactor != null) {
            existing.setFocusFactor(focusFactor);
        }
        if (startDate != null && !startDate.isBlank()) {
            existing.setStartDate(parseDateOrDefault(startDate, existing.getStartDate()));
        }
        if (endDate != null && !endDate.isBlank()) {
            existing.setEndDate(parseDateOrDefault(endDate, existing.getEndDate()));
        }
        if (demoDate != null && !demoDate.isBlank()) {
            existing.setDemoDate(parseDateOrDefault(demoDate, existing.getDemoDate()));
        }
        if (demoPlace != null) {
            existing.setDemoPlace(demoPlace.trim());
        }
        if (dailyInfo != null) {
            existing.setDailyInfo(dailyInfo.trim());
        }
        sprintDao.update(existing);
        return getSprint(projectId, sprintId);
    }

    @Transactional
    public void deleteSprint(long projectId, long sprintId) {
        requireSprint(projectId, sprintId);
        sprintDao.delete(sprintId);
    }

    @Transactional
    public List<SprintDto> moveSprint(long projectId, long oldSprintId, long newSprintId) {
        projectService.requireProject(projectId);
        if (oldSprintId == newSprintId) {
            return listSprints(projectId);
        }
        try {
            List<SprintObject> sprints = sprintDao.getSprintsByProjectId(projectId).stream()
                    .sorted(Comparator.comparingLong(SprintObject::getSprintId))
                    .toList();
            SprintObject moving = sprints.stream()
                    .filter(s -> s.getSprintId() == oldSprintId)
                    .findFirst()
                    .orElseThrow(() -> new ResourceNotFoundException("Sprint number not found: " + oldSprintId));
            boolean targetExists = sprints.stream().anyMatch(s -> s.getSprintId() == newSprintId);
            if (!targetExists) {
                throw new ResourceNotFoundException("Target sprint number not found: " + newSprintId);
            }

            if (oldSprintId < newSprintId) {
                for (SprintObject s : sprints) {
                    if (s.getSprintId() > oldSprintId && s.getSprintId() <= newSprintId) {
                        sprintDao.updateSprintId(s.getId(), s.getSprintId() - 1);
                    }
                }
            } else {
                for (SprintObject s : sprints) {
                    if (s.getSprintId() >= newSprintId && s.getSprintId() < oldSprintId) {
                        sprintDao.updateSprintId(s.getId(), s.getSprintId() + 1);
                    }
                }
            }
            sprintDao.updateSprintId(moving.getId(), newSprintId);
            return listSprints(projectId);
        } catch (DaoCheckException e) {
            throw new IllegalStateException("Failed to move sprint: " + e.getMessage(), e);
        }
    }

    @Transactional
    public StoryService.StoryDto assignStory(long projectId, long sprintId, long storyId, long actingAccountId) {
        requireSprint(projectId, sprintId);
        return storyService.updateStory(projectId, storyId, null, null, null, null, null,
                null, null, sprintId, true, actingAccountId);
    }

    @Transactional
    public StoryService.StoryDto dropStory(long projectId, long sprintId, long storyId, long actingAccountId) {
        requireSprint(projectId, sprintId);
        return storyService.updateStory(projectId, storyId, null, null, null, null, null,
                null, null, null, true, actingAccountId);
    }

    public SprintObject requireSprint(long projectId, long sprintId) {
        try {
            SprintObject sprint = sprintDao.get(sprintId);
            if (sprint == null || sprint.getProjectId() != projectId) {
                throw new ResourceNotFoundException("Sprint not found: " + sprintId);
            }
            return sprint;
        } catch (DaoCheckException e) {
            throw new IllegalStateException("Failed to load sprint: " + e.getMessage(), e);
        }
    }

    public SprintObject resolveCurrentOrLatestSprint(long projectId) {
        try {
            SprintObject current = sprintDao.getCurrentSprintByProjectId(projectId, new Date());
            if (current != null) {
                return current;
            }
            return sprintDao.getLatestSprintByProjectId(projectId);
        } catch (DaoCheckException e) {
            throw new IllegalStateException("Failed to resolve current sprint: " + e.getMessage(), e);
        }
    }

    public long resolveReleaseIdForSprint(SprintObject sprint, List<ReleaseObject> releases) {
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

    private SprintDto toDetailedDto(long projectId, SprintObject sprint) {
        try {
            List<ReleaseObject> releases = releaseDao.getReleasesByProjectId(projectId);
            return toSummaryDto(sprint, releases, true);
        } catch (DaoCheckException e) {
            throw new IllegalStateException("Failed to load sprint details: " + e.getMessage(), e);
        }
    }

    private SprintDto toSummaryDto(SprintObject s, List<ReleaseObject> releases, boolean includeMetrics) {
        int totalStoryPoints = 0;
        int remainingStoryPoints = 0;
        double totalTaskHours = 0.0;
        double remainingTaskHours = 0.0;

        if (includeMetrics) {
            try {
                List<StoryObject> stories = storyDao.getStoriesBySprintId(s.getId());
                for (StoryObject story : stories) {
                    totalStoryPoints += story.getEstimate();
                    if (story.getStatus() != StoryObject.STATUS_DONE) {
                        remainingStoryPoints += story.getEstimate();
                    }
                    List<TaskObject> tasks = taskDao.getTasksByStoryId(story.getId());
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
            } catch (DaoCheckException e) {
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
