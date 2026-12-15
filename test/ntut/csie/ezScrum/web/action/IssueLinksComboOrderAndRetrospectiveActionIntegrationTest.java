package ntut.csie.ezScrum.web.action;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.text.SimpleDateFormat;

import org.codehaus.jettison.json.JSONArray;
import org.codehaus.jettison.json.JSONObject;

import ntut.csie.ezScrum.dao.AttachFileDao;
import ntut.csie.ezScrum.dao.enums.HistoryType;
import ntut.csie.ezScrum.dao.enums.IssueType;
import ntut.csie.ezScrum.dao.enums.RoleEnum;
import ntut.csie.ezScrum.dao.enums.UnplannedStatus;
import ntut.csie.ezScrum.dao.vo.AccountObject;
import ntut.csie.ezScrum.dao.vo.AttachFileObject;
import ntut.csie.ezScrum.dao.vo.ProjectObject;
import ntut.csie.ezScrum.dao.vo.ReleaseObject;
import ntut.csie.ezScrum.dao.vo.RetrospectiveObject;
import ntut.csie.ezScrum.dao.vo.SprintObject;
import ntut.csie.ezScrum.dao.vo.StoryObject;
import ntut.csie.ezScrum.dao.vo.TaskObject;
import ntut.csie.ezScrum.dao.vo.UnplannedObject;
import ntut.csie.ezScrum.web.action.ShowIssueInformationAction.IssueDetailView;

/**
 * Action-level integration tests for:
 * 1. Issue detail Link URLs across Product Backlog, Release Plan, Sprint Plan/Backlog,
 *    TaskBoard, Retrospective, and Unplanned endpoints.
 * 2. /viewIssueInfo (ShowIssueInformationAction) and /ajaxGetIssueInfo (AjaxGetIssueInfoAction).
 * 3. /GetSprintsComboInfoAll descending sprint order with ALL pinned first.
 * 4. /showRetrospective2 visibility for ALL, specific past sprints, and latest-sprint fallback.
 */
public class IssueLinksComboOrderAndRetrospectiveActionIntegrationTest extends AbstractActionIntegrationTest {

	public IssueLinksComboOrderAndRetrospectiveActionIntegrationTest(String testName) {
		super(testName);
	}

