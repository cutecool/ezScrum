package com.ezscrum.report.application.service;

import com.ezscrum.history.application.service.HistoryService;
import com.ezscrum.release.application.service.ReleaseService;
import com.ezscrum.sprint.application.service.SprintService;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.account.adapter.out.persistence.AccountDao;
import com.ezscrum.history.adapter.out.persistence.HistoryDao;
import com.ezscrum.sprint.adapter.out.persistence.SprintDao;
import com.ezscrum.story.adapter.out.persistence.StoryDao;
import com.ezscrum.task.adapter.out.persistence.TaskDao;
import com.ezscrum.unplanned.adapter.out.persistence.UnplannedDao;
import com.ezscrum.history.domain.enums.HistoryType;
import com.ezscrum.shared.domain.enums.IssueType;
import com.ezscrum.task.domain.enums.TaskStatus;
import com.ezscrum.unplanned.domain.enums.UnplannedStatus;
import com.ezscrum.shared.domain.exception.DaoCheckException;
import com.ezscrum.account.domain.model.AccountObject;
import com.ezscrum.history.domain.model.HistoryObject;
import com.ezscrum.release.domain.model.ReleaseObject;
import com.ezscrum.sprint.domain.model.SprintObject;
import com.ezscrum.story.domain.model.StoryObject;
import com.ezscrum.task.domain.model.TaskObject;
import com.ezscrum.unplanned.domain.model.UnplannedObject;
import com.ezscrum.shared.domain.exception.ResourceNotFoundException;

@Service
public class ReportService {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy/MM/dd");

    private final SprintService sprintService;
    private final ReleaseService releaseService;
    private final SprintDao sprintDao;
    private final StoryDao storyDao;
    private final TaskDao taskDao;
    private final UnplannedDao unplannedDao;
    private final HistoryDao historyDao;
    private final AccountDao accountDao;

    public ReportService(SprintService sprintService,
                         ReleaseService releaseService,
                         SprintDao sprintDao,
                         StoryDao storyDao,
                         TaskDao taskDao,
                         UnplannedDao unplannedDao,
                         HistoryDao historyDao,
                         AccountDao accountDao) {
        this.sprintService = sprintService;
        this.releaseService = releaseService;
        this.sprintDao = sprintDao;
        this.storyDao = storyDao;
        this.taskDao = taskDao;
        this.unplannedDao = unplannedDao;
        this.historyDao = historyDao;
        this.accountDao = accountDao;
    }

    public record BurndownPoint(String date, double idealPoint, Double realPoint) {
    }

    public record ReleaseBurndownPoint(String label, long sprintId, double idealPoint, Double realPoint) {
    }

    public record ReleaseBurndownReportDto(
            long releaseId,
            long releaseViewId,
            String releaseName,
            String startDate,
            String dueDate,
            double totalStoryPoints,
            List<ReleaseBurndownPoint> points
    ) {
    }

    public record BurndownReportDto(
            long sprintId,
            long sprintViewId,
            String type,
            String startDate,
            String endDate,
            double totalInitialPoints,
            List<BurndownPoint> points
    ) {
    }

    public record RemainingWorkSummaryDto(
            long sprintId,
            long sprintViewId,
            String category,
            int totalCount,
            int nonAssignCount,
            int assignedCount,
            int doneCount,
            double remainingWork
    ) {
    }

    public record ScheduleItemDto(
            long id,
            long viewId,
            String type,
            String name,
            String status,
            String handlerName,
            double estimate,
            double remains,
            long createTime,
            long updateTime
    ) {
    }

    public record ScheduleReportDto(
            long sprintId,
            long sprintViewId,
            String goal,
            String startDate,
            String endDate,
            List<ScheduleItemDto> items
    ) {
    }

