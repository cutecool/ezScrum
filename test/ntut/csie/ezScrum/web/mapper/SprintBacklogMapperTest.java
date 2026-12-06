package ntut.csie.ezScrum.web.mapper;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import ntut.csie.ezScrum.dao.enums.TaskStatus;
import ntut.csie.ezScrum.dao.vo.ProjectObject;
import ntut.csie.ezScrum.dao.vo.StoryObject;
import ntut.csie.ezScrum.dao.vo.TaskObject;
import ntut.csie.ezScrum.issue.sql.service.core.Configuration;
import ntut.csie.ezScrum.refactoring.manager.ProjectManager;
import ntut.csie.ezScrum.test.CreateData.AddStoryToSprint;
import ntut.csie.ezScrum.test.CreateData.AddTaskToStory;
import ntut.csie.ezScrum.test.CreateData.CreateProject;
import ntut.csie.ezScrum.test.CreateData.CreateSprint;
import ntut.csie.ezScrum.test.CreateData.InitialSQL;
import ntut.csie.ezScrum.web.dataInfo.TaskInfo;
import ntut.csie.jcis.core.util.DateUtil;

public class SprintBacklogMapperTest {
	private SprintBacklogMapper mSprintBacklogMapper;
	private Configuration mConfig = null;
	private CreateProject mCP;
	private CreateSprint mCS;
	private AddStoryToSprint mASTS;
	private AddTaskToStory mATTS;
	private static long mProjectId = 1;

	@Before
	public void setUp() throws Exception {
		// Initialize database
		mConfig = new Configuration();
		mConfig.setTestMode(true);
		mConfig.save();

		// 初始化 SQL
		InitialSQL ini = new InitialSQL(mConfig);
		ini.exe();
		ini = null;

		// create test data
		int projectCount = 1;
		int sprintCount = 1;
		int storyCount = 3;
		int storyEstimate = 5;
		int taskCount = 3;
		int taskEstimate = 8;
		String columnBeSet = "EST";

		mCP = new CreateProject(projectCount);
		mCP.exeCreate();

		mCS = new CreateSprint(sprintCount, mCP);
		mCS.exe();

		mASTS = new AddStoryToSprint(storyCount, storyEstimate, mCS, mCP,
				columnBeSet);
		mASTS.exe();

		mATTS = new AddTaskToStory(taskCount, taskEstimate, mASTS, mCP);
		mATTS.exe();

		ProjectObject project = mCP.getAllProjects().get(0);
		mSprintBacklogMapper = new SprintBacklogMapper(project);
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
	}

	@Test(expected = RuntimeException.class)
	public void testConstructor() {
		long sprintId = 5;
		try {
			new SprintBacklogMapper(mCP.getAllProjects().get(0), sprintId);
		} catch (RuntimeException e) {
			String message = "Sprint#" + sprintId + " is not existed.";
			assertEquals(message, e.getMessage());
			throw e;
		}
		Assert.fail("Sprint Id Null exception did not throw!");
	}

	@Test
	public void testGetAllTasks() {
		List<TaskObject> tasks = mSprintBacklogMapper.getTasksInSprint();
		assertEquals(9, tasks.size());
		// check project id
		for (TaskObject task : tasks) {
			assertEquals(1, task.getProjectId());
		}
		// check story id
		assertEquals(1, tasks.get(0).getStoryId().longValue());
		assertEquals(1, tasks.get(1).getStoryId().longValue());
		assertEquals(1, tasks.get(2).getStoryId().longValue());
		assertEquals(2, tasks.get(3).getStoryId().longValue());
		assertEquals(2, tasks.get(4).getStoryId().longValue());
		assertEquals(2, tasks.get(5).getStoryId().longValue());
		assertEquals(3, tasks.get(6).getStoryId().longValue());
		assertEquals(3, tasks.get(7).getStoryId().longValue());
		assertEquals(3, tasks.get(8).getStoryId().longValue());
		// check task id
		for (int i = 0; i < tasks.size(); i++) {
			assertEquals(i + 1, tasks.get(i).getId());
		}
	}

	@Test
	public void testGetStoriesInSprint_WithNullSprint() {
		ProjectObject project = new ProjectObject();
		project.setName("testProject").setComment("testComment")
		.setManager("testManager").setAttachFileSize(2).save();
		SprintBacklogMapper sprintBacklogMapper = new SprintBacklogMapper(project);
		List<StoryObject> stories = sprintBacklogMapper.getStoriesInSprint();
		assertEquals(0, stories.size());
	}

