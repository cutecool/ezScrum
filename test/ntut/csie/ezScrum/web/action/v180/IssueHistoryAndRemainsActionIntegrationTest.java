package ntut.csie.ezScrum.web.action.v180;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import org.codehaus.jettison.json.JSONArray;
import org.codehaus.jettison.json.JSONObject;

import ntut.csie.ezScrum.dao.enums.HistoryType;
import ntut.csie.ezScrum.dao.enums.IssueType;
import ntut.csie.ezScrum.dao.enums.RoleEnum;
import ntut.csie.ezScrum.dao.enums.TaskStatus;
import ntut.csie.ezScrum.dao.vo.AccountObject;
import ntut.csie.ezScrum.dao.vo.ProjectObject;
import ntut.csie.ezScrum.dao.vo.SprintObject;
import ntut.csie.ezScrum.dao.vo.StoryObject;
import ntut.csie.ezScrum.dao.vo.TaskObject;

/**
 * Action-level integration tests for:
 * 1. /showIssueHistory: filtering UNKNOWN & blank entries, legacy Mantis status formatting (10/50/80/90),
 *    PARTNERS & HOWTODEMO formatting, unassigned & orphan handler handling, and CREATE_TASK creation history.
 * 2. /showSprintBacklogTreeListInfo: replaying open task remains from ESTIMATION when no REMAINS history exists,
 *    whole number point formatting, and Handler nick_name display.
 * 3. /getSprintBurndownChartData: ensuring closed tasks still contribute to RealPoint before their close date.
 */
public class IssueHistoryAndRemainsActionIntegrationTest extends AbstractV180ActionIntegrationTest {

	public IssueHistoryAndRemainsActionIntegrationTest(String testName) {
		super(testName);
	}

