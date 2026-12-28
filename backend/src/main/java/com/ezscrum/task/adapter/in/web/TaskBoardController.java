package com.ezscrum.task.adapter.in.web;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ezscrum.shared.adapter.in.web.response.ApiResponseRestBean;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.task.adapter.in.web.bean.TaskBoardRestBean;
import com.ezscrum.task.application.usecase.GetTaskBoardUseCase;
import com.ezscrum.task.application.usecase.GetTaskBoardUseCase.TaskBoardResponse;

import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/projects/{projectId}/taskboard")
@Tag(name = "TaskBoard", description = "Sprint TaskBoard view with stories, status-grouped tasks, and handler filter")
public class TaskBoardController {

    @Autowired private GetTaskBoardUseCase getTaskBoardUseCase;

    @GetMapping
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'taskboard')")
    public ApiResponseRestBean<TaskBoardRestBean> getTaskBoard(@PathVariable long projectId,
                                                               @RequestParam(required = false) Long sprintId,
                                                               @RequestParam(required = false) Long handlerId) throws UsecaseException {
        ResultOutput<TaskBoardResponse> output = new ResultOutput<>();
        getTaskBoardUseCase.execute(new GetTaskBoardUseCase.Input(projectId, sprintId, handlerId), output);
        return ApiResponseRestBean.ok(TaskBoardRestBean.from(output.getResult()));
    }
}