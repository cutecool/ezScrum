package com.ezscrum.account.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ezscrum.account.adapter.out.persistence.AccountGateway;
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
import com.ezscrum.project.adapter.out.persistence.ProjectGateway;

@Configuration(proxyBeanMethods = false)
public class AccountUseCaseConfig {

    @Bean
    public AssignAccountProjectRoleUseCase assignAccountProjectRoleUseCase(AccountGateway accountGateway, ProjectGateway projectGateway) {
        return new AssignAccountProjectRoleUseCaseImpl(accountGateway, projectGateway);
    }

    @Bean
    public ChangeOwnPasswordUseCase changeOwnPasswordUseCase(AccountGateway accountGateway) {
        return new ChangeOwnPasswordUseCaseImpl(accountGateway);
    }

    @Bean
    public CreateAccountUseCase createAccountUseCase(AccountGateway accountGateway, ProjectGateway projectGateway) {
        return new CreateAccountUseCaseImpl(accountGateway, projectGateway);
    }

    @Bean
    public DeleteAccountUseCase deleteAccountUseCase(AccountGateway accountGateway) {
        return new DeleteAccountUseCaseImpl(accountGateway);
    }

    @Bean
    public GetAccountUseCase getAccountUseCase(AccountGateway accountGateway, ProjectGateway projectGateway) {
        return new GetAccountUseCaseImpl(accountGateway, projectGateway);
    }

    @Bean
    public ListAccountsUseCase listAccountsUseCase(AccountGateway accountGateway, ProjectGateway projectGateway) {
        return new ListAccountsUseCaseImpl(accountGateway, projectGateway);
    }

    @Bean
    public RemoveAccountProjectRoleUseCase removeAccountProjectRoleUseCase(AccountGateway accountGateway, ProjectGateway projectGateway) {
        return new RemoveAccountProjectRoleUseCaseImpl(accountGateway, projectGateway);
    }

    @Bean
    public SetSystemAdminUseCase setSystemAdminUseCase(AccountGateway accountGateway, ProjectGateway projectGateway) {
        return new SetSystemAdminUseCaseImpl(accountGateway, projectGateway);
    }

    @Bean
    public UpdateAccountUseCase updateAccountUseCase(AccountGateway accountGateway, ProjectGateway projectGateway) {
        return new UpdateAccountUseCaseImpl(accountGateway, projectGateway);
    }
}