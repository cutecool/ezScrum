package com.ezscrum.report.application.usecase;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.account.adapter.out.persistence.AccountGateway;
import com.ezscrum.account.domain.model.AccountObject;
import com.ezscrum.report.application.dto.ScheduleItemDto;
import com.ezscrum.report.application.dto.ScheduleReportDto;
import com.ezscrum.report.application.support.ReportSupport;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.domain.exception.GatewayCheckException;
import com.ezscrum.sprint.adapter.out.persistence.SprintGateway;
import com.ezscrum.sprint.domain.model.SprintObject;
import com.ezscrum.story.adapter.out.persistence.StoryGateway;
import com.ezscrum.story.domain.model.StoryObject;
import com.ezscrum.task.adapter.out.persistence.TaskGateway;
import com.ezscrum.task.domain.enums.TaskStatus;
import com.ezscrum.task.domain.model.TaskObject;

public class GetScheduleReportUseCaseImpl implements GetScheduleReportUseCase {

    private final SprintGateway sprintGateway;
    private final StoryGateway storyGateway;
    private final TaskGateway taskGateway;
    private final AccountGateway accountGateway;

    public GetScheduleReportUseCaseImpl(SprintGateway sprintGateway, StoryGateway storyGateway,
                                        TaskGateway taskGateway, AccountGateway accountGateway) {
        this.sprintGateway = sprintGateway;
        this.storyGateway = storyGateway;
        this.taskGateway = taskGateway;
        this.accountGateway = accountGateway;
    }

    @Override
    @Transactional(readOnly = true)
    public void execute(Input input, ResultOutput<ScheduleReportDto> output) throws UsecaseException {
        SprintObject sprint = ReportSupport.resolveSprint(sprintGateway, input.projectId(), input.sprintId());
        try {
            List<StoryObject> stories = storyGateway.getStoriesBySprintId(sprint.getId());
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
                for (TaskObject t : taskGateway.getTasksByStoryId(s.getId())) {
                    String handlerName = "";
                    if (t.getHandlerId() > 0) {
                        AccountObject acc = accountCache.computeIfAbsent(t.getHandlerId(), accountGateway::get);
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
            output.setResult(new ScheduleReportDto(
                    sprint.getId(),
                    sprint.getSprintId(),
                    sprint.getGoal(),
                    sprint.getStartDateString(),
                    sprint.getEndDateString(),
                    items
            ));
        } catch (GatewayCheckException e) {
            throw new IllegalStateException("Failed to build schedule report: " + e.getMessage(), e);
        }
    }
}