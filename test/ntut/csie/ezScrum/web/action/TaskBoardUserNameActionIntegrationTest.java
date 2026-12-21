package ntut.csie.ezScrum.web.action;

import java.util.List;

import org.codehaus.jettison.json.JSONArray;
import org.codehaus.jettison.json.JSONObject;

import ntut.csie.ezScrum.dao.enums.RoleEnum;
import ntut.csie.ezScrum.dao.vo.AccountObject;
import ntut.csie.ezScrum.dao.vo.ProjectObject;
import ntut.csie.ezScrum.dao.vo.SprintObject;
import ntut.csie.ezScrum.dao.vo.StoryObject;
import ntut.csie.ezScrum.dao.vo.TaskObject;

/**
 * Action-level integration tests for TaskBoard & Task dialog User Name (nick_name) display,
 * case-insensitive alphabetical sorting, elimination of JSON leak in Handler combo,
 * dual resolution (nick_name + account/User ID), and clean decimal point formatting.
 */
public class TaskBoardUserNameActionIntegrationTest extends AbstractActionIntegrationTest {

	public TaskBoardUserNameActionIntegrationTest(String testName) {
		super(testName);
	}

	public void testHandlerAndPartnerDropdownActionsReturnSortedDisplayNamesWithoutJsonLeak() {
		ProjectObject project = createDbProject("TB_SORT_PROJ", "TaskBoard Sort Project");
		AccountObject uZ = createProjectMember("u_z", "charlie", "Pass1234!", project, RoleEnum.ScrumTeam);
		createProjectMember("u_a", "Alice", "Pass1234!", project, RoleEnum.ScrumTeam);
		createProjectMember("u_m", "bob", "Pass1234!", project, RoleEnum.ScrumMaster);
		createProjectMember("u_blank", "", "Pass1234!", project, RoleEnum.ScrumTeam);

		loginSession(uZ);

		// 1. /AjaxGetHandlerListAll: ALL first, then Alice, bob, charlie, u_blank; zero JSON leakage
		setRequestPathInfo("/AjaxGetHandlerListAll");
		request.setHeader("Referer", "?PID=" + project.getName());
		actionPerform();
		verifyNoActionErrors();
		String handlerAllXml = response.getWriterBuffer().toString();
		String expectedAll = "<Handlers><Result>success</Result>"
				+ "<Handler><Name>ALL</Name></Handler>"
				+ "<Handler><Name>Alice</Name></Handler>"
				+ "<Handler><Name>bob</Name></Handler>"
				+ "<Handler><Name>charlie</Name></Handler>"
				+ "<Handler><Name>u_blank</Name></Handler>"
				+ "</Handlers>";
		assertEquals(expectedAll, handlerAllXml);
		assertFalse("Handler list must not leak AccountObject JSON", handlerAllXml.contains("{"));

		// 2. /AjaxGetHandlerList: sorted case-insensitively by nick_name (fallback to account)
		resetRequestForNextAction("/AjaxGetHandlerList");
		request.setHeader("Referer", "?PID=" + project.getName());
		actionPerform();
		verifyNoActionErrors();
		String handlerXml = response.getWriterBuffer().toString();
		String expectedHandlers = "<Handlers><Result>success</Result>"
				+ "<Handler><Name>Alice</Name></Handler>"
				+ "<Handler><Name>bob</Name></Handler>"
				+ "<Handler><Name>charlie</Name></Handler>"
				+ "<Handler><Name>u_blank</Name></Handler>"
				+ "</Handlers>";
		assertEquals(expectedHandlers, handlerXml);

		// 3. /AjaxGetPartnerList: sorted case-insensitively by nick_name (fallback to account)
		resetRequestForNextAction("/AjaxGetPartnerList");
		request.setHeader("Referer", "?PID=" + project.getName());
		actionPerform();
		verifyNoActionErrors();
		String partnerXml = response.getWriterBuffer().toString();
		String expectedPartners = "<Partners><Result>success</Result>"
				+ "<Partner><Name>Alice</Name></Partner>"
				+ "<Partner><Name>bob</Name></Partner>"
				+ "<Partner><Name>charlie</Name></Partner>"
				+ "<Partner><Name>u_blank</Name></Partner>"
				+ "</Partners>";
		assertEquals(expectedPartners, partnerXml);
	}