	public void testIssueLinksPopulatedAcrossAllSixModules() throws Exception {
		ProjectObject project = createDbProject("LINKS_PROJ", "Links Project");
		AccountObject sm = createProjectMember("sm_links", "Scrum Master", "Pass1234!", project, RoleEnum.ScrumMaster);
		SprintObject sprint = createSprint(project, "Active Sprint", -1, 2);

		SimpleDateFormat slashDate = new SimpleDateFormat("yyyy/MM/dd");
		ReleaseObject release = new ReleaseObject(project.getId());
		release.setName("Release 1.0")
				.setDescription("First release")
				.setStartDate(slashDate.format(daysOffset(-5, 0)))
				.setDueDate(slashDate.format(daysOffset(20, 0)));
		release.save();

		StoryObject story = createStory(project, sprint.getId(), "Linkable Story", 5, 90, 50);
		TaskObject task = createTask(project, story, "Linkable Task", 4.0, 4.0, 0.0);

		RetrospectiveObject retro = new RetrospectiveObject(project.getId());
		retro.setName("Good collaboration")
				.setDescription("Pair programming worked well")
				.setType(RetrospectiveObject.TYPE_GOOD)
				.setStatus(RetrospectiveObject.STATUS_NEW)
				.setSprintId(sprint.getId())
				.save();

		UnplannedObject unplanned = new UnplannedObject();
		unplanned.setProjectObjectId(project.getId())
				.setSprintObjectId(sprint.getId())
				.setName("Urgent hotfix")
				.setHandlerId(sm.getId())
				.setEstimation(3)
				.setActual(1)
				.setNotes("Production alert")
				.setStatus(UnplannedStatus.ASSIGNED)
				.save();

		loginSession(sm);

		// 1. Product Backlog (/showProductBacklog2)
		setRequestPathInfo("/showProductBacklog2");
		request.setHeader("Referer", "?PID=" + project.getName());
		addRequestParameter("FilterType", "");
		actionPerform();
		verifyNoActionErrors();
		JSONObject pbJson = new JSONObject(response.getWriterBuffer().toString());
		String pbLink = pbJson.getJSONArray("Stories").getJSONObject(0).getString("Link");
		assertTrue("Product Backlog Story Link should point to showIssueInformation.do: " + pbLink,
				pbLink.contains("showIssueInformation.do?issueID=" + story.getId())
						&& pbLink.contains("issueType=Story")
						&& pbLink.contains("projectName=" + project.getName()));

		// 2. Release Plan (/AjaxShowStoryfromRelease)
		resetRequestForNextAction("/AjaxShowStoryfromRelease");
		request.setHeader("Referer", "?PID=" + project.getName());
		addRequestParameter("Rid", String.valueOf(release.getId()));
		actionPerform();
		verifyNoActionErrors();
		String relXml = response.getWriterBuffer().toString();
		assertTrue("Release Plan Story XML should contain issue link: " + relXml,
				relXml.contains("<Link>showIssueInformation.do?issueID=" + story.getId()
						+ "&amp;issueType=Story&amp;projectName=" + project.getName() + "</Link>"));

		// 3a. Sprint Plan (/AjaxShowStoryfromSprint)
		resetRequestForNextAction("/AjaxShowStoryfromSprint");
		request.setHeader("Referer", "?PID=" + project.getName());
		addRequestParameter("Sid", String.valueOf(sprint.getId()));
		actionPerform();
		verifyNoActionErrors();
		String spXml = response.getWriterBuffer().toString();
		assertTrue("Sprint Plan Story XML should contain issue link: " + spXml,
				spXml.contains("<Link>showIssueInformation.do?issueID=" + story.getId()
						+ "&amp;issueType=Story&amp;projectName=" + project.getName() + "</Link>"));

		// 3b. Sprint Backlog Tree (/showSprintBacklogTreeListInfo)
		resetRequestForNextAction("/showSprintBacklogTreeListInfo");
		request.setHeader("Referer", "?PID=" + project.getName());
		addRequestParameter("sprintID", String.valueOf(sprint.getId()));
		actionPerform();
		verifyNoActionErrors();
		JSONArray tree = new JSONArray(response.getWriterBuffer().toString());
		JSONObject storyNode = tree.getJSONObject(0);
		JSONObject taskNode = storyNode.getJSONArray("children").getJSONObject(0);
		assertTrue("Sprint Backlog Story Link missing: " + storyNode.getString("Link"),
				storyNode.getString("Link").contains("issueID=" + story.getId())
						&& storyNode.getString("Link").contains("issueType=Story"));
		assertTrue("Sprint Backlog Task Link missing: " + taskNode.getString("Link"),
				taskNode.getString("Link").contains("issueID=" + task.getId())
						&& taskNode.getString("Link").contains("issueType=Task"));

		// 4. TaskBoard (/getTaskBoardStoryTaskList)
		resetRequestForNextAction("/getTaskBoardStoryTaskList");
		request.setHeader("Referer", "?PID=" + project.getName());
		addRequestParameter("UserID", "ALL");
		addRequestParameter("sprintID", String.valueOf(sprint.getId()));
		actionPerform();
		verifyNoActionErrors();
		JSONObject tbStory = new JSONObject(response.getWriterBuffer().toString()).getJSONArray("Stories").getJSONObject(0);
		JSONObject tbTask = tbStory.getJSONArray("Tasks").getJSONObject(0);
		assertTrue("TaskBoard Story Link missing: " + tbStory.getString("Link"),
				tbStory.getString("Link").contains("issueID=" + story.getId())
						&& tbStory.getString("Link").contains("issueType=Story"));
		assertTrue("TaskBoard Task Link missing: " + tbTask.getString("Link"),
				tbTask.getString("Link").contains("issueID=" + task.getId())
						&& tbTask.getString("Link").contains("issueType=Task"));

		// 5. Retrospective (/showRetrospective2)
		resetRequestForNextAction("/showRetrospective2");
		request.setHeader("Referer", "?PID=" + project.getName());
		addRequestParameter("sprintID", String.valueOf(sprint.getId()));
		actionPerform();
		verifyNoActionErrors();
		String retroXml = response.getWriterBuffer().toString();
		assertTrue("Retrospective XML should contain issue link: " + retroXml,
				retroXml.contains("<Link>showIssueInformation.do?issueID=" + retro.getId()
						+ "&amp;issueType=Retrospective&amp;projectName=" + project.getName() + "</Link>"));

		// 6. Unplanned (/GetUnplannedItems)
		resetRequestForNextAction("/GetUnplannedItems");
		request.setHeader("Referer", "?PID=" + project.getName());
		addRequestParameter("SprintID", String.valueOf(sprint.getId()));
		actionPerform();
		verifyNoActionErrors();
		String unplannedXml = response.getWriterBuffer().toString();
		assertTrue("Unplanned XML should contain issue link: " + unplannedXml,
				unplannedXml.contains("<Link>showIssueInformation.do?issueID=" + unplanned.getObjectId()
						+ "&amp;issueType=Unplanned&amp;projectName=" + project.getName() + "</Link>"));
	}