	public void testShowIssueHistoryFiltersNoiseAndFormatsLegacyStatusPartnersAndHandler() throws Exception {
		ProjectObject project = createDbProject("HIST_PROJ", "History Project");
		AccountObject dev = createProjectMember("u_jess", "Jess Lin", "Pass1234!", project, RoleEnum.ScrumTeam);
		SprintObject sprint = createSprint(project, "History Sprint", -2, 2);
		StoryObject story = createStory(project, sprint.getId(), "History Story", 8, 90, 50);
		TaskObject task = createTask(project, story, "History Task", 8.0, 8.0, 0.0);

		long baseTime = System.currentTimeMillis() + 1000L;
		int taskTypeIdx = IssueType.TASK.getIndex();

		// Insert UNKNOWN noise, blank status/note edge cases, legacy status codes, partners, how-to-demo, and handlers
		executeRawSql("INSERT INTO `history` (`issue_object_id`, `issue_type`, `history_type`, `new_value`, `project_object_id`, `account_object_id`, `create_time`) VALUES "
				+ "(" + task.getId() + ", " + taskTypeIdx + ", " + HistoryType.UNKNOWN.getIndex() + ", 'noise', " + project.getId() + ", " + dev.getId() + ", " + (baseTime + 100) + "), "
				+ "(" + task.getId() + ", " + taskTypeIdx + ", " + HistoryType.STATUS.getIndex() + ", '10', " + project.getId() + ", " + dev.getId() + ", " + (baseTime + 200) + "), "
				+ "(" + task.getId() + ", " + taskTypeIdx + ", " + HistoryType.STATUS.getIndex() + ", '50', " + project.getId() + ", " + dev.getId() + ", " + (baseTime + 300) + "), "
				+ "(" + task.getId() + ", " + taskTypeIdx + ", " + HistoryType.STATUS.getIndex() + ", '80', " + project.getId() + ", " + dev.getId() + ", " + (baseTime + 400) + "), "
				+ "(" + task.getId() + ", " + taskTypeIdx + ", " + HistoryType.STATUS.getIndex() + ", '90', " + project.getId() + ", " + dev.getId() + ", " + (baseTime + 500) + "), "
				+ "(" + task.getId() + ", " + taskTypeIdx + ", " + HistoryType.PARTNERS.getIndex() + ", 'Alice;Bob', " + project.getId() + ", " + dev.getId() + ", " + (baseTime + 600) + "), "
				+ "(" + task.getId() + ", " + taskTypeIdx + ", " + HistoryType.HOWTODEMO.getIndex() + ", 'Verify API', " + project.getId() + ", " + dev.getId() + ", " + (baseTime + 700) + "), "
				+ "(" + task.getId() + ", " + taskTypeIdx + ", " + HistoryType.HANDLER.getIndex() + ", '" + dev.getId() + "', " + project.getId() + ", " + dev.getId() + ", " + (baseTime + 800) + "), "
				+ "(" + task.getId() + ", " + taskTypeIdx + ", " + HistoryType.HANDLER.getIndex() + ", '0', " + project.getId() + ", " + dev.getId() + ", " + (baseTime + 900) + "), "
				+ "(" + task.getId() + ", " + taskTypeIdx + ", " + HistoryType.HANDLER.getIndex() + ", '999999', " + project.getId() + ", " + dev.getId() + ", " + (baseTime + 1000) + ")");

		loginSession(dev);
		setRequestPathInfo("/showIssueHistory");
		request.setHeader("Referer", "?PID=" + project.getName());
		addRequestParameter("issueID", String.valueOf(task.getId()));
		addRequestParameter("issueType", IssueType.TASK.getName());
		actionPerform();

		verifyNoActionErrors();
		JSONObject json = new JSONObject(response.getWriterBuffer().toString());
		JSONArray histories = json.getJSONArray("IssueHistories");
		assertTrue("Should have formatted history entries", histories.length() > 0);

		List<String> types = new ArrayList<>();
		List<String> descriptions = new ArrayList<>();
		for (int i = 0; i < histories.length(); i++) {
			JSONObject h = histories.getJSONObject(i);
			String type = h.getString("HistoryType");
			String desc = h.getString("Description");
			assertFalse("Unknown history type must be filtered out", "Unknown".equalsIgnoreCase(type));
			assertFalse("Blank description must be filtered out for type=" + type, desc == null || desc.trim().isEmpty());
			types.add(type);
			descriptions.add(desc);
		}

		// Task creation must record Create Task # (not Create Story #)
		assertTrue("Expected Create Task # in " + types, types.contains(HistoryType.CREATE_TASK.getDescription()));
		assertFalse("Must not record Create Story # for a Task", types.contains(HistoryType.CREATE_STORY.getDescription()));

		// Legacy Mantis status codes formatted cleanly (10->new, 50->assigned, 80/90->closed)
		assertTrue("Expected status new in " + descriptions, descriptions.contains("Change [Status] to new"));
		assertTrue("Expected status assigned in " + descriptions, descriptions.contains("Change [Status] to assigned"));
		assertTrue("Expected status closed in " + descriptions, descriptions.contains("Change [Status] to closed"));
		assertFalse("Raw Mantis status codes must not leak into descriptions",
				descriptions.stream().anyMatch(d -> d.endsWith("to 50") || d.endsWith("to 80") || d.endsWith("to 90")));

		// Partners & HowToDemo formatted cleanly
		assertTrue("Expected Partners history type in " + types, types.contains("Partners"));
		assertTrue("Expected Partners description in " + descriptions,
				descriptions.stream().anyMatch(d -> d.contains("Alice;Bob")));
		assertTrue("Expected HowToDemo description in " + descriptions,
				descriptions.stream().anyMatch(d -> d.contains("Verify API")));

		// Handler resolved to nick_name, unassigned "0" -> Remove handler, orphan 999999 -> safe fallback without NPE
		assertTrue("Expected handler nick_name Jess Lin in " + descriptions,
				descriptions.contains("Change Handler to Jess Lin"));
		assertTrue("Expected Remove handler in " + descriptions,
				descriptions.contains("Remove handler"));
	}