	public void testAjaxEditTaskAndGetEditTaskInfoSupportNickNameAndUserIdAndFormatPoints() {
		ProjectObject project = createDbProject("TB_EDIT_PROJ", "TaskBoard Edit Project");
		AccountObject alice = createProjectMember("u_alice", "Alice Chen", "Pass1234!", project, RoleEnum.ScrumTeam);
		AccountObject bob = createProjectMember("u_bob", "Bob Lin", "Pass1234!", project, RoleEnum.ScrumTeam);
		AccountObject charlie = createProjectMember("u_charlie", "Charlie Wu", "Pass1234!", project, RoleEnum.ScrumTeam);

		SprintObject sprint = createSprint(project, "Sprint Edit", -1, 2);
		StoryObject story = createStory(project, sprint.getId(), "Edit Story", 8, 90, 50);
		TaskObject task = createTask(project, story, "Editable Task", 5.0, 5.0, 0.0);

		loginSession(alice);

		// 1. /ajaxEditTask submitting Handler & Partners by nick_name (User Name) and mixed int/decimal points
		setRequestPathInfo("/ajaxEditTask");
		request.setHeader("Referer", "?PID=" + project.getName());
		addRequestParameter("sprintID", String.valueOf(sprint.getId()));
		addRequestParameter("issueID", String.valueOf(task.getId()));
		addRequestParameter("Name", "Updated Task");
		addRequestParameter("HandlerComboBox_ForEditTask", "Alice Chen");
		addRequestParameter("Partners", "Bob Lin;Charlie Wu");
		addRequestParameter("Estimate", "5.0");
		addRequestParameter("Remains", "3.5");
		addRequestParameter("Actual", "1.0");
		addRequestParameter("Notes", "Updated notes");
		actionPerform();

		verifyNoActionErrors();
		String editXml = response.getWriterBuffer().toString();
		assertTrue("EditTask XML should return Handler nick_name: " + editXml,
				editXml.contains("<Handler>Alice Chen</Handler>"));
		assertTrue("EditTask XML should return Partners nick_name: " + editXml,
				editXml.contains("<Partners>Bob Lin;Charlie Wu</Partners>"));
		assertTrue("Whole estimate 5.0 should format as 5: " + editXml,
				editXml.contains("<Estimate>5</Estimate>"));
		assertTrue("Decimal remains 3.5 should keep 3.5: " + editXml,
				editXml.contains("<Remains>3.5</Remains>"));
		assertTrue("Whole actual 1.0 should format as 1: " + editXml,
				editXml.contains("<Actual>1</Actual>"));

		// Verify persisted DB foreign keys resolved nick_name -> account IDs
		TaskObject reloaded = TaskObject.get(task.getId());
		assertEquals(alice.getId(), reloaded.getHandlerId());
		List<AccountObject> partners = reloaded.getPartners();
		assertEquals(2, partners.size());

		// 2. /getEditTaskInfo returns formatted points and User Name display
		resetRequestForNextAction("/getEditTaskInfo");
		request.setHeader("Referer", "?PID=" + project.getName());
		addRequestParameter("sprintID", String.valueOf(sprint.getId()));
		addRequestParameter("issueID", String.valueOf(task.getId()));
		actionPerform();

		verifyNoActionErrors();
		String getInfoXml = response.getWriterBuffer().toString();
		assertTrue(getInfoXml.contains("<Handler>Alice Chen</Handler>"));
		assertTrue(getInfoXml.contains("<Partners>Bob Lin;Charlie Wu</Partners>"));
		assertTrue(getInfoXml.contains("<Estimate>5</Estimate>"));
		assertTrue(getInfoXml.contains("<Remains>3.5</Remains>"));
		assertTrue(getInfoXml.contains("<Actual>1</Actual>"));

		// 3. /ajaxEditTask backwards compatibility: submitting account (User ID) also resolves properly
		resetRequestForNextAction("/ajaxEditTask");
		request.setHeader("Referer", "?PID=" + project.getName());
		addRequestParameter("sprintID", String.valueOf(sprint.getId()));
		addRequestParameter("issueID", String.valueOf(task.getId()));
		addRequestParameter("Name", "Updated By UserID");
		addRequestParameter("HandlerComboBox_ForEditTask", bob.getUsername());
		addRequestParameter("Partners", charlie.getUsername());
		addRequestParameter("Estimate", "6.0");
		addRequestParameter("Remains", "2.0");
		addRequestParameter("Actual", "4.5");
		addRequestParameter("Notes", "By account");
		actionPerform();

		verifyNoActionErrors();
		String editByIdXml = response.getWriterBuffer().toString();
		assertTrue(editByIdXml.contains("<Handler>Bob Lin</Handler>"));
		assertTrue(editByIdXml.contains("<Partners>Charlie Wu</Partners>"));
		assertTrue(editByIdXml.contains("<Estimate>6</Estimate>"));
		assertTrue(editByIdXml.contains("<Remains>2</Remains>"));
		assertTrue(editByIdXml.contains("<Actual>4.5</Actual>"));
		assertEquals(bob.getId(), TaskObject.get(task.getId()).getHandlerId());
	}

