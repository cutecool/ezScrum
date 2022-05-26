package ntut.csie.ezScrum.dao;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TestName;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ntut.csie.ezScrum.dao.exception.DaoCheckException;
import ntut.csie.ezScrum.util.DateUtil;
import ntut.csie.ezScrum.web.dataObject.SequenceObject;
import ntut.csie.ezScrum.web.dataObject.SprintObject;

public class SprintDaoTest extends BaseDaoTest {
	
	private static Logger logger = LoggerFactory.getLogger(SprintDaoTest.class);
	
	@Rule
	public TestName testname = new TestName();
	
	@Before
	public void setUp() throws SQLException {
		logger.debug("[test] ==> {}", testname.getMethodName());
		initialSql.clearAllData();
		initialSql.createProjectData();
	}

	private Date convertDate(String dateStr) {
		return DateUtil.stringToDate(dateStr);
	}

	@Test
	public void Should_CreateSuccess_When_CreateSprint() throws DaoCheckException {
		// Given
		final long projectId = 1;
		final int sprintInterval = 2;
		final int membersNumbre = 4;
		final int hoursCanCommit = 150;
		final int focusFactor = 80;
		final String goal = "TEST_SPRINT_GOAL";
		final String dailyInfo = "TEST_SPRINT_DAILY_INFO";
		final String demoPlace = "TEST_SPRINT_DEMO_PLACE";
		final String startDate = "2015/05/28";
		final String endDate = "2015/06/12";
		final String demoDate = "2015/06/11";

		SprintObject sprint = new SprintObject();
		sprint.setProjectId(projectId).setInterval(sprintInterval).setMembers(membersNumbre)
				.setAvailableHours(hoursCanCommit).setFocusFactor(focusFactor).setGoal(goal)
				.setStartDate(convertDate(startDate)).setEndDate(convertDate(endDate))
				.setDailyInfo(dailyInfo).setDemoDate(convertDate(demoDate)).setDemoPlace(demoPlace);
		
		// When
		long id = SprintDao.getInstance().create(sprint);
		
		// Then
		SprintObject sprintFromDB = getSprintById(id);
		Objects.requireNonNull(sprintFromDB);
		assertEquals(1, sprintFromDB.getSprintId());
		assertEquals(goal, sprintFromDB.getGoal());
		assertEquals(sprintInterval, sprintFromDB.getInterval());
		assertEquals(membersNumbre, sprintFromDB.getMembers());
		assertEquals(hoursCanCommit, sprintFromDB.getAvailableHours());
		assertEquals(focusFactor, sprintFromDB.getFocusFactor());
		assertEquals(dailyInfo, sprintFromDB.getDailyInfo());
		assertEquals(demoPlace, sprintFromDB.getDemoPlace());
		assertEquals(startDate, DateUtil.dateToString(sprintFromDB.getStartDate()));
		assertEquals(endDate, DateUtil.dateToString(sprintFromDB.getEndDate()));
		assertEquals(demoDate, DateUtil.dateToString(sprintFromDB.getDemoDate()));
		assertEquals(projectId, sprint.getProjectId());
		assertTrue(sprintFromDB.getCreateTime() > 0);
		assertTrue(sprintFromDB.getUpdateTime() > 0);
		
		// Then assert sequence info
		SequenceObject actualSequence = getSequenceByPid(projectId);
		Objects.requireNonNull(actualSequence);
		assertEquals(projectId, actualSequence.getProjectId());
		assertEquals(0, actualSequence.getReleaseIndex());
		assertEquals(1, actualSequence.getSprintIndex());
		assertEquals(0, actualSequence.getIssueIndex());
		assertEquals(0, actualSequence.getTagIndex());
		assertEquals(1, actualSequence.getIncrement());
	}

	@Test
	public void Should_GetOneSprint_When_GetSprintById() throws DaoCheckException, SQLException {
		// Given
		final long ID = 2;
		initialSql.createSprintData();
		
		// When
		SprintObject sprint = SprintDao.getInstance().get(ID);
		
		// Then
		assertNotNull(sprint);
		assertEquals(222, sprint.getSprintId());
		assertEquals("TEST_SPRINT_2", sprint.getGoal());
		assertEquals(3, sprint.getInterval());
		assertEquals(6, sprint.getMembers());
		assertEquals(200, sprint.getAvailableHours());
		assertEquals(70, sprint.getFocusFactor());
		assertEquals("2022/05/15", DateUtil.dateToString(sprint.getStartDate()));
		assertEquals("2022/06/04", DateUtil.dateToString(sprint.getEndDate()));
		assertEquals("2022/06/13-09:00:00", DateUtil.format16ByDate(sprint.getDemoDate()));
		assertEquals("Room 222", sprint.getDemoPlace());
		assertEquals("DAILY INFO", sprint.getDailyInfo());
		assertEquals(2, sprint.getProjectId());
		assertTrue(sprint.getCreateTime() > 0);
		assertTrue(sprint.getUpdateTime() > 0);
	}
	
