package com.ezscrum.pat.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ezscrum.pat.adapter.out.persistence.PersonalAccessTokenGateway;
import com.ezscrum.pat.application.usecase.CreatePatUseCase;
import com.ezscrum.pat.application.usecase.CreatePatUseCaseImpl;
import com.ezscrum.pat.application.usecase.ListPatsUseCase;
import com.ezscrum.pat.application.usecase.ListPatsUseCaseImpl;
import com.ezscrum.pat.application.usecase.RevokePatUseCase;
import com.ezscrum.pat.application.usecase.RevokePatUseCaseImpl;

@Configuration(proxyBeanMethods = false)
public class PatUseCaseConfig {

    @Bean
    public CreatePatUseCase createPatUseCase(PersonalAccessTokenGateway patGateway) {
        return new CreatePatUseCaseImpl(patGateway);
    }

    @Bean
    public ListPatsUseCase listPatsUseCase(PersonalAccessTokenGateway patGateway) {
        return new ListPatsUseCaseImpl(patGateway);
    }

    @Bean
    public RevokePatUseCase revokePatUseCase(PersonalAccessTokenGateway patGateway) {
        return new RevokePatUseCaseImpl(patGateway);
    }
}