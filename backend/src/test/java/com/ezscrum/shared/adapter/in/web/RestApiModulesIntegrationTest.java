package com.ezscrum.shared.adapter.in.web;

import com.ezscrum.account.adapter.in.web.AccountController;
import com.ezscrum.shared.domain.enums.IssueType;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.ezscrum.account.adapter.out.persistence.AccountGateway;
import com.ezscrum.shared.adapter.out.persistence.BaseGatewayTest;
import com.ezscrum.account.domain.model.AccountObject;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@AutoConfigureMockMvc
class RestApiModulesIntegrationTest extends BaseGatewayTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AccountGateway accountGateway;

    @Autowired
    private ObjectMapper objectMapper;

    private String adminToken;

    @BeforeEach
    void setUpAdmin() throws Exception {
        clearAllData();
        AccountObject admin = new AccountObject("p4admin")
                .setNickName("P4 Admin")
                .setEmail("p4admin@example.com")
                .setPassword("secret123")
                .setEnable(true);
        long adminId = accountGateway.create(admin);
        accountGateway.createSystemRole(adminId, true);
        adminToken = loginAndGetToken("p4admin", "secret123");
    }

    @Test
    void p41AuthAndAccountCrudAndRoleAuthorization() throws Exception {
        // Refresh token
        mockMvc.perform(post("/api/v1/auth/refresh")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Code").value(200)).andExpect(jsonPath("$.Status").value("success")).andExpect(jsonPath("$.Links[0].Rel").value("self")).andExpect(jsonPath("$.Data.AccessToken").isNotEmpty())
                .andExpect(jsonPath("$.Data.User.Admin").value(true));

        // Create regular user via AccountController
        MvcResult createRes = mockMvc.perform(post("/api/v1/accounts")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"alice\",\"nickName\":\"Alice\",\"email\":\"alice@test.com\",\"password\":\"pass123\",\"enable\":true,\"admin\":false}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.Code").value(201)).andExpect(jsonPath("$.Status").value("success")).andExpect(jsonPath("$.Links[0].Rel").value("self")).andExpect(jsonPath("$.Links[0].Href", containsString("/api/v1/accounts/"))).andExpect(jsonPath("$.Data.Username").value("alice"))
                .andExpect(jsonPath("$.Data.Admin").value(false))
                .andReturn();
        long aliceId = objectMapper.readTree(createRes.getResponse().getContentAsString()).get("Data").get("Id").asLong();

        // Duplicate username -> 409 Conflict
        mockMvc.perform(post("/api/v1/accounts")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"alice\",\"password\":\"pass123\"}"))
                .andExpect(status().isConflict());

        // Non-admin cannot access /api/v1/accounts
        String aliceToken = loginAndGetToken("alice", "pass123");
        mockMvc.perform(get("/api/v1/accounts")
                        .header(HttpHeaders.AUTHORIZATION, bearer(aliceToken)))
                .andExpect(status().isForbidden());

        // Alice changes own password and logs in with new password
        mockMvc.perform(put("/api/v1/auth/password")
                        .header(HttpHeaders.AUTHORIZATION, bearer(aliceToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\":\"pass123\",\"newPassword\":\"newpass456\"}"))
                .andExpect(status().isNoContent());
        loginAndGetToken("alice", "newpass456");

        // Admin updates & deletes alice
        mockMvc.perform(put("/api/v1/accounts/" + aliceId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nickName\":\"Alice Updated\",\"enable\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Data.NickName").value("Alice Updated"));

        mockMvc.perform(delete("/api/v1/accounts/" + aliceId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isNoContent());
    }

    @Test
    void p42ProjectMembersAndScrumRolesFlow() throws Exception {
        long projectId = createProject("DemoProject");

        // Create two team users (unsorted order)
        long zoeId = createUser("zoe", "Zoe", "pass123");
        long bobId = createUser("bob", "Bob", "pass123");

        // Non-member sees empty project list
        String bobToken = loginAndGetToken("bob", "pass123");
        mockMvc.perform(get("/api/v1/projects")
                        .header(HttpHeaders.AUTHORIZATION, bearer(bobToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Data", hasSize(0)));

        // Assign zoe & bob as ScrumTeam
        mockMvc.perform(post("/api/v1/projects/" + projectId + "/members")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"accountId\":" + zoeId + ",\"role\":\"ScrumTeam\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/projects/" + projectId + "/members")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"accountId\":" + bobId + ",\"role\":\"ScrumTeam\"}"))
                .andExpect(status().isOk());

        // Workers list sorted alphabetically by displayName (bob before zoe)
        mockMvc.perform(get("/api/v1/projects/" + projectId + "/workers")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Data", hasSize(2)))
                .andExpect(jsonPath("$.Data[0].Username").value("bob"))
                .andExpect(jsonPath("$.Data[1].Username").value("zoe"));

        // ScrumRoles list & update
        mockMvc.perform(get("/api/v1/projects/" + projectId + "/scrum-roles")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Data[0].Role").isNotEmpty());
    }

    @Test
    void p43StoryTagAndAttachFileStreamingFlow() throws Exception {
        long projectId = createProject("BacklogProject");

        // Create tag
        MvcResult tagRes = mockMvc.perform(post("/api/v1/projects/" + projectId + "/tags")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Backend\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.Data.Name").value("Backend"))
                .andReturn();
        long tagId = objectMapper.readTree(tagRes.getResponse().getContentAsString()).get("Data").get("Id").asLong();

        // Create story with tag
        MvcResult storyRes = mockMvc.perform(post("/api/v1/projects/" + projectId + "/stories")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"As a user I want REST API\",\"estimate\":8,\"importance\":100,\"value\":90,\"tagIds\":[" + tagId + "]}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.Data.Name").value("As a user I want REST API"))
                .andExpect(jsonPath("$.Data.Tags", hasSize(1)))
                .andExpect(jsonPath("$.Data.Tags[0].Name").value("Backend"))
                .andReturn();
        long storyId = objectMapper.readTree(storyRes.getResponse().getContentAsString()).get("Data").get("Id").asLong();

        // Upload attachment & download stream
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
        long attachId = objectMapper.readTree(uploadRes.getResponse().getContentAsString()).get("Data").get("Id").asLong();

        mockMvc.perform(get("/api/v1/projects/" + projectId + "/attach-files/" + attachId + "/download")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, containsString("spec.txt")))
                .andExpect(content().bytes("hello ezScrum v2".getBytes(StandardCharsets.UTF_8)));

        // Product backlog batch list includes tag & attachFile metadata
        mockMvc.perform(get("/api/v1/projects/" + projectId + "/stories")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Data", hasSize(1)))
                .andExpect(jsonPath("$.Data[0].Tags", hasSize(1)))
                .andExpect(jsonPath("$.Data[0].AttachFiles", hasSize(1)));
    }

    @Test
    void p44P45P46SprintTaskBoardReleaseUnplannedRetroAndReportsFlow() throws Exception {
        long projectId = createProject("FullScrumProject");
        long devId = createUser("dev1", "Dev One", "pass123");
        mockMvc.perform(post("/api/v1/projects/" + projectId + "/members")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"accountId\":" + devId + ",\"role\":\"ScrumTeam\"}"))
                .andExpect(status().isOk());

        // Create sprint
        MvcResult sprintRes = mockMvc.perform(post("/api/v1/projects/" + projectId + "/sprints")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"goal\":\"Deliver P4 REST API\",\"interval\":2,\"members\":3,\"availableHours\":80,\"focusFactor\":80,\"startDate\":\"2026-12-15\",\"endDate\":\"2026-12-28\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.Data.ReleaseId").value(0))
                .andReturn();
        long sprintId = objectMapper.readTree(sprintRes.getResponse().getContentAsString()).get("Data").get("Id").asLong();

        // Create story & assign to sprint
        MvcResult storyRes = mockMvc.perform(post("/api/v1/projects/" + projectId + "/stories")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Implement TaskBoard API\",\"estimate\":5,\"sprintId\":" + sprintId + "}"))
                .andExpect(status().isCreated())
                .andReturn();
        long storyId = objectMapper.readTree(storyRes.getResponse().getContentAsString()).get("Data").get("Id").asLong();

        // Create task -> checkout -> done
        MvcResult taskRes = mockMvc.perform(post("/api/v1/projects/" + projectId + "/tasks")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"storyId\":" + storyId + ",\"name\":\"Build controller\",\"estimate\":6}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.Data.Remains").value(6.0))
                .andReturn();
        long taskId = objectMapper.readTree(taskRes.getResponse().getContentAsString()).get("Data").get("Id").asLong();

        mockMvc.perform(post("/api/v1/projects/" + projectId + "/tasks/" + taskId + "/checkout")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"handlerId\":" + devId + ",\"notes\":\"Starting work\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Data.Status").value("CHECKOUT"))
                .andExpect(jsonPath("$.Data.HandlerName").value("dev1"));

        // TaskBoard returns story row with task in checkedOut column
        mockMvc.perform(get("/api/v1/projects/" + projectId + "/taskboard")
                        .param("sprintId", String.valueOf(sprintId))
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Data.Sprint.ReleaseId").value(0))
                .andExpect(jsonPath("$.Data.Rows", hasSize(1)))
                .andExpect(jsonPath("$.Data.Rows[0].CheckedOut", hasSize(1)));

        // Task history contains formatted entries
        mockMvc.perform(get("/api/v1/projects/" + projectId + "/histories")
                        .param("issueType", "TASK")
                        .param("issueId", String.valueOf(taskId))
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Data[0].Description", containsString("Create Task #")));

        // Release, Unplanned, Retrospective CRUD
        mockMvc.perform(post("/api/v1/projects/" + projectId + "/releases")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"v2.0.0-beta.1\",\"description\":\"P4 Release\",\"startDate\":\"2026-12-01\",\"dueDate\":\"2026-12-31\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.Data.SprintIds", hasSize(1)));

        mockMvc.perform(post("/api/v1/projects/" + projectId + "/unplanned")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sprintId\":" + sprintId + ",\"name\":\"Fix prod alert\",\"handlerId\":" + devId + ",\"estimation\":2}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.Data.HandlerName").value("dev1"));

        mockMvc.perform(post("/api/v1/projects/" + projectId + "/retrospectives")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sprintId\":" + sprintId + ",\"name\":\"Clean JPA layers\",\"type\":\"Good\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.Data.Type").value("Good"));

        // Reports: Burndown (story & task), Remaining Work, Schedule
        mockMvc.perform(get("/api/v1/projects/" + projectId + "/reports/burndown")
                        .param("sprintId", String.valueOf(sprintId))
                        .param("type", "task")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Data.TotalInitialPoints").value(6.0))
                .andExpect(jsonPath("$.Data.Points").isArray());

        mockMvc.perform(get("/api/v1/projects/" + projectId + "/reports/remaining-work")
                        .param("sprintId", String.valueOf(sprintId))
                        .param("category", "task")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Data.AssignedCount").value(1))
                .andExpect(jsonPath("$.Data.RemainingWork").value(6.0));

        mockMvc.perform(get("/api/v1/projects/" + projectId + "/reports/schedule")
                        .param("sprintId", String.valueOf(sprintId))
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Data.Items", hasSize(2)));

        // Story CSV export & import
        mockMvc.perform(get("/api/v1/projects/" + projectId + "/reports/stories/export")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Implement TaskBoard API")));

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

    @Test
    void p4GapApisReleaseBurndownReleaseStoriesSprintMoveAndAvailableMembers() throws Exception {
        long projectId = createProject("GapApisProject");
        long assignedUserId = createUser("assigned1", "Assigned", "pass123");
        createUser("freeA", "Free A", "pass123");
        createUser("freeB", "Free B", "pass123");

        mockMvc.perform(post("/api/v1/projects/" + projectId + "/members")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"accountId\":" + assignedUserId + ",\"role\":\"ScrumTeam\"}"))
                .andExpect(status().isOk());

        // 1. Available members excludes assigned1, includes freeA, freeB, p4admin sorted alphabetically
        mockMvc.perform(get("/api/v1/projects/" + projectId + "/members/available")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Data", hasSize(3)))
                .andExpect(jsonPath("$.Data[0].Username").value("freeA"))
                .andExpect(jsonPath("$.Data[1].Username").value("freeB"))
                .andExpect(jsonPath("$.Data[2].Username").value("p4admin"));

        // 2. Create 2 sprints and move sprint #1 -> #2
        MvcResult sp1Res = mockMvc.perform(post("/api/v1/projects/" + projectId + "/sprints")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"goal\":\"Sprint One\",\"startDate\":\"2026-12-01\",\"endDate\":\"2026-12-10\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        long sp1Id = objectMapper.readTree(sp1Res.getResponse().getContentAsString()).get("Data").get("Id").asLong();

        MvcResult sp2Res = mockMvc.perform(post("/api/v1/projects/" + projectId + "/sprints")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"goal\":\"Sprint Two\",\"startDate\":\"2026-12-11\",\"endDate\":\"2026-12-20\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        long sp2Id = objectMapper.readTree(sp2Res.getResponse().getContentAsString()).get("Data").get("Id").asLong();

        mockMvc.perform(put("/api/v1/projects/" + projectId + "/sprints/move")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"oldSprintId\":1,\"newSprintId\":2}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Data[0].Id").value(sp1Id))
                .andExpect(jsonPath("$.Data[0].SprintId").value(2))
                .andExpect(jsonPath("$.Data[1].Id").value(sp2Id))
                .andExpect(jsonPath("$.Data[1].SprintId").value(1));

        // 3. Create stories in both sprints & a release spanning Dec 1..31
        mockMvc.perform(post("/api/v1/projects/" + projectId + "/stories")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Release Story A\",\"estimate\":5,\"sprintId\":" + sp1Id + "}"))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/v1/projects/" + projectId + "/stories")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Release Story B\",\"estimate\":8,\"sprintId\":" + sp2Id + "}"))
                .andExpect(status().isCreated());

        MvcResult relRes = mockMvc.perform(post("/api/v1/projects/" + projectId + "/releases")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Rel 2.0\",\"startDate\":\"2026-12-01\",\"dueDate\":\"2026-12-31\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        long releaseId = objectMapper.readTree(relRes.getResponse().getContentAsString()).get("Data").get("Id").asLong();

        // Release stories endpoint returns both stories
        mockMvc.perform(get("/api/v1/projects/" + projectId + "/releases/" + releaseId + "/stories")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Data", hasSize(2)));

        // 4. Release burndown returns Start + 2 sprint points with totalStoryPoints = 13.0
        mockMvc.perform(get("/api/v1/projects/" + projectId + "/reports/release-burndown")
                        .param("releaseId", String.valueOf(releaseId))
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Data.TotalStoryPoints").value(13.0))
                .andExpect(jsonPath("$.Data.Points", hasSize(3)))
                .andExpect(jsonPath("$.Data.Points[0].Label").value("Start"))
                .andExpect(jsonPath("$.Data.Points[0].IdealPoint").value(13.0))
                .andExpect(jsonPath("$.Data.Points[2].IdealPoint").value(0.0));
    }

    private long createProject(String name) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/projects")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"" + name + "\",\"comment\":\"Test project\",\"manager\":\"PO\",\"attachFileSize\":5}"))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).get("Data").get("Id").asLong();
    }

    private long createUser(String username, String nickName, String password) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/accounts")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"nickName\":\"" + nickName + "\",\"password\":\"" + password + "\",\"enable\":true,\"admin\":false}"))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).get("Data").get("Id").asLong();
    }

    private String loginAndGetToken(String username, String password) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode json = objectMapper.readTree(res.getResponse().getContentAsString());
        return json.get("Data").get("AccessToken").asString();
    }

    private static String bearer(String token) {
        return "Bearer " + token;
    }
}
