package com.ezscrum.shared.adapter.in.web;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.ezscrum.shared.adapter.out.persistence.BaseGatewayTest;

/**
 * Integration test template verifying P3.4 API cross-cutting foundation:
 * system version endpoint, OpenAPI 3 / Swagger UI, RFC 7807 ProblemDetail validation errors, and CORS.
 */
@AutoConfigureMockMvc
class ApiFoundationIntegrationTest extends BaseGatewayTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void systemVersionEndpointReturnsDynamicVersionWithoutAuth() throws Exception {
        mockMvc.perform(get("/api/v1/system/version"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.Code").value(200))
                .andExpect(jsonPath("$.Status").value("success"))
                .andExpect(jsonPath("$.Data.Name").value("ezScrum"))
                .andExpect(jsonPath("$.Data.Version").value("2.0.0-beta.2"))
                .andExpect(jsonPath("$.Data.CopyrightYear").value("2009-2026"))
                .andExpect(jsonPath("$.Links[0].Rel").value("self"))
                .andExpect(jsonPath("$.Links[0].Href").value(containsString("/api/v1/system/version")));
    }

    @Test
    void openApiDocsAndSwaggerUiAreAccessible() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openapi").value(containsString("3.")))
                .andExpect(jsonPath("$.info.title").value("ezScrum REST API"))
                .andExpect(jsonPath("$.info.version").value("2.0.0-beta.2"))
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"))
                .andExpect(jsonPath("$.paths['/api/v1/system/version'].get").exists())
                .andExpect(jsonPath("$.paths['/api/v1/auth/login'].post").exists());

        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Swagger UI")));
    }

    @Test
    void validationAndMalformedJsonReturnRfc7807ProblemDetail() throws Exception {
        // Blank fields -> 400 ProblemDetail with field errors
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"\",\"password\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Bad Request"))
                .andExpect(jsonPath("$.detail").value("Validation failed"))
                .andExpect(jsonPath("$.errors.username").value("username is required"))
                .andExpect(jsonPath("$.errors.password").value("password is required"));

        // Malformed JSON -> 400 ProblemDetail
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid-json"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value("Malformed JSON request body"));
    }

    @Test
    void corsPreflightAllowsConfiguredReactDevOrigin() throws Exception {
        mockMvc.perform(options("/api/v1/system/version")
                        .header(HttpHeaders.ORIGIN, "http://localhost:5173")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:5173"))
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS, "true"));
    }
}