	@Test
	public void testGetStoriesInSprint() {
		long projectId = mCP.getAllProjects().get(0).getId();
		List<StoryObject> stories = mSprintBacklogMapper.getStoriesInSprint();
		assertEquals(3, stories.size());
		// check project id
		assertEquals(projectId, stories.get(0).getProjectId());
		assertEquals(projectId, stories.get(1).getProjectId());
		assertEquals(projectId, stories.get(2).getProjectId());
		// check story id
		assertEquals(1, stories.get(0).getId());
		assertEquals(2, stories.get(1).getId());
		assertEquals(3, stories.get(2).getId());
	}

	@Test
	public void testGetTasksByStoryId_WithNotExistStory() {
		long notExistStoryId = -1;
		List<TaskObject> tasks = mSprintBacklogMapper.getTasksByStoryId(notExistStoryId);
		assertEquals(0, tasks.size());
	}

	@Test
	public void testGetTasksByStoryId_WithStory1() {
		long story1Id = 1;
		List<TaskObject> tasks = mSprintBacklogMapper.getTasksByStoryId(story1Id);
		assertEquals(3, tasks.size());
		// check project id
		assertEquals(1, tasks.get(0).getProjectId());
		assertEquals(1, tasks.get(1).getProjectId());
		assertEquals(1, tasks.get(2).getProjectId());
		// check story id
		assertEquals(1, tasks.get(0).getStoryId().longValue());
		assertEquals(1, tasks.get(1).getStoryId().longValue());
		assertEquals(1, tasks.get(2).getStoryId().longValue());
		// check task id
		assertEquals(1, tasks.get(0).getId());
		assertEquals(2, tasks.get(1).getId());
		assertEquals(3, tasks.get(2).getId());
	}

	@Test
	public void testGetTasksByStoryId_WithStory2() {
		long story2Id = 2;
		List<TaskObject> tasks = mSprintBacklogMapper.getTasksByStoryId(story2Id);
		assertEquals(3, tasks.size());
		// check project id
		assertEquals(1, tasks.get(0).getProjectId());
		assertEquals(1, tasks.get(1).getProjectId());
		assertEquals(1, tasks.get(2).getProjectId());
		// check story id
		assertEquals(2, tasks.get(0).getStoryId().longValue());
		assertEquals(2, tasks.get(1).getStoryId().longValue());
		assertEquals(2, tasks.get(2).getStoryId().longValue());
		// check task id
		assertEquals(4, tasks.get(0).getId());
		assertEquals(5, tasks.get(1).getId());
		assertEquals(6, tasks.get(2).getId());
	}

	@Test
	public void testGetTasksByStoryId_WithStory3() {
		long story3Id = 3;
		List<TaskObject> tasks = mSprintBacklogMapper.getTasksByStoryId(story3Id);
		assertEquals(3, tasks.size());
		// check project id
		assertEquals(1, tasks.get(0).getProjectId());
		assertEquals(1, tasks.get(1).getProjectId());
		assertEquals(1, tasks.get(2).getProjectId());
		// check story id
		assertEquals(3, tasks.get(0).getStoryId().longValue());
		assertEquals(3, tasks.get(1).getStoryId().longValue());
		assertEquals(3, tasks.get(2).getStoryId().longValue());
		// check task id
		assertEquals(7, tasks.get(0).getId());
		assertEquals(8, tasks.get(1).getId());
		assertEquals(9, tasks.get(2).getId());
	}

	@Test
	public void testGetStoriesWithNoParent() {
		// check existed stories before test
		List<StoryObject> existedStories = mSprintBacklogMapper.getStoriesWithNoParent();
		assertEquals(0, existedStories.size());
		List<StoryObject> storiesInSprint = mSprintBacklogMapper.getStoriesInSprint();
		assertEquals(1, storiesInSprint.get(0).getSprintId().longValue());
		assertEquals(1, storiesInSprint.get(1).getSprintId().longValue());
		assertEquals(1, storiesInSprint.get(2).getSprintId().longValue());

		// remove story#1 from sprint
		storiesInSprint.get(0).setSprintId(null).save();

		// check dropped stories after add a dropped story
		existedStories = mSprintBacklogMapper.getStoriesWithNoParent();
		storiesInSprint = mSprintBacklogMapper.getStoriesInSprint();

		assertNull(existedStories.get(0).getSprintId());
		assertEquals(1, storiesInSprint.get(0).getSprintId().longValue());
		assertEquals(1, storiesInSprint.get(1).getSprintId().longValue());
		assertEquals(1, existedStories.size());
		assertEquals(2, storiesInSprint.size());
	}

