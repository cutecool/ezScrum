package com.ezscrum.history.application.usecase;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.account.adapter.out.persistence.AccountGateway;
import com.ezscrum.history.adapter.out.persistence.HistoryGateway;
import com.ezscrum.history.application.dto.HistoryDto;
import com.ezscrum.history.application.support.HistorySupport;
import com.ezscrum.history.domain.enums.HistoryType;
import com.ezscrum.history.domain.model.HistoryObject;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.domain.enums.IssueType;
import com.ezscrum.shared.domain.exception.GatewayCheckException;
import com.ezscrum.story.adapter.out.persistence.StoryGateway;
import com.ezscrum.story.application.support.StorySupport;
import com.ezscrum.task.adapter.out.persistence.TaskGateway;
import com.ezscrum.task.application.support.TaskSupport;

public class GetIssueHistoriesUseCaseImpl implements GetIssueHistoriesUseCase {

    private final HistoryGateway historyGateway;
    private final AccountGateway accountGateway;
    private final StoryGateway storyGateway;
    private final TaskGateway taskGateway;

    public GetIssueHistoriesUseCaseImpl(HistoryGateway historyGateway,
                                        AccountGateway accountGateway,
                                        StoryGateway storyGateway,
                                        TaskGateway taskGateway) {
        this.historyGateway = historyGateway;
        this.accountGateway = accountGateway;
        this.storyGateway = storyGateway;
        this.taskGateway = taskGateway;
    }

    @Override
    @Transactional(readOnly = true)
    public void execute(Input input, ResultOutput<List<HistoryDto>> output) throws UsecaseException {
        if (input.issueType() == IssueType.STORY) {
            StorySupport.requireStory(storyGateway, input.projectId(), input.issueId());
        } else if (input.issueType() == IssueType.TASK) {
            TaskSupport.requireTask(taskGateway, input.projectId(), input.issueId());
        }
        try {
            List<HistoryObject> raw = historyGateway.getByIssue(input.issueId(), input.issueType());
            Map<Long, String> accountNameCache = new HashMap<>();
            List<HistoryDto> dtos = raw.stream()
                    .filter(h -> h.getHistoryType() != null && h.getHistoryType() != HistoryType.UNKNOWN)
                    .map(h -> HistorySupport.toDto(accountGateway, h, accountNameCache))
                    .filter(dto -> dto.description() != null && !dto.description().isBlank())
                    .toList();
            output.setResult(dtos);
        } catch (GatewayCheckException e) {
            throw new IllegalStateException("Failed to load histories: " + e.getMessage(), e);
        }
    }
}