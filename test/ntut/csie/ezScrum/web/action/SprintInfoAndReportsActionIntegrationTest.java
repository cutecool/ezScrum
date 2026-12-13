package ntut.csie.ezScrum.web.action;

import java.util.List;

import org.codehaus.jettison.json.JSONObject;

import ntut.csie.ezScrum.dao.enums.RoleEnum;
import ntut.csie.ezScrum.dao.enums.UnplannedStatus;
import ntut.csie.ezScrum.dao.vo.AccountObject;
import ntut.csie.ezScrum.dao.vo.ProjectObject;
import ntut.csie.ezScrum.dao.vo.SprintObject;
import ntut.csie.ezScrum.dao.vo.StoryObject;
import ntut.csie.ezScrum.dao.vo.UnplannedObject;
import ntut.csie.ezScrum.web.control.RemainingWorkReport;

/**
 * Action-level integration tests for:
 * 1. ReleaseID default "Release #0" (instead of "Release #-1") on unlinked sprints.
 * 2. /showSprintInformation: Project attribute, formatted StoryPoint without ".0",
 *    invalid/missing sprintID fallback, and PID query parameter support without Referer.
 * 3. /showRemainingReport & /showScheduleReport: active sprint, non-numeric sprintID fallback,
 *    PID query parameter fallback without Referer, and fallback when today is outside all sprints.
 */
public class SprintInfoAndReportsActionIntegrationTest extends AbstractActionIntegrationTest {

	public SprintInfoAndReportsActionIntegrationTest(String testName) {
		super(testName);
	}

	public void testUnlinkedSprintDefaultsReleaseIdToZeroInTaskBoardAndSprintBacklog() throws Exception {
		ProjectObject project = createDbProject("REL0_PROJ", "Release Zero Project");
		AccountObject sm = createProjectMember("sm_user", "Scrum Master", "Pass1234!", project, RoleEnum.ScrumMaster);
		SprintObject sprint = createSprint(project, "Unlinked Sprint", -1, 2);
		createStory(project, sprint.getId(), "Story A", 5, 90, 50);

		loginSession(sm);

		// 1. /GetSprintInfoForTaskBoard
		setRequestPathInfo("/GetSprintInfoForTaskBoard");
		request.setHeader("Referer", "?PID=" + project.getName());
		addRequestParameter("SprintID", String.valueOf(sprint.getId()));
		actionPerform();
		verifyNoActionErrors();
		JSONObject tbInfo = new JSONObject(response.getWriterBuffer().toString());
		assertEquals("Release #0", tbInfo.getString("ReleaseID"));

		// 2. /showSprintInfobyCombo (AjaxGetSprintIndexInfoAction) -> Release #None (never Release #-1)
		resetRequestForNextAction("/showSprintInfobyCombo");
		request.setHeader("Referer", "?PID=" + project.getName());
		addRequestParameter("sprintID", String.valueOf(sprint.getId()));
		actionPerform();
		verifyNoActionErrors();
		JSONObject comboInfo = new JSONObject(response.getWriterBuffer().toString());
		assertEquals("Release #None", comboInfo.getJSONObject("Sprint").getString("ReleaseID"));

		// 3. /showSprintBacklog2 returns Release #None (never Release #-1)
		resetRequestForNextAction("/showSprintBacklog2");
		request.setHeader("Referer", "?PID=" + project.getName());
		addRequestParameter("sprintID", String.valueOf(sprint.getId()));
		actionPerform();
		verifyNoActionErrors();
		JSONObject sbInfo = new JSONObject(response.getWriterBuffer().toString());
		assertFalse("Sprint Backlog must never show Release #-1",
				sbInfo.getJSONObject("Sprint").getString("ReleaseID").contains("-1"));
	}