	@Test
	public void testGetStory_WithNotExistStoryId() {
		long notExistStoryId = -1;
		StoryObject story = mSprintBacklogMapper.getStory(notExistStoryId);
		assertEquals(null, story);
	}

	@Test
	public void testGetStory() {
		long projectId = mCP.getAllProjects().get(0).getId();
		StoryObject story1 = mSprintBacklogMapper.getStory(1);
		StoryObject story2 = mSprintBacklogMapper.getStory(2);
		StoryObject story3 = mSprintBacklogMapper.getStory(3);
		// check project id
		assertEquals(projectId, story1.getProjectId());
		assertEquals(projectId, story2.getProjectId());
		assertEquals(projectId, story3.getProjectId());
		// check story id
		assertEquals(1, story1.getId());
		assertEquals(2, story2.getId());
		assertEquals(3, story3.getId());
	}

	@Test
	public void testGetTask() {
		TaskObject task = null;
		TaskObject expectTask = null;

		// assert first task
		task = mSprintBacklogMapper.getTask(mATTS.getTasksId().get(0));
		expectTask = mATTS.getTasks().get(0);
		assertEquals(expectTask.getName(), task.getName());
		assertEquals(expectTask.getNotes(), task.getNotes());
		assertEquals(expectTask.getActual(), task.getActual(), 0.0001);
		assertEquals(expectTask.getEstimate(), task.getEstimate(), 0.0001);
		assertEquals(expectTask.getStoryId(), task.getStoryId());
		assertEquals(expectTask.getProjectId(), task.getProjectId());
		assertEquals(expectTask.getRemains(), task.getRemains(), 0.0001);

		// assert second task
		task = mSprintBacklogMapper.getTask(mATTS.getTasksId().get(1));
		expectTask = mATTS.getTasks().get(1);
		assertEquals(expectTask.getName(), task.getName());
		assertEquals(expectTask.getNotes(), task.getNotes());
		assertEquals(expectTask.getActual(), task.getActual(), 0.0001);
		assertEquals(expectTask.getEstimate(), task.getEstimate(), 0.0001);
		assertEquals(expectTask.getStoryId(), task.getStoryId());
		assertEquals(expectTask.getProjectId(), task.getProjectId());
		assertEquals(expectTask.getRemains(), task.getRemains(), 0.0001);

		// assert third task
		task = mSprintBacklogMapper.getTask(mATTS.getTasksId().get(2));
		expectTask = mATTS.getTasks().get(2);
		assertEquals(expectTask.getName(), task.getName());
		assertEquals(expectTask.getNotes(), task.getNotes());
		assertEquals(expectTask.getActual(), task.getActual(), 0.0001);
		assertEquals(expectTask.getEstimate(), task.getEstimate(), 0.0001);
		assertEquals(expectTask.getStoryId(), task.getStoryId());
		assertEquals(expectTask.getProjectId(), task.getProjectId());
		assertEquals(expectTask.getRemains(), task.getRemains(), 0.0001);

		// assert fourth task
		task = mSprintBacklogMapper.getTask(mATTS.getTasksId().get(3));
		expectTask = mATTS.getTasks().get(3);
		assertEquals(expectTask.getName(), task.getName());
		assertEquals(expectTask.getNotes(), task.getNotes());
		assertEquals(expectTask.getActual(), task.getActual(), 0.0001);
		assertEquals(expectTask.getEstimate(), task.getEstimate(), 0.0001);
		assertEquals(expectTask.getStoryId(), task.getStoryId());
		assertEquals(expectTask.getProjectId(), task.getProjectId());
		assertEquals(expectTask.getRemains(), task.getRemains(), 0.0001);

		// assert fifth task
		task = mSprintBacklogMapper.getTask(mATTS.getTasksId().get(4));
		expectTask = mATTS.getTasks().get(4);
		assertEquals(expectTask.getName(), task.getName());
		assertEquals(expectTask.getNotes(), task.getNotes());
		assertEquals(expectTask.getActual(), task.getActual(), 0.0001);
		assertEquals(expectTask.getEstimate(), task.getEstimate(), 0.0001);
		assertEquals(expectTask.getStoryId(), task.getStoryId());
		assertEquals(expectTask.getProjectId(), task.getProjectId());
		assertEquals(expectTask.getRemains(), task.getRemains(), 0.0001);

		// assert sixth task
		task = mSprintBacklogMapper.getTask(mATTS.getTasksId().get(5));
		expectTask = mATTS.getTasks().get(5);
		assertEquals(expectTask.getName(), task.getName());
		assertEquals(expectTask.getNotes(), task.getNotes());
		assertEquals(expectTask.getActual(), task.getActual(), 0.0001);
		assertEquals(expectTask.getEstimate(), task.getEstimate(), 0.0001);
		assertEquals(expectTask.getStoryId(), task.getStoryId());
		assertEquals(expectTask.getProjectId(), task.getProjectId());
		assertEquals(expectTask.getRemains(), task.getRemains(), 0.0001);

		// assert seventh task
		task = mSprintBacklogMapper.getTask(mATTS.getTasksId().get(6));
		expectTask = mATTS.getTasks().get(6);
		assertEquals(expectTask.getName(), task.getName());
		assertEquals(expectTask.getNotes(), task.getNotes());
		assertEquals(expectTask.getActual(), task.getActual(), 0.0001);
		assertEquals(expectTask.getEstimate(), task.getEstimate(), 0.0001);
		assertEquals(expectTask.getStoryId(), task.getStoryId());
		assertEquals(expectTask.getProjectId(), task.getProjectId());
		assertEquals(expectTask.getRemains(), task.getRemains(), 0.0001);

		// assert eighth task
		task = mSprintBacklogMapper.getTask(mATTS.getTasksId().get(7));
		expectTask = mATTS.getTasks().get(7);
		assertEquals(expectTask.getName(), task.getName());
		assertEquals(expectTask.getNotes(), task.getNotes());
		assertEquals(expectTask.getActual(), task.getActual(), 0.0001);
		assertEquals(expectTask.getEstimate(), task.getEstimate(), 0.0001);
		assertEquals(expectTask.getStoryId(), task.getStoryId());
		assertEquals(expectTask.getProjectId(), task.getProjectId());
		assertEquals(expectTask.getRemains(), task.getRemains(), 0.0001);

		// assert nine task
		task = mSprintBacklogMapper.getTask(mATTS.getTasksId().get(8));
		expectTask = mATTS.getTasks().get(8);
		assertEquals(expectTask.getName(), task.getName());
		assertEquals(expectTask.getNotes(), task.getNotes());
		assertEquals(expectTask.getActual(), task.getActual(), 0.0001);
		assertEquals(expectTask.getEstimate(), task.getEstimate(), 0.0001);
		assertEquals(expectTask.getStoryId(), task.getStoryId());
		assertEquals(expectTask.getProjectId(), task.getProjectId());
		assertEquals(expectTask.getRemains(), task.getRemains(), 0.0001);
	}

