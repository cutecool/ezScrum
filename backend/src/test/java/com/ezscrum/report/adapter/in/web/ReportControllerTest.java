package com.ezscrum.report.adapter.in.web;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MvcResult;

import com.ezscrum.shared.adapter.in.web.BaseControllerTest;

class ReportControllerTest extends BaseControllerTest {

    @Test
    void burndownRemainingWorkScheduleReleaseBurndownAndCsvExportImportFlow() throws Exception {
        long projectId = createProject("ReportProject");
        long devId = createUser("dev1", "Dev One", "pass123");
        long sp1Id = createSprint(projectId, "Sprint 1", "2026-12-01", "2026-12-10");
        long sp2Id = createSprint(projectId, "Sprint 2", "2026-12-11", "2026-12-20");

        long story1Id = createStory(projectId, "Report Story A", 5, sp1Id);
        createStory(projectId, "Report Story B", 8, sp2Id);

        MvcResult taskRes = mockMvc.perform(post("/api/v1/projects/" + projectId + "/tasks")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"storyId\":" + story1Id + ",\"name\":\"Report Task\",\"estimate\":6}"))
                .andExpect(status().isCreated())
                .andReturn();
        long taskId = extractDataId(taskRes);

        mockMvc.perform(post("/api/v1/projects/" + projectId + "/tasks/" + taskId + "/checkout")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"handlerId\":" + devId + ",\"notes\":\"Starting\"}"))
                .andExpect(status().isOk());

        // Sprint Burndown (task)
        mockMvc.perform(get("/api/v1/projects/" + projectId + "/reports/burndown")
                        .param("sprintId", String.valueOf(sp1Id))
                        .param("type", "task")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Data.TotalInitialPoints").value(6.0))
                .andExpect(jsonPath("$.Data.Points").isArray());

        // Remaining Work
        mockMvc.perform(get("/api/v1/projects/" + projectId + "/reports/remaining-work")
                        .param("sprintId", String.valueOf(sp1Id))
                        .param("category", "task")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Data.AssignedCount").value(1))
                .andExpect(jsonPath("$.Data.RemainingWork").value(6.0));

        // Schedule Report
        mockMvc.perform(get("/api/v1/projects/" + projectId + "/reports/schedule")
                        .param("sprintId", String.valueOf(sp1Id))
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Data.Items", hasSize(2)));

        // Release Burndown
        MvcResult relRes = mockMvc.perform(post("/api/v1/projects/" + projectId + "/releases")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Rel 2.0\",\"startDate\":\"2026-12-01\",\"dueDate\":\"2026-12-31\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        long releaseId = extractDataId(relRes);

        mockMvc.perform(get("/api/v1/projects/" + projectId + "/reports/release-burndown")
                        .param("releaseId", String.valueOf(releaseId))
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Data.TotalStoryPoints").value(13.0))
                .andExpect(jsonPath("$.Data.Points", hasSize(3)))
                .andExpect(jsonPath("$.Data.Points[0].Label").value("Start"))
                .andExpect(jsonPath("$.Data.Points[0].IdealPoint").value(13.0))
                .andExpect(jsonPath("$.Data.Points[2].IdealPoint").value(0.0));

        // CSV Export & Import
        mockMvc.perform(get("/api/v1/projects/" + projectId + "/reports/stories/export")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Report Story A")));

        MockMultipartFile csvFile = new MockMultipartFile(
                "file", "import.csv", "text/csv",
                "Name,Estimate,Importance,Value,Notes,HowToDemo\nImported Story,3,80,70,note1,demo1\n"
                        .getBytes(StandardCharsets.UTF_8));
        mockMvc.perform(multipart("/api/v1/projects/" + projectId + "/reports/stories/import")
                        .file(csvFile)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Data.ImportedCount").value(1))
                .andExpect(jsonPath("$.Data.Stories[0].Name").value("Imported Story"));
    }
}