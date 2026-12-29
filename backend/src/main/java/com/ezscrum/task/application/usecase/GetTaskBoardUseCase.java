package com.ezscrum.task.application.usecase;

import java.util.List;

import com.ezscrum.project.application.dto.ProjectMemberDto;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.sprint.application.dto.SprintDto;
import com.ezscrum.story.application.dto.StoryDto;
import com.ezscrum.task.application.dto.TaskDto;

public interface GetTaskBoardUseCase
        extends Usecase<GetTaskBoardUseCase.Input, ResultOutput<GetTaskBoardUseCase.TaskBoardResponse>, UsecaseException> {

    record Input(long projectId, Long sprintId, Long handlerId)
            implements com.ezscrum.shared.application.usecase.Input {
    }

    record StoryBoardRow(
            StoryDto story,
            List<TaskDto> notCheckedOut,
            List<TaskDto> checkedOut,
            List<TaskDto> done
    ) {
    }

    record TaskBoardResponse(
            SprintDto sprint,
            List<ProjectMemberDto> handlers,
            List<StoryBoardRow> rows
    ) {
    }
}