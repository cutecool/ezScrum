package com.ezscrum.pat.adapter.in.web;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import com.ezscrum.shared.adapter.in.web.BaseControllerTest;

import tools.jackson.databind.JsonNode;

class PatControllerTest extends BaseControllerTest {

    @Test
    void patCrudScopeEnforcementAndRevocationFlow() throws Exception {
        createProject("PatProject");

        // Create read-only PAT
        MvcResult roRes = mockMvc.perform(post("/api/v1/pats")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"CI ReadOnly\",\"scope\":\"read-only\",\"expiresInDays\":30}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.Code").value(201))
                .andExpect(jsonPath("$.Data.Token.Name").value("CI ReadOnly"))
                .andExpect(jsonPath("$.Data.Token.Scope").value("read-only"))
                .andExpect(jsonPath("$.Data.RawToken", startsWith("ezs_pat_")))
                .andReturn();
        JsonNode roData = objectMapper.readTree(roRes.getResponse().getContentAsString()).get("Data");
        long roId = roData.get("Token").get("Id").asLong();
        String roRawToken = roData.get("RawToken").asString();

        // Create read-write PAT
        MvcResult rwRes = mockMvc.perform(post("/api/v1/pats")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"MCP ReadWrite\",\"scope\":\"read-write\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.Data.Token.Scope").value("read-write"))
                .andReturn();
        String rwRawToken = objectMapper.readTree(rwRes.getResponse().getContentAsString())
                .get("Data").get("RawToken").asString();

        // List PATs returns 2 entries without RawToken
        mockMvc.perform(get("/api/v1/pats")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Data", hasSize(2)));

        // Read-only PAT can GET /api/v1/projects via Bearer and X-API-Key
        mockMvc.perform(get("/api/v1/projects")
                        .header(HttpHeaders.AUTHORIZATION, bearer(roRawToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Data", hasSize(1)));

        mockMvc.perform(get("/api/v1/projects")
                        .header("X-API-Key", roRawToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Data", hasSize(1)));

        // Read-only PAT is forbidden on mutating REST endpoint
        mockMvc.perform(post("/api/v1/projects")
                        .header(HttpHeaders.AUTHORIZATION, bearer(roRawToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"BlockedProject\"}"))
                .andExpect(status().isForbidden());

        // Read-write PAT can POST /api/v1/projects
        mockMvc.perform(post("/api/v1/projects")
                        .header(HttpHeaders.AUTHORIZATION, bearer(rwRawToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"PatCreatedProject\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.Data.Name").value("PatCreatedProject"));

        // Revoke read-only PAT -> subsequent request returns 401
        mockMvc.perform(delete("/api/v1/pats/" + roId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/projects")
                        .header(HttpHeaders.AUTHORIZATION, bearer(roRawToken)))
                .andExpect(status().isUnauthorized());
    }
}