	@Test
	public void testUpdateTask() {
		long taskId = 1;
		// get old task
		TaskObject oldTask = TaskObject.get(taskId);
		// check task status before update task
		assertEquals(1, oldTask.getId());
		assertEquals("TEST_TASK_1", oldTask.getName());
		assertEquals(-1, oldTask.getHandlerId());
		assertEquals(8, oldTask.getEstimate(), 0.0001);
		assertEquals(8, oldTask.getRemains(), 0.0001);
		assertEquals(0, oldTask.getActual(), 0.0001);
		assertEquals("TEST_TASK_NOTES_1", oldTask.getNotes());
		assertEquals(0, oldTask.getPartnersId().size());
		// create task info
		TaskInfo taskInfo = new TaskInfo();
		taskInfo.taskId = taskId;
		// set new value
		taskInfo.name = "NEW_TEST_TASK_NAME";
		taskInfo.handlerId = 1;
		taskInfo.estimate = 5;
		taskInfo.remains = 3;
		taskInfo.actual = 6;
		taskInfo.notes = "NEW_TEST_TASK_NOTES";
		List<Long> partnersId = new ArrayList<>();
		partnersId.add(1L);
		partnersId.add(2L);
		taskInfo.partnersId = partnersId;
		// update task
		mSprintBacklogMapper.updateTask(taskId, taskInfo);
		// get new task
		TaskObject newTask = TaskObject.get(taskId);
		// check new task status after update
		assertEquals(1, newTask.getId());
		assertEquals("NEW_TEST_TASK_NAME", newTask.getName());
		assertEquals(1, newTask.getHandlerId());
		assertEquals(5, newTask.getEstimate(), 0.0001);
		assertEquals(3, newTask.getRemains(), 0.0001);
		assertEquals(6, newTask.getActual(), 0.0001);
		assertEquals("NEW_TEST_TASK_NOTES", newTask.getNotes());
		assertEquals(2, newTask.getPartnersId().size());
		assertEquals(1, newTask.getPartnersId().get(0).longValue());
		assertEquals(2, newTask.getPartnersId().get(1).longValue());
	}