	@Test
	public void Should_GetTowSprints_When_GetByProjectId() throws DaoCheckException, SQLException {
		// Given
		final long projectId = 1;
		initialSql.createSprintData();
		
		// When
		List<SprintObject> sprints = SprintDao.getInstance().getSprintsByProjectId(projectId);
		
		// Then
		assertEquals(2, sprints.size());
		sprints.forEach(sprint -> assertEquals(projectId, sprint.getProjectId()));
	}

	@Test
	public void Should_GetFourSprints_When_GetByProjectIdAndDuration() throws DaoCheckException, SQLException {
		// Given
		final long projectId = 1;
		final Date date1 = convertDate("2021/06/20");
		final Date date2 = convertDate("2021/08/31");
		initialSql.create9SprintData();
		
		// When
		List<SprintObject> sprints = SprintDao.getInstance().getDurationSprints(projectId, date1, date2);
		
		// Then
		assertEquals(4, sprints.size());
		sprints.forEach(sprint -> assertEquals(projectId, sprint.getProjectId()));
		assertEquals(555, sprints.get(0).getSprintId());
		assertEquals(666, sprints.get(1).getSprintId());
		assertEquals(777, sprints.get(2).getSprintId());
		assertEquals(888, sprints.get(3).getSprintId());
	}
	
	@Test
	public void Should_UpdateSuccess_When_UpdateFirstSprint() throws InterruptedException, SQLException, DaoCheckException {
		// Given
		final long ID = 1;
		initialSql.createSprintData();
		
		final int sprintInterval = 3;
		final int membersNumbre = 5;
		final int hoursCanCommit = 180;
		final int focusFactor = 49;
		final String goal = "TEST_SPRINT_GOAL";
		final String dailyInfo = "TEST_SPRINT_DAILY_INFO";
		final String demoPlace = "TEST_SPRINT_DEMO_PLACE";
		final String startDate = "2015/05/28";
		final String endDate = "2015/06/11";
		final String demoDate = "2015/06/11";

		// When
		SprintObject sprint = SprintDao.getInstance().get(ID);
		Thread.sleep(100);
		sprint.setInterval(sprintInterval)
		        .setMembers(membersNumbre)
		        .setAvailableHours(hoursCanCommit)
		        .setFocusFactor(focusFactor)
		        .setGoal(goal)
		        .setStartDate(convertDate(startDate))
		        .setEndDate(convertDate(endDate))
		        .setDemoDate(convertDate(demoDate))
		        .setDailyInfo(dailyInfo)
		        .setDemoPlace(demoPlace);
		boolean result = SprintDao.getInstance().update(sprint);
		assertTrue(result);

		// Then
		SprintObject sprintFromDB = SprintDao.getInstance().get(ID);
		Objects.requireNonNull(sprintFromDB);
		assertEquals(ID, sprintFromDB.getId());
		assertEquals(111, sprintFromDB.getSprintId());
		assertEquals(goal, sprintFromDB.getGoal());
		assertEquals(sprintInterval, sprintFromDB.getInterval());
		assertEquals(membersNumbre, sprintFromDB.getMembers());
		assertEquals(hoursCanCommit, sprintFromDB.getAvailableHours());
		assertEquals(focusFactor, sprintFromDB.getFocusFactor());
		assertEquals(startDate, sprintFromDB.getStartDateString());
		assertEquals(endDate, sprintFromDB.getEndDateString());
		assertEquals(demoDate, sprintFromDB.getDemoDateString());
		assertEquals(dailyInfo, sprintFromDB.getDailyInfo());
		assertEquals(demoPlace, sprintFromDB.getDemoPlace());
		assertEquals(sprint.getCreateTime(), sprintFromDB.getCreateTime());
		assertTrue(sprintFromDB.getUpdateTime() > sprint.getUpdateTime());
	}

	@Test
	public void Should_DeleteSuccess_When_DeleteOneSprint() throws SQLException, DaoCheckException {
		// Given
		initialSql.createSprintData();
		
		// When
		boolean result = SprintDao.getInstance().delete(1);
		
		// Then
		assertTrue(result);
		SprintObject sprint = SprintDao.getInstance().get(1);
		assertNull(sprint);
	}
	
	@Test
	public void Should_GetLastOneSprint_When_getLatestSprintByProjectId() throws DaoCheckException, SQLException {
		// Given
		initialSql.createSprintData();
		
		// When
		SprintObject sprint1 = SprintDao.getInstance().getLatestSprintByProjectId(1);
		// Then
		assertNotNull(sprint1);
		assertEquals(333, sprint1.getSprintId());
		
		// When
		SprintObject sprint2 = SprintDao.getInstance().getLatestSprintByProjectId(2);
		// Then
		assertNotNull(sprint2);
		assertEquals(222, sprint2.getSprintId());
		
		// When
		SprintObject sprint3 = SprintDao.getInstance().getLatestSprintByProjectId(3);
		// Then
		assertNull(sprint3);
	}

	@Test
	public void Should_GetCurrentSprint_When_GetByCurrentDateAndProjectId() throws DaoCheckException, SQLException {
		// Given
		final long projectId = 1;
		final Date now = convertDate("2021/06/20");
		initialSql.create9SprintData();
		
		// When
		SprintObject sprint = SprintDao.getInstance().getCurrentSprintByProjectId(projectId, now);
		
		// Then
		assertEquals(444, sprint.getSprintId());
	}
}
