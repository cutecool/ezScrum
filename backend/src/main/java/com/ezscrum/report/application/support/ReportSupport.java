package com.ezscrum.report.application.support;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.Map;

import com.ezscrum.history.application.support.HistorySupport;
import com.ezscrum.history.domain.enums.HistoryType;
import com.ezscrum.history.domain.model.HistoryObject;
import com.ezscrum.shared.domain.exception.ResourceNotFoundException;
import com.ezscrum.sprint.adapter.out.persistence.SprintGateway;
import com.ezscrum.sprint.application.support.SprintSupport;
import com.ezscrum.sprint.domain.model.SprintObject;
import com.ezscrum.story.domain.model.StoryObject;
import com.ezscrum.task.domain.enums.TaskStatus;
import com.ezscrum.task.domain.model.TaskObject;

public final class ReportSupport {

    public static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy/MM/dd");

    private ReportSupport() {
    }

    public static SprintObject resolveSprint(SprintGateway sprintGateway, long projectId, Long sprintId) {
        if (sprintId != null && sprintId > 0) {
            return SprintSupport.requireSprint(sprintGateway, projectId, sprintId);
        }
        SprintObject sprint = SprintSupport.resolveCurrentOrLatestSprint(sprintGateway, projectId);
        if (sprint == null) {
            throw new ResourceNotFoundException("No sprints found for project: " + projectId);
        }
        return sprint;
    }

    public static double computeStoryRemainingAt(List<StoryObject> stories,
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
                    String formatted = HistorySupport.formatStatusValue(h.getNewValue());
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

    public static double computeTaskRemainingAt(List<TaskObject> tasks,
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
                    String formatted = HistorySupport.formatStatusValue(h.getNewValue());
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

    public static double parseDoubleOr(String raw, double fallback) {
        if (raw == null || raw.isBlank()) {
            return fallback;
        }
        try {
            return Double.parseDouble(raw.trim());
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }

    public static LocalDate toLocalDate(Date d) {
        if (d == null) {
            return LocalDate.now();
        }
        return d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    public static double round1(double v) {
        return Math.round(v * 10.0) / 10.0;
    }
}