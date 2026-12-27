package com.ezscrum.story.application.usecase;

import org.springframework.stereotype.Service;

import com.ezscrum.story.application.service.StoryService;
import com.ezscrum.shared.application.usecase.VoidOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

@Service
public class DeleteStoryUseCaseImpl implements DeleteStoryUseCase {

    private final StoryService storyService;

    public DeleteStoryUseCaseImpl(StoryService storyService) {
        this.storyService = storyService;
    }

    @Override
    public void execute(Input input, VoidOutput output) throws UsecaseException {
        storyService.deleteStory(input.projectId(), input.storyId());
    }
}