	public void testViewIssueInfoAndAjaxGetIssueInfoLoadAllFourIssueTypes() throws Exception {
		ProjectObject project = createDbProject("DETAIL_PROJ", "Detail Project");
		AccountObject dev = createProjectMember("u_detail", "Alice Wang", "Pass1234!", project, RoleEnum.ScrumTeam);
		SprintObject sprint = createSprint(project, "Detail Sprint", -1, 2);

		StoryObject story = createStory(project, sprint.getId(), "Detail Story", 8, 95, 70);
		TaskObject task = createTask(project, story, "Detail Task", 5.0, 3.5, 1.5);
		task.setHandlerId(dev.getId());
		task.save();

		RetrospectiveObject retro = new RetrospectiveObject(project.getId());
		retro.setName("Improve CI speed")
				.setDescription("Parallelize builds")
				.setType(RetrospectiveObject.TYPE_IMPROVEMENT)
				.setStatus(RetrospectiveObject.STATUS_NEW)
				.setSprintId(sprint.getId())
				.save();

		UnplannedObject unplanned = new UnplannedObject();
		unplanned.setProjectObjectId(project.getId())
				.setSprintObjectId(sprint.getId())
				.setName("DB index tuning")
				.setHandlerId(dev.getId())
				.setEstimation(2)
				.setActual(2)
				.setNotes("Added index")
				.setStatus(UnplannedStatus.CLOSED)
				.save();

		// Attach file to Story and insert an UNKNOWN history row to confirm noise filtering
		File tmp = File.createTempFile("issue_info_", ".txt");
		try {
			Files.write(tmp.toPath(), "attachment bytes".getBytes(StandardCharsets.UTF_8));
			AttachFileDao.getInstance().create(new AttachFileObject()
					.setProjectId(project.getId())
					.setIssueId(story.getId())
					.setIssueType(IssueType.STORY)
					.setFileName("notes.txt")
					.setDiskFile("")
					.setFileSize(16)
					.setContentType("text/plain")
					.setContent(tmp));
		} finally {
			tmp.delete();
		}
		executeRawSql("INSERT INTO `history` (`issue_object_id`, `issue_type`, `history_type`, `new_value`, `project_object_id`, `account_object_id`, `create_time`) VALUES ("
				+ story.getId() + ", " + IssueType.STORY.getIndex() + ", " + HistoryType.UNKNOWN.getIndex()
				+ ", 'noise', " + project.getId() + ", " + dev.getId() + ", " + (System.currentTimeMillis() + 500) + ")");

		loginSession(dev);

		// 1. /viewIssueInfo for Story
		setRequestPathInfo("/viewIssueInfo");
		addRequestParameter("projectName", project.getName());
		addRequestParameter("issueID", String.valueOf(story.getId()));
		addRequestParameter("issueType", "Story");
		actionPerform();
		verifyNoActionErrors();
		verifyForward("scrumIssue");
		IssueDetailView storyView = (IssueDetailView) request.getAttribute("issue");
		assertNotNull(storyView);
		assertEquals("Story", storyView.getCategory());
		assertEquals("Detail Story", storyView.getSummary());
		assertEquals("8", storyView.getEstimated());
		assertEquals(String.valueOf(sprint.getId()), storyView.getSprintID());

		// 2. /viewIssueInfo for Task (same numeric id=1 disambiguated by issueType=Task!)
		resetRequestForNextAction("/viewIssueInfo");
		addRequestParameter("projectName", project.getName());
		addRequestParameter("issueID", String.valueOf(task.getId()));
		addRequestParameter("issueType", "Task");
		actionPerform();
		verifyNoActionErrors();
		verifyForward("scrumIssue");
		IssueDetailView taskView = (IssueDetailView) request.getAttribute("issue");
		assertEquals("Task", taskView.getCategory());
		assertEquals("Detail Task", taskView.getSummary());
		assertEquals("Alice Wang", taskView.getAssignto());
		assertEquals("5", taskView.getEstimated());

		// 3. /viewIssueInfo for Retrospective
		resetRequestForNextAction("/viewIssueInfo");
		addRequestParameter("projectName", project.getName());
		addRequestParameter("issueID", String.valueOf(retro.getId()));
		addRequestParameter("issueType", "Retrospective");
		actionPerform();
		verifyNoActionErrors();
		verifyForward("scrumIssue");
		IssueDetailView retroView = (IssueDetailView) request.getAttribute("issue");
		assertEquals("Improvement", retroView.getCategory());
		assertEquals("Improve CI speed", retroView.getSummary());
		assertEquals("Parallelize builds", retroView.getDescription());

		// 4. /viewIssueInfo for Unplanned
		resetRequestForNextAction("/viewIssueInfo");
		addRequestParameter("projectName", project.getName());
		addRequestParameter("issueID", String.valueOf(unplanned.getObjectId()));
		addRequestParameter("issueType", "Unplanned");
		actionPerform();
		verifyNoActionErrors();
		verifyForward("scrumIssue");
		IssueDetailView unplannedView = (IssueDetailView) request.getAttribute("issue");
		assertEquals("Unplanned", unplannedView.getCategory());
		assertEquals("DB index tuning", unplannedView.getSummary());
		assertEquals("Alice Wang", unplannedView.getAssignto());

		// 5. /viewIssueInfo invalid issueID -> error forward
		resetRequestForNextAction("/viewIssueInfo");
		addRequestParameter("issueID", "999999");
		addRequestParameter("issueType", "Story");
		actionPerform();
		verifyForward("error");

		// 6. /ajaxGetIssueInfo for Story -> child Task relationship + attach file + filtered history
		resetRequestForNextAction("/ajaxGetIssueInfo");
		addRequestParameter("issueID", String.valueOf(story.getId()));
		addRequestParameter("issueType", "Story");
		actionPerform();
		verifyNoActionErrors();
		String storyXml = response.getWriterBuffer().toString();
		assertTrue(storyXml.contains("<Result>true</Result>"));
		assertTrue("Story should list child task relationship: " + storyXml,
				storyXml.contains("<RelationID>" + task.getId() + "</RelationID>")
						&& storyXml.contains("<RelationType>parent of</RelationType>")
						&& storyXml.contains("<RelationIssueType>Task</RelationIssueType>"));
		assertTrue("Story should list attached file: " + storyXml, storyXml.contains("<Filename>notes.txt</Filename>"));
		assertFalse("UNKNOWN history noise must be filtered out: " + storyXml, storyXml.contains("<Field>Unknown</Field>"));

		// 7. /ajaxGetIssueInfo for Task -> parent Story relationship
		resetRequestForNextAction("/ajaxGetIssueInfo");
		addRequestParameter("issueID", String.valueOf(task.getId()));
		addRequestParameter("issueType", "Task");
		actionPerform();
		verifyNoActionErrors();
		String taskXml = response.getWriterBuffer().toString();
		assertTrue("Task should list parent story relationship: " + taskXml,
				taskXml.contains("<RelationID>" + story.getId() + "</RelationID>")
						&& taskXml.contains("<RelationType>child of</RelationType>")
						&& taskXml.contains("<RelationIssueType>Story</RelationIssueType>"));
	}

