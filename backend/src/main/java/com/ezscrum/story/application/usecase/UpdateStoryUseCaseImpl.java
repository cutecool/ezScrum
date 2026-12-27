package com.ezscrum.story.application.usecase;

import org.springframework.stereotype.Service;

import com.ezscrum.story.application.service.StoryService.StoryDto;
import com.ezscrum.story.application.service.StoryService;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

@Service
public class UpdateStoryUseCaseImpl implements UpdateStoryUseCase {

    private final StoryService storyService;

    public UpdateStoryUseCaseImpl(StoryService storyService) {
        this.storyService = storyService;
    }

    @Override
    public void execute(Input input, ResultOutput<StoryDto> output) throws UsecaseException {
        output.setResult(storyService.updateStory(input.projectId(), input.storyId(), input.name(), input.status(), input.estimate(), input.importance(), input.value(), input.notes(), input.howToDemo(), input.sprintId(), input.updateSprint(), input.actingAccountId()));
    }
}