	@Test
	public void testAddTask() {
		// create task info
		TaskInfo taskInfo = new TaskInfo();
		taskInfo.name = "NEW_TEST_TASK_NAME";
		taskInfo.handlerId = 1;
		taskInfo.estimate = 5;
		taskInfo.actual = 6;
		taskInfo.notes = "NEW_TEST_TASK_NOTES";
		taskInfo.partnersId.add(1L);

		long taskId = mSprintBacklogMapper.addTask(mProjectId, taskInfo);

		TaskObject actualTask = TaskObject.get(taskId);
		assertEquals(taskInfo.name, actualTask.getName());
		assertEquals(taskInfo.notes, actualTask.getNotes());
		assertEquals(taskInfo.estimate, actualTask.getEstimate(), 0.0001);
		assertEquals(taskInfo.estimate, actualTask.getRemains(), 0.0001);
		assertEquals(0, actualTask.getActual(), 0.0001);
		assertEquals(taskInfo.handlerId, actualTask.getHandlerId());
		assertEquals(taskInfo.partnersId.get(0), actualTask.getPartnersId()
				.get(0));
	}

	@Test
	public void testAddExistingTasksToStory() {
		// get story
		StoryObject story = mASTS.getStories().get(0);

		// check story tasks status before test
		List<TaskObject> oldTaskIds = story.getTasksBySpecificStory();
		assertEquals(3, oldTaskIds.size());
		assertEquals(1, oldTaskIds.get(0).getId());
		assertEquals(2, oldTaskIds.get(1).getId());
		assertEquals(3, oldTaskIds.get(2).getId());

		// create a new task
		TaskObject newTask = new TaskObject();
		newTask.setProjectId(1).save();
		// check new task status before be added to story
		assertEquals(1, newTask.getProjectId());
		assertNull(newTask.getStoryId());
		assertEquals(10, newTask.getId());

		// add new existing task to story
		List<Long> tasksId = new ArrayList<>();
		tasksId.add(newTask.getId());

		mSprintBacklogMapper.addExistingTasksToStory(tasksId, 1);

		// get story again
		story.reload();

		// check story tasks status after add new existing task
		List<TaskObject> newTaskIds = story.getTasksBySpecificStory();
		assertEquals(4, newTaskIds.size());
		assertEquals(1, newTaskIds.get(0).getId());
		assertEquals(2, newTaskIds.get(1).getId());
		assertEquals(3, newTaskIds.get(2).getId());
		assertEquals(10, newTaskIds.get(3).getId());
	}

	@Test
	public void testAddExistingTasksToStory_WithTwoExistingTasks() {
		StoryObject story = mASTS.getStories().get(0);

		// create a new task 1
		TaskObject newTask1 = new TaskObject();
		newTask1.setProjectId(1).save();
		// check new task status before be added to story
		assertEquals(1, newTask1.getProjectId());
		assertNull(newTask1.getStoryId());
		assertEquals(10, newTask1.getId());

		// create a new task 2
		TaskObject newTask2 = new TaskObject();
		newTask2.setProjectId(1).save();
		// check new existing task status before be added to story
		assertEquals(1, newTask2.getProjectId());
		assertNull(newTask2.getStoryId());
		assertEquals(11, newTask2.getId());

		// add new task 1 and new task 2 to story
		List<Long> tasksId = new ArrayList<>();
		tasksId.add(10L);
		tasksId.add(11L);
		mSprintBacklogMapper.addExistingTasksToStory(tasksId, story.getId());

		// reload story again
		story.reload();

		// check story tasks status after add existing new tasks
		List<TaskObject> tasks = story.getTasksBySpecificStory();
		assertEquals(5, tasks.size());
		assertEquals(1, tasks.get(0).getId());
		assertEquals(2, tasks.get(1).getId());
		assertEquals(3, tasks.get(2).getId());
		assertEquals(10, tasks.get(3).getId());
		assertEquals(11, tasks.get(4).getId());
	}