	public void testCheckOutAndTaskBoardListDisplayNickNameAndFilterByNickNameOrUserId() throws Exception {
		ProjectObject project = createDbProject("TB_BOARD_PROJ", "TaskBoard Filter Project");
		AccountObject alice = createProjectMember("u_alice", "Alice Display", "Pass1234!", project, RoleEnum.ScrumTeam);
		AccountObject bob = createProjectMember("u_bob", "Bob Display", "Pass1234!", project, RoleEnum.ScrumTeam);
		createProjectMember("u_charlie", "Charlie Display", "Pass1234!", project, RoleEnum.ScrumTeam);

		SprintObject sprint = createSprint(project, "Sprint Board", -1, 2);
		StoryObject story = createStory(project, sprint.getId(), "Board Story", 5, 90, 50);
		TaskObject task = createTask(project, story, "Board Task", 5.0, 5.0, 0.0);
		task.setRemains(2.5);
		task.save();

		loginSession(alice);

		// 1. /showCheckOutIssue returns logged-in user's nick_name as default Handler
		setRequestPathInfo("/showCheckOutIssue");
		request.setHeader("Referer", "?PID=" + project.getName());
		addRequestParameter("issueID", String.valueOf(task.getId()));
		addRequestParameter("issueType", "Task");
		actionPerform();
		verifyNoActionErrors();
		JSONObject checkOutInfo = new JSONObject(response.getWriterBuffer().toString());
		assertEquals("Alice Display", checkOutInfo.getJSONObject("Task").getString("Handler"));

		// 2. /checkOutTask with Handler & Partners specified by nick_name
		resetRequestForNextAction("/checkOutTask");
		request.setHeader("Referer", "?PID=" + project.getName());
		addRequestParameter("Id", String.valueOf(task.getId()));
		addRequestParameter("Name", "Board Task");
		addRequestParameter("Handler", "Bob Display");
		addRequestParameter("Partners", "Alice Display");
		addRequestParameter("Notes", "Checked out");
		addRequestParameter("ChangeDate", "");
		actionPerform();
		verifyNoActionErrors();
		JSONObject checkedOutJson = new JSONObject(response.getWriterBuffer().toString());
		assertEquals("Bob Display", checkedOutJson.getJSONObject("Issue").getString("Handler"));
		assertEquals("Alice Display", checkedOutJson.getJSONObject("Issue").getString("Partners"));

		// 3. /getTaskBoardStoryTaskList with UserID=ALL
		resetRequestForNextAction("/getTaskBoardStoryTaskList");
		request.setHeader("Referer", "?PID=" + project.getName());
		addRequestParameter("UserID", "ALL");
		addRequestParameter("sprintID", String.valueOf(sprint.getId()));
		actionPerform();
		verifyNoActionErrors();
		JSONObject boardAll = new JSONObject(response.getWriterBuffer().toString());
		assertEquals(1, boardAll.getInt("Total"));
		JSONObject taskJson = boardAll.getJSONArray("Stories").getJSONObject(0).getJSONArray("Tasks").getJSONObject(0);
		assertEquals("Bob Display", taskJson.getString("HandlerUserName"));
		assertEquals("Alice Display", taskJson.getString("Partners"));
		assertEquals("5", taskJson.getString("Estimate"));
		assertEquals("2.5", taskJson.getString("RemainHours"));

		// 4. Filter by Handler's nick_name ("Bob Display")
		resetRequestForNextAction("/getTaskBoardStoryTaskList");
		request.setHeader("Referer", "?PID=" + project.getName());
		addRequestParameter("UserID", "Bob Display");
		addRequestParameter("sprintID", String.valueOf(sprint.getId()));
		actionPerform();
		verifyNoActionErrors();
		JSONObject byNick = new JSONObject(response.getWriterBuffer().toString());
		assertEquals(1, byNick.getInt("Total"));
		assertEquals(1, byNick.getJSONArray("Stories").getJSONObject(0).getJSONArray("Tasks").length());

		// 5. Filter by Handler's account / User ID ("u_bob") -> backwards compatible
		resetRequestForNextAction("/getTaskBoardStoryTaskList");
		request.setHeader("Referer", "?PID=" + project.getName());
		addRequestParameter("UserID", bob.getUsername());
		addRequestParameter("sprintID", String.valueOf(sprint.getId()));
		actionPerform();
		verifyNoActionErrors();
		JSONObject byUserId = new JSONObject(response.getWriterBuffer().toString());
		assertEquals(1, byUserId.getInt("Total"));

		// 6. Filter by Partner's nick_name ("Alice Display")
		resetRequestForNextAction("/getTaskBoardStoryTaskList");
		request.setHeader("Referer", "?PID=" + project.getName());
		addRequestParameter("UserID", "Alice Display");
		addRequestParameter("sprintID", String.valueOf(sprint.getId()));
		actionPerform();
		verifyNoActionErrors();
		JSONObject byPartner = new JSONObject(response.getWriterBuffer().toString());
		assertEquals(1, byPartner.getInt("Total"));

		// 7. Filter by unrelated user ("Charlie Display") -> 0 stories/tasks
		resetRequestForNextAction("/getTaskBoardStoryTaskList");
		request.setHeader("Referer", "?PID=" + project.getName());
		addRequestParameter("UserID", "Charlie Display");
		addRequestParameter("sprintID", String.valueOf(sprint.getId()));
		actionPerform();
		verifyNoActionErrors();
		JSONObject byOther = new JSONObject(response.getWriterBuffer().toString());
		JSONArray otherStories = byOther.getJSONArray("Stories");
		assertEquals(0, otherStories.length());
	}

