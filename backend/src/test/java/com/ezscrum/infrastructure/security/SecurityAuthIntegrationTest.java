package com.ezscrum.infrastructure.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.ezscrum.account.adapter.out.persistence.AccountGateway;
import com.ezscrum.shared.adapter.out.persistence.BaseGatewayTest;
import com.ezscrum.project.adapter.out.persistence.ProjectGateway;
import com.ezscrum.account.domain.enums.RoleEnum;
import com.ezscrum.account.domain.model.AccountObject;
import com.ezscrum.project.domain.model.ProjectObject;
import com.ezscrum.infrastructure.util.EncryptUtil;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@AutoConfigureMockMvc
class SecurityAuthIntegrationTest extends BaseGatewayTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AccountGateway accountGateway;

    @Autowired
    private ProjectGateway projectGateway;

    @Autowired
    private EzScrumPasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        clearAllData();
    }

    @Test
    void legacyMd5LoginSucceedsAndTransparentlyUpgradesPasswordToPbkdf2() throws Exception {
        String rawPassword = "legacySecret123";
        String legacyMd5 = EncryptUtil.getMd5(rawPassword);
        long now = System.currentTimeMillis();
        jdbcClient.sql("INSERT INTO `account` (account, nick_name, email, password, enable, create_time, update_time) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?)")
                .params("legacy_user", "Legacy User", "legacy@test.com", legacyMd5, 1, now, now)
                .update();

        AccountObject before = accountGateway.get("legacy_user");
        assertThat(passwordEncoder.upgradeEncoding(before.getPassword())).isTrue();

        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"legacy_user\",\"password\":\"" + rawPassword + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Code").value(200))
                .andExpect(jsonPath("$.Status").value("success"))
                .andExpect(jsonPath("$.Data.TokenType").value("Bearer"))
                .andExpect(jsonPath("$.Data.AccessToken").isNotEmpty())
                .andExpect(jsonPath("$.Data.User.Username").value("legacy_user"))
                .andExpect(jsonPath("$.Data.User.Admin").value(false))
                .andExpect(jsonPath("$.Links[0].Rel").value("self"))
                .andReturn();

        // Stored password must now be transparently upgraded to PBKDF2-HMAC-SHA256
        AccountObject after = accountGateway.get("legacy_user");
        assertThat(after.getPassword()).startsWith("$pbkdf2-sha256$");
        assertThat(passwordEncoder.upgradeEncoding(after.getPassword())).isFalse();
        assertThat(passwordEncoder.matches(rawPassword, after.getPassword())).isTrue();

        // Issued JWT works on /api/v1/auth/me
        String token = extractAccessToken(result);
        mockMvc.perform(get("/api/v1/auth/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Code").value(200))
                .andExpect(jsonPath("$.Status").value("success"))
                .andExpect(jsonPath("$.Data.Username").value("legacy_user"))
                .andExpect(jsonPath("$.Data.NickName").value("Legacy User"));
    }

    @Test
    void pbkdf2LoginSucceedsAndInvalidCredentialsReturn401() throws Exception {
        AccountObject user = new AccountObject()
                .setUsername("modern_user")
                .setNickName("Modern User")
                .setEmail("modern@test.com")
                .setPassword("P@ssw0rd2026")
                .setEnable(true);
        accountGateway.create(user);

        AccountObject disabled = new AccountObject()
                .setUsername("disabled_user")
                .setNickName("Disabled")
                .setEmail("disabled@test.com")
                .setPassword("secret")
                .setEnable(false);
        accountGateway.create(disabled);

        // Valid PBKDF2 login
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"modern_user\",\"password\":\"P@ssw0rd2026\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Data.AccessToken").isNotEmpty())
                .andExpect(jsonPath("$.Data.User.Username").value("modern_user"));

        // Wrong password -> 401
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"modern_user\",\"password\":\"wrong\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));

        // Disabled account -> 401
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"disabled_user\",\"password\":\"secret\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void unauthenticatedAndTamperedOrExpiredJwtReturn401WhileActuatorIsPublic() throws Exception {
        // Unauthenticated protected endpoint -> 401 JSON
        mockMvc.perform(get("/api/v1/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));

        // Tampered JWT -> 401
        mockMvc.perform(get("/api/v1/auth/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer invalid.jwt.token"))
                .andExpect(status().isUnauthorized());

        // Expired JWT -> 401
        AccountObject user = new AccountObject()
                .setUsername("exp_user")
                .setNickName("Exp")
                .setEmail("exp@test.com")
                .setPassword("secret")
                .setEnable(true);
        long uid = accountGateway.create(user);
        EzScrumUserPrincipal principal = new EzScrumUserPrincipal(
                uid, "exp_user", "Exp", "exp@test.com", "", true, false, null);
        String expiredToken = jwtTokenProvider.generateToken(principal, -10);

        mockMvc.perform(get("/api/v1/auth/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + expiredToken))
                .andExpect(status().isUnauthorized());

        // Actuator health & info remain accessible without auth
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
        mockMvc.perform(get("/actuator/info"))
                .andExpect(status().isOk());
    }

    @Test
    void systemAdminHasGlobalAccessWithoutProjectRole() throws Exception {
        long projectId = projectGateway.create(new ProjectObject("PROJ_ALPHA").setComment("Alpha").setManager("po"));
        long adminId = accountGateway.create(new AccountObject()
                .setUsername("admin")
                .setNickName("Administrator")
                .setEmail("admin@test.com")
                .setPassword("adminPass")
                .setEnable(true));
        accountGateway.createSystemRole(adminId, true);

        String adminToken = loginAndGetToken("admin", "adminPass");

        mockMvc.perform(get("/api/v1/test-security/admin-only")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.scope").value("admin"));

        // Admin has access to any project even with zero project_role entries
        mockMvc.perform(get("/api/v1/test-security/projects/" + projectId + "/edit")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.scope").value("editProject"));

        mockMvc.perform(get("/api/v1/test-security/projects/" + projectId + "/backlog")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isOk());
    }

    @Test
    void projectRolesEnforceScrumRolePermissionsAndRejectUnauthorizedUsers() throws Exception {
        long projectId = projectGateway.create(new ProjectObject("PROJ_BETA").setComment("Beta").setManager("po"));

        long poId = accountGateway.create(new AccountObject()
                .setUsername("po_user").setNickName("PO").setEmail("po@test.com").setPassword("pw").setEnable(true));
        accountGateway.createProjectRole(projectId, poId, RoleEnum.ProductOwner);

        long devId = accountGateway.create(new AccountObject()
                .setUsername("dev_user").setNickName("Dev").setEmail("dev@test.com").setPassword("pw").setEnable(true));
        accountGateway.createProjectRole(projectId, devId, RoleEnum.ScrumTeam);

        long shId = accountGateway.create(new AccountObject()
                .setUsername("sh_user").setNickName("SH").setEmail("sh@test.com").setPassword("pw").setEnable(true));
        accountGateway.createProjectRole(projectId, shId, RoleEnum.Stakeholder);

        accountGateway.create(new AccountObject()
                .setUsername("outsider").setNickName("Out").setEmail("out@test.com").setPassword("pw").setEnable(true));

        String poToken = loginAndGetToken("po_user", "pw");
        String devToken = loginAndGetToken("dev_user", "pw");
        String shToken = loginAndGetToken("sh_user", "pw");
        String outsiderToken = loginAndGetToken("outsider", "pw");

        // ProductOwner: can edit project & access backlog, but NOT system admin
        mockMvc.perform(get("/api/v1/test-security/projects/" + projectId + "/edit")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + poToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/test-security/projects/" + projectId + "/backlog")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + poToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/test-security/admin-only")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + poToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        // ScrumTeam: can access backlog, CANNOT edit project
        mockMvc.perform(get("/api/v1/test-security/projects/" + projectId + "/backlog")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + devToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/test-security/projects/" + projectId + "/edit")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + devToken))
                .andExpect(status().isForbidden());

        // Stakeholder: can read report, CANNOT access backlog
        mockMvc.perform(get("/api/v1/test-security/projects/" + projectId + "/report")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + shToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/test-security/projects/" + projectId + "/backlog")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + shToken))
                .andExpect(status().isForbidden());

        // Outsider: denied project access (403)
        mockMvc.perform(get("/api/v1/test-security/projects/" + projectId + "/access")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + outsiderToken))
                .andExpect(status().isForbidden());
    }

    private String loginAndGetToken(String username, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn();
        return extractAccessToken(result);
    }

    private String extractAccessToken(MvcResult result) throws Exception {
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("Data").get("AccessToken").asString();
    }
}