    @Transactional(readOnly = true)
    public BurndownReportDto getBurndownReport(long projectId, Long sprintId, String type) {
        SprintObject sprint = resolveSprint(projectId, sprintId);
        String normalizedType = "task".equalsIgnoreCase(type) ? "task" : "story";

        LocalDate start = toLocalDate(sprint.getStartDate());
        LocalDate end = toLocalDate(sprint.getEndDate());
        if (end.isBefore(start)) {
            end = start;
        }
        LocalDate today = LocalDate.now();

        List<LocalDate> days = new ArrayList<>();
        for (LocalDate d = start; !d.isAfter(end); d = d.plusDays(1)) {
            days.add(d);
        }

        try {
            List<StoryObject> stories = storyDao.getStoriesBySprintId(sprint.getId());
            List<TaskObject> tasks = new ArrayList<>();
            if ("task".equals(normalizedType)) {
                for (StoryObject s : stories) {
                    tasks.addAll(taskDao.getTasksByStoryId(s.getId()));
                }
            }

            Map<Long, List<HistoryObject>> historyMap = new HashMap<>();
            if ("story".equals(normalizedType)) {
                for (StoryObject s : stories) {
                    historyMap.put(s.getId(), historyDao.getByIssue(s.getId(), IssueType.STORY));
                }
            } else {
                for (TaskObject t : tasks) {
                    historyMap.put(t.getId(), historyDao.getByIssue(t.getId(), IssueType.TASK));
                }
            }

            double totalInitial = "story".equals(normalizedType)
                    ? stories.stream().mapToDouble(StoryObject::getEstimate).sum()
                    : tasks.stream().mapToDouble(TaskObject::getEstimate).sum();

            int intervals = Math.max(1, days.size() - 1);
            List<BurndownPoint> points = new ArrayList<>();
            for (int i = 0; i < days.size(); i++) {
                LocalDate day = days.get(i);
                double ideal = days.size() == 1
                        ? totalInitial
                        : round1(totalInitial * (1.0 - (double) i / intervals));
                Double real = null;
                if (!day.isAfter(today)) {
                    long endOfDayMillis = day.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli() - 1;
                    double remaining = "story".equals(normalizedType)
                            ? computeStoryRemainingAt(stories, historyMap, endOfDayMillis)
                            : computeTaskRemainingAt(tasks, historyMap, endOfDayMillis);
                    real = round1(remaining);
                }
                points.add(new BurndownPoint(day.format(DATE_FMT), ideal, real));
            }

            return new BurndownReportDto(
                    sprint.getId(),
                    sprint.getSprintId(),
                    normalizedType,
                    start.format(DATE_FMT),
                    end.format(DATE_FMT),
                    round1(totalInitial),
                    points
            );
        } catch (DaoCheckException e) {
            throw new IllegalStateException("Failed to build burndown report: " + e.getMessage(), e);
        }
    }

    @Transactional(readOnly = true)
    public ReleaseBurndownReportDto getReleaseBurndownReport(long projectId, long releaseId) {
        ReleaseObject release = releaseService.requireRelease(projectId, releaseId);
        try {
            long rStart = release.getStartDate() != null ? release.getStartDate().getTime() : 0L;
            long rDue = release.getDueDate() != null ? release.getDueDate().getTime() : Long.MAX_VALUE;
            List<SprintObject> releaseSprints = sprintDao.getSprintsByProjectId(projectId).stream()
                    .filter(s -> s.getStartDate() != null && s.getEndDate() != null
                            && s.getStartDate().getTime() >= rStart
                            && s.getEndDate().getTime() <= rDue)
                    .sorted(java.util.Comparator.comparingLong(SprintObject::getSprintId))
                    .toList();

            List<StoryObject> allStories = new ArrayList<>();
            Map<Long, List<HistoryObject>> historyMap = new HashMap<>();
            for (SprintObject sp : releaseSprints) {
                for (StoryObject st : storyDao.getStoriesBySprintId(sp.getId())) {
                    allStories.add(st);
                    historyMap.put(st.getId(), historyDao.getByIssue(st.getId(), IssueType.STORY));
                }
            }

            double totalPoints = allStories.stream().mapToDouble(StoryObject::getEstimate).sum();
            int sprintCount = releaseSprints.size();
            LocalDate today = LocalDate.now();
            List<ReleaseBurndownPoint> points = new ArrayList<>();

            // Point 0: Release Start
            points.add(new ReleaseBurndownPoint("Start", 0L, round1(totalPoints), round1(totalPoints)));

            for (int i = 0; i < sprintCount; i++) {
                SprintObject sp = releaseSprints.get(i);
                double ideal = round1(totalPoints * (1.0 - (double) (i + 1) / sprintCount));
                LocalDate sprintEnd = toLocalDate(sp.getEndDate());
                Double real = null;
                if (!sprintEnd.isAfter(today) || !toLocalDate(sp.getStartDate()).isAfter(today)) {
                    LocalDate cutoffDate = sprintEnd.isAfter(today) ? today : sprintEnd;
                    long cutoffMillis = cutoffDate.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli() - 1;
                    real = round1(computeStoryRemainingAt(allStories, historyMap, cutoffMillis));
                }
                points.add(new ReleaseBurndownPoint("Sprint #" + sp.getSprintId(), sp.getId(), ideal, real));
            }

            return new ReleaseBurndownReportDto(
                    release.getId(),
                    release.getReleaseId(),
                    release.getName(),
                    release.getStartDateString(),
                    release.getEndDateString(),
                    round1(totalPoints),
                    points
            );
        } catch (DaoCheckException e) {
            throw new IllegalStateException("Failed to build release burndown report: " + e.getMessage(), e);
        }
    }

