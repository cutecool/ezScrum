package ntut.csie.ezScrum.dao;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.sql.SQLException;
import java.util.List;
import java.util.Objects;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TestName;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ntut.csie.ezScrum.dao.exception.DaoCheckException;
import ntut.csie.ezScrum.dao.vo.TaskObject;

public class TaskDaoTest extends BaseDaoTest {
	
	private static Logger logger = LoggerFactory.getLogger(TaskDaoTest.class);
	
	@Rule
	public TestName testname = new TestName();
	
	@Before
	public void setUp() throws SQLException {
		logger.debug("[test] ==> {}", testname.getMethodName());
		initialSql.clearAllData();
		initialSql.createProjectData();
	}
	
	@Test
	public void Should_CreateSuccess_When_CreateTask() throws DaoCheckException {
		// Given
		final long projectId = 1;
		final String name = "TEST_TASK";
		final String note = "TEST_NOTE";
		final int estimation = 13;
		final int remains = 13;
		final int actual = 0;
		
		TaskObject task = new TaskObject();
		task.setName(name)
			.setNotes(note)
			.setEstimate(estimation)
			.setRemains(remains)
			.setActual(actual)
			.setProjectId(projectId);
		
		// When
		long id = TaskDao.getInstance().create(task);

		// Then
		TaskObject taskFromDB = getTaskById(id);
		Objects.requireNonNull(taskFromDB);
		
		assertEquals(1, taskFromDB.getId());
		assertEquals(1, taskFromDB.getTaskId());
		assertEquals(projectId, taskFromDB.getProjectId());
		assertNull(taskFromDB.getStoryId());
		assertEquals(name, taskFromDB.getName());
		assertEquals(note, taskFromDB.getNotes());
		assertEquals(estimation, taskFromDB.getEstimate(), 0.0001);
		assertEquals(remains, taskFromDB.getRemains(), 0.0001);
		assertEquals(actual, taskFromDB.getActual(), 0.0001);
		assertTrue(taskFromDB.getCreateTime() > 0);
		assertTrue(taskFromDB.getUpdateTime() > 0);
	}

	@Test
	public void Should_GetOneTask_When_GetTaskById() throws SQLException, DaoCheckException {
		// Given
		final long ID = 2;
		initialSql.createTaskData();
		
		// When
		TaskObject task = TaskDao.getInstance().get(ID);

		// Then
		assertEquals(ID, task.getId());
		assertEquals(222, task.getTaskId());
		assertEquals("TEST_TASK_2", task.getName());
		assertEquals("TEST_NOTE", task.getNotes());
		assertEquals(2, task.getProjectId());
		assertNull(task.getStoryId());
		assertEquals(15, task.getEstimate(), 0.0001);
		assertEquals(5, task.getRemains(), 0.0001);
		assertEquals(3, task.getActual(), 0.0001);
		assertTrue(task.getCreateTime() > 0);
		assertTrue(task.getUpdateTime() > 0);
	}

	@Test
	public void Should_UpdateSuccess_When_UpdateFirstTask() throws DaoCheckException, SQLException, InterruptedException {
		// Given
		final long ID = 1;
		initialSql.createTaskData();
		
		final String name = "Update_Task";
		final String note = "Update_Note";
		final int estimation = 20;
		final int remains = 10;
		final int actual = 5;
		final Long storyId = 35L;
		
		// When
		TaskObject task = TaskDao.getInstance().get(ID);
		Thread.sleep(100);
		task.setName(name)
		        .setNotes(note)
		        .setEstimate(estimation)
		        .setRemains(remains)
		        .setActual(actual)
		        .setStoryId(storyId);
		boolean result = TaskDao.getInstance().update(task);
		assertEquals(true, result);

		// Then
		TaskObject taskFromDB = TaskDao.getInstance().get(ID);
		assertEquals(ID, taskFromDB.getId());
		assertEquals(task.getTaskId(), taskFromDB.getTaskId());
		assertEquals(name, taskFromDB.getName());
		assertEquals(note, taskFromDB.getNotes());
		assertEquals(task.getProjectId(), taskFromDB.getProjectId());
		assertEquals(storyId, taskFromDB.getStoryId());
		assertEquals(estimation, taskFromDB.getEstimate(), 0.0001);
		assertEquals(remains, taskFromDB.getRemains(), 0.0001);
		assertEquals(actual, taskFromDB.getActual(), 0.0001);
		assertEquals(task.getCreateTime(), taskFromDB.getCreateTime());
		assertTrue(taskFromDB.getUpdateTime() > task.getUpdateTime());
	}

