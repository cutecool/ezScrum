package com.ezscrum.task.adapter.in.web;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import com.ezscrum.shared.adapter.in.web.BaseControllerTest;

class TaskBoardControllerTest extends BaseControllerTest {

    @Test
    void taskBoardReturnsSprintStoryRowsAndColumns() throws Exception {
        long projectId = createProject("TaskBoardProject");
        long devId = createUser("dev1", "Dev One", "pass123");
        mockMvc.perform(post("/api/v1/projects/" + projectId + "/members")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"accountId\":" + devId + ",\"role\":\"ScrumTeam\"}"))
                .andExpect(status().isOk());

        long sprintId = createSprint(projectId, "Board Sprint", "2026-12-15", "2026-12-28");
        long storyId = createStory(projectId, "Board Story", 5, sprintId);

        MvcResult taskRes = mockMvc.perform(post("/api/v1/projects/" + projectId + "/tasks")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"storyId\":" + storyId + ",\"name\":\"Board Task\",\"estimate\":4}"))
                .andExpect(status().isCreated())
                .andReturn();
        long taskId = extractDataId(taskRes);

        mockMvc.perform(post("/api/v1/projects/" + projectId + "/tasks/" + taskId + "/checkout")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"handlerId\":" + devId + ",\"notes\":\"Working\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/projects/" + projectId + "/taskboard")
                        .param("sprintId", String.valueOf(sprintId))
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Data.Sprint.ReleaseId").value(0))
                .andExpect(jsonPath("$.Data.Handlers", hasSize(1)))
                .andExpect(jsonPath("$.Data.Rows", hasSize(1)))
                .andExpect(jsonPath("$.Data.Rows[0].CheckedOut", hasSize(1)));
    }
}