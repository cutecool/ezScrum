package com.ezscrum.history.application.usecase;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.account.adapter.out.persistence.AccountDao;
import com.ezscrum.history.adapter.out.persistence.HistoryDao;
import com.ezscrum.history.application.dto.HistoryDto;
import com.ezscrum.history.application.support.HistorySupport;
import com.ezscrum.history.domain.enums.HistoryType;
import com.ezscrum.history.domain.model.HistoryObject;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.domain.enums.IssueType;
import com.ezscrum.shared.domain.exception.DaoCheckException;
import com.ezscrum.story.adapter.out.persistence.StoryDao;
import com.ezscrum.story.application.support.StorySupport;
import com.ezscrum.task.adapter.out.persistence.TaskDao;
import com.ezscrum.task.application.support.TaskSupport;

public class GetIssueHistoriesUseCaseImpl implements GetIssueHistoriesUseCase {

    private final HistoryDao historyDao;
    private final AccountDao accountDao;
    private final StoryDao storyDao;
    private final TaskDao taskDao;

    public GetIssueHistoriesUseCaseImpl(HistoryDao historyDao,
                                        AccountDao accountDao,
                                        StoryDao storyDao,
                                        TaskDao taskDao) {
        this.historyDao = historyDao;
        this.accountDao = accountDao;
        this.storyDao = storyDao;
        this.taskDao = taskDao;
    }

    @Override
    @Transactional(readOnly = true)
    public void execute(Input input, ResultOutput<List<HistoryDto>> output) throws UsecaseException {
        if (input.issueType() == IssueType.STORY) {
            StorySupport.requireStory(storyDao, input.projectId(), input.issueId());
        } else if (input.issueType() == IssueType.TASK) {
            TaskSupport.requireTask(taskDao, input.projectId(), input.issueId());
        }
        try {
            List<HistoryObject> raw = historyDao.getByIssue(input.issueId(), input.issueType());
            Map<Long, String> accountNameCache = new HashMap<>();
            List<HistoryDto> dtos = raw.stream()
                    .filter(h -> h.getHistoryType() != null && h.getHistoryType() != HistoryType.UNKNOWN)
                    .map(h -> HistorySupport.toDto(accountDao, h, accountNameCache))
                    .filter(dto -> dto.description() != null && !dto.description().isBlank())
                    .toList();
            output.setResult(dtos);
        } catch (DaoCheckException e) {
            throw new IllegalStateException("Failed to load histories: " + e.getMessage(), e);
        }
    }
}