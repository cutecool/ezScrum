package com.ezscrum.attachfile.adapter.in.web;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MvcResult;

import com.ezscrum.shared.adapter.in.web.BaseControllerTest;

class AttachFileControllerTest extends BaseControllerTest {

    @Test
    void uploadListDownloadAndDeleteAttachmentFlow() throws Exception {
        long projectId = createProject("AttachProject");
        long storyId = createStory(projectId, "Story with attachment", 5, null);

        MockMultipartFile file = new MockMultipartFile(
                "file", "spec.txt", MediaType.TEXT_PLAIN_VALUE, "hello ezScrum v2".getBytes(StandardCharsets.UTF_8));
        MvcResult uploadRes = mockMvc.perform(multipart("/api/v1/projects/" + projectId + "/attach-files")
                        .file(file)
                        .param("issueType", "STORY")
                        .param("issueId", String.valueOf(storyId))
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.Data.FileName").value("spec.txt"))
                .andReturn();
        long attachId = extractDataId(uploadRes);

        mockMvc.perform(get("/api/v1/projects/" + projectId + "/attach-files")
                        .param("issueType", "STORY")
                        .param("issueId", String.valueOf(storyId))
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Data", hasSize(1)));

        mockMvc.perform(get("/api/v1/projects/" + projectId + "/attach-files/" + attachId + "/download")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, containsString("spec.txt")))
                .andExpect(content().bytes("hello ezScrum v2".getBytes(StandardCharsets.UTF_8)));

        mockMvc.perform(delete("/api/v1/projects/" + projectId + "/attach-files/" + attachId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isNoContent());
    }
}