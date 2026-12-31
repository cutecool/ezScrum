package com.ezscrum.mcp.adapter.in.mcp;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import com.ezscrum.shared.adapter.in.web.BaseControllerTest;

import tools.jackson.databind.JsonNode;

class McpServerIntegrationTest extends BaseControllerTest {

    private static final String MCP_ENDPOINT = "/api/mcp";
    private static final String MCP_ACCEPT = "application/json, text/event-stream";

    @Test
    void unauthenticatedMcpRequestReturns401() throws Exception {
        mockMvc.perform(post(MCP_ENDPOINT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MCP_ACCEPT)
                        .content(initializeRequest()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void streamableHttpInitializeToolsResourcesPromptsAndSecurityEnforcement() throws Exception {
        long projectId = createProject("McpProject");
        long sprintId = createSprint(projectId, "MCP Sprint 1", "2026-12-20", "2027-01-02");

        // Create admin read-write PAT and read-only PAT
        String rwPat = createPat(adminToken, "MCP RW", "read-write");
        String roPat = createPat(adminToken, "MCP RO", "read-only");

        // Create non-member user with read-write PAT
        createUser("outsider", "Outsider", "pass123");
        String outsiderJwt = loginAndGetToken("outsider", "pass123");
        String outsiderPat = createPat(outsiderJwt, "Outsider RW", "read-write");

        // 1. Initialize MCP session with RW PAT
        String sessionId = initializeMcpSession(rwPat);
        assertThat(sessionId).isNotBlank();

        // 2. tools/list contains all 11 Scrum tools
        JsonNode toolsResult = callMcp(rwPat, sessionId,
                "{\"jsonrpc\":\"2.0\",\"id\":2,\"method\":\"tools/list\",\"params\":{}}");
        String toolsJson = toolsResult.toString();
        assertThat(toolsJson).contains(
                "list_projects", "get_current_sprint", "search_stories", "get_taskboard",
                "get_burndown_data", "get_issue_history", "create_story", "create_task",
                "checkout_task", "update_task_remains", "add_retrospective");

        // 3. Call write tools: create_story -> create_task -> checkout_task -> update_task_remains -> add_retrospective
        JsonNode createStoryResp = callMcp(rwPat, sessionId,
                "{\"jsonrpc\":\"2.0\",\"id\":3,\"method\":\"tools/call\",\"params\":{\"name\":\"create_story\","
                        + "\"arguments\":{\"projectId\":" + projectId + ",\"name\":\"MCP Story\",\"estimate\":5,\"sprintId\":" + sprintId + "}}}");
        assertThat(createStoryResp.path("result").path("isError").asBoolean(false)).isFalse();
        String storyPayloadText = extractToolText(createStoryResp);
        long storyId = objectMapper.readTree(storyPayloadText).get("id").asLong();

        JsonNode createTaskResp = callMcp(rwPat, sessionId,
                "{\"jsonrpc\":\"2.0\",\"id\":4,\"method\":\"tools/call\",\"params\":{\"name\":\"create_task\","
                        + "\"arguments\":{\"projectId\":" + projectId + ",\"storyId\":" + storyId + ",\"name\":\"MCP Task\",\"estimate\":4.0}}}");
        assertThat(createTaskResp.path("result").path("isError").asBoolean(false)).isFalse();
        long taskId = objectMapper.readTree(extractToolText(createTaskResp)).get("id").asLong();

        JsonNode checkoutResp = callMcp(rwPat, sessionId,
                "{\"jsonrpc\":\"2.0\",\"id\":5,\"method\":\"tools/call\",\"params\":{\"name\":\"checkout_task\","
                        + "\"arguments\":{\"projectId\":" + projectId + ",\"taskId\":" + taskId + ",\"notes\":\"Picked up by AI\"}}}");
        assertThat(extractToolText(checkoutResp)).contains("CHECKOUT");

        JsonNode remainsResp = callMcp(rwPat, sessionId,
                "{\"jsonrpc\":\"2.0\",\"id\":6,\"method\":\"tools/call\",\"params\":{\"name\":\"update_task_remains\","
                        + "\"arguments\":{\"projectId\":" + projectId + ",\"taskId\":" + taskId + ",\"remains\":1.5,\"notes\":\"Halfway\"}}}");
        assertThat(extractToolText(remainsResp)).contains("1.5");

        JsonNode retroResp = callMcp(rwPat, sessionId,
                "{\"jsonrpc\":\"2.0\",\"id\":7,\"method\":\"tools/call\",\"params\":{\"name\":\"add_retrospective\","
                        + "\"arguments\":{\"projectId\":" + projectId + ",\"sprintId\":" + sprintId + ",\"name\":\"MCP works great\",\"type\":\"Good\"}}}");
        assertThat(extractToolText(retroResp)).contains("MCP works great");

        // 4. Call read tools: get_taskboard, get_burndown_data, get_issue_history
        JsonNode boardResp = callMcp(rwPat, sessionId,
                "{\"jsonrpc\":\"2.0\",\"id\":8,\"method\":\"tools/call\",\"params\":{\"name\":\"get_taskboard\","
                        + "\"arguments\":{\"projectId\":" + projectId + "}}}");
        assertThat(extractToolText(boardResp)).contains("MCP Story").contains("MCP Task");

        JsonNode historyResp = callMcp(rwPat, sessionId,
                "{\"jsonrpc\":\"2.0\",\"id\":9,\"method\":\"tools/call\",\"params\":{\"name\":\"get_issue_history\","
                        + "\"arguments\":{\"projectId\":" + projectId + ",\"issueType\":\"TASK\",\"issueId\":" + taskId + "}}}");
        assertThat(extractToolText(historyResp)).contains("Create Task #");

        // 5. Read MCP Resource: ezscrum://projects/{projectId}/summary
        JsonNode resourceResp = callMcp(rwPat, sessionId,
                "{\"jsonrpc\":\"2.0\",\"id\":10,\"method\":\"resources/read\",\"params\":{\"uri\":\"ezscrum://projects/" + projectId + "/summary\"}}");
        assertThat(resourceResp.toString()).contains("McpProject").contains("MCP Sprint 1");

        // 6. Get MCP Prompt: daily_standup_summary
        JsonNode promptResp = callMcp(rwPat, sessionId,
                "{\"jsonrpc\":\"2.0\",\"id\":11,\"method\":\"prompts/get\",\"params\":{\"name\":\"daily_standup_summary\",\"arguments\":{\"projectId\":\"" + projectId + "\"}}}");
        assertThat(promptResp.toString()).contains("get_taskboard").contains("get_burndown_data");

        // 7. Read-only PAT can call read tool (list_projects) but is denied on write tool (create_story)
        String roSession = initializeMcpSession(roPat);
        JsonNode roReadResp = callMcp(roPat, roSession,
                "{\"jsonrpc\":\"2.0\",\"id\":12,\"method\":\"tools/call\",\"params\":{\"name\":\"list_projects\",\"arguments\":{}}}");
        assertThat(roReadResp.path("result").path("isError").asBoolean(false)).isFalse();
        assertThat(extractToolText(roReadResp)).contains("McpProject");

        JsonNode roWriteResp = callMcp(roPat, roSession,
                "{\"jsonrpc\":\"2.0\",\"id\":13,\"method\":\"tools/call\",\"params\":{\"name\":\"create_story\","
                        + "\"arguments\":{\"projectId\":" + projectId + ",\"name\":\"Should Fail\"}}}");
        assertThat(isMcpError(roWriteResp)).isTrue();

        // 8. Outsider (non-member) cannot access McpProject via MCP
        String outsiderSession = initializeMcpSession(outsiderPat);
        JsonNode outsiderResp = callMcp(outsiderPat, outsiderSession,
                "{\"jsonrpc\":\"2.0\",\"id\":14,\"method\":\"tools/call\",\"params\":{\"name\":\"get_current_sprint\","
                        + "\"arguments\":{\"projectId\":" + projectId + "}}}");
        assertThat(isMcpError(outsiderResp)).isTrue();
    }

    @Test
    void nonAdminProjectMemberCanUseTaskBoardTools() throws Exception {
        long projectId = createProject("MemberMcpProject");
        long sprintId = createSprint(projectId, "Member Sprint 1", "2026-12-20", "2027-01-02");
        long storyId = createStory(projectId, "Member Story", 5, sprintId);

        long devId = createUser("dev_mcp", "Dev MCP", "pass123");
        mockMvc.perform(post("/api/v1/projects/" + projectId + "/members")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"accountId\":" + devId + ",\"role\":\"ScrumTeam\"}"))
                .andExpect(status().isOk());

        MvcResult taskRes = mockMvc.perform(post("/api/v1/projects/" + projectId + "/tasks")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"storyId\":" + storyId + ",\"name\":\"Member Task\",\"estimate\":4}"))
                .andExpect(status().isCreated())
                .andReturn();
        long taskId = extractDataId(taskRes);

        String devJwt = loginAndGetToken("dev_mcp", "pass123");
        String devPat = createPat(devJwt, "Dev MCP RW", "read-write");
        String devSession = initializeMcpSession(devPat);

        JsonNode boardResp = callMcp(devPat, devSession,
                "{\"jsonrpc\":\"2.0\",\"id\":2,\"method\":\"tools/call\",\"params\":{\"name\":\"get_taskboard\","
                        + "\"arguments\":{\"projectId\":" + projectId + "}}}");
        assertThat(isMcpError(boardResp)).isFalse();
        assertThat(extractToolText(boardResp)).contains("Member Story").contains("Member Task");

        JsonNode checkoutResp = callMcp(devPat, devSession,
                "{\"jsonrpc\":\"2.0\",\"id\":3,\"method\":\"tools/call\",\"params\":{\"name\":\"checkout_task\","
                        + "\"arguments\":{\"projectId\":" + projectId + ",\"taskId\":" + taskId + ",\"notes\":\"Dev checkout\"}}}");
        assertThat(isMcpError(checkoutResp)).isFalse();
        assertThat(extractToolText(checkoutResp)).contains("CHECKOUT");

        JsonNode remainsResp = callMcp(devPat, devSession,
                "{\"jsonrpc\":\"2.0\",\"id\":4,\"method\":\"tools/call\",\"params\":{\"name\":\"update_task_remains\","
                        + "\"arguments\":{\"projectId\":" + projectId + ",\"taskId\":" + taskId + ",\"remains\":2.0,\"notes\":\"In progress\"}}}");
        assertThat(isMcpError(remainsResp)).isFalse();
        assertThat(extractToolText(remainsResp)).contains("2.0");
    }

    private String createPat(String jwt, String name, String scope) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/pats")
                        .header(HttpHeaders.AUTHORIZATION, bearer(jwt))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"" + name + "\",\"scope\":\"" + scope + "\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString())
                .get("Data").get("RawToken").asString();
    }