	public void testShowSprintInformationHandlesValidMissingInvalidSprintIdAndPidParam() {
		ProjectObject project = createDbProject("SINFO_PROJ", "Sprint Info Project");
		AccountObject po = createProjectMember("po_sinfo", "PO User", "Pass1234!", project, RoleEnum.ProductOwner);
		SprintObject sprint = createSprint(project, "Info Sprint", -1, 2);
		createStory(project, sprint.getId(), "Story 1", 5, 90, 50);
		createStory(project, sprint.getId(), "Story 2", 8, 80, 40);

		loginSession(po);

		// 1. Valid sprintID with PID parameter (no Referer header)
		setRequestPathInfo("/showSprintInformation");
		addRequestParameter("PID", project.getName());
		addRequestParameter("sprintID", String.valueOf(sprint.getId()));
		actionPerform();
		verifyNoActionErrors();
		verifyForward("success");
		ProjectObject attrProject = (ProjectObject) request.getAttribute("Project");
		assertNotNull("Project attribute must be set for ShowSprintInformation.jsp", attrProject);
		assertEquals("SINFO_PROJ", attrProject.getName());
		assertEquals("13", request.getAttribute("StoryPoint"));
		assertEquals(sprint.getId(), request.getAttribute("SprintID"));

		// 2. Missing sprintID -> falls back to current sprint cleanly
		resetRequestForNextAction("/showSprintInformation");
		addRequestParameter("PID", project.getName());
		actionPerform();
		verifyNoActionErrors();
		verifyForward("success");
		assertEquals(sprint.getId(), request.getAttribute("SprintID"));

		// 3. Non-numeric sprintID -> does not throw NumberFormatException, falls back cleanly
		resetRequestForNextAction("/showSprintInformation");
		addRequestParameter("PID", project.getName());
		addRequestParameter("sprintID", "not_a_number");
		actionPerform();
		verifyNoActionErrors();
		verifyForward("success");
		assertEquals(sprint.getId(), request.getAttribute("SprintID"));
	}

	public void testScrumReportsHandlePidParamInvalidSprintIdAndPastOnlySprints() {
		ProjectObject project = createDbProject("RPT_PROJ", "Scrum Report Project");
		AccountObject member = createProjectMember("rpt_user", "Report User", "Pass1234!", project, RoleEnum.ScrumTeam);

		// Only a past sprint exists (ended 10 days ago) -> today is outside all sprint ranges!
		SprintObject pastSprint = createSprint(project, "Past Sprint", -24, 2);
		StoryObject story = createStory(project, pastSprint.getId(), "Past Story", 5, 90, 50);
		createTask(project, story, "Past Task", 4.0, 2.0, 2.0);

		loginSession(member);

		// 1. /showRemainingReport without sprintID and without Referer (using PID param) -> falls back to latest sprint
		setRequestPathInfo("/showRemainingReport");
		addRequestParameter("PID", project.getName());
		actionPerform();
		verifyNoActionErrors();
		verifyForward("success");
		assertNotNull("RemainingWorkReport attribute must be set", request.getAttribute("RemainingWorkReport"));
		assertNotNull("SprintPlans combo must be set", request.getAttribute("SprintPlans"));

		// 2. /showRemainingReport with non-numeric sprintID -> falls back cleanly
		resetRequestForNextAction("/showRemainingReport");
		addRequestParameter("PID", project.getName());
		addRequestParameter("sprintID", "invalid_id");
		actionPerform();
		verifyNoActionErrors();
		verifyForward("success");
		assertNotNull(request.getAttribute("RemainingWorkReport"));

		// 3. /showScheduleReport without sprintID when today is outside all sprints -> falls back cleanly
		resetRequestForNextAction("/showScheduleReport");
		addRequestParameter("PID", project.getName());
		actionPerform();
		verifyNoActionErrors();
		verifyForward("success");
		assertNotNull("ScheduleReport attribute must be set", request.getAttribute("report"));
		assertNotNull("SprintPlans combo must be set", request.getAttribute("SprintPlans"));

		// 4. /showScheduleReport with non-numeric sprintID -> falls back cleanly
		resetRequestForNextAction("/showScheduleReport");
		addRequestParameter("PID", project.getName());
		addRequestParameter("sprintID", "bad_sprint");
		actionPerform();
		verifyNoActionErrors();
		verifyForward("success");
		assertNotNull(request.getAttribute("report"));
	}

