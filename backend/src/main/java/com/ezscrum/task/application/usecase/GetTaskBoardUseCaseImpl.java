package com.ezscrum.task.application.usecase;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.account.domain.model.AccountObject;
import com.ezscrum.project.application.service.ProjectService;
import com.ezscrum.project.application.service.ProjectService.ProjectMemberDto;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.domain.exception.DaoCheckException;
import com.ezscrum.sprint.application.service.SprintService;
import com.ezscrum.sprint.application.service.SprintService.SprintDto;
import com.ezscrum.story.application.service.StoryService;
import com.ezscrum.story.application.service.StoryService.StoryDto;
import com.ezscrum.task.adapter.out.persistence.TaskDao;
import com.ezscrum.task.application.service.TaskService;
import com.ezscrum.task.application.service.TaskService.TaskDto;
import com.ezscrum.task.domain.enums.TaskStatus;
import com.ezscrum.task.domain.model.TaskObject;

@Service
public class GetTaskBoardUseCaseImpl implements GetTaskBoardUseCase {

    private final SprintService sprintService;
    private final StoryService storyService;
    private final TaskService taskService;
    private final TaskDao taskDao;
    private final ProjectService projectService;

    public GetTaskBoardUseCaseImpl(SprintService sprintService,
                                   StoryService storyService,
                                   TaskService taskService,
                                   TaskDao taskDao,
                                   ProjectService projectService) {
        this.sprintService = sprintService;
        this.storyService = storyService;
        this.taskService = taskService;
        this.taskDao = taskDao;
        this.projectService = projectService;
    }

    @Override
    @Transactional(readOnly = true)
    public void execute(Input input, ResultOutput<TaskBoardResponse> output) throws UsecaseException {
        SprintDto sprint = (input.sprintId() != null && input.sprintId() > 0)
                ? sprintService.getSprint(input.projectId(), input.sprintId())
                : sprintService.getCurrentOrLatestSprint(input.projectId());

        List<StoryDto> stories = storyService.listStories(input.projectId(), sprint.id(), false);
        Map<Long, AccountObject> accountCache = new HashMap<>();
        List<StoryBoardRow> rows = new ArrayList<>();

        for (StoryDto story : stories) {
            List<TaskDto> notCheckedOut = new ArrayList<>();
            List<TaskDto> checkedOut = new ArrayList<>();
            List<TaskDto> done = new ArrayList<>();
            try {
                for (TaskObject t : taskDao.getTasksByStoryId(story.id())) {
                    TaskDto dto = taskService.toDto(t, accountCache);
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
            } catch (DaoCheckException e) {
                throw new UsecaseException("Failed to load tasks for story " + story.id(), e);
            }
            rows.add(new StoryBoardRow(story, notCheckedOut, checkedOut, done));
        }

        List<ProjectMemberDto> handlers = projectService.listWorkers(input.projectId());
        output.setResult(new TaskBoardResponse(sprint, handlers, rows));
    }

    private static boolean matchesHandler(TaskDto task, long handlerId) {
        if (task.handlerId() == handlerId) {
            return true;
        }
        return task.partners().stream().anyMatch(p -> p.accountId() == handlerId);
    }
}