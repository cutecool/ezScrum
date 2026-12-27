package com.ezscrum.story.application.usecase;

import com.ezscrum.story.application.service.StoryService.StoryDto;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface UpdateStoryUseCase extends Usecase<UpdateStoryUseCase.Input, ResultOutput<StoryDto>, UsecaseException> {
    record Input(long projectId, long storyId, String name, Integer status, Integer estimate, Integer importance, Integer value, String notes, String howToDemo, Long sprintId, boolean updateSprint, long actingAccountId) implements com.ezscrum.shared.application.usecase.Input {}
}