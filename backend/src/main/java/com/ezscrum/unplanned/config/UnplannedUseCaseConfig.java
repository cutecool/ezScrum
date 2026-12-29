package com.ezscrum.unplanned.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ezscrum.account.adapter.out.persistence.AccountDao;
import com.ezscrum.project.adapter.out.persistence.ProjectDao;
import com.ezscrum.unplanned.adapter.out.persistence.UnplannedDao;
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
    public CreateUnplannedUseCase createUnplannedUseCase(UnplannedDao unplannedDao,
                                                         AccountDao accountDao,
                                                         ProjectDao projectDao) {
        return new CreateUnplannedUseCaseImpl(unplannedDao, accountDao, projectDao);
    }

    @Bean
    public DeleteUnplannedUseCase deleteUnplannedUseCase(UnplannedDao unplannedDao) {
        return new DeleteUnplannedUseCaseImpl(unplannedDao);
    }

    @Bean
    public GetUnplannedUseCase getUnplannedUseCase(UnplannedDao unplannedDao, AccountDao accountDao) {
        return new GetUnplannedUseCaseImpl(unplannedDao, accountDao);
    }

    @Bean
    public ListUnplannedUseCase listUnplannedUseCase(UnplannedDao unplannedDao,
                                                     AccountDao accountDao,
                                                     ProjectDao projectDao) {
        return new ListUnplannedUseCaseImpl(unplannedDao, accountDao, projectDao);
    }

    @Bean
    public UpdateUnplannedUseCase updateUnplannedUseCase(UnplannedDao unplannedDao, AccountDao accountDao) {
        return new UpdateUnplannedUseCaseImpl(unplannedDao, accountDao);
    }
}