	public void testGetSprintsComboInfoAllReturnsAllFirstThenDescendingNewestToOldest() throws Exception {
		ProjectObject project = createDbProject("COMBO_PROJ", "Sprint Combo Project");
		AccountObject sm = createProjectMember("sm_combo", "SM Combo", "Pass1234!", project, RoleEnum.ScrumMaster);

		// Create 3 past sprints in chronological order (oldest -> newest)
		SprintObject sprintOld = createSprint(project, "Old Sprint", -60, 2);
		SprintObject sprintMid = createSprint(project, "Mid Sprint", -40, 2);
		SprintObject sprintNew = createSprint(project, "Newest Sprint", -20, 2);

		loginSession(sm);
		setRequestPathInfo("/GetSprintsComboInfoAll");
		request.setHeader("Referer", "?PID=" + project.getName());
		actionPerform();

		verifyNoActionErrors();
		JSONObject json = new JSONObject(response.getWriterBuffer().toString());
		JSONArray sprints = json.getJSONArray("Sprints");
		assertEquals(4, sprints.length());
		assertEquals("ALL", sprints.getJSONObject(0).getString("Id"));
		assertEquals(String.valueOf(sprintNew.getId()), sprints.getJSONObject(1).getString("Id"));
		assertEquals(String.valueOf(sprintMid.getId()), sprints.getJSONObject(2).getString("Id"));
		assertEquals(String.valueOf(sprintOld.getId()), sprints.getJSONObject(3).getString("Id"));

		// CurrentSprint falls back to latest sprint when no sprint covers today
		assertEquals(String.valueOf(sprintNew.getId()), json.getJSONObject("CurrentSprint").getString("Id"));
	}

