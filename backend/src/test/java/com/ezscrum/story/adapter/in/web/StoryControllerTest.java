package com.ezscrum.story.adapter.in.web;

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

class StoryControllerTest extends BaseControllerTest {

    @Test
    void storyCrudAndTagAssociationFlow() throws Exception {
        long projectId = createProject("StoryProject");

        MvcResult tagRes = mockMvc.perform(post("/api/v1/projects/" + projectId + "/tags")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Backend\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        long tagId = extractDataId(tagRes);

        MvcResult storyRes = mockMvc.perform(post("/api/v1/projects/" + projectId + "/stories")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"As a user I want REST API\",\"estimate\":8,\"importance\":100,\"value\":90,\"tagIds\":[" + tagId + "]}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.Data.Name").value("As a user I want REST API"))
                .andExpect(jsonPath("$.Data.Tags", hasSize(1)))
                .andExpect(jsonPath("$.Data.Tags[0].Name").value("Backend"))
                .andReturn();
        long storyId = extractDataId(storyRes);

        mockMvc.perform(get("/api/v1/projects/" + projectId + "/stories")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Data", hasSize(1)))
                .andExpect(jsonPath("$.Data[0].Tags", hasSize(1)));

        mockMvc.perform(put("/api/v1/projects/" + projectId + "/stories/" + storyId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Updated Story\",\"estimate\":13}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Data.Name").value("Updated Story"))
                .andExpect(jsonPath("$.Data.Estimate").value(13));

        mockMvc.perform(delete("/api/v1/projects/" + projectId + "/stories/" + storyId + "/tags/" + tagId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Data.Tags", hasSize(0)));

        mockMvc.perform(delete("/api/v1/projects/" + projectId + "/stories/" + storyId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isNoContent());
    }
}