package com.ezscrum.release.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ezscrum.project.adapter.out.persistence.ProjectDao;
import com.ezscrum.release.adapter.out.persistence.ReleaseDao;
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
import com.ezscrum.sprint.adapter.out.persistence.SprintDao;
import com.ezscrum.story.application.usecase.ListStoriesUseCase;

@Configuration(proxyBeanMethods = false)
public class ReleaseUseCaseConfig {

    @Bean
    public CreateReleaseUseCase createReleaseUseCase(ReleaseDao releaseDao, SprintDao sprintDao, ProjectDao projectDao) {
        return new CreateReleaseUseCaseImpl(releaseDao, sprintDao, projectDao);
    }

    @Bean
    public DeleteReleaseUseCase deleteReleaseUseCase(ReleaseDao releaseDao) {
        return new DeleteReleaseUseCaseImpl(releaseDao);
    }

    @Bean
    public GetReleaseUseCase getReleaseUseCase(ReleaseDao releaseDao, SprintDao sprintDao) {
        return new GetReleaseUseCaseImpl(releaseDao, sprintDao);
    }

    @Bean
    public ListReleaseStoriesUseCase listReleaseStoriesUseCase(ReleaseDao releaseDao, SprintDao sprintDao,
                                                               ListStoriesUseCase listStoriesUseCase) {
        return new ListReleaseStoriesUseCaseImpl(releaseDao, sprintDao, listStoriesUseCase);
    }

    @Bean
    public ListReleasesUseCase listReleasesUseCase(ReleaseDao releaseDao, SprintDao sprintDao, ProjectDao projectDao) {
        return new ListReleasesUseCaseImpl(releaseDao, sprintDao, projectDao);
    }

    @Bean
    public UpdateReleaseUseCase updateReleaseUseCase(ReleaseDao releaseDao, SprintDao sprintDao) {
        return new UpdateReleaseUseCaseImpl(releaseDao, sprintDao);
    }
}