package com.ezscrum.sprint.application.usecase;

import org.springframework.stereotype.Service;

import com.ezscrum.story.application.service.StoryService.StoryDto;
import com.ezscrum.sprint.application.service.SprintService;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

@Service
public class DropStoryFromSprintUseCaseImpl implements DropStoryFromSprintUseCase {

    private final SprintService sprintService;

    public DropStoryFromSprintUseCaseImpl(SprintService sprintService) {
        this.sprintService = sprintService;
    }

    @Override
    public void execute(Input input, ResultOutput<StoryDto> output) throws UsecaseException {
        output.setResult(sprintService.dropStory(input.projectId(), input.sprintId(), input.storyId(), input.actingAccountId()));
    }
}