package com.ezscrum.task.adapter.in.web.bean;

import java.util.List;

import com.ezscrum.project.adapter.in.web.bean.ProjectMemberRestBean;
import com.ezscrum.sprint.adapter.in.web.bean.SprintRestBean;
import com.ezscrum.task.application.usecase.GetTaskBoardUseCase.TaskBoardResponse;

public record TaskBoardRestBean(
        SprintRestBean sprint,
        List<ProjectMemberRestBean> handlers,
        List<StoryBoardRowRestBean> rows
) {
    public static TaskBoardRestBean from(TaskBoardResponse resp) {
        return new TaskBoardRestBean(
                SprintRestBean.from(resp.sprint()),
                resp.handlers().stream().map(ProjectMemberRestBean::from).toList(),
                resp.rows().stream().map(StoryBoardRowRestBean::from).toList()
        );
    }
}