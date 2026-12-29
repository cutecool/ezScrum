package com.ezscrum.account.adapter.in.web;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import com.ezscrum.shared.adapter.in.web.BaseControllerTest;

class AccountControllerTest extends BaseControllerTest {

    @Test
    void accountCrudConflictAndAdminAuthorization() throws Exception {
        // Create regular user
        MvcResult createRes = mockMvc.perform(post("/api/v1/accounts")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"alice\",\"nickName\":\"Alice\",\"email\":\"alice@test.com\",\"password\":\"pass123\",\"enable\":true,\"admin\":false}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.Code").value(201))
                .andExpect(jsonPath("$.Status").value("success"))
                .andExpect(jsonPath("$.Links[0].Rel").value("self"))
                .andExpect(jsonPath("$.Links[0].Href", containsString("/api/v1/accounts/")))
                .andExpect(jsonPath("$.Data.Username").value("alice"))
                .andExpect(jsonPath("$.Data.Admin").value(false))
                .andReturn();
        long aliceId = extractDataId(createRes);

        // Duplicate username -> 409 Conflict
        mockMvc.perform(post("/api/v1/accounts")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"alice\",\"password\":\"pass123\"}"))
                .andExpect(status().isConflict());

        // Non-admin cannot access /api/v1/accounts
        String aliceToken = loginAndGetToken("alice", "pass123");
        mockMvc.perform(get("/api/v1/accounts")
                        .header(HttpHeaders.AUTHORIZATION, bearer(aliceToken)))
                .andExpect(status().isForbidden());

        // Admin lists & gets alice
        mockMvc.perform(get("/api/v1/accounts/" + aliceId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Data.Username").value("alice"));

        // Admin updates & deletes alice
        mockMvc.perform(put("/api/v1/accounts/" + aliceId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nickName\":\"Alice Updated\",\"enable\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Data.NickName").value("Alice Updated"));

        mockMvc.perform(delete("/api/v1/accounts/" + aliceId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isNoContent());
    }
}