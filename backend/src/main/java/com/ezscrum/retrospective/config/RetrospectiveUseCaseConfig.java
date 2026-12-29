package com.ezscrum.retrospective.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ezscrum.project.adapter.out.persistence.ProjectGateway;
import com.ezscrum.retrospective.adapter.out.persistence.RetrospectiveGateway;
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
    public CreateRetrospectiveUseCase createRetrospectiveUseCase(RetrospectiveGateway retrospectiveGateway,
                                                                 ProjectGateway projectGateway) {
        return new CreateRetrospectiveUseCaseImpl(retrospectiveGateway, projectGateway);
    }

    @Bean
    public DeleteRetrospectiveUseCase deleteRetrospectiveUseCase(RetrospectiveGateway retrospectiveGateway) {
        return new DeleteRetrospectiveUseCaseImpl(retrospectiveGateway);
    }

    @Bean
    public GetRetrospectiveUseCase getRetrospectiveUseCase(RetrospectiveGateway retrospectiveGateway) {
        return new GetRetrospectiveUseCaseImpl(retrospectiveGateway);
    }

    @Bean
    public ListRetrospectivesUseCase listRetrospectivesUseCase(RetrospectiveGateway retrospectiveGateway,
                                                               ProjectGateway projectGateway) {
        return new ListRetrospectivesUseCaseImpl(retrospectiveGateway, projectGateway);
    }

    @Bean
    public UpdateRetrospectiveUseCase updateRetrospectiveUseCase(RetrospectiveGateway retrospectiveGateway) {
        return new UpdateRetrospectiveUseCaseImpl(retrospectiveGateway);
    }
}