    @Transactional(readOnly = true)
    public RemainingWorkSummaryDto getRemainingWorkReport(long projectId, Long sprintId, String category) {
        SprintObject sprint = resolveSprint(projectId, sprintId);
        String cat = category != null ? category.trim().toLowerCase() : "story";
        try {
            if ("task".equals(cat)) {
                List<StoryObject> stories = storyDao.getStoriesBySprintId(sprint.getId());
                int total = 0, nonAssign = 0, assigned = 0, done = 0;
                double remaining = 0.0;
                for (StoryObject s : stories) {
                    for (TaskObject t : taskDao.getTasksByStoryId(s.getId())) {
                        total++;
                        if (t.getStatus() == TaskStatus.DONE) {
                            done++;
                        } else if (t.getStatus() == TaskStatus.CHECKOUT) {
                            assigned++;
                            remaining += (t.getRemains() == 0.0 && t.getEstimate() > 0.0) ? t.getEstimate() : t.getRemains();
                        } else {
                            nonAssign++;
                            remaining += (t.getRemains() == 0.0 && t.getEstimate() > 0.0) ? t.getEstimate() : t.getRemains();
                        }
                    }
                }
                return new RemainingWorkSummaryDto(sprint.getId(), sprint.getSprintId(), "task",
                        total, nonAssign, assigned, done, round1(remaining));
            } else if ("unplanned".equals(cat)) {
                List<UnplannedObject> items = unplannedDao.getUnplannedBySprintId(sprint.getId());
                int nonAssign = 0, assigned = 0, done = 0;
                double remaining = 0.0;
                for (UnplannedObject u : items) {
                    if (u.getStatus() == UnplannedStatus.CLOSED) {
                        done++;
                    } else if (u.getStatus() == UnplannedStatus.ASSIGNED) {
                        assigned++;
                        remaining += u.getEstimation();
                    } else {
                        nonAssign++;
                        remaining += u.getEstimation();
                    }
                }
                return new RemainingWorkSummaryDto(sprint.getId(), sprint.getSprintId(), "unplanned",
                        items.size(), nonAssign, assigned, done, round1(remaining));
            } else {
                List<StoryObject> stories = storyDao.getStoriesBySprintId(sprint.getId());
                int nonAssign = 0, done = 0;
                double remaining = 0.0;
                for (StoryObject s : stories) {
                    if (s.getStatus() == StoryObject.STATUS_DONE) {
                        done++;
                    } else {
                        nonAssign++;
                        remaining += s.getEstimate();
                    }
                }
                return new RemainingWorkSummaryDto(sprint.getId(), sprint.getSprintId(), "story",
                        stories.size(), nonAssign, 0, done, round1(remaining));
            }
        } catch (DaoCheckException e) {
            throw new IllegalStateException("Failed to build remaining work report: " + e.getMessage(), e);
        }
    }

    @Transactional(readOnly = true)
    public ScheduleReportDto getScheduleReport(long projectId, Long sprintId) {
        SprintObject sprint = resolveSprint(projectId, sprintId);
        try {
            List<StoryObject> stories = storyDao.getStoriesBySprintId(sprint.getId());
            Map<Long, AccountObject> accountCache = new HashMap<>();
            List<ScheduleItemDto> items = new ArrayList<>();
            for (StoryObject s : stories) {
                items.add(new ScheduleItemDto(
                        s.getId(),
                        s.getStoryId(),
                        "STORY",
                        s.getName(),
                        s.getStatus() == StoryObject.STATUS_DONE ? "done" : "new",
                        "",
                        s.getEstimate(),
                        s.getStatus() == StoryObject.STATUS_DONE ? 0.0 : s.getEstimate(),
                        s.getCreateTime(),
                        s.getUpdateTime()
                ));
                for (TaskObject t : taskDao.getTasksByStoryId(s.getId())) {
                    String handlerName = "";
                    if (t.getHandlerId() > 0) {
                        AccountObject acc = accountCache.computeIfAbsent(t.getHandlerId(), accountDao::get);
                        handlerName = acc != null ? acc.getDisplayName() : ("#" + t.getHandlerId());
                    }
                    double effRemains = t.getStatus() == TaskStatus.DONE
                            ? 0.0
                            : ((t.getRemains() == 0.0 && t.getEstimate() > 0.0) ? t.getEstimate() : t.getRemains());
                    items.add(new ScheduleItemDto(
                            t.getId(),
                            t.getTaskId(),
                            "TASK",
                            t.getName(),
                            t.getStatusString(),
                            handlerName,
                            t.getEstimate(),
                            effRemains,
                            t.getCreateTime(),
                            t.getUpdateTime()
                    ));
                }
            }
            return new ScheduleReportDto(
                    sprint.getId(),
                    sprint.getSprintId(),
                    sprint.getGoal(),
                    sprint.getStartDateString(),
                    sprint.getEndDateString(),
                    items
            );
        } catch (DaoCheckException e) {
            throw new IllegalStateException("Failed to build schedule report: " + e.getMessage(), e);
        }
    }

