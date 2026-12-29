package com.ezscrum.unplanned.adapter.in.web;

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

class UnplannedControllerTest extends BaseControllerTest {

    @Test
    void unplannedCrudFlow() throws Exception {
        long projectId = createProject("UnplannedProject");
        long devId = createUser("dev1", "Dev One", "pass123");
        long sprintId = createSprint(projectId, "Unplanned Sprint", "2026-12-15", "2026-12-28");

        MvcResult createRes = mockMvc.perform(post("/api/v1/projects/" + projectId + "/unplanned")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sprintId\":" + sprintId + ",\"name\":\"Fix prod alert\",\"handlerId\":" + devId + ",\"estimation\":2}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.Data.HandlerName").value("dev1"))
                .andReturn();
        long unplannedId = extractDataId(createRes);

        mockMvc.perform(get("/api/v1/projects/" + projectId + "/unplanned")
                        .param("sprintId", String.valueOf(sprintId))
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Data", hasSize(1)));

        mockMvc.perform(put("/api/v1/projects/" + projectId + "/unplanned/" + unplannedId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Fix prod alert updated\",\"actual\":3}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Data.Name").value("Fix prod alert updated"))
                .andExpect(jsonPath("$.Data.Actual").value(3));

        mockMvc.perform(delete("/api/v1/projects/" + projectId + "/unplanned/" + unplannedId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isNoContent());
    }
}