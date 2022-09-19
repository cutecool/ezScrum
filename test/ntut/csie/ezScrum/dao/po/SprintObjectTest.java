package ntut.csie.ezScrum.dao.po;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Date;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import ntut.csie.ezScrum.dao.consts.SprintFieldConsts;
import ntut.csie.ezScrum.dao.vo.RetrospectiveObject;
import ntut.csie.ezScrum.dao.vo.SprintObject;
import ntut.csie.ezScrum.dao.vo.StoryObject;
import ntut.csie.ezScrum.dao.vo.TaskObject;
import ntut.csie.ezScrum.issue.sql.service.core.Configuration;
import ntut.csie.ezScrum.issue.sql.service.core.IQueryValueSet;
import ntut.csie.ezScrum.issue.sql.service.internal.MySQLQuerySet;
import ntut.csie.ezScrum.issue.sql.service.tool.internal.MySQLControl;
import ntut.csie.ezScrum.refactoring.manager.ProjectManager;
import ntut.csie.ezScrum.test.CreateData.CreateProject;
import ntut.csie.ezScrum.test.CreateData.InitialSQL;
import ntut.csie.ezScrum.util.DateUtil;

public class SprintObjectTest {
	
	private static final String sprintGoal = "TEST_SPRINT_GOAL";
	private static final String sprintDailyInfo = "TEST_SPRINT_DAILY_INFO";
	private static final String sprintDemoPlace = "TEST_SPRINT_DEMO_PLACE";
	private static final String sprintStartDate = "2015/05/28";
	private static final String sprintDemoDate = "2015/06/11";
	private static final String sprintDueDate = "2015/06/11";
	
	private MySQLControl mControl = null;
	private Configuration mConfig = null;
	private CreateProject mCP = null;
	private static final int mPROJECT_COUNT = 1;
	private long mProjectId = -1;
	private long mSprintId = -1;

	@Before
	public void setUp() {
		mConfig = new Configuration();
		mConfig.setTestMode(true);
		mConfig.save();

		InitialSQL ini = new InitialSQL(mConfig);
		ini.exe();

		mCP = new CreateProject(mPROJECT_COUNT);
		mCP.exeCreate();

		mControl = new MySQLControl(mConfig);
		mControl.connect();

		mProjectId = mCP.getAllProjects().get(0).getId();

		// create Sprint
		SprintObject sprint = createSprint();
		mSprintId = sprint.getId();
	}

	@After
	public void tearDown() {
		InitialSQL ini = new InitialSQL(mConfig);
		ini.exe();

		// 刪除外部檔案
		ProjectManager projectManager = new ProjectManager();
		projectManager.deleteAllProject();

		// 讓 config 回到 Production 模式
		mConfig.setTestMode(false);
		mConfig.save();

		mConfig = null;
		mControl = null;
		mCP = null;
	}

