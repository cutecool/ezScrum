package ntut.csie.ezScrum.web.dataObject;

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

import ntut.csie.ezScrum.dao.consts.ReleaseFieldConsts;
import ntut.csie.ezScrum.dao.exception.DaoCheckException;
import ntut.csie.ezScrum.dao.po.ProjectObject;
import ntut.csie.ezScrum.dao.po.ReleaseObject;
import ntut.csie.ezScrum.dao.po.SprintObject;
import ntut.csie.ezScrum.dao.po.StoryObject;
import ntut.csie.ezScrum.issue.sql.service.core.Configuration;
import ntut.csie.ezScrum.issue.sql.service.core.IQueryValueSet;
import ntut.csie.ezScrum.issue.sql.service.internal.MySQLQuerySet;
import ntut.csie.ezScrum.issue.sql.service.tool.internal.MySQLControl;
import ntut.csie.ezScrum.refactoring.manager.ProjectManager;
import ntut.csie.ezScrum.test.CreateData.CreateProject;
import ntut.csie.ezScrum.test.CreateData.InitialSQL;
import ntut.csie.ezScrum.util.DateUtil;

public class ReleaseObjectTest {
	private MySQLControl mControl = null;
	private Configuration mConfig = null;
	private CreateProject mCP = null;
	private final int mPROJECT_COUNT = 1;
	private ReleaseObject mRelease = null;
	private ProjectObject mProject = null;

