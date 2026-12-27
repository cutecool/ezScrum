package com.ezscrum.report.application.usecase;

import java.util.List;

import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.story.application.service.StoryService.StoryDto;

public interface ImportStoriesCsvUseCase
        extends Usecase<ImportStoriesCsvUseCase.Input, ResultOutput<ImportStoriesCsvUseCase.ImportStoriesResponse>, UsecaseException> {

    record Input(long projectId, byte[] csvBytes, long actingAccountId)
            implements com.ezscrum.shared.application.usecase.Input {
    }

    record ImportStoriesResponse(int importedCount, List<StoryDto> stories) {
    }
}