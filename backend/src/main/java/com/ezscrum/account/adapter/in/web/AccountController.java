package com.ezscrum.account.adapter.in.web;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ezscrum.account.application.service.AccountService.AccountDto;
import com.ezscrum.account.application.usecase.AssignAccountProjectRoleUseCase;
import com.ezscrum.account.application.usecase.CreateAccountUseCase;
import com.ezscrum.account.application.usecase.DeleteAccountUseCase;
import com.ezscrum.account.application.usecase.GetAccountUseCase;
import com.ezscrum.account.application.usecase.ListAccountsUseCase;
import com.ezscrum.account.application.usecase.RemoveAccountProjectRoleUseCase;
import com.ezscrum.account.application.usecase.SetSystemAdminUseCase;
import com.ezscrum.account.application.usecase.UpdateAccountUseCase;
import com.ezscrum.account.domain.enums.RoleEnum;
import com.ezscrum.infrastructure.security.EzScrumUserPrincipal;
import com.ezscrum.shared.application.usecase.EmptyInput;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.application.usecase.VoidOutput;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/v1/accounts")
@PreAuthorize("@ezAuth.isAdmin()")
@Tag(name = "Accounts", description = "System administrator account and role management")
public class AccountController {

    private final ListAccountsUseCase listAccountsUseCase;
    private final GetAccountUseCase getAccountUseCase;
    private final CreateAccountUseCase createAccountUseCase;
    private final UpdateAccountUseCase updateAccountUseCase;
    private final DeleteAccountUseCase deleteAccountUseCase;
    private final SetSystemAdminUseCase setSystemAdminUseCase;
    private final AssignAccountProjectRoleUseCase assignAccountProjectRoleUseCase;
    private final RemoveAccountProjectRoleUseCase removeAccountProjectRoleUseCase;

    public AccountController(ListAccountsUseCase listAccountsUseCase,
                             GetAccountUseCase getAccountUseCase,
                             CreateAccountUseCase createAccountUseCase,
                             UpdateAccountUseCase updateAccountUseCase,
                             DeleteAccountUseCase deleteAccountUseCase,
                             SetSystemAdminUseCase setSystemAdminUseCase,
                             AssignAccountProjectRoleUseCase assignAccountProjectRoleUseCase,
                             RemoveAccountProjectRoleUseCase removeAccountProjectRoleUseCase) {
        this.listAccountsUseCase = listAccountsUseCase;
        this.getAccountUseCase = getAccountUseCase;
        this.createAccountUseCase = createAccountUseCase;
        this.updateAccountUseCase = updateAccountUseCase;
        this.deleteAccountUseCase = deleteAccountUseCase;
        this.setSystemAdminUseCase = setSystemAdminUseCase;
        this.assignAccountProjectRoleUseCase = assignAccountProjectRoleUseCase;
        this.removeAccountProjectRoleUseCase = removeAccountProjectRoleUseCase;
    }

    public record CreateAccountRequest(
            @NotBlank(message = "username is required") String username,
            String nickName,
            String email,
            @NotBlank(message = "password is required") String password,
            Boolean enable,
            Boolean admin
    ) {
    }

    public record UpdateAccountRequest(
            String nickName,
            String email,
            Boolean enable,
            String password,
            Boolean admin
    ) {
    }

    public record SystemRoleRequest(@NotNull Boolean admin) {
    }

    public record AssignProjectRoleRequest(
            @Positive(message = "projectId must be positive") long projectId,
            @NotNull(message = "role is required") RoleEnum role
    ) {
    }

    @GetMapping
    public List<AccountDto> listAccounts() throws UsecaseException {
        ResultOutput<List<AccountDto>> output = new ResultOutput<>();
        listAccountsUseCase.execute(EmptyInput.INSTANCE, output);
        return output.getResult();
    }

    @GetMapping("/{accountId}")
    public AccountDto getAccount(@PathVariable long accountId) throws UsecaseException {
        ResultOutput<AccountDto> output = new ResultOutput<>();
        getAccountUseCase.execute(new GetAccountUseCase.Input(accountId), output);
        return output.getResult();
    }

    @PostMapping
    public ResponseEntity<AccountDto> createAccount(@Valid @RequestBody CreateAccountRequest req) throws UsecaseException {
        ResultOutput<AccountDto> output = new ResultOutput<>();
        createAccountUseCase.execute(new CreateAccountUseCase.Input(
                req.username(),
                req.nickName(),
                req.email(),
                req.password(),
                req.enable() == null || req.enable(),
                Boolean.TRUE.equals(req.admin())
        ), output);
        return ResponseEntity.status(HttpStatus.CREATED).body(output.getResult());
    }

    @PutMapping("/{accountId}")
    public AccountDto updateAccount(@PathVariable long accountId,
                                    @Valid @RequestBody UpdateAccountRequest req) throws UsecaseException {
        ResultOutput<AccountDto> output = new ResultOutput<>();
        updateAccountUseCase.execute(new UpdateAccountUseCase.Input(
                accountId, req.nickName(), req.email(), req.enable(), req.password(), req.admin()
        ), output);
        return output.getResult();
    }

    @DeleteMapping("/{accountId}")
    public ResponseEntity<Void> deleteAccount(@PathVariable long accountId,
                                              @AuthenticationPrincipal EzScrumUserPrincipal principal) throws UsecaseException {
        deleteAccountUseCase.execute(new DeleteAccountUseCase.Input(accountId, principal.getAccountId()), VoidOutput.INSTANCE);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{accountId}/system-role")
    public AccountDto setSystemAdmin(@PathVariable long accountId,
                                     @Valid @RequestBody SystemRoleRequest req) throws UsecaseException {
        ResultOutput<AccountDto> output = new ResultOutput<>();
        setSystemAdminUseCase.execute(new SetSystemAdminUseCase.Input(accountId, req.admin()), output);
        return output.getResult();
    }

    @PostMapping("/{accountId}/project-roles")
    public AccountDto assignProjectRole(@PathVariable long accountId,
                                        @Valid @RequestBody AssignProjectRoleRequest req) throws UsecaseException {
        ResultOutput<AccountDto> output = new ResultOutput<>();
        assignAccountProjectRoleUseCase.execute(
                new AssignAccountProjectRoleUseCase.Input(accountId, req.projectId(), req.role()), output);
        return output.getResult();
    }

    @DeleteMapping("/{accountId}/project-roles")
    public AccountDto removeProjectRole(@PathVariable long accountId,
                                        @RequestParam long projectId,
                                        @RequestParam RoleEnum role) throws UsecaseException {
        ResultOutput<AccountDto> output = new ResultOutput<>();
        removeAccountProjectRoleUseCase.execute(
                new RemoveAccountProjectRoleUseCase.Input(accountId, projectId, role), output);
        return output.getResult();
    }
}