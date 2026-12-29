package com.ezscrum.retrospective.adapter.in.web;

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
import org.springframework.test.web.servlet.MvcResult;

import com.ezscrum.shared.adapter.in.web.BaseControllerTest;

class RetrospectiveControllerTest extends BaseControllerTest {

    @Test
    void retrospectiveCrudFlow() throws Exception {
        long projectId = createProject("RetroProject");
        long sprintId = createSprint(projectId, "Retro Sprint", "2026-12-15", "2026-12-28");

        MvcResult createRes = mockMvc.perform(post("/api/v1/projects/" + projectId + "/retrospectives")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sprintId\":" + sprintId + ",\"name\":\"Clean architecture\",\"type\":\"Good\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.Data.Type").value("Good"))
                .andReturn();
        long retroId = extractDataId(createRes);

        mockMvc.perform(get("/api/v1/projects/" + projectId + "/retrospectives")
                        .param("sprintId", String.valueOf(sprintId))
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Data", hasSize(1)));

        mockMvc.perform(put("/api/v1/projects/" + projectId + "/retrospectives/" + retroId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Clean architecture updated\",\"status\":\"closed\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Data.Name").value("Clean architecture updated"))
                .andExpect(jsonPath("$.Data.Status").value("closed"));

        mockMvc.perform(delete("/api/v1/projects/" + projectId + "/retrospectives/" + retroId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isNoContent());
    }
}