package com.ezscrum.infrastructure.security;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.ezscrum.pat.adapter.out.persistence.PersonalAccessTokenGateway;
import com.ezscrum.pat.domain.enums.PatScope;
import com.ezscrum.pat.domain.model.PersonalAccessToken;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Stateless Personal Access Token (PAT) authentication filter.
 * Supports both {@code Authorization: Bearer ezs_pat_...} and {@code X-API-Key: ezs_pat_...}.
 */
@Component
public class PatAuthenticationFilter extends OncePerRequestFilter {

    public static final String AUTHORITY_PAT_READ_ONLY = "PAT_SCOPE_READ_ONLY";
    public static final String AUTHORITY_PAT_READ_WRITE = "PAT_SCOPE_READ_WRITE";

    private static final String BEARER_PREFIX = "Bearer ";
    private static final String API_KEY_HEADER = "X-API-Key";

    private final PersonalAccessTokenGateway patGateway;
    private final EzScrumUserDetailsService userDetailsService;

    public PatAuthenticationFilter(PersonalAccessTokenGateway patGateway,
                                   EzScrumUserDetailsService userDetailsService) {
        this.patGateway = patGateway;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        if (SecurityContextHolder.getContext().getAuthentication() == null) {
            String rawToken = extractPat(request);
            if (rawToken != null) {
                long now = System.currentTimeMillis();
                Optional<PersonalAccessToken> tokenOpt = patGateway.findByRawToken(rawToken);
                if (tokenOpt.isPresent() && tokenOpt.get().isActiveAt(now)) {
                    PersonalAccessToken pat = tokenOpt.get();
                    EzScrumUserPrincipal principal = userDetailsService.loadPrincipalByAccountId(pat.getAccountId());
                    if (principal != null && principal.isEnabled()) {
                        // Enforce read-only scope on mutating REST API endpoints (MCP POST is enforced per-tool)
                        if (pat.getScope() == PatScope.READ_ONLY && isMutatingRestRequest(request)) {
                            response.setStatus(HttpStatus.FORBIDDEN.value());
                            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
                            response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
                            response.getWriter().write("{\"type\":\"about:blank\",\"title\":\"Forbidden\",\"status\":403,"
                                    + "\"detail\":\"Read-only PAT cannot perform write operations\",\"instance\":\""
                                    + request.getRequestURI() + "\"}");
                            return;
                        }

                        List<GrantedAuthority> authorities = new ArrayList<>(principal.getAuthorities());
                        authorities.add(new SimpleGrantedAuthority(
                                pat.getScope().canWrite() ? AUTHORITY_PAT_READ_WRITE : AUTHORITY_PAT_READ_ONLY));

                        UsernamePasswordAuthenticationToken authentication =
                                new UsernamePasswordAuthenticationToken(principal, null, authorities);
                        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                        SecurityContextHolder.getContext().setAuthentication(authentication);
                        patGateway.touchLastUsed(pat.getId(), now);
                    }
                }
            }
        }
        filterChain.doFilter(request, response);
    }

    private static String extractPat(HttpServletRequest request) {
        String apiKey = request.getHeader(API_KEY_HEADER);
        if (apiKey != null && apiKey.trim().startsWith(PersonalAccessTokenGateway.TOKEN_PREFIX)) {
            return apiKey.trim();
        }
        String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authHeader != null && authHeader.startsWith(BEARER_PREFIX)) {
            String token = authHeader.substring(BEARER_PREFIX.length()).trim();
            if (token.startsWith(PersonalAccessTokenGateway.TOKEN_PREFIX)) {
                return token;
            }
        }
        return null;
    }

    private static boolean isMutatingRestRequest(HttpServletRequest request) {
        String uri = request.getRequestURI();
        if (uri != null && uri.startsWith("/api/mcp")) {
            return false;
        }
        String method = request.getMethod();
        return "POST".equalsIgnoreCase(method)
                || "PUT".equalsIgnoreCase(method)
                || "PATCH".equalsIgnoreCase(method)
                || "DELETE".equalsIgnoreCase(method);
    }
}