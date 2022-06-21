package ntut.csie.ezScrum.restful.mobilel.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotSame;

import java.util.List;

import org.codehaus.jettison.json.JSONArray;
import org.codehaus.jettison.json.JSONException;
import org.codehaus.jettison.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import ntut.csie.ezScrum.issue.sql.service.core.Configuration;
import ntut.csie.ezScrum.refactoring.manager.ProjectManager;
import ntut.csie.ezScrum.restful.mobile.service.StoryWebService;
import ntut.csie.ezScrum.test.CreateData.AddStoryToSprint;
import ntut.csie.ezScrum.test.CreateData.AddTaskToStory;
import ntut.csie.ezScrum.test.CreateData.CreateProductBacklog;
import ntut.csie.ezScrum.test.CreateData.CreateProject;
import ntut.csie.ezScrum.test.CreateData.CreateSprint;
import ntut.csie.ezScrum.test.CreateData.InitialSQL;
import ntut.csie.ezScrum.web.dataObject.AccountObject;
import ntut.csie.ezScrum.web.dataObject.StoryObject;
import ntut.csie.ezScrum.web.dataObject.TaskObject;
import ntut.csie.ezScrum.web.databaseEnum.StoryFieldConsts;
import ntut.csie.ezScrum.web.databaseEnum.TaskFieldConsts;

public class StoryWebServiceTest {
	private int mProjectCount = 1;
	private int mSprintCount = 1;
	private int mStoryCount = 5;
	private int mTaskCount = 3;
	private StoryWebService mStoryWebService;
	private CreateProject mCP;
	private CreateSprint mCS;
	private AddStoryToSprint mASTS;
	private AddTaskToStory mATTS;
	private Configuration mConfig;

	@Before
	public void setUp() throws Exception {
		mConfig = new Configuration();
		mConfig.setTestMode(true);
		mConfig.save();

		// 初始化 SQL
		InitialSQL ini = new InitialSQL(mConfig);
		ini.exe();

		// 新增Project
		mCP = new CreateProject(mProjectCount);
		mCP.exeCreate();

		// 新增Sprint
		mCS = new CreateSprint(mSprintCount, mCP);
		mCS.exe();

		// 新增Story
		mASTS = new AddStoryToSprint(mStoryCount, 1, mCS, mCP,
				CreateProductBacklog.COLUMN_TYPE_EST);
		mASTS.exe();
		
		mATTS = new AddTaskToStory(mTaskCount, 8, mASTS, mCP);
		mATTS.exe();

		// create account
		String TEST_ACCOUNT_NAME = "TEST_ACCOUNT_1";
		String TEST_ACCOUNT_NICKNAME = "TEST_ACCOUNT_NICKNAME_1";
		String TEST_ACCOUNT_PASSWORD = "TEST_ACCOUNT_PASSWORD_1";
		String TEST_ACCOUNT_EMAIL = "TEST_ACCOUNT_EMAIL_1";

		AccountObject account = new AccountObject(TEST_ACCOUNT_NAME);
		account.setNickName(TEST_ACCOUNT_NICKNAME);
		account.setPassword(TEST_ACCOUNT_PASSWORD);
		account.setEmail(TEST_ACCOUNT_EMAIL);
		account.setEnable(true);
		account.save();
		account.reload();

		mStoryWebService = new StoryWebService(account, mCP.getAllProjects()
				.get(0).getName());
	}

	@After
	public void tearDown() {
		InitialSQL ini = new InitialSQL(mConfig);
		ini.exe(); // 初始化 SQL

		// 刪除外部檔案
		ProjectManager projectManager = new ProjectManager();
		projectManager.deleteAllProject();

		mConfig.setTestMode(false);
		mConfig.save();

		// release
		mStoryWebService = null;
		mCP = null;
		mCS = null;
		mASTS = null;
		mATTS = null;
		mConfig = null;
	}

	@Test
	public void testCreateStory() throws JSONException {
		JSONObject storyJson = new JSONObject();
		storyJson.put("name", "TEST_NAME").put("notes", "TEST_NOTES")
				.put("how_to_demo", "TEST_HOW_TO_DEMO").put("importance", 99)
				.put("value", 15).put("estimate", 21).put("status", 0)
				.put("sprint_id", -1).put("tags", "");

		String response = mStoryWebService.createStory(storyJson.toString());

		JSONObject responseJson = new JSONObject(response);
		assertEquals("SUCCESS", responseJson.getString("status"));
		assertNotSame("NULL", responseJson.getString("storyId"));
	}