    private String initializeMcpSession(String pat) throws Exception {
        MvcResult initRes = mockMvc.perform(post(MCP_ENDPOINT)
                        .header(HttpHeaders.AUTHORIZATION, bearer(pat))
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MCP_ACCEPT)
                        .content(initializeRequest()))
                .andExpect(status().isOk())
                .andReturn();
        String sessionId = initRes.getResponse().getHeader("Mcp-Session-Id");
        JsonNode body = parseMcpBody(initRes.getResponse().getContentAsString());
        assertThat(body.path("result").path("serverInfo").path("name").asString()).isEqualTo("ezscrum-mcp-server");

        // Send notifications/initialized
        mockMvc.perform(post(MCP_ENDPOINT)
                        .header(HttpHeaders.AUTHORIZATION, bearer(pat))
                        .header("Mcp-Session-Id", sessionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MCP_ACCEPT)
                        .content("{\"jsonrpc\":\"2.0\",\"method\":\"notifications/initialized\"}"))
                .andExpect(status().isAccepted());
        return sessionId;
    }

    private JsonNode callMcp(String pat, String sessionId, String jsonRpcBody) throws Exception {
        MvcResult res = mockMvc.perform(post(MCP_ENDPOINT)
                        .header(HttpHeaders.AUTHORIZATION, bearer(pat))
                        .header("Mcp-Session-Id", sessionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MCP_ACCEPT)
                        .content(jsonRpcBody))
                .andExpect(status().isOk())
                .andReturn();
        return parseMcpBody(res.getResponse().getContentAsString());
    }

    private JsonNode parseMcpBody(String raw) {
        String trimmed = raw.trim();
        if (trimmed.startsWith("{")) {
            return objectMapper.readTree(trimmed);
        }
        // Parse SSE event stream ("data:{...}")
        for (String line : trimmed.split("\\r?\\n")) {
            if (line.startsWith("data:")) {
                String data = line.substring(5).trim();
                if (!data.isEmpty()) {
                    return objectMapper.readTree(data);
                }
            }
        }
        throw new IllegalStateException("Unable to parse MCP response: " + raw);
    }

    private static String extractToolText(JsonNode resp) {
        return resp.path("result").path("content").path(0).path("text").asString("");
    }

    private static boolean isMcpError(JsonNode resp) {
        return resp.has("error") || resp.path("result").path("isError").asBoolean(false);
    }

    private static String initializeRequest() {
        return "{\"jsonrpc\":\"2.0\",\"id\":1,\"method\":\"initialize\",\"params\":{"
                + "\"protocolVersion\":\"2025-03-26\","
                + "\"capabilities\":{},"
                + "\"clientInfo\":{\"name\":\"ezscrum-test-client\",\"version\":\"1.0.0\"}}}";
    }
}