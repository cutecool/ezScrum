package com.ezscrum.adapter.in.web;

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

import com.ezscrum.domain.enums.RoleEnum;
import com.ezscrum.infrastructure.security.EzScrumUserPrincipal;
import com.ezscrum.application.service.AccountService;
import com.ezscrum.application.service.AccountService.AccountDto;

import io.swagger.v3.oas.annotations.Operation;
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

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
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
    @Operation(summary = "List all user accounts")
    public List<AccountDto> listAccounts() {
        return accountService.listAccounts();
    }

    @GetMapping("/{accountId}")
    @Operation(summary = "Get account details by ID")
    public AccountDto getAccount(@PathVariable long accountId) {
        return accountService.getAccount(accountId);
    }

    @PostMapping
    @Operation(summary = "Create a new user account")
    public ResponseEntity<AccountDto> createAccount(@Valid @RequestBody CreateAccountRequest req) {
        AccountDto created = accountService.createAccount(
                req.username(),
                req.nickName(),
                req.email(),
                req.password(),
                req.enable() == null || req.enable(),
                Boolean.TRUE.equals(req.admin())
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{accountId}")
    @Operation(summary = "Update an existing user account")
    public AccountDto updateAccount(@PathVariable long accountId, @Valid @RequestBody UpdateAccountRequest req) {
        return accountService.updateAccount(
                accountId,
                req.nickName(),
                req.email(),
                req.enable(),
                req.password(),
                req.admin()
        );
    }

    @DeleteMapping("/{accountId}")
    @Operation(summary = "Delete a user account")
    public ResponseEntity<Void> deleteAccount(@PathVariable long accountId,
                                              @AuthenticationPrincipal EzScrumUserPrincipal principal) {
        accountService.deleteAccount(accountId, principal.getAccountId());
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{accountId}/system-role")
    @Operation(summary = "Grant or revoke system administrator role")
    public AccountDto setSystemAdmin(@PathVariable long accountId, @Valid @RequestBody SystemRoleRequest req) {
        return accountService.setSystemAdmin(accountId, req.admin());
    }

    @PostMapping("/{accountId}/project-roles")
    @Operation(summary = "Assign a project role to an account")
    public AccountDto assignProjectRole(@PathVariable long accountId,
                                        @Valid @RequestBody AssignProjectRoleRequest req) {
        return accountService.assignProjectRole(accountId, req.projectId(), req.role());
    }

    @DeleteMapping("/{accountId}/project-roles")
    @Operation(summary = "Remove a project role from an account")
    public AccountDto removeProjectRole(@PathVariable long accountId,
                                        @RequestParam long projectId,
                                        @RequestParam RoleEnum role) {
        return accountService.removeProjectRole(accountId, projectId, role);
    }
}
