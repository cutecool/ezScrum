package ntut.csie.ezScrum.dao;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.sql.SQLException;
import java.util.List;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TestName;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ntut.csie.ezScrum.dao.exception.DaoCheckException;
import ntut.csie.ezScrum.dao.po.TagObject;

public class TagDaoTest extends BaseDaoTest {
	
	private static Logger logger = LoggerFactory.getLogger(TagDaoTest.class);
	
	@Rule
	public TestName testname = new TestName();
	
	@Before
	public void setUp() throws SQLException {
		logger.debug("[test] ==> {}", testname.getMethodName());
		initialSql.clearAllData();
		initialSql.createProjectData();
	}
	
	@Test
	public void Should_CreateSuccess_When_CreateTag() throws DaoCheckException {
		// Given
		final long projectId = 1;
		final String tagName = "TEST_TAG_NAME_1";
		
		TagObject tag = new TagObject();
		tag.setName(tagName).setProjectId(projectId);
		
		// When
		long id = TagDao.getInstance().create(tag);

		// Then
		TagObject tagFromDB = getTagById(id);
		assertEquals(1, tagFromDB.getObjectId());
		assertEquals(1, tagFromDB.getViewId());
		assertEquals(projectId, tagFromDB.getProjectId());
		assertEquals(tagName, tagFromDB.getName());
		assertTrue(tagFromDB.getCreateTime() > 0);
		assertTrue(tagFromDB.getUpdateTime() > 0);
	}
	
	@Test
	public void Should_GetOneTag_When_GetTagById() throws SQLException, DaoCheckException {
		// Given
		final long ID = 2;
		initialSql.createTagData();
		
		// When
		TagObject tag = TagDao.getInstance().get(ID);

		// Then
		assertNotNull(tag);
		assertEquals(ID, tag.getObjectId());
		assertEquals(222, tag.getViewId());
		assertEquals("TEST_TAG_2", tag.getName());
		assertEquals(2, tag.getProjectId());
		assertTrue(tag.getCreateTime() > 0);
		assertTrue(tag.getUpdateTime() > 0);
	}
	
	@Test
	public void Should_UpdateSuccess_When_UpdateFirstTag() throws SQLException, DaoCheckException, InterruptedException {
		// Given
		final long ID = 1;
		initialSql.createTagData();
		
		String name = "Update_Tag";
		
		// When
		TagObject tag = TagDao.getInstance().get(ID);
		Thread.sleep(100);
		tag.setName(name);
		boolean result = TagDao.getInstance().update(tag);
		assertTrue(result);
		
		// Then
		TagObject tagFromDB = TagDao.getInstance().get(ID);
		assertEquals(ID, tagFromDB.getObjectId());
		assertEquals(tag.getViewId(), tagFromDB.getViewId());
		assertEquals(name, tagFromDB.getName());
		assertEquals(tag.getProjectId(), tagFromDB.getProjectId());
		assertEquals(tag.getCreateTime(), tagFromDB.getCreateTime());
		assertTrue(tagFromDB.getUpdateTime() > tag.getUpdateTime());
	}
	
	@Test
	public void Should_DeleteSuccess_When_DeleteOneTag() throws SQLException, DaoCheckException {
		// Given
		initialSql.createTagData();
		
		// When
		boolean result = TagDao.getInstance().delete(1);
		
		// Then
		assertTrue(result);
		TagObject tag = TagDao.getInstance().get(1);
		assertNull(tag);
	}
	
	@Test
	public void Should_GetOneTag_When_GetTagByIdInSpecificProject() throws SQLException, DaoCheckException {
		// Given
		final long projectId = 1;
		final String tagName = "TEST_TAG_3";
		initialSql.createTagData();
		
		// When
		TagObject tag = TagDao.getInstance().getTagByNameInSpecificProject(projectId, tagName);
		
		// assert
		assertNotNull(tag);
		assertEquals(projectId, tag.getProjectId());
		assertEquals(tagName, tag.getName());
	}
	
	@Test
	public void Should_GetThreeTags_WhenGetTagInSpecificProject() throws SQLException, DaoCheckException {
		// Given
		initialSql.create9TagData();
		final Long projectId = 2L;
		
		// When
		List<TagObject> tags = TagDao.getInstance().getTagsOfProject(projectId);
		
		// Then
		assertEquals(3, tags.size());
		assertEquals(2, tags.get(0).getObjectId());
		assertEquals(5, tags.get(1).getObjectId());
		assertEquals(8, tags.get(2).getObjectId());
	}
	
	@Test
	public void Should_GetTwoTags_When_GetTagsInSpecificStory() throws SQLException, DaoCheckException {
		// Given
		final long storyUniqueId = 333L;
		initialSql.create9TagData();
		initialSql.createStoryTagRelationData();
		
		// When
		List<TagObject> tags = TagDao.getInstance().getTagsOfStory(storyUniqueId);
		
		// Then
		assertEquals(2, tags.size());
		assertEquals(3, tags.get(0).getObjectId());
		assertEquals(4, tags.get(1).getObjectId());
	}
	
	@Test
	public void Should_AddSuccess_When_AddTagToStory() throws DaoCheckException, SQLException {
		// Given
		final long projectId = 1;
		final long storyObjectId = 3;
		final long tag1ObjectId = 1;
		final long tag2ObjectId = 3;
		initialSql.createTagData();
		
		// When
		TagDao.getInstance().addTagToStory(storyObjectId, tag1ObjectId, projectId);
		TagDao.getInstance().addTagToStory(storyObjectId, tag2ObjectId, projectId);
		
		// Then
		List<TagObject> tags = TagDao.getInstance().getTagsOfStory(storyObjectId);
		assertEquals(2, tags.size());
		assertEquals(tag1ObjectId, tags.get(0).getObjectId());
		assertEquals(tag2ObjectId, tags.get(1).getObjectId());
	}
	
	@Test
	public void Should_RemoveSuccess_When_RemoveTagById() throws SQLException, DaoCheckException {
		// Given
		initialSql.create9TagData();
		initialSql.createStoryTagRelationData();
		final long storyObjectId = 333;
		final long tagObjectId = 4;
		
		// When
		boolean result = TagDao.getInstance().removeTagFromStory(storyObjectId, tagObjectId);
		
		// Then
		assertTrue(result);
		List<TagObject> tags = TagDao.getInstance().getTagsOfStory(storyObjectId);
		assertEquals(1, tags.size());
		assertEquals(3, tags.get(0).getObjectId());
	}
}
