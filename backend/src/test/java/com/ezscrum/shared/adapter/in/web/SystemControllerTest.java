package com.ezscrum.shared.adapter.in.web;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

class SystemControllerTest extends BaseControllerTest {

    @Test
    void versionEndpointReturnsUnifiedEnvelope() throws Exception {
        mockMvc.perform(get("/api/v1/system/version"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Code").value(200))
                .andExpect(jsonPath("$.Status").value("success"))
                .andExpect(jsonPath("$.Data.Name").value("ezScrum"))
                .andExpect(jsonPath("$.Data.Version").isNotEmpty())
                .andExpect(jsonPath("$.Data.CopyrightYear").isNotEmpty())
                .andExpect(jsonPath("$.Links[0].Rel").value("self"))
                .andExpect(jsonPath("$.Links[0].Href", containsString("/api/v1/system/version")));
    }
}