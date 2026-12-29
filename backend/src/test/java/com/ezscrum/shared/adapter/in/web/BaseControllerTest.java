package com.ezscrum.shared.adapter.in.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.ezscrum.account.adapter.out.persistence.AccountGateway;
import com.ezscrum.account.domain.model.AccountObject;
import com.ezscrum.shared.adapter.out.persistence.BaseGatewayTest;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@AutoConfigureMockMvc
public abstract class BaseControllerTest extends BaseGatewayTest {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected AccountGateway accountGateway;

    @Autowired
    protected ObjectMapper objectMapper;

    protected long adminAccountId;
    protected String adminToken;

    @BeforeEach
    void setUpAdminAccount() throws Exception {
        clearAllData();
        AccountObject admin = new AccountObject("p4admin")
                .setNickName("P4 Admin")
                .setEmail("p4admin@example.com")
                .setPassword("secret123")
                .setEnable(true);
        adminAccountId = accountGateway.create(admin);
        accountGateway.createSystemRole(adminAccountId, true);
        adminToken = loginAndGetToken("p4admin", "secret123");
    }

    protected long createProject(String name) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/projects")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"" + name + "\",\"comment\":\"Test project\",\"manager\":\"PO\",\"attachFileSize\":5}"))
                .andExpect(status().isCreated())
                .andReturn();
        return extractDataId(res);
    }

    protected long createUser(String username, String nickName, String password) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/accounts")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"nickName\":\"" + nickName + "\",\"password\":\"" + password + "\",\"enable\":true,\"admin\":false}"))
                .andExpect(status().isCreated())
                .andReturn();
        return extractDataId(res);
    }

    protected long createSprint(long projectId, String goal, String startDate, String endDate) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/projects/" + projectId + "/sprints")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"goal\":\"" + goal + "\",\"interval\":2,\"members\":3,\"availableHours\":80,\"focusFactor\":80,\"startDate\":\"" + startDate + "\",\"endDate\":\"" + endDate + "\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        return extractDataId(res);
    }

    protected long createStory(long projectId, String name, int estimate, Long sprintId) throws Exception {
        String sprintField = sprintId != null ? ",\"sprintId\":" + sprintId : "";
        MvcResult res = mockMvc.perform(post("/api/v1/projects/" + projectId + "/stories")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"" + name + "\",\"estimate\":" + estimate + sprintField + "}"))
                .andExpect(status().isCreated())
                .andReturn();
        return extractDataId(res);
    }

    protected String loginAndGetToken(String username, String password) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode json = objectMapper.readTree(res.getResponse().getContentAsString());
        return json.get("Data").get("AccessToken").asString();
    }

    protected long extractDataId(MvcResult result) throws Exception {
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("Data").get("Id").asLong();
    }

    protected static String bearer(String token) {
        return "Bearer " + token;
    }
}