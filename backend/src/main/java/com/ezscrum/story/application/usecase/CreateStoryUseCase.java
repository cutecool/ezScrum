package com.ezscrum.story.application.usecase;

import java.util.List;
import com.ezscrum.story.application.service.StoryService.StoryDto;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface CreateStoryUseCase extends Usecase<CreateStoryUseCase.Input, ResultOutput<StoryDto>, UsecaseException> {
    record Input(long projectId, String name, Integer estimate, Integer importance, Integer value, String notes, String howToDemo, Long sprintId, List<Long> tagIds, long actingAccountId) implements com.ezscrum.shared.application.usecase.Input {}
}