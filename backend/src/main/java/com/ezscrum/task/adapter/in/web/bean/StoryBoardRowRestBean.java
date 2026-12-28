package com.ezscrum.task.adapter.in.web.bean;

import java.util.List;

import com.ezscrum.story.adapter.in.web.bean.StoryRestBean;
import com.ezscrum.task.application.usecase.GetTaskBoardUseCase.StoryBoardRow;

public record StoryBoardRowRestBean(
        StoryRestBean story,
        List<TaskRestBean> notCheckedOut,
        List<TaskRestBean> checkedOut,
        List<TaskRestBean> done
) {
    public static StoryBoardRowRestBean from(StoryBoardRow row) {
        return new StoryBoardRowRestBean(
                StoryRestBean.from(row.story()),
                row.notCheckedOut().stream().map(TaskRestBean::from).toList(),
                row.checkedOut().stream().map(TaskRestBean::from).toList(),
                row.done().stream().map(TaskRestBean::from).toList()
        );
    }
}