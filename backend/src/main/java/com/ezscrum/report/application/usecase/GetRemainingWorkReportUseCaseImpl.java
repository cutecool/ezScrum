package com.ezscrum.report.application.usecase;

import java.util.List;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.report.application.dto.RemainingWorkSummaryDto;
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
import com.ezscrum.unplanned.adapter.out.persistence.UnplannedGateway;
import com.ezscrum.unplanned.domain.enums.UnplannedStatus;
import com.ezscrum.unplanned.domain.model.UnplannedObject;

public class GetRemainingWorkReportUseCaseImpl implements GetRemainingWorkReportUseCase {

    private final SprintGateway sprintGateway;
    private final StoryGateway storyGateway;
    private final TaskGateway taskGateway;
    private final UnplannedGateway unplannedGateway;

    public GetRemainingWorkReportUseCaseImpl(SprintGateway sprintGateway, StoryGateway storyGateway,
                                             TaskGateway taskGateway, UnplannedGateway unplannedGateway) {
        this.sprintGateway = sprintGateway;
        this.storyGateway = storyGateway;
        this.taskGateway = taskGateway;
        this.unplannedGateway = unplannedGateway;
    }

    @Override
    @Transactional(readOnly = true)
    public void execute(Input input, ResultOutput<RemainingWorkSummaryDto> output) throws UsecaseException {
        SprintObject sprint = ReportSupport.resolveSprint(sprintGateway, input.projectId(), input.sprintId());
        String cat = input.category() != null ? input.category().trim().toLowerCase() : "story";
        try {
            if ("task".equals(cat)) {
                List<StoryObject> stories = storyGateway.getStoriesBySprintId(sprint.getId());
                int total = 0, nonAssign = 0, assigned = 0, done = 0;
                double remaining = 0.0;
                for (StoryObject s : stories) {
                    for (TaskObject t : taskGateway.getTasksByStoryId(s.getId())) {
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
                output.setResult(new RemainingWorkSummaryDto(sprint.getId(), sprint.getSprintId(), "task",
                        total, nonAssign, assigned, done, ReportSupport.round1(remaining)));
            } else if ("unplanned".equals(cat)) {
                List<UnplannedObject> items = unplannedGateway.getUnplannedBySprintId(sprint.getId());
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
                output.setResult(new RemainingWorkSummaryDto(sprint.getId(), sprint.getSprintId(), "unplanned",
                        items.size(), nonAssign, assigned, done, ReportSupport.round1(remaining)));
            } else {
                List<StoryObject> stories = storyGateway.getStoriesBySprintId(sprint.getId());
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
                output.setResult(new RemainingWorkSummaryDto(sprint.getId(), sprint.getSprintId(), "story",
                        stories.size(), nonAssign, 0, done, ReportSupport.round1(remaining)));
            }
        } catch (GatewayCheckException e) {
            throw new IllegalStateException("Failed to build remaining work report: " + e.getMessage(), e);
        }
    }
}