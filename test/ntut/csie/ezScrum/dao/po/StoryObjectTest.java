package ntut.csie.ezScrum.dao.po;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import ntut.csie.ezScrum.dao.AttachFileDao;
import ntut.csie.ezScrum.dao.StoryDao;
import ntut.csie.ezScrum.dao.TagDao;
import ntut.csie.ezScrum.dao.enums.HistoryType;
import ntut.csie.ezScrum.dao.enums.IssueType;
import ntut.csie.ezScrum.dao.exception.DaoCheckException;
import ntut.csie.ezScrum.dao.vo.AttachFileObject;
import ntut.csie.ezScrum.dao.vo.HistoryObject;
import ntut.csie.ezScrum.dao.vo.ProjectObject;
import ntut.csie.ezScrum.dao.vo.SprintObject;
import ntut.csie.ezScrum.dao.vo.StoryObject;
import ntut.csie.ezScrum.dao.vo.TagObject;
import ntut.csie.ezScrum.dao.vo.TaskObject;
import ntut.csie.ezScrum.issue.sql.service.core.Configuration;
import ntut.csie.ezScrum.refactoring.manager.ProjectManager;
import ntut.csie.ezScrum.test.CreateData.CreateProject;
import ntut.csie.ezScrum.test.CreateData.InitialSQL;

/**
 * 
 * @author samhuang 2015/03/12
 * 
 */
public class StoryObjectTest {
	private Configuration mConfig = null;
	private CreateProject mCP = null;
	private static final int mPROJECT_COUNT = 1;
	private long mProjectId = -1;

	@Before
	public void setUp() {
		mConfig = new Configuration();
		mConfig.setTestMode(true);
		mConfig.save();

		InitialSQL ini = new InitialSQL(mConfig);
		ini.exe();

		mCP = new CreateProject(mPROJECT_COUNT);
		mCP.exeCreate();

		mProjectId = mCP.getAllProjects().get(0).getId();
	}

	@After
	public void tearDown() throws Exception {
		InitialSQL ini = new InitialSQL(mConfig);
		ini.exe();

		// 刪除外部檔案
		ProjectManager projectManager = new ProjectManager();
		projectManager.deleteAllProject();

		// 讓 config 回到 Production 模式
		mConfig.setTestMode(false);
		mConfig.save();
	}

	@Test
	public void testSave_Create_New_Story() throws DaoCheckException {
		StoryObject story = createStory();

		story = StoryDao.getInstance().get(story.getId());
		assertEquals(1, story.getId());
		assertEquals("TEST_NAME", story.getName());
		assertEquals("TEST_NOTE", story.getNotes());
		assertEquals("TEST_HOW_TO_DEMO", story.getHowToDemo());
		assertEquals(1, story.getImportance());
		assertEquals(2, story.getValue());
		assertEquals(3, story.getEstimate());
		assertEquals(StoryObject.STATUS_DONE, story.getStatus());
		assertEquals(1, story.getSprintId().longValue());
	}

	@Test
	public void testSave_Update_Story() {
		StoryObject story = createStory();

		story.setName("TEST_NAME2").setNotes("TEST_NOTE2")
				.setHowToDemo("TEST_HOW_TO_DEMO2").setImportance(2).setValue(3)
				.setEstimate(4).setStatus(StoryObject.STATUS_UNCHECK)
				.setSprintId(2L).save();

		story = StoryObject.get(story.getId());

		assertEquals(1, story.getId());
		assertEquals("TEST_NAME2", story.getName());
		assertEquals("TEST_NOTE2", story.getNotes());
		assertEquals("TEST_HOW_TO_DEMO2", story.getHowToDemo());
		assertEquals(2, story.getImportance());
		assertEquals(3, story.getValue());
		assertEquals(4, story.getEstimate());
		assertEquals(StoryObject.STATUS_UNCHECK, story.getStatus());
		assertEquals(2, story.getSprintId().longValue());
	}

