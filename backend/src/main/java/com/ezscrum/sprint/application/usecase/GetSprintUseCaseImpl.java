package com.ezscrum.sprint.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.release.adapter.out.persistence.ReleaseGateway;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.sprint.adapter.out.persistence.SprintGateway;
import com.ezscrum.sprint.application.dto.SprintDto;
import com.ezscrum.sprint.application.support.SprintSupport;
import com.ezscrum.sprint.domain.model.SprintObject;
import com.ezscrum.story.adapter.out.persistence.StoryGateway;
import com.ezscrum.task.adapter.out.persistence.TaskGateway;

public class GetSprintUseCaseImpl implements GetSprintUseCase {

    private final SprintGateway sprintGateway;
    private final ReleaseGateway releaseGateway;
    private final StoryGateway storyGateway;
    private final TaskGateway taskGateway;

    public GetSprintUseCaseImpl(SprintGateway sprintGateway, ReleaseGateway releaseGateway, StoryGateway storyGateway, TaskGateway taskGateway) {
        this.sprintGateway = sprintGateway;
        this.releaseGateway = releaseGateway;
        this.storyGateway = storyGateway;
        this.taskGateway = taskGateway;
    }

    @Override
    @Transactional(readOnly = true)
    public void execute(Input input, ResultOutput<SprintDto> output) throws UsecaseException {
        SprintObject sprint = SprintSupport.requireSprint(sprintGateway, input.projectId(), input.sprintId());
        output.setResult(SprintSupport.toDetailedDto(input.projectId(), sprint, releaseGateway, storyGateway, taskGateway));
    }
}