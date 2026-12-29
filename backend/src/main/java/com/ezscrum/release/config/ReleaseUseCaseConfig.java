package com.ezscrum.release.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ezscrum.project.adapter.out.persistence.ProjectGateway;
import com.ezscrum.release.adapter.out.persistence.ReleaseGateway;
import com.ezscrum.release.application.usecase.CreateReleaseUseCase;
import com.ezscrum.release.application.usecase.CreateReleaseUseCaseImpl;
import com.ezscrum.release.application.usecase.DeleteReleaseUseCase;
import com.ezscrum.release.application.usecase.DeleteReleaseUseCaseImpl;
import com.ezscrum.release.application.usecase.GetReleaseUseCase;
import com.ezscrum.release.application.usecase.GetReleaseUseCaseImpl;
import com.ezscrum.release.application.usecase.ListReleaseStoriesUseCase;
import com.ezscrum.release.application.usecase.ListReleaseStoriesUseCaseImpl;
import com.ezscrum.release.application.usecase.ListReleasesUseCase;
import com.ezscrum.release.application.usecase.ListReleasesUseCaseImpl;
import com.ezscrum.release.application.usecase.UpdateReleaseUseCase;
import com.ezscrum.release.application.usecase.UpdateReleaseUseCaseImpl;
import com.ezscrum.sprint.adapter.out.persistence.SprintGateway;
import com.ezscrum.story.application.usecase.ListStoriesUseCase;

@Configuration(proxyBeanMethods = false)
public class ReleaseUseCaseConfig {

    @Bean
    public CreateReleaseUseCase createReleaseUseCase(ReleaseGateway releaseGateway, SprintGateway sprintGateway, ProjectGateway projectGateway) {
        return new CreateReleaseUseCaseImpl(releaseGateway, sprintGateway, projectGateway);
    }

    @Bean
    public DeleteReleaseUseCase deleteReleaseUseCase(ReleaseGateway releaseGateway) {
        return new DeleteReleaseUseCaseImpl(releaseGateway);
    }

    @Bean
    public GetReleaseUseCase getReleaseUseCase(ReleaseGateway releaseGateway, SprintGateway sprintGateway) {
        return new GetReleaseUseCaseImpl(releaseGateway, sprintGateway);
    }

    @Bean
    public ListReleaseStoriesUseCase listReleaseStoriesUseCase(ReleaseGateway releaseGateway, SprintGateway sprintGateway,
                                                               ListStoriesUseCase listStoriesUseCase) {
        return new ListReleaseStoriesUseCaseImpl(releaseGateway, sprintGateway, listStoriesUseCase);
    }

    @Bean
    public ListReleasesUseCase listReleasesUseCase(ReleaseGateway releaseGateway, SprintGateway sprintGateway, ProjectGateway projectGateway) {
        return new ListReleasesUseCaseImpl(releaseGateway, sprintGateway, projectGateway);
    }

    @Bean
    public UpdateReleaseUseCase updateReleaseUseCase(ReleaseGateway releaseGateway, SprintGateway sprintGateway) {
        return new UpdateReleaseUseCaseImpl(releaseGateway, sprintGateway);
    }
}