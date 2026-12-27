package com.ezscrum.story.application.usecase;

import com.ezscrum.story.application.service.StoryService.StoryDto;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface RemoveStoryTagUseCase extends Usecase<RemoveStoryTagUseCase.Input, ResultOutput<StoryDto>, UsecaseException> {
    record Input(long projectId, long storyId, long tagId) implements com.ezscrum.shared.application.usecase.Input {}
}