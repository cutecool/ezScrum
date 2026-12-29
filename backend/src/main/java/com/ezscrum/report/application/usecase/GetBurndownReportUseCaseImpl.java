package com.ezscrum.report.application.usecase;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.history.adapter.out.persistence.HistoryGateway;
import com.ezscrum.history.domain.model.HistoryObject;
import com.ezscrum.report.application.dto.BurndownPoint;
import com.ezscrum.report.application.dto.BurndownReportDto;
import com.ezscrum.report.application.support.ReportSupport;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.domain.enums.IssueType;
import com.ezscrum.shared.domain.exception.GatewayCheckException;
import com.ezscrum.sprint.adapter.out.persistence.SprintGateway;
import com.ezscrum.sprint.domain.model.SprintObject;
import com.ezscrum.story.adapter.out.persistence.StoryGateway;
import com.ezscrum.story.domain.model.StoryObject;
import com.ezscrum.task.adapter.out.persistence.TaskGateway;
import com.ezscrum.task.domain.model.TaskObject;

public class GetBurndownReportUseCaseImpl implements GetBurndownReportUseCase {

    private final SprintGateway sprintGateway;
    private final StoryGateway storyGateway;
    private final TaskGateway taskGateway;
    private final HistoryGateway historyGateway;

    public GetBurndownReportUseCaseImpl(SprintGateway sprintGateway, StoryGateway storyGateway,
                                        TaskGateway taskGateway, HistoryGateway historyGateway) {
        this.sprintGateway = sprintGateway;
        this.storyGateway = storyGateway;
        this.taskGateway = taskGateway;
        this.historyGateway = historyGateway;
    }

    @Override
    @Transactional(readOnly = true)
    public void execute(Input input, ResultOutput<BurndownReportDto> output) throws UsecaseException {
        SprintObject sprint = ReportSupport.resolveSprint(sprintGateway, input.projectId(), input.sprintId());
        String normalizedType = "task".equalsIgnoreCase(input.type()) ? "task" : "story";

        LocalDate start = ReportSupport.toLocalDate(sprint.getStartDate());
        LocalDate end = ReportSupport.toLocalDate(sprint.getEndDate());
        if (end.isBefore(start)) {
            end = start;
        }
        LocalDate today = LocalDate.now();

        List<LocalDate> days = new ArrayList<>();
        for (LocalDate d = start; !d.isAfter(end); d = d.plusDays(1)) {
            days.add(d);
        }

        try {
            List<StoryObject> stories = storyGateway.getStoriesBySprintId(sprint.getId());
            List<TaskObject> tasks = new ArrayList<>();
            if ("task".equals(normalizedType)) {
                for (StoryObject s : stories) {
                    tasks.addAll(taskGateway.getTasksByStoryId(s.getId()));
                }
            }

            Map<Long, List<HistoryObject>> historyMap = new HashMap<>();
            if ("story".equals(normalizedType)) {
                for (StoryObject s : stories) {
                    historyMap.put(s.getId(), historyGateway.getByIssue(s.getId(), IssueType.STORY));
                }
            } else {
                for (TaskObject t : tasks) {
                    historyMap.put(t.getId(), historyGateway.getByIssue(t.getId(), IssueType.TASK));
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
                        : ReportSupport.round1(totalInitial * (1.0 - (double) i / intervals));
                Double real = null;
                if (!day.isAfter(today)) {
                    long endOfDayMillis = day.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli() - 1;
                    double remaining = "story".equals(normalizedType)
                            ? ReportSupport.computeStoryRemainingAt(stories, historyMap, endOfDayMillis)
                            : ReportSupport.computeTaskRemainingAt(tasks, historyMap, endOfDayMillis);
                    real = ReportSupport.round1(remaining);
                }
                points.add(new BurndownPoint(day.format(ReportSupport.DATE_FMT), ideal, real));
            }

            output.setResult(new BurndownReportDto(
                    sprint.getId(),
                    sprint.getSprintId(),
                    normalizedType,
                    start.format(ReportSupport.DATE_FMT),
                    end.format(ReportSupport.DATE_FMT),
                    ReportSupport.round1(totalInitial),
                    points
            ));
        } catch (GatewayCheckException e) {
            throw new IllegalStateException("Failed to build burndown report: " + e.getMessage(), e);
        }
    }
}