	public void testShowRetrospectiveAndUnplannedSupportAllPastSprintsAndLatestFallback() {
		ProjectObject project1 = createDbProject("RETRO_PROJ_1", "Retro Project 1");
		ProjectObject project2 = createDbProject("RETRO_PROJ_2", "Retro Project 2");
		AccountObject sm = createProjectMember("sm_retro", "SM Retro", "Pass1234!", project1, RoleEnum.ScrumMaster);

		// Only past sprints exist (no current sprint today -> previously returned 0 retrospectives!)
		SprintObject pastSprint1 = createSprint(project1, "Past Sprint 1", -40, 2);
		SprintObject pastSprint2 = createSprint(project1, "Past Sprint 2", -20, 2);
		SprintObject otherProjSprint = createSprint(project2, "Other Project Sprint", -20, 2);

		RetrospectiveObject imp1 = new RetrospectiveObject(project1.getId());
		imp1.setName("Improve test coverage")
				.setDescription("Add Action ITs")
				.setType(RetrospectiveObject.TYPE_IMPROVEMENT)
				.setStatus(RetrospectiveObject.STATUS_NEW)
				.setSprintId(pastSprint1.getId())
				.save();

		RetrospectiveObject good2 = new RetrospectiveObject(project1.getId());
		good2.setName("Fast TaskBoard")
				.setDescription("100x faster")
				.setType(RetrospectiveObject.TYPE_GOOD)
				.setStatus(RetrospectiveObject.STATUS_NEW)
				.setSprintId(pastSprint2.getId())
				.save();

		RetrospectiveObject otherRetro = new RetrospectiveObject(project2.getId());
		otherRetro.setName("Other Project Secret")
				.setDescription("Must not leak")
				.setType(RetrospectiveObject.TYPE_GOOD)
				.setStatus(RetrospectiveObject.STATUS_NEW)
				.setSprintId(otherProjSprint.getId())
				.save();

		UnplannedObject pastUnplanned = new UnplannedObject();
		pastUnplanned.setProjectObjectId(project1.getId())
				.setSprintObjectId(pastSprint2.getId())
				.setName("Latest Past Unplanned")
				.setHandlerId(sm.getId())
				.setEstimation(4)
				.setActual(4)
				.setNotes("Done")
				.setStatus(UnplannedStatus.CLOSED)
				.save();

		loginSession(sm);

		// 1. /showRetrospective2 with sprintID=ALL returns items from BOTH past sprints, excluding project2
		setRequestPathInfo("/showRetrospective2");
		request.setHeader("Referer", "?PID=" + project1.getName());
		addRequestParameter("sprintID", "ALL");
		actionPerform();
		verifyNoActionErrors();
		String allXml = response.getWriterBuffer().toString();
		assertTrue("ALL must include pastSprint1 Improvement: " + allXml, allXml.contains("Improve test coverage"));
		assertTrue("ALL must include pastSprint2 Good: " + allXml, allXml.contains("Fast TaskBoard"));
		assertFalse("ALL must not leak project2 retrospectives: " + allXml, allXml.contains("Other Project Secret"));

		// 2. /showRetrospective2 with specific older pastSprint1 ID returns only pastSprint1's item
		resetRequestForNextAction("/showRetrospective2");
		request.setHeader("Referer", "?PID=" + project1.getName());
		addRequestParameter("sprintID", String.valueOf(pastSprint1.getId()));
		actionPerform();
		verifyNoActionErrors();
		String s1Xml = response.getWriterBuffer().toString();
		assertTrue("Specific past sprint must return its retrospective: " + s1Xml, s1Xml.contains("Improve test coverage"));
		assertFalse("Specific past sprint must not include other sprint's item: " + s1Xml, s1Xml.contains("Fast TaskBoard"));

		// 3. /showRetrospective2 with omitted sprintID falls back cleanly to latest sprint (pastSprint2)
		resetRequestForNextAction("/showRetrospective2");
		request.setHeader("Referer", "?PID=" + project1.getName());
		actionPerform();
		verifyNoActionErrors();
		String fallbackXml = response.getWriterBuffer().toString();
		assertTrue("Default fallback should load latest sprint's retrospective: " + fallbackXml,
				fallbackXml.contains("Fast TaskBoard"));
		assertFalse("Default fallback should not include older sprint's item: " + fallbackXml,
				fallbackXml.contains("Improve test coverage"));

		// 4. /GetUnplannedItems with empty SprintID also falls back cleanly to latest sprint (pastSprint2)
		resetRequestForNextAction("/GetUnplannedItems");
		request.setHeader("Referer", "?PID=" + project1.getName());
		addRequestParameter("SprintID", "");
		actionPerform();
		verifyNoActionErrors();
		String unplannedFallbackXml = response.getWriterBuffer().toString();
		assertTrue("Unplanned empty SprintID should fall back to latest sprint: " + unplannedFallbackXml,
				unplannedFallbackXml.contains("Latest Past Unplanned"));
	}

