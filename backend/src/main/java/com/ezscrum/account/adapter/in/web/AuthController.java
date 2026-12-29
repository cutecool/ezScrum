package com.ezscrum.account.adapter.in.web;

import java.net.URI;

import org.springframework.beans.factory.annotation.Autowired;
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

import com.ezscrum.account.adapter.in.web.bean.AuthUserRestBean;
import com.ezscrum.account.adapter.in.web.bean.LoginRestBean;
import com.ezscrum.account.adapter.out.persistence.AccountGateway;
import com.ezscrum.account.application.usecase.ChangeOwnPasswordUseCase;
import com.ezscrum.account.domain.model.AccountObject;
import com.ezscrum.infrastructure.security.EzScrumUserDetailsService;
import com.ezscrum.infrastructure.security.EzScrumUserPrincipal;
import com.ezscrum.infrastructure.security.JwtTokenProvider;
import com.ezscrum.shared.adapter.in.web.response.ApiResponseRestBean;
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

    @Autowired
    private AccountGateway accountGateway;

    @Autowired
    private ChangeOwnPasswordUseCase changeOwnPasswordUseCase;

    @Autowired
    private EzScrumUserDetailsService userDetailsService;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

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

    @PostMapping("/login")
    @SecurityRequirements
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        AccountObject account = accountGateway.confirmAccount(request.username().trim(), request.password());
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
        LoginRestBean data = new LoginRestBean(
                token,
                "Bearer",
                jwtTokenProvider.getExpirationSeconds(),
                AuthUserRestBean.from(principal)
        );
        return ResponseEntity.ok(ApiResponseRestBean.ok(data));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponseRestBean<AuthUserRestBean>> me(
            @AuthenticationPrincipal EzScrumUserPrincipal principal) {
        return ResponseEntity.ok(ApiResponseRestBean.ok(AuthUserRestBean.from(principal)));
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponseRestBean<LoginRestBean>> refresh(
            @AuthenticationPrincipal EzScrumUserPrincipal principal) {
        EzScrumUserPrincipal fresh = userDetailsService.loadPrincipalByAccountId(principal.getAccountId());
        if (fresh == null || !fresh.isEnabled()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        String token = jwtTokenProvider.generateToken(fresh);
        LoginRestBean data = new LoginRestBean(
                token,
                "Bearer",
                jwtTokenProvider.getExpirationSeconds(),
                AuthUserRestBean.from(fresh)
        );
        return ResponseEntity.ok(ApiResponseRestBean.ok(data));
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