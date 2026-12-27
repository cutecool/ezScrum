package com.ezscrum.story.application.usecase;

import org.springframework.stereotype.Service;

import java.util.List;
import com.ezscrum.story.application.service.StoryService.StoryDto;
import com.ezscrum.story.application.service.StoryService;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

@Service
public class CreateStoryUseCaseImpl implements CreateStoryUseCase {

    private final StoryService storyService;

    public CreateStoryUseCaseImpl(StoryService storyService) {
        this.storyService = storyService;
    }

    @Override
    public void execute(Input input, ResultOutput<StoryDto> output) throws UsecaseException {
        output.setResult(storyService.createStory(input.projectId(), input.name(), input.estimate(), input.importance(), input.value(), input.notes(), input.howToDemo(), input.sprintId(), input.tagIds(), input.actingAccountId()));
    }
}