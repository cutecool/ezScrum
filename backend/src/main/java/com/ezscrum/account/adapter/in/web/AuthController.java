package com.ezscrum.account.adapter.in.web;

import java.net.URI;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ezscrum.account.adapter.out.persistence.AccountDao;
import com.ezscrum.account.application.usecase.ChangeOwnPasswordUseCase;
import com.ezscrum.account.domain.model.AccountObject;
import com.ezscrum.infrastructure.security.EzScrumUserDetailsService;
import com.ezscrum.infrastructure.security.EzScrumUserPrincipal;
import com.ezscrum.infrastructure.security.JwtTokenProvider;
import com.ezscrum.infrastructure.security.ProjectPermission;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.application.usecase.VoidOutput;

import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Authentication", description = "JWT login and current user identity endpoints")
public class AuthController {

    private final AccountDao accountDao;
    private final ChangeOwnPasswordUseCase changeOwnPasswordUseCase;
    private final EzScrumUserDetailsService userDetailsService;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthController(AccountDao accountDao,
                          ChangeOwnPasswordUseCase changeOwnPasswordUseCase,
                          EzScrumUserDetailsService userDetailsService,
                          JwtTokenProvider jwtTokenProvider) {
        this.accountDao = accountDao;
        this.changeOwnPasswordUseCase = changeOwnPasswordUseCase;
        this.userDetailsService = userDetailsService;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    public record LoginRequest(
            @NotBlank(message = "username is required") String username,
            @NotBlank(message = "password is required") String password
    ) {
    }

    public record ChangePasswordRequest(
            @NotBlank(message = "currentPassword is required") String currentPassword,
            @NotBlank(message = "newPassword is required") String newPassword
    ) {
    }

    public record UserInfo(
            long id,
            String username,
            String nickName,
            String email,
            boolean admin,
            Map<Long, ProjectPermission> projectPermissions
    ) {
        public static UserInfo from(EzScrumUserPrincipal principal) {
            return new UserInfo(
                    principal.getAccountId(),
                    principal.getUsername(),
                    principal.getNickName(),
                    principal.getEmail(),
                    principal.isSystemAdmin(),
                    principal.getProjectPermissions()
            );
        }
    }

    public record LoginResponse(
            String accessToken,
            String tokenType,
            long expiresIn,
            UserInfo user
    ) {
    }

    @PostMapping("/login")
    @SecurityRequirements
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        AccountObject account = accountDao.confirmAccount(request.username().trim(), request.password());
        if (account == null) {
            ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                    HttpStatus.UNAUTHORIZED, "Invalid username or password");
            problem.setTitle("Unauthorized");
            problem.setInstance(URI.create(httpRequest.getRequestURI()));
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                    .body(problem);
        }

        EzScrumUserPrincipal principal = userDetailsService.buildPrincipal(account);
        String token = jwtTokenProvider.generateToken(principal);
        return ResponseEntity.ok(new LoginResponse(
                token,
                "Bearer",
                jwtTokenProvider.getExpirationSeconds(),
                UserInfo.from(principal)
        ));
    }

    @GetMapping("/me")
    public ResponseEntity<UserInfo> me(@AuthenticationPrincipal EzScrumUserPrincipal principal) {
        return ResponseEntity.ok(UserInfo.from(principal));
    }

    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refresh(@AuthenticationPrincipal EzScrumUserPrincipal principal) {
        EzScrumUserPrincipal fresh = userDetailsService.loadPrincipalByAccountId(principal.getAccountId());
        if (fresh == null || !fresh.isEnabled()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        String token = jwtTokenProvider.generateToken(fresh);
        return ResponseEntity.ok(new LoginResponse(
                token,
                "Bearer",
                jwtTokenProvider.getExpirationSeconds(),
                UserInfo.from(fresh)
        ));
    }

    @PutMapping("/password")
    public ResponseEntity<Void> changePassword(@AuthenticationPrincipal EzScrumUserPrincipal principal,
                                               @Valid @RequestBody ChangePasswordRequest request) throws UsecaseException {
        changeOwnPasswordUseCase.execute(
                new ChangeOwnPasswordUseCase.Input(principal.getAccountId(), request.currentPassword(), request.newPassword()),
                VoidOutput.INSTANCE);
        return ResponseEntity.noContent().build();
    }
}