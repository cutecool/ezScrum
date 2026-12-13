package ntut.csie.ezScrum.web.action.v180;

import java.util.Map;

import org.codehaus.jettison.json.JSONObject;

import ntut.csie.ezScrum.dao.enums.RoleEnum;
import ntut.csie.ezScrum.dao.vo.AccountObject;
import ntut.csie.ezScrum.dao.vo.ProjectObject;
import ntut.csie.ezScrum.dao.vo.SprintObject;
import ntut.csie.ezScrum.dao.vo.StoryObject;
import ntut.csie.ezScrum.web.form.LogonForm;

/**
 * Action-level integration tests verifying system admin global visibility and access
 * when admin exists only in the `system` table and has zero rows in `project_role`.
 */
public class AdminGlobalAccessActionIntegrationTest extends AbstractV180ActionIntegrationTest {

	public AdminGlobalAccessActionIntegrationTest(String testName) {
		super(testName);
	}

	public void testAdminLogonSetsGlobalPermissionsAndForwardsToManagement() {
		createSystemAdmin("admin", "Administrator", "AdminPass123!");

		LogonForm form = new LogonForm();
		form.setUserId("admin");
		form.setPassword("AdminPass123!");
		setRequestPathInfo("/logonSubmit");
		setActionForm(form);

		actionPerform();

		verifyNoActionErrors();
		verifyForward("success");

		assertEquals(Boolean.TRUE, request.getSession().getAttribute("CreateProject"));
		assertEquals(Boolean.TRUE, request.getSession().getAttribute("Administration"));
		@SuppressWarnings("unchecked")
		Map<String, ?> scrumRoles = (Map<String, ?>) request.getSession().getAttribute("ScrumRoles");
		assertNotNull("ScrumRoles map should be initialized in session", scrumRoles);
		assertNotNull("Admin ScrumRoles map should include system role", scrumRoles.get("system"));
		assertNotNull(request.getSession().getAttribute("UserSession"));
	}

	public void testAdminWithoutProjectRoleSeesAllProjectsAndEntersSummaryBacklogAndReports() throws Exception {
		AccountObject admin = createSystemAdmin("sysadmin", "System Admin", "SysPass123!");
		ProjectObject projectA = createDbProject("PROJ_ALPHA", "Project Alpha");
		ProjectObject projectB = createDbProject("PROJ_BETA", "Project Beta");
		SprintObject sprint = createSprint(projectA, "Alpha Sprint 1", -2, 2);
		StoryObject story = createStory(projectA, sprint.getId(), "Alpha Story", 8, 90, 50);
		createTask(projectA, story, "Alpha Task", 4.0, 4.0, 0.0);

		// 1. /viewProjectList shows all projects to system admin with no project_role rows
		loginSession(admin);
		setRequestPathInfo("/viewProjectList");
		actionPerform();
		verifyNoActionErrors();
		String listXml = response.getWriterBuffer().toString();
		assertTrue("Admin should see PROJ_ALPHA: " + listXml, listXml.contains("<ID>PROJ_ALPHA</ID>"));
		assertTrue("Admin should see PROJ_BETA: " + listXml, listXml.contains("<ID>PROJ_BETA</ID>"));

		// 2. /viewProject allows system admin to enter project summary (not permissionDenied)
		resetRequestForNextAction("/viewProject");
		addRequestParameter("PID", projectA.getName());
		actionPerform();
		verifyNoActionErrors();
		verifyForward("SummaryView");
		assertEquals("false", request.getSession().getAttribute("isGuest"));

		// 3. /showProductBacklog2 returns stories instead of permission denied
		resetRequestForNextAction("/showProductBacklog2");
		request.setHeader("Referer", "?PID=" + projectA.getName());
		addRequestParameter("FilterType", "");
		actionPerform();
		verifyNoActionErrors();
		String backlogJsonText = response.getWriterBuffer().toString();
		JSONObject backlogJson = new JSONObject(backlogJsonText);
		assertTrue(backlogJson.getBoolean("success"));
		assertEquals(1, backlogJson.getInt("Total"));

		// 4. /showRemainingReport succeeds for system admin
		resetRequestForNextAction("/showRemainingReport");
		addRequestParameter("PID", projectA.getName());
		actionPerform();
		verifyNoActionErrors();
		verifyForward("success");

		// 5. /showScheduleReport succeeds for system admin
		resetRequestForNextAction("/showScheduleReport");
		addRequestParameter("PID", projectA.getName());
		actionPerform();
		verifyNoActionErrors();
		verifyForward("success");
	}

	public void testGetAccountListMarksSystemAdminRoleAndNonAdminMember() {
		AccountObject admin = createSystemAdmin("admin", "Super Admin", "AdminPass123!");
		ProjectObject project = createDbProject("PROJ_RBAC", "Project RBAC");
		createProjectMember("dev01", "Developer One", "DevPass123!", project, RoleEnum.ScrumTeam);

		loginSession(admin);
		setRequestPathInfo("/getAccountList");
		actionPerform();

		verifyNoActionErrors();
		String xml = response.getWriterBuffer().toString();
		assertTrue("Account list XML should include admin: " + xml, xml.contains("<Account>admin</Account>"));
		assertTrue("Account list XML should include system_admin role: " + xml, xml.contains("system_admin"));
		assertTrue("Account list XML should include dev01: " + xml, xml.contains("<Account>dev01</Account>"));
	}
}
