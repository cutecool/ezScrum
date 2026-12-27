package com.ezscrum.account.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ezscrum.account.application.service.AccountService;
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

@Configuration(proxyBeanMethods = false)
public class AccountUseCaseConfig {

    @Bean
    public AssignAccountProjectRoleUseCase assignAccountProjectRoleUseCase(AccountService accountService) {
        return new AssignAccountProjectRoleUseCaseImpl(accountService);
    }

    @Bean
    public ChangeOwnPasswordUseCase changeOwnPasswordUseCase(AccountService accountService) {
        return new ChangeOwnPasswordUseCaseImpl(accountService);
    }

    @Bean
    public CreateAccountUseCase createAccountUseCase(AccountService accountService) {
        return new CreateAccountUseCaseImpl(accountService);
    }

    @Bean
    public DeleteAccountUseCase deleteAccountUseCase(AccountService accountService) {
        return new DeleteAccountUseCaseImpl(accountService);
    }

    @Bean
    public GetAccountUseCase getAccountUseCase(AccountService accountService) {
        return new GetAccountUseCaseImpl(accountService);
    }

    @Bean
    public ListAccountsUseCase listAccountsUseCase(AccountService accountService) {
        return new ListAccountsUseCaseImpl(accountService);
    }

    @Bean
    public RemoveAccountProjectRoleUseCase removeAccountProjectRoleUseCase(AccountService accountService) {
        return new RemoveAccountProjectRoleUseCaseImpl(accountService);
    }

    @Bean
    public SetSystemAdminUseCase setSystemAdminUseCase(AccountService accountService) {
        return new SetSystemAdminUseCaseImpl(accountService);
    }

    @Bean
    public UpdateAccountUseCase updateAccountUseCase(AccountService accountService) {
        return new UpdateAccountUseCaseImpl(accountService);
    }
}