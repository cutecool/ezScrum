package com.ezscrum.adapter.in.web;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ezscrum.adapter.out.persistence.TaskDao;
import com.ezscrum.domain.enums.TaskStatus;
import com.ezscrum.domain.exception.DaoCheckException;
import com.ezscrum.domain.model.AccountObject;
import com.ezscrum.domain.model.TaskObject;
import com.ezscrum.application.service.ProjectService;
import com.ezscrum.application.service.ProjectService.ProjectMemberDto;
import com.ezscrum.application.service.SprintService;
import com.ezscrum.application.service.SprintService.SprintDto;
import com.ezscrum.application.service.StoryService;
import com.ezscrum.application.service.StoryService.StoryDto;
import com.ezscrum.application.service.TaskService;
import com.ezscrum.application.service.TaskService.TaskDto;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/projects/{projectId}/taskboard")
@Tag(name = "TaskBoard", description = "Sprint TaskBoard view with stories, status-grouped tasks, and handler filter")
public class TaskBoardController {

    private final SprintService sprintService;
    private final StoryService storyService;
    private final TaskService taskService;
    private final TaskDao taskDao;
    private final ProjectService projectService;

    public TaskBoardController(SprintService sprintService,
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

    public record StoryBoardRow(
            StoryDto story,
            List<TaskDto> notCheckedOut,
            List<TaskDto> checkedOut,
            List<TaskDto> done
    ) {
    }

    public record TaskBoardResponse(
            SprintDto sprint,
            List<ProjectMemberDto> handlers,
            List<StoryBoardRow> rows
    ) {
    }

    @GetMapping
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'taskboard')")
    @Operation(summary = "Get TaskBoard for a sprint (defaults to current/latest sprint, optional handlerId filter)")
    public TaskBoardResponse getTaskBoard(@PathVariable long projectId,
                                          @RequestParam(required = false) Long sprintId,
                                          @RequestParam(required = false) Long handlerId) {
        SprintDto sprint = (sprintId != null && sprintId > 0)
                ? sprintService.getSprint(projectId, sprintId)
                : sprintService.getCurrentOrLatestSprint(projectId);

        List<StoryDto> stories = storyService.listStories(projectId, sprint.id(), false);
        Map<Long, AccountObject> accountCache = new HashMap<>();
        List<StoryBoardRow> rows = new ArrayList<>();

        for (StoryDto story : stories) {
            List<TaskDto> notCheckedOut = new ArrayList<>();
            List<TaskDto> checkedOut = new ArrayList<>();
            List<TaskDto> done = new ArrayList<>();
            try {
                for (TaskObject t : taskDao.getTasksByStoryId(story.id())) {
                    TaskDto dto = taskService.toDto(t, accountCache);
                    if (handlerId != null && handlerId > 0 && !matchesHandler(dto, handlerId)) {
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
                throw new IllegalStateException("Failed to load tasks for story " + story.id(), e);
            }
            rows.add(new StoryBoardRow(story, notCheckedOut, checkedOut, done));
        }

        List<ProjectMemberDto> handlers = projectService.listWorkers(projectId);
        return new TaskBoardResponse(sprint, handlers, rows);
    }

    private static boolean matchesHandler(TaskDto task, long handlerId) {
        if (task.handlerId() == handlerId) {
            return true;
        }
        return task.partners().stream().anyMatch(p -> p.accountId() == handlerId);
    }
}
