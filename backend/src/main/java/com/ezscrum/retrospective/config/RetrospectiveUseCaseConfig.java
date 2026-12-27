package com.ezscrum.retrospective.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ezscrum.retrospective.application.service.RetrospectiveService;
import com.ezscrum.retrospective.application.usecase.CreateRetrospectiveUseCase;
import com.ezscrum.retrospective.application.usecase.CreateRetrospectiveUseCaseImpl;
import com.ezscrum.retrospective.application.usecase.DeleteRetrospectiveUseCase;
import com.ezscrum.retrospective.application.usecase.DeleteRetrospectiveUseCaseImpl;
import com.ezscrum.retrospective.application.usecase.GetRetrospectiveUseCase;
import com.ezscrum.retrospective.application.usecase.GetRetrospectiveUseCaseImpl;
import com.ezscrum.retrospective.application.usecase.ListRetrospectivesUseCase;
import com.ezscrum.retrospective.application.usecase.ListRetrospectivesUseCaseImpl;
import com.ezscrum.retrospective.application.usecase.UpdateRetrospectiveUseCase;
import com.ezscrum.retrospective.application.usecase.UpdateRetrospectiveUseCaseImpl;

@Configuration(proxyBeanMethods = false)
public class RetrospectiveUseCaseConfig {

    @Bean
    public CreateRetrospectiveUseCase createRetrospectiveUseCase(RetrospectiveService retrospectiveService) {
        return new CreateRetrospectiveUseCaseImpl(retrospectiveService);
    }

    @Bean
    public DeleteRetrospectiveUseCase deleteRetrospectiveUseCase(RetrospectiveService retrospectiveService) {
        return new DeleteRetrospectiveUseCaseImpl(retrospectiveService);
    }

    @Bean
    public GetRetrospectiveUseCase getRetrospectiveUseCase(RetrospectiveService retrospectiveService) {
        return new GetRetrospectiveUseCaseImpl(retrospectiveService);
    }

    @Bean
    public ListRetrospectivesUseCase listRetrospectivesUseCase(RetrospectiveService retrospectiveService) {
        return new ListRetrospectivesUseCaseImpl(retrospectiveService);
    }

    @Bean
    public UpdateRetrospectiveUseCase updateRetrospectiveUseCase(RetrospectiveService retrospectiveService) {
        return new UpdateRetrospectiveUseCaseImpl(retrospectiveService);
    }
}