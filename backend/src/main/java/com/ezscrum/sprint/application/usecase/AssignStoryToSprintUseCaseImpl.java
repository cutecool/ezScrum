package com.ezscrum.sprint.application.usecase;

import org.springframework.stereotype.Service;

import com.ezscrum.story.application.service.StoryService.StoryDto;
import com.ezscrum.sprint.application.service.SprintService;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

@Service
public class AssignStoryToSprintUseCaseImpl implements AssignStoryToSprintUseCase {

    private final SprintService sprintService;

    public AssignStoryToSprintUseCaseImpl(SprintService sprintService) {
        this.sprintService = sprintService;
    }

    @Override
    public void execute(Input input, ResultOutput<StoryDto> output) throws UsecaseException {
        output.setResult(sprintService.assignStory(input.projectId(), input.sprintId(), input.storyId(), input.actingAccountId()));
    }
}