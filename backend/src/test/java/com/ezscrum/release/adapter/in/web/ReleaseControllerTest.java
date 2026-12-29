package com.ezscrum.release.adapter.in.web;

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

class ReleaseControllerTest extends BaseControllerTest {

    @Test
    void releaseCrudAndReleaseStoriesFlow() throws Exception {
        long projectId = createProject("ReleaseProject");
        long sp1Id = createSprint(projectId, "Sprint 1", "2026-12-01", "2026-12-10");
        long sp2Id = createSprint(projectId, "Sprint 2", "2026-12-11", "2026-12-20");
        createStory(projectId, "Release Story A", 5, sp1Id);
        createStory(projectId, "Release Story B", 8, sp2Id);

        MvcResult relRes = mockMvc.perform(post("/api/v1/projects/" + projectId + "/releases")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Rel 2.0\",\"description\":\"P4 Release\",\"startDate\":\"2026-12-01\",\"dueDate\":\"2026-12-31\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.Data.SprintIds", hasSize(2)))
                .andReturn();
        long releaseId = extractDataId(relRes);

        mockMvc.perform(get("/api/v1/projects/" + projectId + "/releases/" + releaseId + "/stories")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Data", hasSize(2)));

        mockMvc.perform(put("/api/v1/projects/" + projectId + "/releases/" + releaseId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Rel 2.0 Updated\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Data.Name").value("Rel 2.0 Updated"));

        mockMvc.perform(delete("/api/v1/projects/" + projectId + "/releases/" + releaseId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isNoContent());
    }
}