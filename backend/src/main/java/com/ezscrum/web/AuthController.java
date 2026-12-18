package com.ezscrum.web;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ezscrum.dao.AccountDao;
import com.ezscrum.dao.vo.AccountObject;
import com.ezscrum.security.EzScrumUserDetailsService;
import com.ezscrum.security.EzScrumUserPrincipal;
import com.ezscrum.security.JwtTokenProvider;
import com.ezscrum.security.ProjectPermission;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AccountDao accountDao;
    private final EzScrumUserDetailsService userDetailsService;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthController(AccountDao accountDao,
                          EzScrumUserDetailsService userDetailsService,
                          JwtTokenProvider jwtTokenProvider) {
        this.accountDao = accountDao;
        this.userDetailsService = userDetailsService;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    public record LoginRequest(String username, String password) {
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
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        if (request == null || request.username() == null || request.username().isBlank()
                || request.password() == null || request.password().isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("status", 401, "error", "Unauthorized", "message", "Invalid username or password"));
        }

        AccountObject account = accountDao.confirmAccount(request.username().trim(), request.password());
        if (account == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("status", 401, "error", "Unauthorized", "message", "Invalid username or password"));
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
}