	@Test(expected = RuntimeException.class)
	public void testAddExistingTasksToStory_WithNotExistingTask() {
		// get story
		StoryObject story = mASTS.getStories().get(0);

		// check story tasks status before test
		List<TaskObject> oldTaskIds = story.getTasksBySpecificStory();
		assertEquals(3, oldTaskIds.size());
		assertEquals(1, oldTaskIds.get(0).getId());
		assertEquals(2, oldTaskIds.get(1).getId());
		assertEquals(3, oldTaskIds.get(2).getId());

		// create a new task
		TaskObject newTask = new TaskObject();
		newTask.setProjectId(1).save();
		// check new task status before be added to story
		assertEquals(1, newTask.getProjectId());
		assertNull(newTask.getStoryId());
		assertEquals(-1, newTask.getId());

		// add new existing task to story
		List<Long> tasksId = new ArrayList<>();
		tasksId.add(newTask.getId());

		try {
			mSprintBacklogMapper.addExistingTasksToStory(tasksId, 1);
		} catch (RuntimeException e) {
			String message = "Task#-1 is not existed.";
			assertEquals(message, e.getMessage());
			throw e;
		}
		Assert.fail("Add Task Failure exception did not throw!");
		
	}

	@Test
	public void testGetTasksWithNoParent() {
		long projectId = mCP.getAllProjects().get(0).getId();

		// add two task, no parent
		String TEST_NAME = "NEW_TEST_TASK_NAME_";
		String TEST_NOTE = "NEW_TEST_TASK_NOTE_";
		int TEST_EST = 5;
		int TEST_HANDLER = 1;
		int TEST_ACTUAL = 3;

		TaskObject expectTask1 = new TaskObject();
		expectTask1.setName(TEST_NAME + 1).setNotes(TEST_NOTE + 1)
				.setEstimate(TEST_EST).setHandlerId(TEST_HANDLER)
				.setActual(TEST_ACTUAL).setProjectId(projectId).save();

		TaskObject expectTask2 = new TaskObject();
		expectTask2.setName(TEST_NAME + 2).setNotes(TEST_NOTE + 2)
				.setEstimate(TEST_EST + 2).setHandlerId(TEST_HANDLER)
				.setActual(TEST_ACTUAL + 2).setProjectId(projectId).save();

		// assert size
		List<TaskObject> tasks = mSprintBacklogMapper.getTasksWithNoParent(projectId);
		assertEquals(2, tasks.size());

		// assert first task
		TaskObject actualTask = tasks.get(0);
		assertEquals(expectTask1.getName(), actualTask.getName());
		assertEquals(expectTask1.getNotes(), actualTask.getNotes());
		assertEquals(expectTask1.getEstimate(), actualTask.getEstimate(), 0.0001);
		assertEquals(expectTask1.getActual(), actualTask.getActual(), 0.0001);
		assertEquals(expectTask1.getHandlerId(), actualTask.getHandlerId());

		// assert second task
		actualTask = tasks.get(1);
		assertEquals(expectTask2.getName(), actualTask.getName());
		assertEquals(expectTask2.getNotes(), actualTask.getNotes());
		assertEquals(expectTask2.getEstimate(), actualTask.getEstimate(), 0.0001);
		assertEquals(expectTask2.getActual(), actualTask.getActual(), 0.0001);
		assertEquals(expectTask2.getHandlerId(), actualTask.getHandlerId());
	}

	@Test
	public void testDeleteExistingTasks() {
		long projectId = mCP.getAllProjects().get(0).getId();

		// add two task, no parent
		String TEST_NAME = "NEW_TEST_TASK_NAME_";
		String TEST_NOTE = "NEW_TEST_TASK_NOTE_";
		int TEST_EST = 5;
		int TEST_HANDLER = 1;
		int TEST_ACTUAL = 3;

		TaskObject expectTask1 = new TaskObject();
		expectTask1.setName(TEST_NAME + 1).setNotes(TEST_NOTE + 1)
				.setEstimate(TEST_EST).setHandlerId(TEST_HANDLER)
				.setActual(TEST_ACTUAL).setProjectId(projectId).save();

		TaskObject expectTask2 = new TaskObject();
		expectTask2.setName(TEST_NAME + 2).setNotes(TEST_NOTE + 2)
				.setEstimate(TEST_EST + 2).setHandlerId(TEST_HANDLER)
				.setActual(TEST_ACTUAL + 2).setProjectId(projectId).save();

		long[] deleteId = new long[2];
		deleteId[0] = expectTask1.getId();
		deleteId[1] = expectTask2.getId();

		// delete these tasks
		mSprintBacklogMapper.deleteExistingTasks(deleteId);

		assertEquals(null, TaskObject.get(expectTask1.getId()));
		assertEquals(null, TaskObject.get(expectTask2.getId()));
	}