	@Test
	public void testUpdateStory() throws JSONException {
		StoryObject story = mASTS.getStories().get(0);

		JSONObject storyJson = new JSONObject();
		storyJson.put("id", story.getId()).put("name", "NAME")
				.put("notes", "NOTES").put("how_to_demo", "HOW_TO_DEMO")
				.put("importance", 99).put("value", 15).put("estimate", 21)
				.put("status", StoryObject.STATUS_DONE).put("sprint_id", 1L).put("tags", "");
		
		String response = mStoryWebService.updateStory(storyJson.toString());
		JSONObject responseJson = new JSONObject(response);
		assertEquals(story.getId(), responseJson.getLong(StoryFieldConsts.ID));
		assertEquals("NAME", responseJson.getString(StoryFieldConsts.NAME));
		assertEquals("NOTES", responseJson.getString(StoryFieldConsts.NOTES));
		assertEquals("HOW_TO_DEMO", responseJson.getString(StoryFieldConsts.HOW_TO_DEMO));
		assertEquals(21, responseJson.getInt(StoryFieldConsts.ESTIMATION));
		assertEquals(99, responseJson.getInt(StoryFieldConsts.IMPORTANCE));
		assertEquals(15, responseJson.getInt(StoryFieldConsts.VALUE));
		assertEquals(StoryObject.STATUS_DONE, responseJson.getInt(StoryFieldConsts.STATUS));
		assertEquals(1L, responseJson.getLong(StoryFieldConsts.SPRINT_ID));
	}

	@Test
	public void testGetTasksInStory() throws JSONException {
		StoryObject story = mASTS.getStories().get(0);
		List<TaskObject> tasks = story.getTasksBySpecificStory();
		
		String response = mStoryWebService.getTasksInStory(story.getId());
		JSONObject responseJson = new JSONObject(response);
		JSONArray tasksJson = responseJson.getJSONArray("tasks");
		for (int i = 0; i < tasksJson.length(); i++) {
			JSONObject taskJson = tasksJson.getJSONObject(i);
			TaskObject task = tasks.get(i);
			assertEquals(task.getId(), taskJson.getLong(TaskFieldConsts.ID));
			assertEquals(task.getName(), taskJson.getString(TaskFieldConsts.NAME));
			assertEquals(task.getNotes(), taskJson.getString(TaskFieldConsts.NOTES));
			assertEquals(task.getEstimate(), taskJson.getInt(TaskFieldConsts.ESTIMATION));
			assertEquals(task.getActual(), taskJson.getInt(TaskFieldConsts.ACTUAL));
			assertEquals(task.getRemains(), taskJson.getInt(TaskFieldConsts.REMAIN));
			assertEquals(task.getStatus(), taskJson.getInt(TaskFieldConsts.STATUS));
			assertEquals(task.getTaskId(), taskJson.getInt(TaskFieldConsts.TASK_ID));
			assertEquals(task.getProjectId(), taskJson.getInt(TaskFieldConsts.PROJECT_ID));
			assertEquals("{}", taskJson.getJSONObject(TaskFieldConsts.HANDLER).toString());
		}
	}

	@Test
	public void testAddExistedTask() {
		long projectId = mCP.getAllProjects().get(0).getId();
		StoryObject story = mASTS.getStories().get(0);
		assertEquals(3, story.getTasksBySpecificStory().size());
		
		TaskObject task1 = new TaskObject(projectId);
		task1.setName("TASK_NAME1").save();
		
		TaskObject task2 = new TaskObject(projectId);
		task2.setName("TASK_NAME2").save();
		
		String taskIdJsonString = String.format("[%s, %s]", task1.getId(), task2.getId());
		mStoryWebService.addExistedTask(story.getId(), taskIdJsonString);
		
		story.reload();
		assertEquals(5, story.getTasksBySpecificStory().size());
		
		TaskObject actualTask1 = story.getTasksBySpecificStory().get(3);
		assertEquals(task1.getId(), actualTask1.getId());
		assertEquals(task1.getName(), actualTask1.getName());
		
		TaskObject actualTask2 = story.getTasksBySpecificStory().get(4);
		assertEquals(task2.getId(), actualTask2.getId());
		assertEquals(task2.getName(), actualTask2.getName());
	}
}
