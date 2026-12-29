package com.ezscrum.task.application.usecase;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.account.adapter.out.persistence.AccountGateway;
import com.ezscrum.account.domain.model.AccountObject;
import com.ezscrum.history.adapter.out.persistence.HistoryGateway;
import com.ezscrum.project.application.dto.ProjectMemberDto;
import com.ezscrum.project.application.usecase.ListProjectWorkersUseCase;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.domain.exception.GatewayCheckException;
import com.ezscrum.sprint.application.dto.SprintDto;
import com.ezscrum.sprint.application.usecase.GetCurrentSprintUseCase;
import com.ezscrum.sprint.application.usecase.GetSprintUseCase;
import com.ezscrum.story.application.dto.StoryDto;
import com.ezscrum.story.application.usecase.ListStoriesUseCase;
import com.ezscrum.task.adapter.out.persistence.TaskGateway;
import com.ezscrum.task.application.dto.TaskDto;
import com.ezscrum.task.application.support.TaskSupport;
import com.ezscrum.task.domain.enums.TaskStatus;
import com.ezscrum.task.domain.model.TaskObject;

public class GetTaskBoardUseCaseImpl implements GetTaskBoardUseCase {

    private final GetSprintUseCase getSprintUseCase;
    private final GetCurrentSprintUseCase getCurrentSprintUseCase;
    private final ListStoriesUseCase listStoriesUseCase;
    private final ListProjectWorkersUseCase listProjectWorkersUseCase;
    private final TaskGateway taskGateway;
    private final AccountGateway accountGateway;
    private final HistoryGateway historyGateway;

    public GetTaskBoardUseCaseImpl(GetSprintUseCase getSprintUseCase,
                                   GetCurrentSprintUseCase getCurrentSprintUseCase,
                                   ListStoriesUseCase listStoriesUseCase,
                                   ListProjectWorkersUseCase listProjectWorkersUseCase,
                                   TaskGateway taskGateway,
                                   AccountGateway accountGateway,
                                   HistoryGateway historyGateway) {
        this.getSprintUseCase = getSprintUseCase;
        this.getCurrentSprintUseCase = getCurrentSprintUseCase;
        this.listStoriesUseCase = listStoriesUseCase;
        this.listProjectWorkersUseCase = listProjectWorkersUseCase;
        this.taskGateway = taskGateway;
        this.accountGateway = accountGateway;
        this.historyGateway = historyGateway;
    }

    @Override
    @Transactional(readOnly = true)
    public void execute(Input input, ResultOutput<TaskBoardResponse> output) throws UsecaseException {
        ResultOutput<SprintDto> sprintOut = new ResultOutput<>();
        if (input.sprintId() != null && input.sprintId() > 0) {
            getSprintUseCase.execute(new GetSprintUseCase.Input(input.projectId(), input.sprintId()), sprintOut);
        } else {
            getCurrentSprintUseCase.execute(new GetCurrentSprintUseCase.Input(input.projectId()), sprintOut);
        }
        SprintDto sprint = sprintOut.getResult();

        ResultOutput<List<StoryDto>> storiesOut = new ResultOutput<>();
        listStoriesUseCase.execute(new ListStoriesUseCase.Input(input.projectId(), sprint.id(), false), storiesOut);
        List<StoryDto> stories = storiesOut.getResult();

        Map<Long, AccountObject> accountCache = new HashMap<>();
        List<StoryBoardRow> rows = new ArrayList<>();

        for (StoryDto story : stories) {
            List<TaskDto> notCheckedOut = new ArrayList<>();
            List<TaskDto> checkedOut = new ArrayList<>();
            List<TaskDto> done = new ArrayList<>();
            try {
                for (TaskObject t : taskGateway.getTasksByStoryId(story.id())) {
                    TaskDto dto = TaskSupport.toDto(taskGateway, accountGateway, historyGateway, t, accountCache);
                    if (input.handlerId() != null && input.handlerId() > 0 && !matchesHandler(dto, input.handlerId())) {
                        continue;
                    }
                    if (dto.status() == TaskStatus.DONE) {
                        done.add(dto);
                    } else if (dto.status() == TaskStatus.CHECKOUT) {
                        checkedOut.add(dto);
                    } else {
                        notCheckedOut.add(dto);
                    }
                }
            } catch (GatewayCheckException e) {
                throw new UsecaseException("Failed to load tasks for story " + story.id(), e);
            }
            rows.add(new StoryBoardRow(story, notCheckedOut, checkedOut, done));
        }

        ResultOutput<List<ProjectMemberDto>> handlersOut = new ResultOutput<>();
        listProjectWorkersUseCase.execute(new ListProjectWorkersUseCase.Input(input.projectId()), handlersOut);
        output.setResult(new TaskBoardResponse(sprint, handlersOut.getResult(), rows));
    }

    private static boolean matchesHandler(TaskDto task, long handlerId) {
        if (task.handlerId() == handlerId) {
            return true;
        }
        return task.partners().stream().anyMatch(p -> p.accountId() == handlerId);
    }
}