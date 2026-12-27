package com.ezscrum.story.application.usecase;

import java.util.List;
import com.ezscrum.story.application.service.StoryService.StoryDto;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface ListStoriesUseCase extends Usecase<ListStoriesUseCase.Input, ResultOutput<List<StoryDto>>, UsecaseException> {
    record Input(long projectId, Long sprintId, Boolean unassignedOnly) implements com.ezscrum.shared.application.usecase.Input {}
}