	public void testDisabledAccountsExcludedFromDropdownsButPreservedOnExistingTask() throws Exception {
		ProjectObject project = createDbProject("TB_DISABLE_PROJ", "TaskBoard Disabled Account Project");
		AccountObject activeAlice = createProjectMember("u_active_alice", "Alice Active", "Pass1234!", project, RoleEnum.ScrumTeam);
		AccountObject activeBob = createProjectMember("u_active_bob", "Bob Active", "Pass1234!", project, RoleEnum.ScrumMaster);
		AccountObject disabledHandler = createProjectMember("u_disabled_h", "Disabled Handler", "Pass1234!", project, RoleEnum.ScrumTeam);
		AccountObject disabledPartner = createProjectMember("u_disabled_p", "Disabled Partner", "Pass1234!", project, RoleEnum.ScrumTeam);

		SprintObject sprint = createSprint(project, "Sprint Disabled Test", -1, 2);
		StoryObject story = createStory(project, sprint.getId(), "Disabled Account Story", 5, 90, 50);
		TaskObject task = createTask(project, story, "Legacy Assigned Task", 4.0, 2.0, 2.0);
		task.setHandlerId(disabledHandler.getId())
				.addPartner(disabledPartner.getId());
		task.save();

		// Disable the previously assigned accounts
		disabledHandler.setEnable(false).save();
		disabledPartner.setEnable(false).save();

		loginSession(activeAlice);

		// 1. /AjaxGetHandlerList must exclude disabled accounts
		setRequestPathInfo("/AjaxGetHandlerList");
		request.setHeader("Referer", "?PID=" + project.getName());
		actionPerform();
		verifyNoActionErrors();
		String handlerXml = response.getWriterBuffer().toString();
		String expectedHandlers = "<Handlers><Result>success</Result>"
				+ "<Handler><Name>Alice Active</Name></Handler>"
				+ "<Handler><Name>Bob Active</Name></Handler>"
				+ "</Handlers>";
		assertEquals(expectedHandlers, handlerXml);

		// 2. /AjaxGetPartnerList must exclude disabled accounts
		resetRequestForNextAction("/AjaxGetPartnerList");
		request.setHeader("Referer", "?PID=" + project.getName());
		actionPerform();
		verifyNoActionErrors();
		String partnerXml = response.getWriterBuffer().toString();
		String expectedPartners = "<Partners><Result>success</Result>"
				+ "<Partner><Name>Alice Active</Name></Partner>"
				+ "<Partner><Name>Bob Active</Name></Partner>"
				+ "</Partners>";
		assertEquals(expectedPartners, partnerXml);

		// 3. /AjaxGetHandlerListAll must also exclude disabled accounts
		resetRequestForNextAction("/AjaxGetHandlerListAll");
		request.setHeader("Referer", "?PID=" + project.getName());
		actionPerform();
		verifyNoActionErrors();
		String handlerAllXml = response.getWriterBuffer().toString();
		assertFalse(handlerAllXml.contains("Disabled Handler"));
		assertFalse(handlerAllXml.contains("Disabled Partner"));
		assertTrue(handlerAllXml.contains("<Handler><Name>Alice Active</Name></Handler>"));
		assertTrue(handlerAllXml.contains("<Handler><Name>Bob Active</Name></Handler>"));

		// 4. /getEditTaskInfo still returns previously assigned disabled Handler & Partner
		resetRequestForNextAction("/getEditTaskInfo");
		request.setHeader("Referer", "?PID=" + project.getName());
		addRequestParameter("sprintID", String.valueOf(sprint.getId()));
		addRequestParameter("issueID", String.valueOf(task.getId()));
		actionPerform();
		verifyNoActionErrors();
		String editInfoXml = response.getWriterBuffer().toString();
		assertTrue("Existing disabled Handler must remain visible: " + editInfoXml,
				editInfoXml.contains("<Handler>Disabled Handler</Handler>"));
		assertTrue("Existing disabled Partner must remain visible: " + editInfoXml,
				editInfoXml.contains("<Partners>Disabled Partner</Partners>"));

		// 5. /ajaxEditTask editing task notes & adding an active partner preserves disabled Handler & disabled Partner
		resetRequestForNextAction("/ajaxEditTask");
		request.setHeader("Referer", "?PID=" + project.getName());
		addRequestParameter("sprintID", String.valueOf(sprint.getId()));
		addRequestParameter("issueID", String.valueOf(task.getId()));
		addRequestParameter("Name", "Legacy Assigned Task Updated");
		addRequestParameter("HandlerComboBox_ForEditTask", "Disabled Handler");
		addRequestParameter("Partners", "Disabled Partner;Bob Active");
		addRequestParameter("Estimate", "4.0");
		addRequestParameter("Remains", "1.5");
		addRequestParameter("Actual", "2.5");
		addRequestParameter("Notes", "Keep legacy disabled assignments");
		actionPerform();
		verifyNoActionErrors();
		String editResultXml = response.getWriterBuffer().toString();
		assertTrue(editResultXml.contains("<Handler>Disabled Handler</Handler>"));
		assertTrue(editResultXml.contains("<Partners>Disabled Partner;Bob Active</Partners>"));

		TaskObject reloaded = TaskObject.get(task.getId());
		assertEquals(disabledHandler.getId(), reloaded.getHandlerId());
		List<AccountObject> partners = reloaded.getPartners();
		assertEquals(2, partners.size());
		assertTrue(partners.stream().anyMatch(p -> p.getId() == disabledPartner.getId()));
		assertTrue(partners.stream().anyMatch(p -> p.getId() == activeBob.getId()));
	}
}