	public void testSprintBacklogTreeListReplaysRemainsFromEstimationAndBurndownCountsClosedTaskBeforeCloseDate()
			throws Exception {
		ProjectObject project = createDbProject("REMAIN_PROJ", "Remains Replay Project");
		AccountObject dev = createProjectMember("u_dev", "Simon Tu", "Pass1234!", project, RoleEnum.ScrumTeam);

		// Sprint starts 7 days ago, spans 2 weeks so there are guaranteed multiple weekdays before today
		SprintObject sprint = createSprint(project, "Replay Sprint", -7, 2);
		StoryObject story = createStory(project, sprint.getId(), "Replay Story", 13, 95, 60);

		// Pick 3 deterministic weekdays within [sprintStart .. today]: createDay < beforeCloseDay < closeDay
		List<Date> pastWeekdays = new ArrayList<>();
		for (int offset = -7; offset <= 0; offset++) {
			Date candidate = daysOffset(offset, 12);
			Calendar cal = Calendar.getInstance();
			cal.setTime(candidate);
			int dow = cal.get(Calendar.DAY_OF_WEEK);
			if (dow != Calendar.SATURDAY && dow != Calendar.SUNDAY) {
				pastWeekdays.add(candidate);
			}
		}
		assertTrue("Need at least 3 weekdays in sprint history window", pastWeekdays.size() >= 3);
		Date createDay = pastWeekdays.get(0);
		Date beforeCloseDay = pastWeekdays.get(1);
		Date closeDay = pastWeekdays.get(2);

		// Task 1: Open task with ONLY ESTIMATION=8 history (no REMAINS history — simulates migrated v1.5 open task)
		TaskObject openTask = createTask(project, story, "Migrated Open Task", 8.0, 8.0, 0.0);
		openTask.setHandlerId(dev.getId());
		openTask.setStatus(TaskStatus.CHECKOUT);
		openTask.save();

		// Task 2: Task estimated at 6h on createDay, closed (remains=0) on closeDay
		TaskObject closedTask = createTask(project, story, "Closed Mid-Sprint Task", 6.0, 0.0, 6.0);
		closedTask.setHandlerId(dev.getId());
		closedTask.setStatus(TaskStatus.DONE);
		closedTask.save();

		long createTs = createDay.getTime() - 3 * 3600 * 1000L; // 09:00 on createDay
		long closeTs = closeDay.getTime() + 2 * 3600 * 1000L;  // 14:00 on closeDay
		int taskTypeIdx = IssueType.TASK.getIndex();

		// Replace history for deterministic timestamp replay
		executeRawSql("DELETE FROM `history` WHERE `issue_object_id` IN (" + openTask.getId() + ", " + closedTask.getId()
				+ ") AND `issue_type` = " + taskTypeIdx);
		executeRawSql("UPDATE `task` SET `create_time` = " + createTs + " WHERE `id` IN ("
				+ openTask.getId() + ", " + closedTask.getId() + ")");
		executeRawSql("INSERT INTO `history` (`issue_object_id`, `issue_type`, `history_type`, `new_value`, `project_object_id`, `account_object_id`, `create_time`) VALUES "
				// openTask: created + estimation 8 on createDay, NO REMAINS history
				+ "(" + openTask.getId() + ", " + taskTypeIdx + ", " + HistoryType.CREATE_TASK.getIndex() + ", '" + openTask.getId() + "', " + project.getId() + ", " + dev.getId() + ", " + createTs + "), "
				+ "(" + openTask.getId() + ", " + taskTypeIdx + ", " + HistoryType.ESTIMATION.getIndex() + ", '8', " + project.getId() + ", " + dev.getId() + ", " + (createTs + 1000) + "), "
				// closedTask: created + estimation 6 on createDay, closed + remains 0 on closeDay
				+ "(" + closedTask.getId() + ", " + taskTypeIdx + ", " + HistoryType.CREATE_TASK.getIndex() + ", '" + closedTask.getId() + "', " + project.getId() + ", " + dev.getId() + ", " + createTs + "), "
				+ "(" + closedTask.getId() + ", " + taskTypeIdx + ", " + HistoryType.ESTIMATION.getIndex() + ", '6', " + project.getId() + ", " + dev.getId() + ", " + (createTs + 1000) + "), "
				+ "(" + closedTask.getId() + ", " + taskTypeIdx + ", " + HistoryType.STATUS.getIndex() + ", 'closed', " + project.getId() + ", " + dev.getId() + ", " + closeTs + "), "
				+ "(" + closedTask.getId() + ", " + taskTypeIdx + ", " + HistoryType.REMAINS.getIndex() + ", '0', " + project.getId() + ", " + dev.getId() + ", " + (closeTs + 1000) + ")");

		loginSession(dev);

		// 1. /showSprintBacklogTreeListInfo: openTask must show remains "8" (not "0") and Handler "Simon Tu"
		setRequestPathInfo("/showSprintBacklogTreeListInfo");
		request.setHeader("Referer", "?PID=" + project.getName());
		addRequestParameter("sprintID", String.valueOf(sprint.getId()));
		actionPerform();
		verifyNoActionErrors();

		JSONArray tree = new JSONArray(response.getWriterBuffer().toString());
		assertEquals(1, tree.length());
		JSONArray children = tree.getJSONObject(0).getJSONArray("children");
		JSONObject openTaskNode = null;
		for (int i = 0; i < children.length(); i++) {
			JSONObject node = children.getJSONObject(i);
			if (node.getString("ID").equals(String.valueOf(openTask.getId()))) {
				openTaskNode = node;
				break;
			}
		}
		assertNotNull("Open task should appear in Sprint Backlog tree", openTaskNode);
		assertEquals("Simon Tu", openTaskNode.getString("Handler"));
		assertEquals("8", openTaskNode.getString("Estimate"));
		// Check day column 1 (Date_1) is "8", NOT "0" and NOT "8.0"
		assertEquals("Open task with only ESTIMATION history must replay 8h remaining, not 0",
				"8", openTaskNode.getString("Date_1"));

		// 2. /getSprintBurndownChartData (Type=task): before close date RealPoint=14 (8+6), on/after close date RealPoint=8
		resetRequestForNextAction("/getSprintBurndownChartData");
		request.setHeader("Referer", "?PID=" + project.getName());
		addRequestParameter("SprintID", String.valueOf(sprint.getId()));
		addRequestParameter("Type", "task");
		actionPerform();
		verifyNoActionErrors();

		JSONObject chartJson = new JSONObject(response.getWriterBuffer().toString());
		assertTrue(chartJson.getBoolean("success"));
		JSONArray points = chartJson.getJSONArray("Points");

		SimpleDateFormat chartDateFmt = new SimpleDateFormat("yyyy/MM/dd");
		String dayBeforeCloseKey = chartDateFmt.format(beforeCloseDay);
		String closeDayKey = chartDateFmt.format(closeDay);
		String latestWeekdayKey = chartDateFmt.format(pastWeekdays.get(pastWeekdays.size() - 1));

		String beforeCloseReal = null;
		String closeDayReal = null;
		String latestReal = null;
		for (int i = 0; i < points.length(); i++) {
			JSONObject pt = points.getJSONObject(i);
			String d = pt.getString("Date");
			if (d.equals(dayBeforeCloseKey)) {
				beforeCloseReal = pt.getString("RealPoint");
			} else if (d.equals(closeDayKey)) {
				closeDayReal = pt.getString("RealPoint");
			} else if (d.equals(latestWeekdayKey)) {
				latestReal = pt.getString("RealPoint");
			}
		}

		assertEquals("Weekday before close should still include closedTask's 6h (8+6=14)", "14", beforeCloseReal);
		assertEquals("Close weekday should drop closedTask's 6h leaving openTask's 8h", "8", closeDayReal);
		assertEquals("Latest weekday should remain 8h from openTask", "8", latestReal);
	}
}