	@Test
	public void testDropTask() {
		long taskId = mATTS.getTasks().get(0).getId();

		mSprintBacklogMapper.dropTask(taskId);

		TaskObject task = TaskObject.get(taskId);
		assertNull(task.getStoryId());
	}

	@Test
	public void testCloseStory() {
		String closeNote = "CLOSE_NOTE";
		String closeName = "CLOSE_NAME";
		StoryObject story = mASTS.getStories().get(0);
		long storyId = story.getId();
		Date updateTime = DateUtil.dayFillter("2015/03/30-11:35:27",
				DateUtil._16DIGIT_DATE_TIME);

		// story default status is UNCHECK
		assertEquals(StoryObject.STATUS_UNCHECK, story.getStatus());

		mSprintBacklogMapper.closeStory(storyId, closeName, closeNote,
				updateTime);
		story = StoryObject.get(storyId);
		assertEquals(StoryObject.STATUS_DONE, story.getStatus());
	}

	@Test
	public void testReopenStory() {
		String reopenName = "REOPEN_NAME";
		String reopenNote = "REOPEN_NOTE";
		String closeName = "CLOSE_NAME";
		StoryObject story = mASTS.getStories().get(0);
		long storyId = story.getId();
		Date updateTime = DateUtil.dayFillter("2015/03/30-11:35:27",
				DateUtil._16DIGIT_DATE_TIME);

		// story default status is UNCHECK
		assertEquals(StoryObject.STATUS_UNCHECK, story.getStatus());

		// set story's status to DONE and assert it
		mSprintBacklogMapper.closeStory(storyId, closeName, reopenNote,
				updateTime);
		story = StoryObject.get(storyId);
		assertEquals(StoryObject.STATUS_DONE, story.getStatus());

		// reopen the story
		updateTime = DateUtil.dayFillter("2015/03/30-11:40:27",
				DateUtil._16DIGIT_DATE_TIME);
		;
		mSprintBacklogMapper.reopenStory(storyId, reopenName, reopenName,
				updateTime);
		story = StoryObject.get(storyId);
		assertEquals(StoryObject.STATUS_UNCHECK, story.getStatus());
		assertEquals(reopenName, story.getName());
	}

	@Test
	public void testCloseTask() {
		String closeName = "CLOSE_NAME";
		String closeNote = "CLOSE_NOTE";
		int actual = 3;
		Date specificDate = new Date(System.currentTimeMillis());

		// assert status, default status should be UNCHECK
		TaskObject task = mATTS.getTasks().get(0);
		assertEquals(TaskStatus.UNCHECK, task.getStatus());
		assertEquals(8, task.getRemains(), 0.0001);

		mSprintBacklogMapper.closeTask(task.getId(), closeName, closeNote,
				actual, specificDate);

		TaskObject closedTask = TaskObject.get(task.getId());
		assertEquals(closeName, closedTask.getName());
		assertEquals(closeNote, closedTask.getNotes());
		assertEquals(0, closedTask.getRemains(), 0.0001);
		assertEquals(TaskStatus.DONE, closedTask.getStatus());
		assertEquals(specificDate.getTime(), closedTask.getUpdateTime());
	}

	@Test
	public void testResetTask() {
		String RESET_NAME = "RESET_NAME";
		String RESET_NOTE = "RESET_NOTE";
		Date SPECIFIC_DATE = new Date(System.currentTimeMillis());

		// assert status, default status should be UNCHECK
		TaskObject task = mATTS.getTasks().get(0);
		task.setStatus(TaskStatus.CHECKOUT).save();
		assertEquals(TaskStatus.CHECKOUT, task.getStatus());

		mSprintBacklogMapper.resetTask(task.getId(), RESET_NAME, RESET_NOTE,
				SPECIFIC_DATE);

		TaskObject resetTask = TaskObject.get(task.getId());
		assertEquals(RESET_NAME, resetTask.getName());
		assertEquals(RESET_NOTE, resetTask.getNotes());
		assertEquals(TaskStatus.UNCHECK, resetTask.getStatus());
		assertEquals(SPECIFIC_DATE.getTime(), resetTask.getUpdateTime());
	}