	@Before
	public void setUp() throws DaoCheckException {
		mConfig = new Configuration();
		mConfig.setTestMode(true);
		mConfig.save();

		InitialSQL ini = new InitialSQL(mConfig);
		ini.exe();

		mCP = new CreateProject(mPROJECT_COUNT);
		mCP.exeCreate();

		mControl = new MySQLControl(mConfig);
		mControl.connect();

		mProject = mCP.getAllProjects().get(0);
		mRelease = createRelease();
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
	public void testSaveCreateNewRelease() throws SQLException, DaoCheckException {
		// Test Data
		String releaseName = "TEST_RELEASE_NAME";
		String releaseDescription = "TEST_RELEASE_DESCRIPTION";
		String releaseStartDate = "2015/08/03";
		String releaseDueDate = "2015/10/31";

		// Create release object
		ReleaseObject release = new ReleaseObject();
		release.setName(releaseName).setDescription(releaseDescription)
				.setStartDate(releaseStartDate).setDueDate(releaseDueDate)
				.setProjectId(mProject.getId())
				.save();

		// 從資料庫撈出 Release
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(ReleaseFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(ReleaseFieldConsts.ID, release.getId());

		String query = valueSet.getSelectQuery();
		ResultSet result = mControl.executeQuery(query);
		ReleaseObject releaseCreated = null;
		if (result.next()) {
			releaseCreated = convert(result);
		}
		// Close result set
		closeResultSet(result);

		// assert
		assertNotNull(releaseCreated);
		assertEquals(release.getId(), releaseCreated.getId());
		assertEquals(release.getProjectId(), releaseCreated.getProjectId());
		assertEquals(releaseName, releaseCreated.getName());
		assertEquals(releaseDescription, releaseCreated.getDescription());
		assertEquals(releaseStartDate, releaseCreated.getStartDateString());
		assertEquals(releaseDueDate, releaseCreated.getEndDateString());
	}

	@Test
	public void testSaveUpdateRelease() throws DaoCheckException {
		// Test Data
		String releaseName = "TEST_RELEASE_NAME_NEW";
		String releaseDescription = "TEST_RELEASE_DESCRIPTION_NEW";
		String releaseStartDate = "2015/06/03";
		String releaseDueDate = "2015/08/31";

		// Update Release
		mRelease.setName(releaseName).setDescription(releaseDescription)
				.setStartDate(releaseStartDate).setDueDate(releaseDueDate)
				.save();

		ReleaseObject release = ReleaseObject.get(mRelease.getId());

		// assert
		assertEquals(releaseName, release.getName());
		assertEquals(releaseDescription, release.getDescription());
		assertEquals(releaseStartDate, release.getStartDateString());
		assertEquals(releaseDueDate, release.getEndDateString());
	}

	@Test
	public void testDelete() {
		// Get releaseId
		long releaseId = mRelease.getId();
		// Assert release exist
		assertNotNull(mRelease);
		// Delete release
		boolean deleteStatus = mRelease.delete();
		// Assert Delete Status
		assertTrue(deleteStatus);

		// Reload release object
		ReleaseObject release = ReleaseObject.get(releaseId);
		// Assert release object is null
		assertNull(release);
	}

	@Test
	public void testContainsSprint() throws DaoCheckException {
		ReleaseObject release = new ReleaseObject();
		release.setName("TEST_RELEASE").setStartDate("2015/08/01")
				.setDueDate("2015/08/31").setProjectId(mProject.getId()).save();
		SprintObject sprint1 = new SprintObject();
		sprint1.setGoal("TEST_SPRINT_GOAL_1").setStartDate(DateUtil.stringToDate("2015/07/24"))
				.setEndDate(DateUtil.stringToDate("2015/08/01")).setProjectId(mProject.getId()).save();
		SprintObject sprint2 = new SprintObject();
		sprint2.setGoal("TEST_SPRINT_GOAL_2").setStartDate(DateUtil.stringToDate("2015/08/31"))
				.setEndDate(DateUtil.stringToDate("2015/09/06")).setProjectId(mProject.getId()).save();
		SprintObject sprint3 = new SprintObject();
		sprint3.setGoal("TEST_SPRINT_GOAL_3").setStartDate(DateUtil.stringToDate("2015/08/15"))
				.setEndDate(DateUtil.stringToDate("2015/08/21")).setProjectId(mProject.getId()).save();
		// assert
		assertFalse(release.containsSprint(sprint1));
		assertFalse(release.containsSprint(sprint2));
		assertTrue(release.containsSprint(sprint3));
	}

	@Test
	public void testGetSprints() throws DaoCheckException {
		ReleaseObject release = new ReleaseObject();
		release.setName("TEST_RELEASE").setStartDate("2015/08/01")
				.setDueDate("2015/08/31").setProjectId(mProject.getId()).save();
		SprintObject sprint1 = new SprintObject();
		sprint1.setGoal("TEST_SPRINT_GOAL_1").setStartDate(DateUtil.stringToDate("2015/08/01"))
				.setEndDate(DateUtil.stringToDate("2015/08/07")).setProjectId(mProject.getId()).save();
		SprintObject sprint2 = new SprintObject();
		sprint2.setGoal("TEST_SPRINT_GOAL_2").setStartDate(DateUtil.stringToDate("2015/08/08"))
				.setEndDate(DateUtil.stringToDate("2015/08/14")).setProjectId(mProject.getId()).save();
		SprintObject sprint3 = new SprintObject();
		sprint3.setGoal("TEST_SPRINT_GOAL_3").setStartDate(DateUtil.stringToDate("2015/08/15"))
				.setEndDate(DateUtil.stringToDate("2015/08/21")).setProjectId(mProject.getId()).save();
		// assert sprint count
		assertEquals(3, release.getSprintsByRelease().size());
		// assert sprint 1
		assertEquals(sprint1.getId(), release.getSprintsByRelease().get(0).getId());
		assertEquals(sprint1.getGoal(), release.getSprintsByRelease().get(0)
				.getGoal());
		assertEquals(sprint1.getStartDateString(), release.getSprintsByRelease().get(0)
				.getStartDateString());
		assertEquals(sprint1.getEndDateString(), release.getSprintsByRelease().get(0)
				.getEndDateString());
		// assert sprint 2
		assertEquals(sprint2.getId(), release.getSprintsByRelease().get(1).getId());
		assertEquals(sprint2.getGoal(), release.getSprintsByRelease().get(1)
				.getGoal());
		assertEquals(sprint2.getStartDateString(), release.getSprintsByRelease().get(1)
				.getStartDateString());
		assertEquals(sprint2.getEndDateString(), release.getSprintsByRelease().get(1)
				.getEndDateString());
		// assert sprint 3
		assertEquals(sprint3.getId(), release.getSprintsByRelease().get(2).getId());
		assertEquals(sprint3.getGoal(), release.getSprintsByRelease().get(2)
				.getGoal());
		assertEquals(sprint3.getStartDateString(), release.getSprintsByRelease().get(2)
				.getStartDateString());
		assertEquals(sprint3.getEndDateString(), release.getSprintsByRelease().get(2)
				.getEndDateString());
	}

	@Test
	public void testGetStories() {
		// Test Data
		String storyName = "TEST_STORY_NAME_";
		String storyNotes = "TEST_STORY_NOTES_";
		String storyHowtodemo = "TEST_STORY_HOW_TO_DEMO_";
		int storyEstimate = 8;
		int storyImportance = 96;

		// Create Sprint
		SprintObject sprint = new SprintObject();
		sprint.setInterval(2).setAvailableHours(100).setMembers(4)
				.setGoal("TEST_SPRINT_GOAL")
				.setDailyInfo("TEST_SPRINT_DAILY_INFO")
				.setStartDate(DateUtil.stringToDate("2015/08/03"))
				.setDemoDate(DateUtil.stringToDate("2015/08/17"))
				.setEndDate(DateUtil.stringToDate("2015/08/17"))
				.setProjectId(mProject.getId())
				.save();

		// Create Story 1
		StoryObject story1 = new StoryObject();
		story1.setSprintId(sprint.getId())
				.setProjectId(mProject.getId())
				.setName(storyName + 1)
				.setEstimate(storyEstimate)
				.setStatus(StoryObject.STATUS_UNCHECK).setNotes(storyNotes + 1)
				.setImportance(storyImportance)
				.setHowToDemo(storyHowtodemo + 1).save();

		// Create Story 2
		StoryObject story2 = new StoryObject();
		story2.setSprintId(sprint.getId())
				.setName(storyName + 2)
				.setProjectId(mProject.getId())
				.setEstimate(storyEstimate)
				.setStatus(StoryObject.STATUS_UNCHECK).setNotes(storyNotes + 2)
				.setImportance(storyImportance)
				.setHowToDemo(storyHowtodemo + 2).save();

		// Create Story 3
		StoryObject story3 = new StoryObject();
		story3.setSprintId(sprint.getId())
				.setName(storyName + 3)
				.setProjectId(mProject.getId())
				.setEstimate(storyEstimate)
				.setStatus(StoryObject.STATUS_UNCHECK).setNotes(storyNotes + 3)
				.setImportance(storyImportance)
				.setHowToDemo(storyHowtodemo + 3).save();

		// GetStories
		List<StoryObject> stories = mRelease.getStories();

		// Assert
		assertEquals(3, stories.size());

		for (int i = 0; i < stories.size(); i++) {
			assertEquals(storyName + (i + 1), stories.get(i).getName());
			assertEquals(storyNotes + (i + 1), stories.get(i).getNotes());
			assertEquals(storyHowtodemo + (i + 1), stories.get(i)
					.getHowToDemo());
			assertEquals(storyEstimate, stories.get(i).getEstimate());
			assertEquals(storyImportance, stories.get(i).getImportance());
			assertEquals(StoryObject.STATUS_UNCHECK, stories.get(i).getStatus());
			assertEquals(sprint.getId(), stories.get(i).getSprintId().longValue());
		}
	}

	@Test
	public void testGetDoneStoryByDate() {
		// Test Data
		String storyName = "TEST_STORY_NAME_";
		String storyNotes = "TEST_STORY_NOTES_";
		String storyHowtodemo = "TEST_STORY_HOW_TO_DEMO_";
		int storyEstimate = 8;
		int storyImportance = 96;

		// Create Sprint
		SprintObject sprint = new SprintObject();
		sprint.setInterval(2).setAvailableHours(100).setMembers(4)
				.setGoal("TEST_SPRINT_GOAL")
				.setDailyInfo("TEST_SPRINT_DAILY_INFO")
				.setStartDate(DateUtil.stringToDate("2015/08/03"))
				.setDemoDate(DateUtil.stringToDate("2015/08/17"))
				.setEndDate(DateUtil.stringToDate("2015/08/17"))
				.setProjectId(mProject.getId())
				.save();

		// Create Story 1
		StoryObject story1 = new StoryObject();
		story1.setSprintId(sprint.getId())
				.setName(storyName + 1)
				.setProjectId(mProject.getId())
				.setEstimate(storyEstimate)
				.setStatus(StoryObject.STATUS_UNCHECK).setNotes(storyNotes + 1)
				.setImportance(storyImportance)
				.setHowToDemo(storyHowtodemo + 1).save();

		// Create Story 2
		StoryObject story2 = new StoryObject();
		story2.setSprintId(sprint.getId())
				.setName(storyName + 2)
				.setProjectId(mProject.getId())
				.setEstimate(storyEstimate)
				.setStatus(StoryObject.STATUS_UNCHECK).setNotes(storyNotes + 2)
				.setImportance(storyImportance)
				.setHowToDemo(storyHowtodemo + 2).save();

		// Create Story 3
		StoryObject story3 = new StoryObject();
		story3.setSprintId(sprint.getId())
				.setName(storyName + 3)
				.setProjectId(mProject.getId())
				.setEstimate(storyEstimate)
				.setStatus(StoryObject.STATUS_UNCHECK).setNotes(storyNotes + 3)
				.setImportance(storyImportance)
				.setHowToDemo(storyHowtodemo + 3).save();
		
		assertEquals(3, mRelease.getStories().size());
		assertEquals(0.0, mRelease.getDoneStoryAmount());
		
		story1.setStatus(StoryObject.STATUS_DONE).save();
		assertEquals(3, mRelease.getStories().size());
		assertEquals(1.0, mRelease.getDoneStoryAmount());
		
		story2.setStatus(StoryObject.STATUS_DONE).save();
		assertEquals(3, mRelease.getStories().size());
		assertEquals(2.0, mRelease.getDoneStoryAmount());
		
		story3.setStatus(StoryObject.STATUS_DONE).save();
		assertEquals(3, mRelease.getStories().size());
		assertEquals(3.0, mRelease.getDoneStoryAmount());
	}
	
	@Test
	public void testContains() throws DaoCheckException {
		ReleaseObject release = new ReleaseObject();
		release.setStartDate("2015/08/24");
		release.setDueDate("2015/08/31");
		release.setProjectId(mProject.getId());
		release.save();
		assertFalse(release.contains(DateUtil.dayFilter("2015/08/23")));
		assertTrue(release.contains(DateUtil.dayFilter("2015/08/24")));
		assertTrue(release.contains(DateUtil.dayFilter("2015/08/25")));
		assertTrue(release.contains(DateUtil.dayFilter("2015/08/26")));
		assertTrue(release.contains(DateUtil.dayFilter("2015/08/27")));
		assertTrue(release.contains(DateUtil.dayFilter("2015/08/28")));
		assertTrue(release.contains(DateUtil.dayFilter("2015/08/29")));
		assertTrue(release.contains(DateUtil.dayFilter("2015/08/30")));
		assertTrue(release.contains(DateUtil.dayFilter("2015/08/31")));
		assertFalse(release.contains(DateUtil.dayFilter("2015/09/01")));
	}

	private ReleaseObject createRelease() throws DaoCheckException {
		// Test Data
		String releaseName = "TEST_RELEASE_NAME";
		String releaseDescription = "TEST_RELEASE_DESCRIPTION";
		String releaseStartDate = "2015/08/03";
		String releaseDueDate = "2015/10/31";

		// Create release object
		ReleaseObject release = new ReleaseObject();
		release.setName(releaseName).setDescription(releaseDescription)
				.setStartDate(releaseStartDate).setDueDate(releaseDueDate)
				.setProjectId(mProject.getId()).save();

		// assert
		assertNotSame(-1, release.getId());
		assertEquals(mProject.getId(), release.getProjectId());
		assertEquals(releaseName, release.getName());
		assertEquals(releaseDescription, release.getDescription());
		assertEquals(releaseStartDate, release.getStartDateString());
		assertEquals(releaseDueDate, release.getEndDateString());
		return release;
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
	
	private ReleaseObject convert(ResultSet result) throws SQLException {
		ReleaseObject release = new ReleaseObject();
		release.setId(result.getLong(ReleaseFieldConsts.ID))
				.setReleaseId(result.getLong(ReleaseFieldConsts.RELEASE_ID))
				.setProjectId(result.getLong(ReleaseFieldConsts.PROJECT_ID))
				.setName(result.getString(ReleaseFieldConsts.NAME))
				.setDescription(result.getString(ReleaseFieldConsts.DESCRIPTION))
				.setStartDate(toDateString(result.getTimestamp(ReleaseFieldConsts.START_DATE)))
				.setDueDate(toDateString(result.getTimestamp(ReleaseFieldConsts.END_DATE)))
				.setCreateTime(result.getLong(ReleaseFieldConsts.CREATE_TIME))
				.setUpdateTime(result.getLong(ReleaseFieldConsts.UPDATE_TIME));
		return release;
	}
	
	private String toDateString(Timestamp timestamp) {
		Date date = new Date(timestamp.getTime());
		return DateUtil.dateToString(date);
	}
}
