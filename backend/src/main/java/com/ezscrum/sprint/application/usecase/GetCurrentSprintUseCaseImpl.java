package com.ezscrum.sprint.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.project.adapter.out.persistence.ProjectGateway;
import com.ezscrum.project.application.support.ProjectSupport;
import com.ezscrum.release.adapter.out.persistence.ReleaseGateway;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.domain.exception.ResourceNotFoundException;
import com.ezscrum.sprint.adapter.out.persistence.SprintGateway;
import com.ezscrum.sprint.application.dto.SprintDto;
import com.ezscrum.sprint.application.support.SprintSupport;
import com.ezscrum.sprint.domain.model.SprintObject;
import com.ezscrum.story.adapter.out.persistence.StoryGateway;
import com.ezscrum.task.adapter.out.persistence.TaskGateway;

public class GetCurrentSprintUseCaseImpl implements GetCurrentSprintUseCase {

    private final SprintGateway sprintGateway;
    private final ReleaseGateway releaseGateway;
    private final StoryGateway storyGateway;
    private final TaskGateway taskGateway;
    private final ProjectGateway projectGateway;

    public GetCurrentSprintUseCaseImpl(SprintGateway sprintGateway, ReleaseGateway releaseGateway,
                                       StoryGateway storyGateway, TaskGateway taskGateway, ProjectGateway projectGateway) {
        this.sprintGateway = sprintGateway;
        this.releaseGateway = releaseGateway;
        this.storyGateway = storyGateway;
        this.taskGateway = taskGateway;
        this.projectGateway = projectGateway;
    }

    @Override
    @Transactional(readOnly = true)
    public void execute(Input input, ResultOutput<SprintDto> output) throws UsecaseException {
        ProjectSupport.requireProject(projectGateway, input.projectId());
        SprintObject sprint = SprintSupport.resolveCurrentOrLatestSprint(sprintGateway, input.projectId());
        if (sprint == null) {
            throw new ResourceNotFoundException("No sprints found for project: " + input.projectId());
        }
        output.setResult(SprintSupport.toDetailedDto(input.projectId(), sprint, releaseGateway, storyGateway, taskGateway));
    }
}