package ntut.csie.ezScrum.dao;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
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
import ntut.csie.ezScrum.web.dataObject.StoryObject;

public class StoryDaoTest extends BaseDaoTest {
	
	private static Logger logger = LoggerFactory.getLogger(StoryDaoTest.class);
	
	@Rule
	public TestName testname = new TestName();
	
	@Before
	public void setUp() throws SQLException {
		logger.debug("[test] ==> {}", testname.getMethodName());
		initialSql.clearAllData();
		initialSql.createProjectData();
	}

	@Test
	public void Should_CreateSuccess_When_CreateStory() throws DaoCheckException {
		// Given
		final long projectId = 1;
		final Long sprintId = 1L;
		final String storyName = "TEST_STORY";
		final String storyNote = "TEST_NOTE";
		final int estimation = 13;
		final int importance = 99;
		final int value = 99;
		
		StoryObject story = new StoryObject();
		story.setProjectId(projectId)
			.setSprintId(sprintId)
			.setName(storyName)
			.setNotes(storyNote)
			.setEstimate(estimation)
			.setImportance(importance)
			.setValue(value);
		
		// When
		long id = StoryDao.getInstance().create(story);
		
		// Then
		StoryObject storyFromDB = getStoryById(id);
		Objects.requireNonNull(storyFromDB);
		assertEquals(1, storyFromDB.getId());
		assertEquals(1, storyFromDB.getStoryId());
		assertEquals(projectId, storyFromDB.getProjectId());
		assertEquals(storyName, storyFromDB.getName());
		assertEquals(StoryObject.STATUS_UNCHECK, storyFromDB.getStatus());
		assertEquals(storyNote, storyFromDB.getNotes());
		assertEquals(sprintId, storyFromDB.getSprintId());
		assertEquals(estimation, storyFromDB.getEstimate());
		assertEquals(importance, storyFromDB.getImportance());
		assertEquals(value, storyFromDB.getValue());
		assertTrue(storyFromDB.getCreateTime() > 0);
		assertTrue(storyFromDB.getUpdateTime() > 0);
	}

	@Test
	public void Should_GetOneStory_When_GetStoryById() throws SQLException, DaoCheckException {
		// Given
		final long ID = 2;
		initialSql.createStoryData();
		
		// When
		StoryObject story = StoryDao.getInstance().get(ID);
		
		// Then
		assertNotNull(story);
		assertEquals(ID, story.getId());
		assertEquals(222, story.getStoryId());
		assertEquals("TEST_STORY_2", story.getName());
		assertEquals(8, story.getEstimate());
		assertEquals(98, story.getImportance());
		assertEquals(80, story.getValue());
		assertEquals(StoryObject.STATUS_UNCHECK, story.getStatus());
		assertEquals("TEST_NOTE", story.getNotes());
		assertEquals("TEST_DEMO", story.getHowToDemo());
		assertEquals(2, story.getProjectId());
		assertNull(story.getSprintId());
		assertTrue(story.getCreateTime() > 0);
		assertTrue(story.getUpdateTime() > 0);
	}
	
	@Test
	public void Should_UpdateSuccess_When_UpdateFirstStory() throws SQLException, DaoCheckException, InterruptedException {
		// Given
		final long ID = 1;
		initialSql.createStoryData();
		
		final String name = "Update_Story";
		final String note = "Update_Note";
		final int estimation = 20;
		final int importance = 50;
		final int value = 10;
		final int status = StoryObject.STATUS_DONE;
		final Long sprintId = 35L;
		
		// When
		StoryObject story = StoryDao.getInstance().get(ID);
		Thread.sleep(100);
		story.setName(name)
				.setNotes(note)
				.setEstimate(estimation)
				.setImportance(importance)
				.setValue(value)
				.setStatus(status)
				.setSprintId(sprintId);
		boolean result = StoryDao.getInstance().update(story);
		assertEquals(true, result);

		// Then
		StoryObject storyFromDB = StoryDao.getInstance().get(ID);
		assertEquals(ID, story.getId());
		assertEquals(111, storyFromDB.getStoryId());
		assertEquals(name, storyFromDB.getName());
		assertEquals(note, storyFromDB.getNotes());
		assertEquals(estimation, storyFromDB.getEstimate());
		assertEquals(importance, storyFromDB.getImportance());
		assertEquals(value, storyFromDB.getValue());
		assertEquals(status, StoryObject.STATUS_DONE);
		assertEquals(story.getProjectId(), storyFromDB.getProjectId());
		assertEquals(sprintId, storyFromDB.getSprintId());
		assertEquals(story.getCreateTime(), storyFromDB.getCreateTime());
		assertTrue(storyFromDB.getUpdateTime() > story.getUpdateTime());
	}
	
	@Test
	public void Should_DeleteSuccess_When_DeleteOneStory() throws SQLException, DaoCheckException {
		// Given
		initialSql.createStoryData();
		
		// When
		boolean result = StoryDao.getInstance().delete(1);
		
		// Then
		assertTrue(result);
		StoryObject story = StoryDao.getInstance().get(1);
		assertNull(story);
	}
	
	@Test
	public void Should_GetThreeStories_WhenGetStoryInSpecificSprint() throws SQLException, DaoCheckException {
		// Given
		initialSql.create9StoryData();
		final Long sprintId = 1L;
		
		// When
		List<StoryObject> stories = StoryDao.getInstance().getStoriesBySprintId(sprintId);
		
		// Then
		assertEquals(3, stories.size());
		assertEquals(1, stories.get(0).getId());
		assertEquals(3, stories.get(1).getId());
		assertEquals(9, stories.get(2).getId());
	}
	
	@Test
	public void Should_GetTwoStories_WhenGetStoriesWithoutSprint() throws SQLException, DaoCheckException {
		// Given
		initialSql.create9StoryData();
		final long projectId = 1;
		
		// When
		List<StoryObject> stories = StoryDao.getInstance().getStoriesWithoutSprint(projectId);
		
		// Then
		assertEquals(2, stories.size());
		assertEquals(2, stories.get(0).getId());
		assertEquals(8, stories.get(1).getId());
	}
	
	@Test
	public void Should_GetSixStories_WhenGetStoryByProjectId() throws SQLException, DaoCheckException {
		// Given
		initialSql.create9StoryData();
		final long projectId = 1;
		
		// When
		List<StoryObject> stories = StoryDao.getInstance().getStoriesByProjectId(projectId);
		
		// Then
		assertEquals(6, stories.size());
		assertEquals(1, stories.get(0).getId());
		assertEquals(2, stories.get(1).getId());
		assertEquals(3, stories.get(2).getId());
		assertEquals(7, stories.get(3).getId());
		assertEquals(8, stories.get(4).getId());
		assertEquals(9, stories.get(5).getId());
	}
}
