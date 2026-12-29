package com.ezscrum.tag.adapter.in.web;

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

class TagControllerTest extends BaseControllerTest {

    @Test
    void tagCrudFlow() throws Exception {
        long projectId = createProject("TagProject");

        MvcResult createRes = mockMvc.perform(post("/api/v1/projects/" + projectId + "/tags")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Backend\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.Data.Name").value("Backend"))
                .andReturn();
        long tagId = extractDataId(createRes);

        mockMvc.perform(get("/api/v1/projects/" + projectId + "/tags")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Data", hasSize(1)));

        mockMvc.perform(put("/api/v1/projects/" + projectId + "/tags/" + tagId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"CoreBackend\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Data.Name").value("CoreBackend"));

        mockMvc.perform(delete("/api/v1/projects/" + projectId + "/tags/" + tagId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isNoContent());
    }
}