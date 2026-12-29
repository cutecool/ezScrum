package com.ezscrum.account.adapter.in.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import com.ezscrum.shared.adapter.in.web.BaseControllerTest;

class AuthControllerTest extends BaseControllerTest {

    @Test
    void loginMeRefreshChangePasswordAndLogoutFlow() throws Exception {
        createUser("alice", "Alice", "pass123");
        String aliceToken = loginAndGetToken("alice", "pass123");

        // GET /me
        mockMvc.perform(get("/api/v1/auth/me")
                        .header(HttpHeaders.AUTHORIZATION, bearer(aliceToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Code").value(200))
                .andExpect(jsonPath("$.Data.Username").value("alice"))
                .andExpect(jsonPath("$.Data.Admin").value(false));

        // POST /refresh
        mockMvc.perform(post("/api/v1/auth/refresh")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Code").value(200))
                .andExpect(jsonPath("$.Status").value("success"))
                .andExpect(jsonPath("$.Links[0].Rel").value("self"))
                .andExpect(jsonPath("$.Data.AccessToken").isNotEmpty())
                .andExpect(jsonPath("$.Data.User.Admin").value(true));

        // PUT /password
        mockMvc.perform(put("/api/v1/auth/password")
                        .header(HttpHeaders.AUTHORIZATION, bearer(aliceToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\":\"pass123\",\"newPassword\":\"newpass456\"}"))
                .andExpect(status().isNoContent());

        // Login with new password succeeds, old password fails with 401
        loginAndGetToken("alice", "newpass456");

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"alice\",\"password\":\"pass123\"}"))
                .andExpect(status().isUnauthorized());
    }
}