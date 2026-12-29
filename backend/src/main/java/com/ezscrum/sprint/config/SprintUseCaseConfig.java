package com.ezscrum.sprint.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ezscrum.project.adapter.out.persistence.ProjectDao;
import com.ezscrum.release.adapter.out.persistence.ReleaseDao;
import com.ezscrum.sprint.adapter.out.persistence.SprintDao;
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
import com.ezscrum.story.adapter.out.persistence.StoryDao;
import com.ezscrum.story.application.usecase.UpdateStoryUseCase;
import com.ezscrum.task.adapter.out.persistence.TaskDao;

@Configuration(proxyBeanMethods = false)
public class SprintUseCaseConfig {

    @Bean
    public AssignStoryToSprintUseCase assignStoryToSprintUseCase(SprintDao sprintDao,
                                                                 UpdateStoryUseCase updateStoryUseCase) {
        return new AssignStoryToSprintUseCaseImpl(sprintDao, updateStoryUseCase);
    }

    @Bean
    public CreateSprintUseCase createSprintUseCase(SprintDao sprintDao, ReleaseDao releaseDao,
                                                   StoryDao storyDao, TaskDao taskDao, ProjectDao projectDao) {
        return new CreateSprintUseCaseImpl(sprintDao, releaseDao, storyDao, taskDao, projectDao);
    }

    @Bean
    public DeleteSprintUseCase deleteSprintUseCase(SprintDao sprintDao) {
        return new DeleteSprintUseCaseImpl(sprintDao);
    }

    @Bean
    public DropStoryFromSprintUseCase dropStoryFromSprintUseCase(SprintDao sprintDao,
                                                                 UpdateStoryUseCase updateStoryUseCase) {
        return new DropStoryFromSprintUseCaseImpl(sprintDao, updateStoryUseCase);
    }

    @Bean
    public GetCurrentSprintUseCase getCurrentSprintUseCase(SprintDao sprintDao, ReleaseDao releaseDao,
                                                           StoryDao storyDao, TaskDao taskDao, ProjectDao projectDao) {
        return new GetCurrentSprintUseCaseImpl(sprintDao, releaseDao, storyDao, taskDao, projectDao);
    }

    @Bean
    public GetSprintUseCase getSprintUseCase(SprintDao sprintDao, ReleaseDao releaseDao,
                                             StoryDao storyDao, TaskDao taskDao) {
        return new GetSprintUseCaseImpl(sprintDao, releaseDao, storyDao, taskDao);
    }

    @Bean
    public ListSprintsUseCase listSprintsUseCase(SprintDao sprintDao, ReleaseDao releaseDao, ProjectDao projectDao) {
        return new ListSprintsUseCaseImpl(sprintDao, releaseDao, projectDao);
    }

    @Bean
    public MoveSprintUseCase moveSprintUseCase(SprintDao sprintDao, ReleaseDao releaseDao, ProjectDao projectDao) {
        return new MoveSprintUseCaseImpl(sprintDao, releaseDao, projectDao);
    }

    @Bean
    public UpdateSprintUseCase updateSprintUseCase(SprintDao sprintDao, ReleaseDao releaseDao,
                                                   StoryDao storyDao, TaskDao taskDao) {
        return new UpdateSprintUseCaseImpl(sprintDao, releaseDao, storyDao, taskDao);
    }
}