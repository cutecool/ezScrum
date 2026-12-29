package com.ezscrum.retrospective.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ezscrum.project.adapter.out.persistence.ProjectDao;
import com.ezscrum.retrospective.adapter.out.persistence.RetrospectiveDao;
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
    public CreateRetrospectiveUseCase createRetrospectiveUseCase(RetrospectiveDao retrospectiveDao,
                                                                 ProjectDao projectDao) {
        return new CreateRetrospectiveUseCaseImpl(retrospectiveDao, projectDao);
    }

    @Bean
    public DeleteRetrospectiveUseCase deleteRetrospectiveUseCase(RetrospectiveDao retrospectiveDao) {
        return new DeleteRetrospectiveUseCaseImpl(retrospectiveDao);
    }

    @Bean
    public GetRetrospectiveUseCase getRetrospectiveUseCase(RetrospectiveDao retrospectiveDao) {
        return new GetRetrospectiveUseCaseImpl(retrospectiveDao);
    }

    @Bean
    public ListRetrospectivesUseCase listRetrospectivesUseCase(RetrospectiveDao retrospectiveDao,
                                                               ProjectDao projectDao) {
        return new ListRetrospectivesUseCaseImpl(retrospectiveDao, projectDao);
    }

    @Bean
    public UpdateRetrospectiveUseCase updateRetrospectiveUseCase(RetrospectiveDao retrospectiveDao) {
        return new UpdateRetrospectiveUseCaseImpl(retrospectiveDao);
    }
}