	@SuppressWarnings("unchecked")
	public void testScrumReportsSortSprintsDescendingAndSupportModernWorkItemTypes() {
		ProjectObject project = createDbProject("RPT_ORD_PROJ", "Scrum Report Order Project");
		AccountObject member = createProjectMember("rpt_ord_user", "Report Order User", "Pass1234!", project, RoleEnum.ScrumTeam);

		SprintObject sprintOld = createSprint(project, "Old Sprint", -42, 2);
		SprintObject sprintMid = createSprint(project, "Mid Sprint", -28, 2);
		SprintObject sprintNewest = createSprint(project, "Newest Sprint", -2, 2);

		StoryObject story = createStory(project, sprintNewest.getId(), "Active Story", 5, 90, 50);
		createTask(project, story, "Active Task", 4.0, 2.0, 2.0);

		UnplannedObject unplannedNew = new UnplannedObject()
				.setProjectObjectId(project.getId())
				.setSprintObjectId(sprintNewest.getId())
				.setName("Unplanned New")
				.setNotes("New unplanned item")
				.setEstimation(2)
				.setActual(0)
				.setStatus(UnplannedStatus.NEW);
		unplannedNew.save();

		UnplannedObject unplannedAssigned = new UnplannedObject()
				.setProjectObjectId(project.getId())
				.setSprintObjectId(sprintNewest.getId())
				.setName("Unplanned Assigned")
				.setNotes("Assigned unplanned item")
				.setEstimation(3)
				.setActual(1)
				.setStatus(UnplannedStatus.NEW);
		unplannedAssigned.save();
		unplannedAssigned.setStatus(UnplannedStatus.ASSIGNED);
		unplannedAssigned.save();

		UnplannedObject unplannedDone = new UnplannedObject()
				.setProjectObjectId(project.getId())
				.setSprintObjectId(sprintNewest.getId())
				.setName("Unplanned Done")
				.setNotes("Closed unplanned item")
				.setEstimation(4)
				.setActual(4)
				.setStatus(UnplannedStatus.NEW);
		unplannedDone.save();
		unplannedDone.setStatus(UnplannedStatus.CLOSED);
		unplannedDone.save();

		loginSession(member);

		// 1. /showRemainingReport with type=Unplanned: descending sprints, modern TypeList, accurate Unplanned counts
		setRequestPathInfo("/showRemainingReport");
		addRequestParameter("PID", project.getName());
		addRequestParameter("sprintID", String.valueOf(sprintNewest.getId()));
		addRequestParameter("type", "Unplanned");
		actionPerform();
		verifyNoActionErrors();
		verifyForward("success");

		List<SprintObject> remainingSprints = (List<SprintObject>) request.getAttribute("SprintPlans");
		assertNotNull(remainingSprints);
		assertEquals(3, remainingSprints.size());
		assertEquals(sprintNewest.getId(), remainingSprints.get(0).getId());
		assertEquals(sprintMid.getId(), remainingSprints.get(1).getId());
		assertEquals(sprintOld.getId(), remainingSprints.get(2).getId());

		String[] typeList = (String[]) request.getAttribute("TypeList");
		assertNotNull(typeList);
		assertEquals(3, typeList.length);
		assertEquals("Task", typeList[0]);
		assertEquals("Story", typeList[1]);
		assertEquals("Unplanned", typeList[2]);
		assertEquals("Unplanned", request.getAttribute("type"));

		RemainingWorkReport report = (RemainingWorkReport) request.getAttribute("RemainingWorkReport");
		assertNotNull(report);
		assertEquals(3, report.getTotalQuantity());
		assertEquals(1, report.getNonAssignQuantity());
		assertEquals(1, report.getAssignedQuantity());
		assertEquals(1, report.getDoneQuantity());

		// 2. /showRemainingReport with legacy Mantis type=Bug -> safely falls back to Task without errors
		resetRequestForNextAction("/showRemainingReport");
		addRequestParameter("PID", project.getName());
		addRequestParameter("sprintID", String.valueOf(sprintNewest.getId()));
		addRequestParameter("type", "Bug");
		actionPerform();
		verifyNoActionErrors();
		verifyForward("success");
		assertEquals("Task", request.getAttribute("type"));
		RemainingWorkReport fallbackReport = (RemainingWorkReport) request.getAttribute("RemainingWorkReport");
		assertNotNull(fallbackReport);
		assertEquals(1, fallbackReport.getTotalQuantity());

		// 3. /showScheduleReport returns SprintPlans in descending order (newest first -> oldest last)
		resetRequestForNextAction("/showScheduleReport");
		addRequestParameter("PID", project.getName());
		actionPerform();
		verifyNoActionErrors();
		verifyForward("success");

		List<SprintObject> scheduleSprints = (List<SprintObject>) request.getAttribute("SprintPlans");
		assertNotNull(scheduleSprints);
		assertEquals(3, scheduleSprints.size());
		assertEquals(sprintNewest.getId(), scheduleSprints.get(0).getId());
		assertEquals(sprintMid.getId(), scheduleSprints.get(1).getId());
		assertEquals(sprintOld.getId(), scheduleSprints.get(2).getId());
	}
}
