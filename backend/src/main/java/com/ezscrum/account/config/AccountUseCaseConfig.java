package com.ezscrum.account.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ezscrum.account.adapter.out.persistence.AccountDao;
import com.ezscrum.account.application.usecase.AssignAccountProjectRoleUseCase;
import com.ezscrum.account.application.usecase.AssignAccountProjectRoleUseCaseImpl;
import com.ezscrum.account.application.usecase.ChangeOwnPasswordUseCase;
import com.ezscrum.account.application.usecase.ChangeOwnPasswordUseCaseImpl;
import com.ezscrum.account.application.usecase.CreateAccountUseCase;
import com.ezscrum.account.application.usecase.CreateAccountUseCaseImpl;
import com.ezscrum.account.application.usecase.DeleteAccountUseCase;
import com.ezscrum.account.application.usecase.DeleteAccountUseCaseImpl;
import com.ezscrum.account.application.usecase.GetAccountUseCase;
import com.ezscrum.account.application.usecase.GetAccountUseCaseImpl;
import com.ezscrum.account.application.usecase.ListAccountsUseCase;
import com.ezscrum.account.application.usecase.ListAccountsUseCaseImpl;
import com.ezscrum.account.application.usecase.RemoveAccountProjectRoleUseCase;
import com.ezscrum.account.application.usecase.RemoveAccountProjectRoleUseCaseImpl;
import com.ezscrum.account.application.usecase.SetSystemAdminUseCase;
import com.ezscrum.account.application.usecase.SetSystemAdminUseCaseImpl;
import com.ezscrum.account.application.usecase.UpdateAccountUseCase;
import com.ezscrum.account.application.usecase.UpdateAccountUseCaseImpl;
import com.ezscrum.project.adapter.out.persistence.ProjectDao;

@Configuration(proxyBeanMethods = false)
public class AccountUseCaseConfig {

    @Bean
    public AssignAccountProjectRoleUseCase assignAccountProjectRoleUseCase(AccountDao accountDao, ProjectDao projectDao) {
        return new AssignAccountProjectRoleUseCaseImpl(accountDao, projectDao);
    }

    @Bean
    public ChangeOwnPasswordUseCase changeOwnPasswordUseCase(AccountDao accountDao) {
        return new ChangeOwnPasswordUseCaseImpl(accountDao);
    }

    @Bean
    public CreateAccountUseCase createAccountUseCase(AccountDao accountDao, ProjectDao projectDao) {
        return new CreateAccountUseCaseImpl(accountDao, projectDao);
    }

    @Bean
    public DeleteAccountUseCase deleteAccountUseCase(AccountDao accountDao) {
        return new DeleteAccountUseCaseImpl(accountDao);
    }

    @Bean
    public GetAccountUseCase getAccountUseCase(AccountDao accountDao, ProjectDao projectDao) {
        return new GetAccountUseCaseImpl(accountDao, projectDao);
    }

    @Bean
    public ListAccountsUseCase listAccountsUseCase(AccountDao accountDao, ProjectDao projectDao) {
        return new ListAccountsUseCaseImpl(accountDao, projectDao);
    }

    @Bean
    public RemoveAccountProjectRoleUseCase removeAccountProjectRoleUseCase(AccountDao accountDao, ProjectDao projectDao) {
        return new RemoveAccountProjectRoleUseCaseImpl(accountDao, projectDao);
    }

    @Bean
    public SetSystemAdminUseCase setSystemAdminUseCase(AccountDao accountDao, ProjectDao projectDao) {
        return new SetSystemAdminUseCaseImpl(accountDao, projectDao);
    }

    @Bean
    public UpdateAccountUseCase updateAccountUseCase(AccountDao accountDao, ProjectDao projectDao) {
        return new UpdateAccountUseCaseImpl(accountDao, projectDao);
    }
}