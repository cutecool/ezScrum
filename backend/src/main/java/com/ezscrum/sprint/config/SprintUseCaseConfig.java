package com.ezscrum.sprint.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ezscrum.sprint.application.service.SprintService;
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

@Configuration(proxyBeanMethods = false)
public class SprintUseCaseConfig {

    @Bean
    public AssignStoryToSprintUseCase assignStoryToSprintUseCase(SprintService sprintService) {
        return new AssignStoryToSprintUseCaseImpl(sprintService);
    }

    @Bean
    public CreateSprintUseCase createSprintUseCase(SprintService sprintService) {
        return new CreateSprintUseCaseImpl(sprintService);
    }

    @Bean
    public DeleteSprintUseCase deleteSprintUseCase(SprintService sprintService) {
        return new DeleteSprintUseCaseImpl(sprintService);
    }

    @Bean
    public DropStoryFromSprintUseCase dropStoryFromSprintUseCase(SprintService sprintService) {
        return new DropStoryFromSprintUseCaseImpl(sprintService);
    }

    @Bean
    public GetCurrentSprintUseCase getCurrentSprintUseCase(SprintService sprintService) {
        return new GetCurrentSprintUseCaseImpl(sprintService);
    }

    @Bean
    public GetSprintUseCase getSprintUseCase(SprintService sprintService) {
        return new GetSprintUseCaseImpl(sprintService);
    }

    @Bean
    public ListSprintsUseCase listSprintsUseCase(SprintService sprintService) {
        return new ListSprintsUseCaseImpl(sprintService);
    }

    @Bean
    public MoveSprintUseCase moveSprintUseCase(SprintService sprintService) {
        return new MoveSprintUseCaseImpl(sprintService);
    }

    @Bean
    public UpdateSprintUseCase updateSprintUseCase(SprintService sprintService) {
        return new UpdateSprintUseCaseImpl(sprintService);
    }
}