	@Test
	public void testGetHistories() {
		StoryObject story = createStory();

		story.setName("TEST_NAME2").setNotes("TEST_NOTE2")
				.setHowToDemo("TEST_HOW_TO_DEMO2").setImportance(2).setValue(3)
				.setEstimate(4).setStatus(StoryObject.STATUS_UNCHECK)
				.setSprintId(2L).save();

		assertEquals(1, story.getId());
		assertEquals("TEST_NAME2", story.getName());
		assertEquals("TEST_NOTE2", story.getNotes());
		assertEquals("TEST_HOW_TO_DEMO2", story.getHowToDemo());
		assertEquals(2, story.getImportance());
		assertEquals(3, story.getValue());
		assertEquals(4, story.getEstimate());
		assertEquals(StoryObject.STATUS_UNCHECK, story.getStatus());
		assertEquals(2, story.getSprintId().longValue());

		List<HistoryObject> histories = story.getHistories();
		assertEquals(11, histories.size());

		HistoryObject history = histories.get(0);
		assertEquals(HistoryType.CREATE_STORY, history.getHistoryType());
		assertEquals("", history.getNewValue());

		history = histories.get(1);
		assertEquals(HistoryType.APPEND_TO_SPRINT, history.getHistoryType());
		assertEquals("1", history.getNewValue());

		history = histories.get(2);
		assertEquals(HistoryType.NAME, history.getHistoryType());
		assertEquals("TEST_NAME", history.getOldValue());
		assertEquals("TEST_NAME2", history.getNewValue());

		history = histories.get(3);
		assertEquals(HistoryType.NOTE, history.getHistoryType());
		assertEquals("TEST_NOTE", history.getOldValue());
		assertEquals("TEST_NOTE2", history.getNewValue());

		history = histories.get(4);
		assertEquals(HistoryType.HOWTODEMO, history.getHistoryType());
		assertEquals("TEST_HOW_TO_DEMO", history.getOldValue());
		assertEquals("TEST_HOW_TO_DEMO2", history.getNewValue());

		history = histories.get(5);
		assertEquals(HistoryType.IMPORTANCE, history.getHistoryType());
		assertEquals("1", history.getOldValue());
		assertEquals("2", history.getNewValue());

		history = histories.get(6);
		assertEquals(HistoryType.VALUE, history.getHistoryType());
		assertEquals("2", history.getOldValue());
		assertEquals("3", history.getNewValue());

		history = histories.get(7);
		assertEquals(HistoryType.ESTIMATION, history.getHistoryType());
		assertEquals("3", history.getOldValue());
		assertEquals("4", history.getNewValue());

		history = histories.get(8);
		assertEquals(HistoryType.STATUS, history.getHistoryType());
		assertEquals("1", history.getOldValue());
		assertEquals("0", history.getNewValue());

		history = histories.get(9);
		assertEquals(HistoryType.REMOVE_FROM_SPRINT, history.getHistoryType());
		assertEquals("1", history.getNewValue());

		history = histories.get(10);
		assertEquals(HistoryType.APPEND_TO_SPRINT, history.getHistoryType());
		assertEquals("2", history.getNewValue());
	}

	@Test
	public void testGetTasks() {
		StoryObject story = createStory();

		assertEquals(0, story.getTasksBySpecificStory().size());

		TaskObject task1 = new TaskObject();
		task1.setName("TASK_NAME_1").setNotes("TASK_NOTE_1").setEstimate(2)
				.setStoryId(story.getId()).setProjectId(mProjectId);
		task1.save();

		TaskObject task2 = new TaskObject();
		task2.setName("TASK_NAME_2").setNotes("TASK_NOTE_2").setEstimate(3)
				.setStoryId(story.getId()).setProjectId(mProjectId);
		task2.save();

		List<TaskObject> tasks = story.getTasksBySpecificStory();
		assertEquals(2, story.getTasksBySpecificStory().size());

		TaskObject task = tasks.get(0);
		assertEquals("TASK_NAME_1", task.getName());
		assertEquals("TASK_NOTE_1", task.getNotes());
		assertEquals(2, task.getEstimate(), 0.0001);

		task = tasks.get(1);
		assertEquals("TASK_NAME_2", task.getName());
		assertEquals("TASK_NOTE_2", task.getNotes());
		assertEquals(3, task.getEstimate(), 0.0001);
	}
	
	@Test
	public void testAddTag() {
		StoryObject story = createStory();
		
		TagObject tag1 = new TagObject();
		tag1.setName("TAG_1").setProjectId(mProjectId).save();
		
		TagObject tag2 = new TagObject();
		tag2.setName("TAG_2").setProjectId(mProjectId).save();
		
		story.addTag(tag1.getObjectId());
		story.save();
		assertEquals(1, story.getTags().size());
		
		story.addTag(tag2.getObjectId());
		story.save();
		assertEquals(2, story.getTags().size());
		
		// 不存在的 tag id, 不會加入成功
		story.addTag(5);
		story.save();
		assertEquals(2, story.getTags().size());
	}
	
