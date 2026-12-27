package com.ezscrum.unplanned.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ezscrum.unplanned.application.service.UnplannedService;
import com.ezscrum.unplanned.application.usecase.CreateUnplannedUseCase;
import com.ezscrum.unplanned.application.usecase.CreateUnplannedUseCaseImpl;
import com.ezscrum.unplanned.application.usecase.DeleteUnplannedUseCase;
import com.ezscrum.unplanned.application.usecase.DeleteUnplannedUseCaseImpl;
import com.ezscrum.unplanned.application.usecase.GetUnplannedUseCase;
import com.ezscrum.unplanned.application.usecase.GetUnplannedUseCaseImpl;
import com.ezscrum.unplanned.application.usecase.ListUnplannedUseCase;
import com.ezscrum.unplanned.application.usecase.ListUnplannedUseCaseImpl;
import com.ezscrum.unplanned.application.usecase.UpdateUnplannedUseCase;
import com.ezscrum.unplanned.application.usecase.UpdateUnplannedUseCaseImpl;

@Configuration(proxyBeanMethods = false)
public class UnplannedUseCaseConfig {

    @Bean
    public CreateUnplannedUseCase createUnplannedUseCase(UnplannedService unplannedService) {
        return new CreateUnplannedUseCaseImpl(unplannedService);
    }

    @Bean
    public DeleteUnplannedUseCase deleteUnplannedUseCase(UnplannedService unplannedService) {
        return new DeleteUnplannedUseCaseImpl(unplannedService);
    }

    @Bean
    public GetUnplannedUseCase getUnplannedUseCase(UnplannedService unplannedService) {
        return new GetUnplannedUseCaseImpl(unplannedService);
    }

    @Bean
    public ListUnplannedUseCase listUnplannedUseCase(UnplannedService unplannedService) {
        return new ListUnplannedUseCaseImpl(unplannedService);
    }

    @Bean
    public UpdateUnplannedUseCase updateUnplannedUseCase(UnplannedService unplannedService) {
        return new UpdateUnplannedUseCaseImpl(unplannedService);
    }
}