    private SprintObject resolveSprint(long projectId, Long sprintId) {
        if (sprintId != null && sprintId > 0) {
            return sprintService.requireSprint(projectId, sprintId);
        }
        SprintObject sprint = sprintService.resolveCurrentOrLatestSprint(projectId);
        if (sprint == null) {
            throw new ResourceNotFoundException("No sprints found for project: " + projectId);
        }
        return sprint;
    }

    private double computeStoryRemainingAt(List<StoryObject> stories,
                                           Map<Long, List<HistoryObject>> historyMap,
                                           long cutoffMillis) {
        double total = 0.0;
        for (StoryObject s : stories) {
            List<HistoryObject> histories = historyMap.getOrDefault(s.getId(), List.of());
            boolean closed = false;
            boolean sawStatusHistory = false;
            double est = s.getEstimate();
            for (HistoryObject h : histories) {
                if (h.getCreateTime() > cutoffMillis) {
                    break;
                }
                if (h.getHistoryType() == HistoryType.ESTIMATION) {
                    est = parseDoubleOr(h.getNewValue(), est);
                } else if (h.getHistoryType() == HistoryType.STATUS) {
                    sawStatusHistory = true;
                    String formatted = HistoryService.formatStatusValue(h.getNewValue());
                    closed = "closed".equals(formatted) || "done".equals(formatted);
                }
            }
            if (!sawStatusHistory && s.getStatus() == StoryObject.STATUS_DONE && s.getUpdateTime() <= cutoffMillis) {
                closed = true;
            }
            if (!closed) {
                total += est;
            }
        }
        return total;
    }

    private double computeTaskRemainingAt(List<TaskObject> tasks,
                                          Map<Long, List<HistoryObject>> historyMap,
                                          long cutoffMillis) {
        double total = 0.0;
        for (TaskObject t : tasks) {
            List<HistoryObject> histories = historyMap.getOrDefault(t.getId(), List.of());
            boolean closed = false;
            boolean sawStatusHistory = false;
            boolean sawRemainsHistory = false;
            double est = t.getEstimate();
            double remains = t.getEstimate();
            for (HistoryObject h : histories) {
                if (h.getCreateTime() > cutoffMillis) {
                    break;
                }
                if (h.getHistoryType() == HistoryType.ESTIMATION) {
                    est = parseDoubleOr(h.getNewValue(), est);
                    if (!sawRemainsHistory) {
                        remains = est;
                    }
                } else if (h.getHistoryType() == HistoryType.REMAINS) {
                    sawRemainsHistory = true;
                    remains = parseDoubleOr(h.getNewValue(), remains);
                } else if (h.getHistoryType() == HistoryType.STATUS) {
                    sawStatusHistory = true;
                    String formatted = HistoryService.formatStatusValue(h.getNewValue());
                    closed = "closed".equals(formatted) || "done".equals(formatted);
                }
            }
            if (!sawStatusHistory && t.getStatus() == TaskStatus.DONE && t.getUpdateTime() <= cutoffMillis) {
                closed = true;
            }
            if (!closed) {
                total += remains;
            }
        }
        return total;
    }

    private static double parseDoubleOr(String raw, double fallback) {
        if (raw == null || raw.isBlank()) {
            return fallback;
        }
        try {
            return Double.parseDouble(raw.trim());
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }

    private static LocalDate toLocalDate(Date d) {
        if (d == null) {
            return LocalDate.now();
        }
        return d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private static double round1(double v) {
        return Math.round(v * 10.0) / 10.0;
    }
}