	@Test
	public void testRemoveTag() {
		StoryObject story = createStory();
		
		TagObject tag1 = new TagObject();
		tag1.setName("TAG_1").setProjectId(mProjectId).save();
		
		TagObject tag2 = new TagObject();
		tag2.setName("TAG_2").setProjectId(mProjectId).save();
		
		TagDao.getInstance().addTagToStory(story.getId(), tag1.getObjectId(), mProjectId);
		TagDao.getInstance().addTagToStory(story.getId(), tag2.getObjectId(), mProjectId);		
		
		// test non-exist tag id
		story.removeTag(10);
		story.save();
		assertEquals(2, story.getTags().size());
		
		story.removeTag(tag1.getObjectId());
		story.save();
		assertEquals(1, story.getTags().size());
		
		story.removeTag(tag2.getObjectId());
		story.save();
		assertEquals(0, story.getTags().size());
	}

	@Test
	public void testGetTags() {	
		// test data
		String storyTagName = "TEST_TAG_NAME_";
		// create story
		StoryObject story = createStory();
		// add 3 tags
		for (int i = 0; i < 3; i++) {
			TagObject tag = new TagObject();
			tag.setName(storyTagName + (i + 1)).setProjectId(mProjectId).save();
			// add tag to story
			story.addTag(tag.getObjectId());
			story.save();
		}
		
		// getTags
		List<TagObject> tags = story.getTags();
		
		// assert
		assertEquals(3, tags.size());
		for (int i = 0; i < 3; i++) {
			assertEquals(storyTagName + (i + 1), tags.get(i).getName());
		}
	}
	
	@Test
	public void testSetTags() {
		// test data
		String storyTagName = "TEST_TAG_NAME_";
		// create story
		StoryObject story = createStory();
		// List
		List<Long> tagIds = new ArrayList<>();
		// add 3 tags
		for (int i = 0; i < 3; i++) {
			TagObject tag = new TagObject();
			tag.setName(storyTagName + (i + 1)).setProjectId(mProjectId).save();
			
			// add tag to List
			tagIds.add(tag.getObjectId());
		}
		
		// SetTags
		story.setTags(tagIds);
		story.save();
		
		// getTags
		List<TagObject> tags = story.getTags();
		// assert
		assertEquals(3, tags.size());
		for (int i = 0; i < 3; i++) {
			assertEquals(storyTagName + (i + 1), tags.get(i).getName());
		}
	}
	
	@Test
	public void testSetTags_MultipleSetTags() {
		// test data
		String storyTagName = "TEST_TAG_NAME_";
		// create story
		StoryObject story = createStory();
		// List
		List<Long> tagIds1 = new ArrayList<>();
		List<Long> tagIds2 = new ArrayList<>();
		// create 3 tags
		TagObject tag1 = new TagObject();
		tag1.setName(storyTagName + 1).setProjectId(mProjectId).save();
		TagObject tag2 = new TagObject();
		tag2.setName(storyTagName + 2).setProjectId(mProjectId).save();
		TagObject tag3 = new TagObject();
		tag3.setName(storyTagName + 3).setProjectId(mProjectId).save();
		
		// add tag1 & tag2 to List1
		tagIds1.add(tag1.getObjectId());
		tagIds1.add(tag2.getObjectId());
		
		// add tag2 & tag3 to List2
		tagIds2.add(tag2.getObjectId());
		tagIds2.add(tag3.getObjectId());
		
		// SetTags 1
		story.setTags(tagIds1);
		story.save();
		// getTags
		List<TagObject> tags = story.getTags();
		// assert
		assertEquals(2, tags.size());
		assertEquals(storyTagName + 1, tags.get(0).getName());
		assertEquals(storyTagName + 2, tags.get(1).getName());
		
		// SetTags 2
		story.setTags(tagIds2);
		story.save();
		// getTags
		tags = story.getTags();
		// assert
		assertEquals(2, tags.size());
		assertEquals(storyTagName + 2, tags.get(0).getName());
		assertEquals(storyTagName + 3, tags.get(1).getName());
	}

