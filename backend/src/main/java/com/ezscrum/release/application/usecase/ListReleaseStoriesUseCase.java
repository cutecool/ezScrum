package com.ezscrum.release.application.usecase;

import java.util.List;
import com.ezscrum.story.application.service.StoryService.StoryDto;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface ListReleaseStoriesUseCase extends Usecase<ListReleaseStoriesUseCase.Input, ResultOutput<List<StoryDto>>, UsecaseException> {
    record Input(long projectId, long releaseId) implements com.ezscrum.shared.application.usecase.Input {}
}