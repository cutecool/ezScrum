package com.ezscrum.task.adapter.in.web;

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

class TaskControllerTest extends BaseControllerTest {

    @Test
    void taskCrudCheckoutDoneReopenResetAndDeleteFlow() throws Exception {
        long projectId = createProject("TaskProject");
        long devId = createUser("dev1", "Dev One", "pass123");
        long storyId = createStory(projectId, "Task Story", 5, null);

        MvcResult taskRes = mockMvc.perform(post("/api/v1/projects/" + projectId + "/tasks")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"storyId\":" + storyId + ",\"name\":\"Build controller\",\"estimate\":6}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.Data.Remains").value(6.0))
                .andReturn();
        long taskId = extractDataId(taskRes);

        // Check out
        mockMvc.perform(post("/api/v1/projects/" + projectId + "/tasks/" + taskId + "/checkout")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"handlerId\":" + devId + ",\"notes\":\"Starting work\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Data.Status").value("CHECKOUT"))
                .andExpect(jsonPath("$.Data.HandlerName").value("dev1"));

        // Done
        mockMvc.perform(post("/api/v1/projects/" + projectId + "/tasks/" + taskId + "/done")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"actual\":5.0,\"notes\":\"Finished\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Data.Status").value("DONE"))
                .andExpect(jsonPath("$.Data.Remains").value(0.0));

        // Reopen
        mockMvc.perform(post("/api/v1/projects/" + projectId + "/tasks/" + taskId + "/reopen")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"remains\":2.0,\"notes\":\"Reopened\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Data.Status").value("CHECKOUT"))
                .andExpect(jsonPath("$.Data.Remains").value(2.0));

        // Reset
        mockMvc.perform(post("/api/v1/projects/" + projectId + "/tasks/" + taskId + "/reset")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"notes\":\"Reset\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Data.Status").value("UNCHECK"));

        // Get & Delete
        mockMvc.perform(get("/api/v1/projects/" + projectId + "/tasks/" + taskId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Data.Name").value("Build controller"));

        mockMvc.perform(delete("/api/v1/projects/" + projectId + "/tasks/" + taskId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isNoContent());
    }
}