	@Test
	public void testGetAttachFiles() throws DaoCheckException {
		StoryObject story = createStory();

		AttachFileObject.Builder fileBuilder = new AttachFileObject.Builder();
		fileBuilder.setContentType("jpg").setIssueId(story.getId())
				.setIssueType(IssueType.STORY).setName("FILE_1").setPath("/TEST_PATH");
		AttachFileObject attachFile = fileBuilder.build();
		AttachFileDao.getInstance().create(attachFile);
		
		attachFile = story.getAttachFiles().get(0);
		assertEquals(1, story.getAttachFiles().size());
		
		assertEquals("jpg", attachFile.getContentType());
		assertEquals("FILE_1", attachFile.getFileName());
		assertEquals("/TEST_PATH", attachFile.getDiskFile());
		assertEquals(IssueType.STORY, attachFile.getIssueType());
	}
	
	@Test
	public void testContainsTask() {
		StoryObject story = createStory();
		TaskObject task = new TaskObject();
		task.setProjectId(mProjectId).save();
		assertFalse(story.containsTask(task));
		task.setStoryId(story.getId());
		task.save();
		assertTrue(story.containsTask(task));
	}
	
	private StoryObject createStory() {
		StoryObject story = StoryObject.get(1);

		assertNull(story);

		story = new StoryObject();
		story.setName("TEST_NAME").setNotes("TEST_NOTE").setProjectId(mProjectId)
				.setHowToDemo("TEST_HOW_TO_DEMO").setImportance(1).setValue(2)
				.setEstimate(3).setStatus(StoryObject.STATUS_DONE)
				.setSprintId(1L).save();
		story = StoryObject.get(story.getId());
		assertEquals(1, story.getId());
		assertEquals("TEST_NAME", story.getName());
		assertEquals("TEST_NOTE", story.getNotes());
		assertEquals("TEST_HOW_TO_DEMO", story.getHowToDemo());
		assertEquals(1, story.getImportance());
		assertEquals(2, story.getValue());
		assertEquals(3, story.getEstimate());
		assertEquals(StoryObject.STATUS_DONE, story.getStatus());
		assertEquals(1, story.getSprintId().longValue());
		
		return story;
	}
	
	@Test
	public void testGetTotalTaskPoints() {
		StoryObject story = new StoryObject();
		story.setProjectId(mProjectId).save();
		
		TaskObject task1 = new TaskObject();
		task1.setStoryId(story.getId())
		     .setEstimate(1)
		     .setProjectId(mProjectId)
		     .save();
		
		TaskObject task2 = new TaskObject();
		task2.setStoryId(story.getId())
		     .setEstimate(2)
		     .setProjectId(mProjectId)
		     .save();

		TaskObject task3 = new TaskObject();
		task3.setStoryId(story.getId())
		     .setEstimate(3)
		     .setProjectId(mProjectId)
		     .save();
		
		double totalEstimatePoint = story.getTotalTaskPoints();
		assertEquals(6.0, totalEstimatePoint);
	}
	
	@Test
	public void testGetTaskRemainsPoints() {
		StoryObject story = new StoryObject();
		story.setProjectId(mProjectId).save();
		
		TaskObject task1 = new TaskObject();
		task1.setStoryId(story.getId())
		     .setEstimate(1)
		     .setProjectId(mProjectId)
		     .save();
		
		TaskObject task2 = new TaskObject();
		task2.setStoryId(story.getId())
		     .setEstimate(2)
		     .setProjectId(mProjectId)
		     .save();

		TaskObject task3 = new TaskObject();
		task3.setStoryId(story.getId())
		     .setEstimate(3)
		     .setProjectId(mProjectId)
		     .save();
		
		assertEquals(6.0, story.getTaskRemainsPoints());
	}
	
	@Test
	public void testGetLimitedPoint() {
		ProjectObject project = new ProjectObject();
		project.setName("testGetLimitedPoint").setAttachFileSize(2).save();
		SprintObject sprint = new SprintObject();
		sprint.setProjectId(project.getId()).save();
		assertEquals(0, sprint.getLimitedPoint());
	}
	
	@Test
	public void testGetLimitedPoint_WithCurrentSprint() {
		ProjectObject project = new ProjectObject();
		project.setName("testGetLimitedPoint").setAttachFileSize(2).save();
		SprintObject sprint = new SprintObject();
		sprint.setAvailableHours(80)
		      .setFocusFactor(25)
		      .setProjectId(project.getId())
		      .save();
		assertEquals(20, sprint.getLimitedPoint());
	}
}
