package com.ezscrum.sprint.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.sprint.adapter.out.persistence.SprintGateway;
import com.ezscrum.sprint.application.support.SprintSupport;
import com.ezscrum.story.application.dto.StoryDto;
import com.ezscrum.story.application.usecase.UpdateStoryUseCase;

public class AssignStoryToSprintUseCaseImpl implements AssignStoryToSprintUseCase {

    private final SprintGateway sprintGateway;
    private final UpdateStoryUseCase updateStoryUseCase;

    public AssignStoryToSprintUseCaseImpl(SprintGateway sprintGateway, UpdateStoryUseCase updateStoryUseCase) {
        this.sprintGateway = sprintGateway;
        this.updateStoryUseCase = updateStoryUseCase;
    }

    @Override
    @Transactional
    public void execute(Input input, ResultOutput<StoryDto> output) throws UsecaseException {
        SprintSupport.requireSprint(sprintGateway, input.projectId(), input.sprintId());
        updateStoryUseCase.execute(new UpdateStoryUseCase.Input(
                input.projectId(), input.storyId(), null, null, null, null, null,
                null, null, input.sprintId(), true, input.actingAccountId()), output);
    }
}