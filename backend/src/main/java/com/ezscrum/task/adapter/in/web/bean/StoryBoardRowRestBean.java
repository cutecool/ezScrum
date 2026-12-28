package com.ezscrum.task.adapter.in.web.bean;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

import com.ezscrum.story.adapter.in.web.bean.StoryRestBean;
import com.ezscrum.task.application.usecase.GetTaskBoardUseCase.StoryBoardRow;

public record StoryBoardRowRestBean(
        @JsonProperty("Story") StoryRestBean story,
        @JsonProperty("NotCheckedOut") List<TaskRestBean> notCheckedOut,
        @JsonProperty("CheckedOut") List<TaskRestBean> checkedOut,
        @JsonProperty("Done") List<TaskRestBean> done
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