	@Test
	public void Should_DeleteSuccess_When_DeleteOneTask() throws SQLException, DaoCheckException {
		// Given
		initialSql.createTaskData();

		// When
		boolean result = TaskDao.getInstance().delete(1);
		
		// Then
		assertTrue(result);
		TaskObject task = TaskDao.getInstance().get(1);
		assertNull(task);
	}

	@Test
	public void Should_GetThreeTasks_WhenGetTaskInSpecificStory() throws SQLException, DaoCheckException {
		// Given
		initialSql.create9TaskData();
		final Long storyUniqueId = 1L;
		
		// When
		List<TaskObject> tasks = TaskDao.getInstance().getTasksByStoryId(storyUniqueId);
		
		// Then
		assertEquals(3, tasks.size());
		assertEquals(1, tasks.get(0).getId());
		assertEquals(3, tasks.get(1).getId());
		assertEquals(9, tasks.get(2).getId());
	}
	
	@Test
	public void Should_GetTwoTasks_WhenGetTasksWithoutStory() throws DaoCheckException, SQLException {
		// Given
		initialSql.create9TaskData();
		final long projectId = 1;
		
		// When
		List<TaskObject> tasks = TaskDao.getInstance().getTasksWithoutStory(projectId);
		
		// Then
		assertEquals(2, tasks.size());
		assertEquals(2, tasks.get(0).getId());
		assertEquals(8, tasks.get(1).getId());
	}
	
	@Test
	public void Should_GetTwoPartnersId_WhenGetPartnersIdOfTask() throws SQLException, DaoCheckException {
		// Given
		initialSql.createIssuePartnersData();
		final long taskId = 111;
		
		// When
		List<Long> partnersId = TaskDao.getInstance().getPartnersIdOfTask(taskId);
		
		// Then
		assertEquals(2, partnersId.size());
		assertEquals(1, partnersId.get(0).longValue());
		assertEquals(2, partnersId.get(1).longValue());
	}
	
	@Test
	public void Should_AddSuccess_When_AddPartnerToTask() throws DaoCheckException {
		// Given
		final long issueId = 3;
		final long partner1Id = 123;
		final long partner2Id = 456;
		final long projectId = 1;
		
		// When
		TaskDao.getInstance().addPartner(issueId, partner1Id, projectId);
		TaskDao.getInstance().addPartner(issueId, partner2Id, projectId);
		
		// Then
		List<Long> partnerIds = TaskDao.getInstance().getPartnersIdOfTask(issueId);
		assertEquals(2, partnerIds.size());
		assertEquals(partner1Id, partnerIds.get(0).longValue());
		assertEquals(partner2Id, partnerIds.get(1).longValue());
	}
	
	@Test
	public void Should_RemoveSuccess_When_RemoveTaskPartnerById() throws SQLException, DaoCheckException {
		// Given
		initialSql.createIssuePartnersData();
		final long issueId = 111;
		final long partnerId = 1;
		
		// When
		boolean result = TaskDao.getInstance().removePartner(issueId, partnerId);
		
		// Then
		assertTrue(result);
		List<Long> ids = TaskDao.getInstance().getPartnersIdOfTask(issueId);
		assertFalse(ids.contains(partnerId));
	}

	@Test
	public void Should_CheckSuccess_WhenPartnerExists() throws DaoCheckException, SQLException {
		// Given
		initialSql.createIssuePartnersData();
		final long issueId = 111;
		final long projectId = 1;
		
		// When
		boolean result = TaskDao.getInstance().partnerExists(issueId, 1, projectId);
		
		// Then
		assertTrue(result);
		
		// When
		result = TaskDao.getInstance().partnerExists(issueId, 3, projectId);
		assertFalse(result);
	}
}
