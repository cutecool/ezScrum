package com.ezscrum.sprint.application.usecase;

import com.ezscrum.story.application.service.StoryService.StoryDto;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface DropStoryFromSprintUseCase extends Usecase<DropStoryFromSprintUseCase.Input, ResultOutput<StoryDto>, UsecaseException> {
    record Input(long projectId, long sprintId, long storyId, long actingAccountId) implements com.ezscrum.shared.application.usecase.Input {}
}