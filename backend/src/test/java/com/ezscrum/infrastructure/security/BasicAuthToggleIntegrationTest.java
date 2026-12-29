package com.ezscrum.infrastructure.security;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import com.ezscrum.account.adapter.out.persistence.AccountGateway;
import com.ezscrum.shared.adapter.out.persistence.BaseGatewayTest;
import com.ezscrum.account.domain.model.AccountObject;

@AutoConfigureMockMvc
@TestPropertySource(properties = "ezscrum.security.basic-auth-enabled=true")
class BasicAuthToggleIntegrationTest extends BaseGatewayTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AccountGateway accountGateway;

    @BeforeEach
    void setUp() {
        clearAllData();
        AccountObject user = new AccountObject("basicuser")
                .setNickName("Basic User")
                .setEmail("basic@example.com")
                .setPassword("basicpass123")
                .setEnable(true);
        long id = accountGateway.create(user);
        accountGateway.createSystemRole(id, true);
    }

    @Test
    void basicAuthSucceedsWhenEnabledAndRejectsInvalidPassword() throws Exception {
        String validHeader = "Basic " + Base64.getEncoder()
                .encodeToString("basicuser:basicpass123".getBytes(StandardCharsets.UTF_8));
        mockMvc.perform(get("/api/v1/auth/me")
                        .header(HttpHeaders.AUTHORIZATION, validHeader))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Code").value(200))
                .andExpect(jsonPath("$.Status").value("success"))
                .andExpect(jsonPath("$.Data.Username").value("basicuser"))
                .andExpect(jsonPath("$.Data.Admin").value(true))
                .andExpect(jsonPath("$.Links[0].Rel").value("self"));

        String invalidHeader = "Basic " + Base64.getEncoder()
                .encodeToString("basicuser:wrongpass".getBytes(StandardCharsets.UTF_8));
        mockMvc.perform(get("/api/v1/auth/me")
                        .header(HttpHeaders.AUTHORIZATION, invalidHeader))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void openApiExposesBasicAuthSchemeWhenEnabled() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.components.securitySchemes.basicAuth.scheme").value("basic"))
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"));
    }
}
