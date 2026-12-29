package com.ezscrum.sprint.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ezscrum.project.adapter.out.persistence.ProjectGateway;
import com.ezscrum.release.adapter.out.persistence.ReleaseGateway;
import com.ezscrum.sprint.adapter.out.persistence.SprintGateway;
import com.ezscrum.sprint.application.usecase.AssignStoryToSprintUseCase;
import com.ezscrum.sprint.application.usecase.AssignStoryToSprintUseCaseImpl;
import com.ezscrum.sprint.application.usecase.CreateSprintUseCase;
import com.ezscrum.sprint.application.usecase.CreateSprintUseCaseImpl;
import com.ezscrum.sprint.application.usecase.DeleteSprintUseCase;
import com.ezscrum.sprint.application.usecase.DeleteSprintUseCaseImpl;
import com.ezscrum.sprint.application.usecase.DropStoryFromSprintUseCase;
import com.ezscrum.sprint.application.usecase.DropStoryFromSprintUseCaseImpl;
import com.ezscrum.sprint.application.usecase.GetCurrentSprintUseCase;
import com.ezscrum.sprint.application.usecase.GetCurrentSprintUseCaseImpl;
import com.ezscrum.sprint.application.usecase.GetSprintUseCase;
import com.ezscrum.sprint.application.usecase.GetSprintUseCaseImpl;
import com.ezscrum.sprint.application.usecase.ListSprintsUseCase;
import com.ezscrum.sprint.application.usecase.ListSprintsUseCaseImpl;
import com.ezscrum.sprint.application.usecase.MoveSprintUseCase;
import com.ezscrum.sprint.application.usecase.MoveSprintUseCaseImpl;
import com.ezscrum.sprint.application.usecase.UpdateSprintUseCase;
import com.ezscrum.sprint.application.usecase.UpdateSprintUseCaseImpl;
import com.ezscrum.story.adapter.out.persistence.StoryGateway;
import com.ezscrum.story.application.usecase.UpdateStoryUseCase;
import com.ezscrum.task.adapter.out.persistence.TaskGateway;

@Configuration(proxyBeanMethods = false)
public class SprintUseCaseConfig {

    @Bean
    public AssignStoryToSprintUseCase assignStoryToSprintUseCase(SprintGateway sprintGateway,
                                                                 UpdateStoryUseCase updateStoryUseCase) {
        return new AssignStoryToSprintUseCaseImpl(sprintGateway, updateStoryUseCase);
    }

    @Bean
    public CreateSprintUseCase createSprintUseCase(SprintGateway sprintGateway, ReleaseGateway releaseGateway,
                                                   StoryGateway storyGateway, TaskGateway taskGateway, ProjectGateway projectGateway) {
        return new CreateSprintUseCaseImpl(sprintGateway, releaseGateway, storyGateway, taskGateway, projectGateway);
    }

    @Bean
    public DeleteSprintUseCase deleteSprintUseCase(SprintGateway sprintGateway) {
        return new DeleteSprintUseCaseImpl(sprintGateway);
    }

    @Bean
    public DropStoryFromSprintUseCase dropStoryFromSprintUseCase(SprintGateway sprintGateway,
                                                                 UpdateStoryUseCase updateStoryUseCase) {
        return new DropStoryFromSprintUseCaseImpl(sprintGateway, updateStoryUseCase);
    }

    @Bean
    public GetCurrentSprintUseCase getCurrentSprintUseCase(SprintGateway sprintGateway, ReleaseGateway releaseGateway,
                                                           StoryGateway storyGateway, TaskGateway taskGateway, ProjectGateway projectGateway) {
        return new GetCurrentSprintUseCaseImpl(sprintGateway, releaseGateway, storyGateway, taskGateway, projectGateway);
    }

    @Bean
    public GetSprintUseCase getSprintUseCase(SprintGateway sprintGateway, ReleaseGateway releaseGateway,
                                             StoryGateway storyGateway, TaskGateway taskGateway) {
        return new GetSprintUseCaseImpl(sprintGateway, releaseGateway, storyGateway, taskGateway);
    }

    @Bean
    public ListSprintsUseCase listSprintsUseCase(SprintGateway sprintGateway, ReleaseGateway releaseGateway, ProjectGateway projectGateway) {
        return new ListSprintsUseCaseImpl(sprintGateway, releaseGateway, projectGateway);
    }

    @Bean
    public MoveSprintUseCase moveSprintUseCase(SprintGateway sprintGateway, ReleaseGateway releaseGateway, ProjectGateway projectGateway) {
        return new MoveSprintUseCaseImpl(sprintGateway, releaseGateway, projectGateway);
    }

    @Bean
    public UpdateSprintUseCase updateSprintUseCase(SprintGateway sprintGateway, ReleaseGateway releaseGateway,
                                                   StoryGateway storyGateway, TaskGateway taskGateway) {
        return new UpdateSprintUseCaseImpl(sprintGateway, releaseGateway, storyGateway, taskGateway);
    }
}