package com.ezscrum.project.adapter.in.web;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import com.ezscrum.shared.adapter.in.web.BaseControllerTest;

class ProjectControllerTest extends BaseControllerTest {

    @Test
    void projectCrudMembersWorkersAvailableAccountsAndScrumRoles() throws Exception {
        long projectId = createProject("DemoProject");

        long zoeId = createUser("zoe", "Zoe", "pass123");
        long bobId = createUser("bob", "Bob", "pass123");
        createUser("freeA", "Free A", "pass123");

        // Non-member sees empty project list
        String bobToken = loginAndGetToken("bob", "pass123");
        mockMvc.perform(get("/api/v1/projects")
                        .header(HttpHeaders.AUTHORIZATION, bearer(bobToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Data", hasSize(0)));

        // Assign zoe & bob as ScrumTeam
        mockMvc.perform(post("/api/v1/projects/" + projectId + "/members")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"accountId\":" + zoeId + ",\"role\":\"ScrumTeam\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/projects/" + projectId + "/members")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"accountId\":" + bobId + ",\"role\":\"ScrumTeam\"}"))
                .andExpect(status().isOk());

        // Workers sorted alphabetically (bob before zoe)
        mockMvc.perform(get("/api/v1/projects/" + projectId + "/workers")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Data", hasSize(2)))
                .andExpect(jsonPath("$.Data[0].Username").value("bob"))
                .andExpect(jsonPath("$.Data[1].Username").value("zoe"));

        // Available accounts excludes bob & zoe, includes freeA & p4admin
        mockMvc.perform(get("/api/v1/projects/" + projectId + "/members/available")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Data", hasSize(2)))
                .andExpect(jsonPath("$.Data[0].Username").value("freeA"))
                .andExpect(jsonPath("$.Data[1].Username").value("p4admin"));

        // Update project
        mockMvc.perform(put("/api/v1/projects/" + projectId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"comment\":\"Updated comment\",\"manager\":\"PM\",\"attachFileSize\":10}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Data.Comment").value("Updated comment"));

        // ScrumRoles list
        mockMvc.perform(get("/api/v1/projects/" + projectId + "/scrum-roles")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Data[0].Role").isNotEmpty());

        // Delete project
        mockMvc.perform(delete("/api/v1/projects/" + projectId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isNoContent());
    }
}