	public void testOrphanTaskViewDetailAndAddDropExistingTaskWorkflow() throws Exception {
		ProjectObject project = createDbProject("ORPHAN_PROJ", "Orphan Task Project");
		AccountObject dev = createProjectMember("dev_orphan", "Orphan Dev", "Pass1234!", project, RoleEnum.ScrumTeam);
		SprintObject sprint = createSprint(project, "Orphan Sprint", -1, 2);
		StoryObject story = createStory(project, sprint.getId(), "Target Story", 5, 90, 50);

		// Create a wild/orphan task with storyId = null (matching Add Existing Task items)
		TaskObject orphanTask = new TaskObject(project.getId());
		orphanTask.setName("Orphan Existing Task")
				.setNotes("No parent story")
				.setEstimate(3.0)
				.setRemains(3.0)
				.setActual(0.0)
				.setStoryId(null)
				.setHandlerId(dev.getId())
				.save();
		assertNull("Orphan task must persist with NULL story_id", TaskObject.get(orphanTask.getId()).getStoryId());

		loginSession(dev);

		// 1. /showAddExistedTask2 lists the orphan task with a valid showIssueInformation link
		setRequestPathInfo("/showAddExistedTask2");
		request.setHeader("Referer", "?PID=" + project.getName());
		addRequestParameter("sprintID", String.valueOf(sprint.getId()));
		addRequestParameter("issueID", String.valueOf(story.getId()));
		actionPerform();
		verifyNoActionErrors();
		String existingXml = response.getWriterBuffer().toString();
		assertTrue("Add Existing Task XML must include orphan task link: " + existingXml,
				existingXml.contains("showIssueInformation.do?issueID=" + orphanTask.getId()
						+ "&amp;issueType=Task&amp;projectName=" + project.getName()));

		// 2. /viewIssueInfo for orphan task must NOT throw NPE on null storyId
		resetRequestForNextAction("/viewIssueInfo");
		addRequestParameter("projectName", project.getName());
		addRequestParameter("issueID", String.valueOf(orphanTask.getId()));
		addRequestParameter("issueType", "Task");
		actionPerform();
		verifyNoActionErrors();
		verifyForward("scrumIssue");
		IssueDetailView orphanView = (IssueDetailView) request.getAttribute("issue");
		assertNotNull(orphanView);
		assertEquals("Task", orphanView.getCategory());
		assertEquals("Orphan Existing Task", orphanView.getSummary());
		assertEquals("None", orphanView.getSprintID());
		assertEquals("0", orphanView.getReleaseID());

		// 3. /ajaxGetIssueInfo for orphan task must NOT throw NPE on null storyId
		resetRequestForNextAction("/ajaxGetIssueInfo");
		addRequestParameter("issueID", String.valueOf(orphanTask.getId()));
		addRequestParameter("issueType", "Task");
		actionPerform();
		verifyNoActionErrors();
		String ajaxXml = response.getWriterBuffer().toString();
		assertTrue("ajaxGetIssueInfo must return Result=true for orphan task: " + ajaxXml,
				ajaxXml.contains("<Result>true</Result>") && ajaxXml.contains("<Relationships></Relationships>"));

		// 4. /addExistedTask attaches orphan task (null -> storyId) without NPE
		resetRequestForNextAction("/addExistedTask");
		request.setHeader("Referer", "?PID=" + project.getName());
		addRequestParameter("sprintID", String.valueOf(sprint.getId()));
		addRequestParameter("issueID", String.valueOf(story.getId()));
		addRequestParameter("selected", new String[] { String.valueOf(orphanTask.getId()) });
		actionPerform();
		verifyNoActionErrors();
		assertEquals(Long.valueOf(story.getId()), TaskObject.get(orphanTask.getId()).getStoryId());

		// 5. /ajaxRemoveSprintTask drops task back to orphan (storyId -> null) without NPE
		resetRequestForNextAction("/ajaxRemoveSprintTask");
		request.setHeader("Referer", "?PID=" + project.getName());
		addRequestParameter("sprintID", String.valueOf(sprint.getId()));
		addRequestParameter("issueID", String.valueOf(orphanTask.getId()));
		addRequestParameter("parentID", String.valueOf(story.getId()));
		actionPerform();
		verifyNoActionErrors();
		assertNull("Dropped task must return to NULL story_id", TaskObject.get(orphanTask.getId()).getStoryId());
	}
}
