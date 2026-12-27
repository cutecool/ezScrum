package com.ezscrum.story.application.usecase;

import org.springframework.stereotype.Service;

import com.ezscrum.story.application.service.StoryService.StoryDto;
import com.ezscrum.story.application.service.StoryService;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

@Service
public class GetStoryUseCaseImpl implements GetStoryUseCase {

    private final StoryService storyService;

    public GetStoryUseCaseImpl(StoryService storyService) {
        this.storyService = storyService;
    }

    @Override
    public void execute(Input input, ResultOutput<StoryDto> output) throws UsecaseException {
        output.setResult(storyService.getStory(input.projectId(), input.storyId()));
    }
}