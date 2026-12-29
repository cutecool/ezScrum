package com.ezscrum.unplanned.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ezscrum.account.adapter.out.persistence.AccountGateway;
import com.ezscrum.project.adapter.out.persistence.ProjectGateway;
import com.ezscrum.unplanned.adapter.out.persistence.UnplannedGateway;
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
    public CreateUnplannedUseCase createUnplannedUseCase(UnplannedGateway unplannedGateway,
                                                         AccountGateway accountGateway,
                                                         ProjectGateway projectGateway) {
        return new CreateUnplannedUseCaseImpl(unplannedGateway, accountGateway, projectGateway);
    }

    @Bean
    public DeleteUnplannedUseCase deleteUnplannedUseCase(UnplannedGateway unplannedGateway) {
        return new DeleteUnplannedUseCaseImpl(unplannedGateway);
    }

    @Bean
    public GetUnplannedUseCase getUnplannedUseCase(UnplannedGateway unplannedGateway, AccountGateway accountGateway) {
        return new GetUnplannedUseCaseImpl(unplannedGateway, accountGateway);
    }

    @Bean
    public ListUnplannedUseCase listUnplannedUseCase(UnplannedGateway unplannedGateway,
                                                     AccountGateway accountGateway,
                                                     ProjectGateway projectGateway) {
        return new ListUnplannedUseCaseImpl(unplannedGateway, accountGateway, projectGateway);
    }

    @Bean
    public UpdateUnplannedUseCase updateUnplannedUseCase(UnplannedGateway unplannedGateway, AccountGateway accountGateway) {
        return new UpdateUnplannedUseCaseImpl(unplannedGateway, accountGateway);
    }
}