	@Test
	public void testReopenTask() {
		String REOPEN_NAME = "REOPEN_NAME";
		String REOPEN_NOTE = "REOPEN_NOTE";
		Date SPECIFIC_DATE = new Date(System.currentTimeMillis());

		// assert status, default status should be UNCHECK
		TaskObject task = mATTS.getTasks().get(0);
		task.setStatus(TaskStatus.DONE).save();
		assertEquals(TaskStatus.DONE, task.getStatus());

		mSprintBacklogMapper.reopenTask(task.getId(), REOPEN_NAME, REOPEN_NOTE,
				SPECIFIC_DATE);

		TaskObject reopenTask = TaskObject.get(task.getId());
		assertEquals(REOPEN_NAME, reopenTask.getName());
		assertEquals(REOPEN_NOTE, reopenTask.getNotes());
		assertEquals(TaskStatus.CHECKOUT, reopenTask.getStatus());
		assertEquals(SPECIFIC_DATE.getTime(), reopenTask.getUpdateTime());
	}

	@Test
	public void testCheckOutTask() {
		String CHECKOUT_NAME = "CHECKOUT_NAME";
		String CHECKOUT_NOTE = "CHECKOUT_NOTE";
		long CHECKOUT_HANDLER = 1;
		List<Long> CHECKOUT_PARTNERS = new ArrayList<>();
		CHECKOUT_PARTNERS.add(1L);
		Date SPECIFIC_DATE = new Date(System.currentTimeMillis());

		// assert status, default status should be UNCHECK
		TaskObject task = mATTS.getTasks().get(0);
		assertEquals(TaskStatus.UNCHECK, task.getStatus());

		mSprintBacklogMapper.checkOutTask(task.getId(), CHECKOUT_NAME,
				CHECKOUT_HANDLER, CHECKOUT_PARTNERS, CHECKOUT_NOTE,
				SPECIFIC_DATE);

		TaskObject checkoutTask = TaskObject.get(task.getId());
		assertEquals(CHECKOUT_NAME, checkoutTask.getName());
		assertEquals(CHECKOUT_NOTE, checkoutTask.getNotes());
		assertEquals(TaskStatus.CHECKOUT, checkoutTask.getStatus());
		assertEquals(1L, checkoutTask.getHandlerId());
		assertEquals(1L, checkoutTask.getPartnersId().get(0).longValue());
		assertEquals(SPECIFIC_DATE.getTime(), checkoutTask.getUpdateTime());
	}

	@Test
	public void testDeleteTask() {
		// get all tasks id
		List<Long> tasksId = mATTS.getTasksId();

		// delete the tasks
		for (long taskId : tasksId) {
			mSprintBacklogMapper.deleteTask(taskId);
		}

		// all tasks should be deleted
		for (long taskId : tasksId) {
			TaskObject task = TaskObject.get(taskId);
			assertEquals(null, task);
		}
	}
	
	@Test
	public void testGetSprintId() {
		ProjectObject project = new ProjectObject();
		project.setName("testGetSprintId").setAttachFileSize(2).save();
		SprintBacklogMapper sprintBacklogMapper = new SprintBacklogMapper(project);
		assertEquals(-1, sprintBacklogMapper.getSprintId());
	}
	
	@Test
	public void testGetSprintGoal() {
		ProjectObject project = new ProjectObject();
		project.setName("testGetSprintId").setAttachFileSize(2).save();
		SprintBacklogMapper sprintBacklogMapper = new SprintBacklogMapper(project);
		assertEquals("", sprintBacklogMapper.getSprintGoal());
	}
	
	@Test
	public void testUpdateStoryRelation() {
		StoryObject story = mASTS.getStories().get(0);
		
		assertEquals("TEST_STORY_1", story.getName());
		assertEquals(1, story.getSprintId().longValue());
		assertEquals(100, story.getImportance());
		assertEquals(5, story.getEstimate());
		
		mSprintBacklogMapper.updateStoryRelation(story.getId(), 1, 5, 10, new Date());
		
		story.reload();
		assertEquals("TEST_STORY_1", story.getName());
		assertEquals(1, story.getSprintId().longValue());
		assertEquals(10, story.getImportance());
		assertEquals(5, story.getEstimate());
	}
}
