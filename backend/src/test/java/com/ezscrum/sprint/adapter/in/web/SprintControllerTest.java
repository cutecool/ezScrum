package com.ezscrum.sprint.adapter.in.web;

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

class SprintControllerTest extends BaseControllerTest {

    @Test
    void sprintCrudMoveAndStoryAssignmentFlow() throws Exception {
        long projectId = createProject("SprintProject");

        long sp1Id = createSprint(projectId, "Sprint One", "2026-12-01", "2026-12-10");
        long sp2Id = createSprint(projectId, "Sprint Two", "2026-12-11", "2026-12-20");

        // List sprints (descending order)
        mockMvc.perform(get("/api/v1/projects/" + projectId + "/sprints")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Data", hasSize(2)))
                .andExpect(jsonPath("$.Data[0].ReleaseId").value(0));

        // Move sprint #1 -> #2
        mockMvc.perform(put("/api/v1/projects/" + projectId + "/sprints/move")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"oldSprintId\":1,\"newSprintId\":2}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Data[0].Id").value(sp1Id))
                .andExpect(jsonPath("$.Data[0].SprintId").value(2))
                .andExpect(jsonPath("$.Data[1].Id").value(sp2Id))
                .andExpect(jsonPath("$.Data[1].SprintId").value(1));

        // Assign & drop story
        long storyId = createStory(projectId, "Sprint Story", 5, null);
        mockMvc.perform(post("/api/v1/projects/" + projectId + "/sprints/" + sp1Id + "/stories/" + storyId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Data.SprintId").value(sp1Id));

        mockMvc.perform(delete("/api/v1/projects/" + projectId + "/sprints/" + sp1Id + "/stories/" + storyId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Data.SprintId").doesNotExist());

        // Delete sprint
        mockMvc.perform(delete("/api/v1/projects/" + projectId + "/sprints/" + sp2Id)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isNoContent());
    }
}