package com.ezscrum.release.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ezscrum.release.application.service.ReleaseService;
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

@Configuration(proxyBeanMethods = false)
public class ReleaseUseCaseConfig {

    @Bean
    public CreateReleaseUseCase createReleaseUseCase(ReleaseService releaseService) {
        return new CreateReleaseUseCaseImpl(releaseService);
    }

    @Bean
    public DeleteReleaseUseCase deleteReleaseUseCase(ReleaseService releaseService) {
        return new DeleteReleaseUseCaseImpl(releaseService);
    }

    @Bean
    public GetReleaseUseCase getReleaseUseCase(ReleaseService releaseService) {
        return new GetReleaseUseCaseImpl(releaseService);
    }

    @Bean
    public ListReleaseStoriesUseCase listReleaseStoriesUseCase(ReleaseService releaseService) {
        return new ListReleaseStoriesUseCaseImpl(releaseService);
    }

    @Bean
    public ListReleasesUseCase listReleasesUseCase(ReleaseService releaseService) {
        return new ListReleasesUseCaseImpl(releaseService);
    }

    @Bean
    public UpdateReleaseUseCase updateReleaseUseCase(ReleaseService releaseService) {
        return new UpdateReleaseUseCaseImpl(releaseService);
    }
}