	@Test
	public void testSaveCreateNewSprint() throws SQLException {
		// Test Data
		int sprintInterval = 2;
		int membersNumbre = 4;
		int hoursCanCommit = 150;
		int focusFactor = 80;

		// create sprint object
		SprintObject sprint = new SprintObject();
		sprint.setProjectId(mProjectId).setInterval(sprintInterval).setMembers(membersNumbre)
				.setAvailableHours(hoursCanCommit).setFocusFactor(focusFactor)
				.setGoal(sprintGoal).setStartDate(DateUtil.stringToDate(sprintStartDate))
				.setEndDate(DateUtil.stringToDate(sprintDueDate)).setDailyInfo(sprintDailyInfo)
				.setDemoDate(DateUtil.stringToDate(sprintDemoDate)).setDemoPlace(sprintDemoPlace)
				.save();

		// 從資料庫撈出 Sprint
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(SprintFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(SprintFieldConsts.ID, sprint.getId());

		String query = valueSet.getSelectQuery();
		ResultSet result = mControl.executeQuery(query);
		SprintObject sprintFromDB = null;
		if (result.next()) {
			sprintFromDB = convert(result);
		}
		closeResultSet(result);

		// assert
		assertNotNull(sprintFromDB);
		assertEquals(sprintInterval, sprintFromDB.getInterval());
		assertEquals(membersNumbre, sprintFromDB.getMembers());
		assertEquals(hoursCanCommit, sprintFromDB.getAvailableHours());
		assertEquals(focusFactor, sprintFromDB.getFocusFactor());
		assertEquals(sprintGoal, sprintFromDB.getGoal());
		assertEquals(sprintDailyInfo, sprintFromDB.getDailyInfo());
		assertEquals(sprintDemoPlace, sprintFromDB.getDemoPlace());
		assertEquals(sprintStartDate, sprintFromDB.getStartDateString());
		assertEquals(sprintDemoDate, sprintFromDB.getDemoDateString());
		assertEquals(sprintDueDate, sprintFromDB.getEndDateString());
	}

	@Test
	public void testSaveUpdateSprint() {
		SprintObject sprint = createSprint();

		// Test Data
		int sprintInterval = 3;
		int membersNumbre = 6;
		int hoursCanCommit = 100;
		int focusFactor = 49;

		sprint.setInterval(sprintInterval).setMembers(membersNumbre)
				.setAvailableHours(hoursCanCommit).setFocusFactor(focusFactor)
				.setGoal(sprintGoal).setStartDate(DateUtil.stringToDate(sprintStartDate))
				.setEndDate(DateUtil.stringToDate(sprintDueDate)).setDailyInfo(sprintDailyInfo)
				.setDemoPlace(sprintDemoPlace).setDemoDate(DateUtil.stringToDate(sprintDemoDate))
				.save();

		sprint = SprintObject.get(sprint.getId());

		// assert
		assertEquals(sprintInterval, sprint.getInterval());
		assertEquals(membersNumbre, sprint.getMembers());
		assertEquals(hoursCanCommit, sprint.getAvailableHours());
		assertEquals(focusFactor, sprint.getFocusFactor());
		assertEquals(sprintGoal, sprint.getGoal());
		assertEquals(sprintDailyInfo, sprint.getDailyInfo());
		assertEquals(sprintDemoPlace, sprint.getDemoPlace());
		assertEquals(sprintStartDate, sprint.getStartDateString());
		assertEquals(sprintDemoDate, sprint.getDemoDateString());
		assertEquals(sprintDueDate, sprint.getEndDateString());
	}

	@Test
	public void testDelete() {
		SprintObject sprint = SprintObject.get(mSprintId);
		assertNotNull(sprint);

		// Delete
		boolean deleteStatus = sprint.delete();
		// assert
		assertTrue(deleteStatus);

		sprint = SprintObject.get(mSprintId);
		assertNull(sprint);
	}
	
	@Test
	public void testgetRetrospectiveByType_Good() {
		SprintObject sprint = createSprint();
		List<RetrospectiveObject> retrospectives = sprint.getRetrospectiveByType(RetrospectiveObject.TYPE_GOOD);
		assertEquals(0, retrospectives.size());
		RetrospectiveObject retrospective1 = new RetrospectiveObject();
		retrospective1.setSprintId(sprint.getId()).setProjectId(sprint.getProjectId()).setType(RetrospectiveObject.TYPE_GOOD).save();
		RetrospectiveObject retrospective2 = new RetrospectiveObject();
		retrospective2.setSprintId(sprint.getId()).setProjectId(sprint.getProjectId()).setType(RetrospectiveObject.TYPE_IMPROVEMENT).save();
		RetrospectiveObject retrospective3 = new RetrospectiveObject();
		retrospective3.setSprintId(sprint.getId()).setProjectId(sprint.getProjectId()).setType(RetrospectiveObject.TYPE_GOOD).save();
		retrospectives = sprint.getRetrospectiveByType(RetrospectiveObject.TYPE_GOOD);
		assertEquals(2, retrospectives.size());
		assertEquals(retrospective1.getId(), retrospectives.get(0).getId());
		assertEquals(retrospective3.getId(), retrospectives.get(1).getId());
	}
	
	@Test
	public void testgetRetrospectiveByType_Improvement() {
		SprintObject sprint = createSprint();
		List<RetrospectiveObject> retrospectives = sprint.getRetrospectiveByType(RetrospectiveObject.TYPE_IMPROVEMENT);
		assertEquals(0, retrospectives.size());
		RetrospectiveObject retrospective1 = new RetrospectiveObject();
		retrospective1.setSprintId(sprint.getId()).setProjectId(sprint.getProjectId()).setType(RetrospectiveObject.TYPE_IMPROVEMENT).save();
		RetrospectiveObject retrospective2 = new RetrospectiveObject();
		retrospective2.setSprintId(sprint.getId()).setProjectId(sprint.getProjectId()).setType(RetrospectiveObject.TYPE_GOOD).save();
		RetrospectiveObject retrospective3 = new RetrospectiveObject();
		retrospective3.setSprintId(sprint.getId()).setProjectId(sprint.getProjectId()).setType(RetrospectiveObject.TYPE_IMPROVEMENT).save();
		retrospectives = sprint.getRetrospectiveByType(RetrospectiveObject.TYPE_IMPROVEMENT);
		assertEquals(2, retrospectives.size());
		assertEquals(retrospective1.getId(), retrospectives.get(0).getId());
		assertEquals(retrospective3.getId(), retrospectives.get(1).getId());
	}

	@Test
	public void testContainsTask() {
		SprintObject sprint = SprintObject.get(mSprintId);
		StoryObject story = new StoryObject();
		story.setSprintId(sprint.getId()).setProjectId(mProjectId);
		story.save();
		TaskObject task = new TaskObject();
		task.setProjectId(mProjectId).save();
		assertFalse(sprint.containsTask(task));
		task.setStoryId(story.getId());
		task.save();
		assertTrue(sprint.containsTask(task));
	}

	private SprintObject createSprint() {
		// Test Data
		int sprintInterval = 2;
		int membersNumbre = 4;
		int hoursCanCommit = 150;
		int focusFactor = 80;

		// create sprint object
		SprintObject sprint = new SprintObject();
		sprint.setProjectId(mProjectId).setInterval(sprintInterval).setMembers(membersNumbre)
				.setAvailableHours(hoursCanCommit).setFocusFactor(focusFactor)
				.setGoal(sprintGoal).setStartDate(DateUtil.stringToDate(sprintStartDate))
				.setEndDate(DateUtil.stringToDate(sprintDueDate)).setDailyInfo(sprintDailyInfo)
				.setDemoDate(DateUtil.stringToDate(sprintDemoDate)).setDemoPlace(sprintDemoPlace)
				.save();

		assertNotSame(-1, sprint.getId());
		assertEquals(sprintInterval, sprint.getInterval());
		assertEquals(membersNumbre, sprint.getMembers());
		assertEquals(hoursCanCommit, sprint.getAvailableHours());
		assertEquals(focusFactor, sprint.getFocusFactor());
		assertEquals(sprintGoal, sprint.getGoal());
		assertEquals(sprintDailyInfo, sprint.getDailyInfo());
		assertEquals(sprintDemoPlace, sprint.getDemoPlace());
		assertEquals(sprintStartDate, sprint.getStartDateString());
		assertEquals(sprintStartDate, sprint.getStartDateString());
		assertEquals(sprintDueDate, sprint.getEndDateString());

		return sprint;
	}
	
	@Test
	public void testContains() {
		SprintObject sprint = new SprintObject();
		sprint.setProjectId(mProjectId);
		sprint.setStartDate(DateUtil.stringToDate("2015/08/24"));
		sprint.setEndDate(DateUtil.stringToDate("2015/08/31"));
		sprint.save();
		assertFalse(sprint.isBetweenCurrentDate(DateUtil.dayFilter("2015/08/23")));
		assertTrue(sprint.isBetweenCurrentDate(DateUtil.dayFilter("2015/08/24")));
		assertTrue(sprint.isBetweenCurrentDate(DateUtil.dayFilter("2015/08/25")));
		assertTrue(sprint.isBetweenCurrentDate(DateUtil.dayFilter("2015/08/26")));
		assertTrue(sprint.isBetweenCurrentDate(DateUtil.dayFilter("2015/08/27")));
		assertTrue(sprint.isBetweenCurrentDate(DateUtil.dayFilter("2015/08/28")));
		assertTrue(sprint.isBetweenCurrentDate(DateUtil.dayFilter("2015/08/29")));
		assertTrue(sprint.isBetweenCurrentDate(DateUtil.dayFilter("2015/08/30")));
		assertTrue(sprint.isBetweenCurrentDate(DateUtil.dayFilter("2015/08/31")));
		assertFalse(sprint.isBetweenCurrentDate(DateUtil.dayFilter("2015/09/01")));
	}
	
	@Test
	public void testGetTotalStoryPoints() {
		SprintObject sprint = new SprintObject();
		sprint.setProjectId(mProjectId);
		sprint.setStartDate(DateUtil.stringToDate("2015/08/24"));
		sprint.setEndDate(DateUtil.stringToDate("2015/08/31"));
		sprint.save();
		
		StoryObject story1 = new StoryObject();
		story1.setSprintId(sprint.getId()).setProjectId(mProjectId)
			  .setEstimate(1).save();
		
		StoryObject story2 = new StoryObject();
		story2.setSprintId(sprint.getId()).setProjectId(mProjectId)
			  .setEstimate(2).save();
		
		StoryObject story3 = new StoryObject();
		story3.setSprintId(sprint.getId()).setProjectId(mProjectId)
			  .setEstimate(3).save();
		assertEquals(6, sprint.getTotalStoryPoints());
	}
	
	@Test
	public void testGetStoryUnclosedPoints() {
		SprintObject sprint = new SprintObject();
		sprint.setProjectId(mProjectId);
		sprint.setStartDate(DateUtil.stringToDate("2015/08/24"));
		sprint.setEndDate(DateUtil.stringToDate("2015/08/31"));
		sprint.save();
		
		StoryObject story1 = new StoryObject();
		story1.setSprintId(sprint.getId()).setProjectId(mProjectId)
			  .setEstimate(1).save();
		
		StoryObject story2 = new StoryObject();
		story2.setSprintId(sprint.getId()).setProjectId(mProjectId)
			  .setEstimate(2).setStatus(StoryObject.STATUS_DONE).save();
		
		StoryObject story3 = new StoryObject();
		story3.setSprintId(sprint.getId()).setProjectId(mProjectId)
			  .setEstimate(3).save();
		assertEquals(4.0, sprint.getStoryUnclosedPoints());
	}
	
	@Test
	public void testGetTotalTaskPoints() {
		SprintObject sprint = new SprintObject();
		sprint.setProjectId(mProjectId);
		sprint.setStartDate(DateUtil.stringToDate("2015/08/24"));
		sprint.setEndDate(DateUtil.stringToDate("2015/08/31"));
		sprint.save();
		
		StoryObject story1 = new StoryObject();
		story1.setSprintId(sprint.getId()).setProjectId(mProjectId)
			  .setEstimate(1).save();
		
		StoryObject story2 = new StoryObject();
		story2.setSprintId(sprint.getId()).setProjectId(mProjectId)
			  .setEstimate(2).setStatus(StoryObject.STATUS_DONE).save();
		
		StoryObject story3 = new StoryObject();
		story3.setSprintId(sprint.getId()).setProjectId(mProjectId)
			  .setEstimate(3).save();
		
		TaskObject task1 = new TaskObject();
		task1.setStoryId(story1.getId()).setProjectId(mProjectId)
		     .setEstimate(4).save();
		
		TaskObject task2 = new TaskObject();
		task2.setStoryId(story2.getId()).setProjectId(mProjectId)
		     .setEstimate(5).save();
		
		TaskObject task3 = new TaskObject();
		task3.setStoryId(story3.getId()).setProjectId(mProjectId)
		     .setEstimate(6).save();
		assertEquals(15.0, sprint.getTotalTaskPoints());
	}
	
	@Test
	public void testGetTaskRemainsPoints() {
		SprintObject sprint = new SprintObject();
		sprint.setProjectId(mProjectId);
		sprint.setStartDate(DateUtil.stringToDate("2015/08/24"));
		sprint.setEndDate(DateUtil.stringToDate("2015/08/31"));
		sprint.save();
		
		StoryObject story1 = new StoryObject();
		story1.setSprintId(sprint.getId()).setProjectId(mProjectId)
			  .setEstimate(1).save();
		
		StoryObject story2 = new StoryObject();
		story2.setSprintId(sprint.getId()).setProjectId(mProjectId)
			  .setEstimate(2).setStatus(StoryObject.STATUS_DONE).save();
		
		StoryObject story3 = new StoryObject();
		story3.setSprintId(sprint.getId()).setProjectId(mProjectId)
			  .setEstimate(3).save();
		
		TaskObject task1 = new TaskObject();
		task1.setStoryId(story1.getId()).setProjectId(mProjectId)
		     .setEstimate(4).save();
		
		TaskObject task2 = new TaskObject();
		task2.setStoryId(story2.getId()).setProjectId(mProjectId)
		     .setEstimate(5).save();
		
		TaskObject task3 = new TaskObject();
		task3.setStoryId(story3.getId()).setProjectId(mProjectId)
		     .setEstimate(6).save();
		assertEquals(15.0, sprint.getTaskRemainsPoints());
	}
	
	@Test
	public void testContainsStory() {
		// Test Data
		int sprintInterval = 2;
		int membersNumbre = 4;
		int hoursCanCommit = 150;
		int focusFactor = 80;

		// create sprint object
		SprintObject sprint = new SprintObject();
		sprint.setProjectId(mProjectId).setInterval(sprintInterval).setMembers(membersNumbre)
				.setAvailableHours(hoursCanCommit).setFocusFactor(focusFactor)
				.setGoal(sprintGoal).setStartDate(DateUtil.stringToDate(sprintStartDate))
				.setEndDate(DateUtil.stringToDate(sprintDueDate)).setDailyInfo(sprintDailyInfo)
				.setDemoDate(DateUtil.stringToDate(sprintDemoDate)).setDemoPlace(sprintDemoPlace)
				.save();
		
		// create story
		StoryObject story = new StoryObject();
		story.setSprintId(sprint.getId())
			.setName("Test_Story").setProjectId(mProjectId)
			.setImportance(99).setValue(98)
			.setEstimate(20).setStatus(StoryObject.STATUS_UNCHECK)
			.save();
		
		assertTrue(sprint.containsStory(story));
	}

	private void closeResultSet(ResultSet result) {
		if (result != null) {
			try {
				result.close();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
	}
	
	private SprintObject convert(ResultSet result) throws SQLException {
		SprintObject sprint = new SprintObject();
		sprint.setId(result.getLong(SprintFieldConsts.ID))
				.setProjectId(result.getLong(SprintFieldConsts.PROJECT_ID))
				.setSprintId(result.getLong(SprintFieldConsts.SPRINT_ID))
				.setGoal(result.getString(SprintFieldConsts.GOAL))
		        .setInterval(result.getInt(SprintFieldConsts.INTERVAL))
		        .setMembers(result.getInt(SprintFieldConsts.MEMBERS))
		        .setAvailableHours(result.getInt(SprintFieldConsts.AVAILABLE_HOURS))
		        .setFocusFactor(result.getInt(SprintFieldConsts.FOCUS_FACTOR))
		        .setStartDate(toDate(result.getTimestamp(SprintFieldConsts.START_DATE)))
		        .setEndDate(toDate(result.getTimestamp(SprintFieldConsts.END_DATE)))
		        .setDemoDate(toDate(result.getTimestamp(SprintFieldConsts.DEMO_DATE)))
		        .setDemoPlace(result.getString(SprintFieldConsts.DEMO_PLACE))
		        .setDailyInfo(result.getString(SprintFieldConsts.DAILY_INFO))
		        .setCreateTime(result.getLong(SprintFieldConsts.CREATE_TIME))
		        .setUpdateTime(result.getLong(SprintFieldConsts.UPDATE_TIME));
		return sprint;
	}
	
	private Date toDate(Timestamp timestamp) {
		return new Date(timestamp.getTime());
	}
}
