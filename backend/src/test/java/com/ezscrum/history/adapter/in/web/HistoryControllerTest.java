package com.ezscrum.history.adapter.in.web;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import com.ezscrum.shared.adapter.in.web.BaseControllerTest;

class HistoryControllerTest extends BaseControllerTest {

    @Test
    void historyEndpointReturnsFormattedStoryAndTaskEntries() throws Exception {
        long projectId = createProject("HistoryProject");
        long storyId = createStory(projectId, "History Story", 5, null);

        MvcResult taskRes = mockMvc.perform(post("/api/v1/projects/" + projectId + "/tasks")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"storyId\":" + storyId + ",\"name\":\"History Task\",\"estimate\":3}"))
                .andExpect(status().isCreated())
                .andReturn();
        long taskId = extractDataId(taskRes);

        mockMvc.perform(get("/api/v1/projects/" + projectId + "/histories")
                        .param("issueType", "STORY")
                        .param("issueId", String.valueOf(storyId))
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Data[0].Description", containsString("Create Story #")));

        mockMvc.perform(get("/api/v1/projects/" + projectId + "/histories")
                        .param("issueType", "TASK")
                        .param("issueId", String.valueOf(taskId))
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Data[0].Description", containsString("Create Task #")));
    }
}