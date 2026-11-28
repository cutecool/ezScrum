package ntut.csie.ezScrum.dao.po;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.codehaus.jettison.json.JSONException;
import org.codehaus.jettison.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import ntut.csie.ezScrum.dao.AttachFileDao;
import ntut.csie.ezScrum.dao.TaskDao;
import ntut.csie.ezScrum.dao.consts.AccountFieldsConsts;
import ntut.csie.ezScrum.dao.consts.TaskFieldConsts;
import ntut.csie.ezScrum.dao.enums.HistoryType;
import ntut.csie.ezScrum.dao.enums.IssueType;
import ntut.csie.ezScrum.dao.enums.TaskStatus;
import ntut.csie.ezScrum.dao.exception.DaoCheckException;
import ntut.csie.ezScrum.dao.vo.AccountObject;
import ntut.csie.ezScrum.dao.vo.AttachFileObject;
import ntut.csie.ezScrum.dao.vo.HistoryObject;
import ntut.csie.ezScrum.dao.vo.TaskObject;
import ntut.csie.ezScrum.issue.sql.service.core.Configuration;
import ntut.csie.ezScrum.refactoring.manager.ProjectManager;
import ntut.csie.ezScrum.test.CreateData.CreateProject;
import ntut.csie.ezScrum.test.CreateData.InitialSQL;
import ntut.csie.jcis.core.util.DateUtil;

/**
 * @author samhuang 2014/12/23
 */
public class TaskObjectTest {
	private Configuration mConfig = null;
	private CreateProject mCP = null;
	private final static int mPROJECT_COUNT = 1;
	private long mProjectId = -1;

	@Before
	public void setUp() throws Exception {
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

		// 讓 config 回到  Production 模式
		mConfig.setTestMode(false);
		mConfig.save();
		
		mConfig = null;
		mCP = null;
	}

	@Test
	public void testSetPartnersId() throws DaoCheckException {
		long TEST_TASK_ID = 1;
		long projectId = mCP.getAllProjects().get(0).getId();
		// create a task
		TaskObject task = new TaskObject();
		task.setName("TEST_NAME").setEstimate(10).setActual(0).setProjectId(projectId);
		task.save();
		// before testSetPartnersId
		List<Long> partnersId = TaskDao.getInstance().getPartnersIdOfTask(TEST_TASK_ID);
		assertEquals(0, partnersId.size());
		// set one partner
		ArrayList<Long> testPartnersId = new ArrayList<>();
		testPartnersId.add(1L);
		task.setPartnersId(testPartnersId);
		// testSetPartnersId_withOnePartner
		partnersId.clear();
		partnersId = TaskDao.getInstance().getPartnersIdOfTask(TEST_TASK_ID);
		assertEquals(1, partnersId.size());
		assertEquals(1L, partnersId.get(0).longValue());
	}

	@Test
	public void testSetPartnersId_WithTwoPartners() throws DaoCheckException {
		long TEST_TASK_ID = 1;
		// create a task
		TaskObject task = new TaskObject();
		task.setName("TEST_NAME").setEstimate(10).setActual(0).setProjectId(mProjectId);
		task.save();
		// before testSetPartnersId
		List<Long> partnersId = TaskDao.getInstance().getPartnersIdOfTask(TEST_TASK_ID);
		assertEquals(0, partnersId.size());
		// set two partners
		ArrayList<Long> testPartnersId = new ArrayList<>();
		testPartnersId.add(1L);
		testPartnersId.add(2L);
		task.setPartnersId(testPartnersId);
		// testSetPartnersId_withTwoPartners
		partnersId.clear();
		partnersId = TaskDao.getInstance().getPartnersIdOfTask(TEST_TASK_ID);
		assertEquals(2, partnersId.size());
		assertEquals(1L, partnersId.get(0).longValue());
		assertEquals(2L, partnersId.get(1).longValue());
	}

	@Test
	public void testSetPartnersId_WithTwoPartnersAddOneAndRemoveOnePartner() throws DaoCheckException {
		long TEST_TASK_ID = 1;
		// create a task
		TaskObject task = new TaskObject();
		task.setName("TEST_NAME").setEstimate(10).setActual(0).setProjectId(mProjectId);
		task.save();
		// set two partners
		ArrayList<Long> oldPartnersId = new ArrayList<>();
		oldPartnersId.add(1L);
		oldPartnersId.add(2L);
		task.setPartnersId(oldPartnersId);
		// testSetPartnersId_withTwoPartnersAddOneAndRemoveOnePartner
		ArrayList<Long> newPartnersId = new ArrayList<>();
		newPartnersId.add(2L);
		newPartnersId.add(3L);
		task.setPartnersId(newPartnersId);
		List<Long> partnersId = TaskDao.getInstance().getPartnersIdOfTask(TEST_TASK_ID);
		partnersId.clear();
		partnersId = TaskDao.getInstance().getPartnersIdOfTask(TEST_TASK_ID);
		assertEquals(2, partnersId.size());
		assertEquals(2L, partnersId.get(0).longValue());
		assertEquals(3L, partnersId.get(1).longValue());
	}

	@Test
	public void testAddPartner() throws DaoCheckException {
		long TEST_TASK_ID = 1;
		// create a task
		TaskObject task = new TaskObject();
		task.setName("TEST_NAME").setEstimate(10).setActual(0).setProjectId(mProjectId);
		task.save();
		// check status before add partner
		List<Long> partnersId = TaskDao.getInstance().getPartnersIdOfTask(TEST_TASK_ID);
		assertEquals(0, partnersId.size());
		// testAddPartner
		task.addPartner(1);
		partnersId.clear();
		partnersId = TaskDao.getInstance().getPartnersIdOfTask(TEST_TASK_ID);
		assertEquals(1, partnersId.size());
		assertEquals(1L, partnersId.get(0).longValue());
	}

	@Test
	public void testAddPartner_WithExistPartner() throws DaoCheckException {
		long TEST_TASK_ID = 1;
		// create a task
		TaskObject task = new TaskObject();
		task.setName("TEST_NAME").setEstimate(10).setActual(0).setProjectId(mProjectId);
		task.save();
		task.addPartner(1);
		// check status before test
		List<Long> partnersId = TaskDao.getInstance().getPartnersIdOfTask(TEST_TASK_ID);
		assertEquals(1, partnersId.size());
		assertEquals(1L, partnersId.get(0).longValue());
		// testAddPartner_withExistPartner
		task.addPartner(1);
		partnersId.clear();
		partnersId = TaskDao.getInstance().getPartnersIdOfTask(TEST_TASK_ID);
		assertEquals(1, partnersId.size());
		assertEquals(1L, partnersId.get(0).longValue());
	}

	@Test
	public void testRemovePartner() throws DaoCheckException {
		long TEST_TASK_ID = 1;
		long projectId = 1;
		// create a task
		TaskObject task = new TaskObject();
		task.setName("TEST_NAME").setEstimate(10).setActual(0).setProjectId(mProjectId);
		task.save();
		// add a partner
		TaskDao.getInstance().addPartner(TEST_TASK_ID, 1, projectId);
		// check status before test
		List<Long> partnersId = TaskDao.getInstance().getPartnersIdOfTask(TEST_TASK_ID);
		assertEquals(1, partnersId.size());
		assertEquals(1L, partnersId.get(0).longValue());
		// testRemovePartner
		task.removePartner(1);
		partnersId.clear();
		partnersId = TaskDao.getInstance().getPartnersIdOfTask(TEST_TASK_ID);
		assertEquals(0, partnersId.size());
	}

	@Test
	public void testRemovePartner_WithTwoPartners() throws DaoCheckException {
		long TEST_TASK_ID = 1;
		long projectId = 1;
		// create a task
		TaskObject task = new TaskObject();
		task.setName("TEST_NAME").setEstimate(10).setActual(0).setProjectId(mProjectId);
		task.save();
		// add two partners
		TaskDao.getInstance().addPartner(TEST_TASK_ID, 1, projectId);
		TaskDao.getInstance().addPartner(TEST_TASK_ID, 2, projectId);
		// check status before test
		List<Long> partnersId = TaskDao.getInstance().getPartnersIdOfTask(TEST_TASK_ID);
		assertEquals(2, partnersId.size());
		assertEquals(1L, partnersId.get(0).longValue());
		assertEquals(2L, partnersId.get(1).longValue());
		// testRemovePartner_withTwoPartners
		task.removePartner(1);
		partnersId.clear();
		partnersId = TaskDao.getInstance().getPartnersIdOfTask(TEST_TASK_ID);
		assertEquals(1, partnersId.size());
		assertEquals(2L, partnersId.get(0).longValue());
	}

	@Test
	public void testGetHandler_UnassignHandler() {
		// create a task
		TaskObject task = new TaskObject();
		task.setName("TEST_NAME").setEstimate(10).setActual(0).setProjectId(mProjectId);
		task.save();
		// testGetHandler
		assertEquals(null, task.getHandler());
	}

	@Test
	public void testGetHandler() {
		String USERNAME = "test_username";
		String PASSWORD = "test_password";
		boolean ENABLE = true;
		// create a account
		AccountObject account = new AccountObject();
		account.setUsername(USERNAME).setPassword(PASSWORD).setEnable(ENABLE);
		account.save();
		// create a task
		TaskObject task = new TaskObject();
		task.setName("TEST_NAME").setEstimate(10).setActual(0).setProjectId(mProjectId)
			.setHandlerId(account.getId());
		task.save();
		// testGetHandler
		assertEquals(account.getId(), task.getHandler().getId());
	}

	@Test
	public void testGetPartnersId() throws DaoCheckException {
		long TEST_TASK_ID = 1;
		long projectId = 1;
		// create a task
		TaskObject task = new TaskObject();
		task.setName("TEST_NAME").setEstimate(10).setActual(0).setProjectId(mProjectId);
		task.save();
		// check status before get partners id
		List<Long> partnersId = task.getPartnersId();
		assertEquals(0, partnersId.size());
		// add a partner
		TaskDao.getInstance().addPartner(TEST_TASK_ID, 1, projectId);
		// testGetPartnersId
		partnersId.clear();
		partnersId = task.getPartnersId();
		assertEquals(1, partnersId.size());
		assertEquals(1L, partnersId.get(0).longValue());
	}

	@Test
	public void testGetPartnersId_WithTwoPartners() throws DaoCheckException {
		long TEST_TASK_ID = 1;
		long projectId = 1;
		// create a task
		TaskObject task = new TaskObject();
		task.setName("TEST_NAME").setEstimate(10).setActual(0).setProjectId(mProjectId);
		task.save();
		// check status before get partners id
		List<Long> partnersId = task.getPartnersId();
		assertEquals(0, partnersId.size());
		// add two partners
		TaskDao.getInstance().addPartner(TEST_TASK_ID, 1, projectId);
		TaskDao.getInstance().addPartner(TEST_TASK_ID, 2, projectId);
		// testGetPartnersId_withTwoPartners
		partnersId.clear();
		partnersId = task.getPartnersId();
		assertEquals(2, partnersId.size());
		assertEquals(1L, partnersId.get(0).longValue());
		assertEquals(2L, partnersId.get(1).longValue());
	}

	@Test
	public void testGetPartners() throws DaoCheckException {
		long TEST_TASK_ID = 1;
		long projectId = 1;
		String USERNAME = "test_username";
		String PASSWORD = "test_password";
		boolean ENABLE = true;
		// create a task
		TaskObject task = new TaskObject();
		task.setName("TEST_NAME").setEstimate(10).setActual(0).setProjectId(mProjectId);
		task.save();
		// before add a partner
		assertEquals(0, task.getPartners().size());
		// create a account
		AccountObject account = new AccountObject();
		account.setUsername(USERNAME).setPassword(PASSWORD).setEnable(ENABLE);
		account.save();
		// add partner
		TaskDao.getInstance().addPartner(TEST_TASK_ID, account.getId(), projectId);
		// testGetPartners
		assertEquals(1, task.getPartners().size());
		assertEquals(account.getId(), task.getPartners().get(0).getId());
	}

	@Test
	public void testGetPartners_WithTwoPartners() throws DaoCheckException {
		long TEST_TASK_ID = 1;
		long projectId = 1;
		String FIRST_USERNAME = "test_first_username";
		String SECOND_USERNAME = "test_second_username";
		String PASSWORD = "test_password";
		boolean ENABLE = true;
		// create a task
		TaskObject task = new TaskObject();
		task.setName("TEST_NAME").setEstimate(10).setActual(0).setProjectId(mProjectId);
		task.save();
		// before add partners
		assertEquals(0, task.getPartners().size());
		// create first account
		AccountObject firstAccount = new AccountObject();
		firstAccount.setUsername(FIRST_USERNAME).setPassword(PASSWORD).setEnable(ENABLE);
		firstAccount.save();
		// create first account
		AccountObject secondAccount = new AccountObject();
		secondAccount.setUsername(SECOND_USERNAME).setPassword(PASSWORD).setEnable(ENABLE);
		secondAccount.save();
		// add two partners
		TaskDao.getInstance().addPartner(TEST_TASK_ID, firstAccount.getId(), projectId);
		TaskDao.getInstance().addPartner(TEST_TASK_ID, secondAccount.getId(), projectId);
		// testGetPartners
		assertEquals(2, task.getPartners().size());
		assertEquals(firstAccount.getId(), task.getPartners().get(0).getId());
		assertEquals(secondAccount.getId(), task.getPartners().get(1).getId());
	}

	@Test
	public void testGetPartnersUsername() throws DaoCheckException {
		long TEST_TASK_ID = 1;
		long projectId = 1;
		String USERNAME = "test_username";
		String PASSWORD = "test_password";
		boolean ENABLE = true;
		// create a task
		TaskObject task = new TaskObject();
		task.setName("TEST_NAME").setEstimate(10).setActual(0).setProjectId(mProjectId);
		task.save();
		// before add a partner get partners username
		assertEquals("", task.getPartnersUsername());
		// create a account
		AccountObject account = new AccountObject();
		account.setUsername(USERNAME).setPassword(PASSWORD).setEnable(ENABLE);
		account.save();
		// add partner
		TaskDao.getInstance().addPartner(TEST_TASK_ID, account.getId(), projectId);
		// testGetPartnersUsername
		assertEquals("test_username", task.getPartnersUsername());
	}

	@Test
	public void testGetPartnersUsername_WithTwoPartners() throws DaoCheckException {
		long TEST_TASK_ID = 1;
		long projectId = 1;
		String FIRST_USERNAME = "test_first_username";
		String SECOND_USERNAME = "test_second_username";
		String PASSWORD = "test_password";
		boolean ENABLE = true;
		// create a task
		TaskObject task = new TaskObject();
		task.setName("TEST_NAME").setEstimate(10).setActual(0).setProjectId(mProjectId);
		task.save();
		// before add partners
		assertEquals("", task.getPartnersUsername());
		// create first account
		AccountObject firstAccount = new AccountObject();
		firstAccount.setUsername(FIRST_USERNAME).setPassword(PASSWORD).setEnable(ENABLE);
		firstAccount.save();
		// create first account
		AccountObject secondAccount = new AccountObject();
		secondAccount.setUsername(SECOND_USERNAME).setPassword(PASSWORD).setEnable(ENABLE);
		secondAccount.save();
		// add two partners
		TaskDao.getInstance().addPartner(TEST_TASK_ID, firstAccount.getId(), projectId);
		TaskDao.getInstance().addPartner(TEST_TASK_ID, secondAccount.getId(), projectId);
		// testGetPartnersUsername_withTwoPartners
		assertEquals("test_first_username;test_second_username", task.getPartnersUsername());
	}

	@Test
	public void testGetHistories() {
		String TEST_NAME = "TEST_NAME";
		String TEST_NAME_NEW = "TEST_NAME_NEW";
		String TEST_NOTE = "TEST_NOTE";
		String TEST_NOTE_NEW = "TEST_NOTE_NEW";
		int TEST_ESTIMATE = 1;
		int TEST_ESTIMATE_NEW = 2;
		int TEST_ACTUAL = 3;
		int TEST_ACTUAL_NEW = 4;
		int TEST_REMAIN = 5;
		int TEST_REMAIN_NEW = 6;
		TaskStatus TEST_STATUS = TaskStatus.UNCHECK;
		TaskStatus TEST_STATUS_NEW = TaskStatus.DONE;
		long TEST_HANDLER = 1;
		long TEST_STORY_ID = 2;

		TaskObject task = new TaskObject();
		task.setName(TEST_NAME).setNotes(TEST_NOTE).setEstimate(TEST_ESTIMATE)
				.setActual(TEST_ACTUAL).setRemains(TEST_REMAIN)
				.setStatus(TEST_STATUS).setProjectId(1).save();

		task.setName(TEST_NAME_NEW).setNotes(TEST_NOTE_NEW)
				.setEstimate(TEST_ESTIMATE_NEW).setActual(TEST_ACTUAL_NEW)
				.setRemains(TEST_REMAIN_NEW).setStatus(TEST_STATUS_NEW)
				.setHandlerId(TEST_HANDLER).setStoryId(TEST_STORY_ID).save();

		assertEquals(9, task.getHistories().size());
	}

	@Test
	public void testGetHistories_WithSetNoParent() {
		String TEST_NAME = "TEST_NAME";
		String TEST_NOTE = "TEST_NOTE";
		int TEST_ESTIMATE = 1;
		int TEST_ACTUAL = 3;
		int TEST_REMAIN = 5;
		TaskStatus TEST_STATUS = TaskStatus.UNCHECK;
		long TEST_STORY_ID = 2;
		long TEST_STORY_ID_NO_PARENT = -1;

		TaskObject task = new TaskObject();
		task.setName(TEST_NAME).setNotes(TEST_NOTE).setEstimate(TEST_ESTIMATE)
				.setActual(TEST_ACTUAL).setRemains(TEST_REMAIN).setStatus(TEST_STATUS)
				.setProjectId(1).setStoryId(TEST_STORY_ID).save();

		task.setStoryId(TEST_STORY_ID_NO_PARENT).save();

		assertEquals(3, task.getHistories().size());
		assertEquals(HistoryType.CREATE_TASK, task.getHistories().get(0).getHistoryType());
		assertEquals(HistoryType.APPEND_TO_STORY, task.getHistories().get(1).getHistoryType());
		assertEquals(HistoryType.REMOVE_FROM_STORY, task.getHistories().get(2).getHistoryType());
	}

	@Test
	public void testGetAttachFiles_OneFile() throws DaoCheckException {
		String TEST_NAME = "TEST_NAME";
		String TEST_NOTE = "TEST_NOTE";
		int TEST_ESTIMATE = 0;
		int TEST_ACTUAL = 1;
		int TEST_REMAIN = 2;
		long TEST_PROJECT = 1;
		long TEST_STORY_ID = 5;

		// the task will be added attach files
		TaskObject task = new TaskObject();
		task.setName(TEST_NAME).setNotes(TEST_NOTE).setEstimate(TEST_ESTIMATE)
				.setActual(TEST_ACTUAL).setRemains(TEST_REMAIN)
				.setStatus(TaskStatus.DONE).setStoryId(TEST_STORY_ID)
				.setProjectId(TEST_PROJECT).save();

		// create a attach file
		String TEST_FILE_NAME = "TEST_FILE_NAME";
		String TEST_FILE_PATH = "/TEST_PATH";
		String TEST_FILE_CONTENT_TYPE = "jpg";
		long TEST_CREATE_TIME = System.currentTimeMillis();

		AttachFileObject.Builder builder = new AttachFileObject.Builder();
		builder.setContentType(TEST_FILE_CONTENT_TYPE).setIssueId(task.getId())
				.setIssueType(IssueType.TASK).setName(TEST_FILE_NAME)
				.setPath(TEST_FILE_PATH).setCreateTime(TEST_CREATE_TIME);
		AttachFileObject attachFile = builder.build();
		AttachFileDao.getInstance().create(attachFile);

		assertEquals(1, task.getAttachFiles().size());
	}

	@Test
	public void testGetAttachFiles_TwoFiles() throws DaoCheckException {
		String TEST_NAME = "TEST_NAME";
		String TEST_NOTE = "TEST_NOTE";
		int TEST_ESTIMATE = 0;
		int TEST_ACTUAL = 1;
		int TEST_REMAIN = 2;
		long TEST_PROJECT = 1;
		long TEST_STORY_ID = 5;

		// the task will be added attach files
		TaskObject task = new TaskObject();
		task.setName(TEST_NAME).setNotes(TEST_NOTE).setEstimate(TEST_ESTIMATE)
				.setActual(TEST_ACTUAL).setRemains(TEST_REMAIN)
				.setStatus(TaskStatus.DONE).setStoryId(TEST_STORY_ID)
				.setProjectId(TEST_PROJECT).save();

		// first attach file
		String TEST_FILE_NAME = "TEST_FILE_NAME";
		String TEST_FILE_PATH = "/TEST_PATH";
		String TEST_FILE_CONTENT_TYPE = "jpg";
		long TEST_CREATE_TIME = System.currentTimeMillis();

		AttachFileObject.Builder builder = new AttachFileObject.Builder();
		builder.setContentType(TEST_FILE_CONTENT_TYPE).setIssueId(task.getId())
				.setIssueType(IssueType.TASK).setName(TEST_FILE_NAME)
				.setPath(TEST_FILE_PATH).setCreateTime(TEST_CREATE_TIME);
		AttachFileObject attachFile = builder.build();
		AttachFileDao.getInstance().create(attachFile);

		String TEST_FILE2_NAME = "TEST_FILE_NAME";
		String TEST_FILE2_PATH = "/TEST_PATH";
		String TEST_FILE2_CONTENT_TYPE = "jpg";

		// second attach file
		AttachFileObject.Builder builder2 = new AttachFileObject.Builder();
		builder2.setContentType(TEST_FILE2_CONTENT_TYPE)
				.setIssueId(task.getId()).setIssueType(IssueType.TASK)
				.setName(TEST_FILE2_NAME).setPath(TEST_FILE2_PATH)
				.setCreateTime(TEST_CREATE_TIME);
		AttachFileObject attachFile2 = builder2.build();
		AttachFileDao.getInstance().create(attachFile2);

		assertEquals(2, task.getAttachFiles().size());
	}

	@Test
	public void testToJSON() throws JSONException {
		// init handler and partner, and setup a task
		String TEST_USERNAME = "TEST_ACCOUNT";
		String TEST_EMAIL = "TEST@ezscrum.tw";
		String TEST_ACCOUNT_NAME = "ACCOUNT_NAME";
		String TEST_ACCOUNT_PW = "123123123";
		AccountObject handler = new AccountObject();
		handler.setEmail(TEST_EMAIL).setNickName(TEST_ACCOUNT_NAME)
				.setUsername(TEST_USERNAME).setPassword(TEST_ACCOUNT_PW).save();

		String TEST_PARTNER_USERNAME = "TEST_PAERTNER_ACCOUNT";
		String TEST_PARTNER_EMAIL = "PARTNER@ezscrum.tw";
		String TEST_PARTNER_NAME = "TEST_PAERTNER_NAME";
		AccountObject partner = new AccountObject();
		partner.setEmail(TEST_PARTNER_EMAIL).setNickName(TEST_PARTNER_NAME)
				.setUsername(TEST_PARTNER_USERNAME).setPassword(TEST_ACCOUNT_PW).save();

		String TEST_NAME = "TEST_NAME";
		String TEST_NOTE = "TEST_NOTE";
		int TEST_ESTIMATE = 0;
		int TEST_ACTUAL = 1;
		int TEST_REMAIN = 2;
		long TEST_PROJECT = 1;
		long TEST_STORY_ID = 5;

		TaskObject task = new TaskObject();
		task.setName(TEST_NAME).setNotes(TEST_NOTE).setEstimate(TEST_ESTIMATE)
				.setActual(TEST_ACTUAL).setRemains(TEST_REMAIN)
				.setStatus(TaskStatus.DONE).setProjectId(TEST_PROJECT)
				.setHandlerId(handler.getId()).setStoryId(TEST_STORY_ID).save();
		ArrayList<Long> partners = new ArrayList<>();
		partners.add(partner.getId());
		task.addPartner(partner.getId());

		// assert json object
		JSONObject json = task.toJSON();
		assertEquals(TEST_NAME, json.getString(TaskFieldConsts.NAME));
		assertEquals(TEST_NOTE, json.getString(TaskFieldConsts.NOTES));
		assertEquals(TEST_ESTIMATE, json.getInt(TaskFieldConsts.ESTIMATION));
		assertEquals(TEST_ACTUAL, json.getInt(TaskFieldConsts.ACTUAL));
		assertEquals(TEST_ESTIMATE, json.getInt(TaskFieldConsts.REMAIN));
		assertEquals(TEST_PROJECT, json.getInt(TaskFieldConsts.PROJECT_ID));
		assertEquals(TEST_STORY_ID, json.getInt(TaskFieldConsts.STORY_ID));

		JSONObject handlerJson = json.getJSONObject(TaskFieldConsts.HANDLER);
		assertEquals(handler.getId(), handlerJson.getLong(AccountFieldsConsts.ID));
		assertEquals(handler.getUsername(), handlerJson.getString(AccountFieldsConsts.ACCOUNT));
		assertEquals(handler.getEmail(), handlerJson.getString(AccountFieldsConsts.EMAIL));
		assertEquals(handler.getNickName(), handlerJson.getString(AccountFieldsConsts.NICK_NAME));

		JSONObject partnerJosn = json.getJSONArray("partners").getJSONObject(0);
		assertEquals(partner.getId(), partnerJosn.getLong(AccountFieldsConsts.ID));
		assertEquals(partner.getUsername(), partnerJosn.getString(AccountFieldsConsts.ACCOUNT));
		assertEquals(partner.getEmail(), partnerJosn.getString(AccountFieldsConsts.EMAIL));
		assertEquals(partner.getNickName(), partnerJosn.getString(AccountFieldsConsts.NICK_NAME));
	}

	/**
	 * 測試新增一個 task
	 */
	@Test
	public void testSave_CreateANewTask() {
		TaskObject task = new TaskObject();
		task.setName("TEST_NAME").setNotes("TEST_NOTES").setEstimate(10)
			.setProjectId(1).setActual(0);
		task.save();

		assertEquals(1, task.getId());
		assertEquals(1, task.getTaskId());
		assertEquals("TEST_NAME", task.getName());
		assertEquals("TEST_NOTES", task.getNotes());
		assertEquals(10, task.getEstimate(), 0.0001);
		assertEquals(10, task.getRemains(), 0.0001);
		assertEquals(0, task.getActual(), 0.0001);
	}

	/**
	 * 測試一個已存在的 task
	 */
	@Test
	public void testSave_UpdateTask() {
		TaskObject task = new TaskObject();
		task.setName("TEST_NAME").setNotes("TEST_NOTES").setEstimate(10)
		.setProjectId(1).setActual(0);
		task.save();

		assertEquals(1, task.getId());
		assertEquals(1, task.getTaskId());
		assertEquals("TEST_NAME", task.getName());
		assertEquals("TEST_NOTES", task.getNotes());
		assertEquals(10, task.getEstimate(), 0.0001);
		assertEquals(10, task.getRemains(), 0.0001);
		assertEquals(0, task.getActual(), 0.0001);

		task.setName("TEST_NAME2").setNotes("TEST_NOTES2").setEstimate(3)
			.setRemains(5).setActual(1);
		task.save();

		assertEquals(1, task.getId());
		assertEquals(1, task.getTaskId());
		assertEquals("TEST_NAME2", task.getName());
		assertEquals("TEST_NOTES2", task.getNotes());
		assertEquals(3, task.getEstimate(), 0.0001);
		assertEquals(5, task.getRemains(), 0.0001);
		assertEquals(1, task.getActual(), 0.0001);
	}

	@Test
	public void testDelete() throws DaoCheckException {
		TaskObject task = new TaskObject();
		task.setName("TEST_NAME").setNotes("TEST_NOTES")
			.setEstimate(10).setProjectId(1).setActual(0);
		task.save();

		assertEquals(1, task.getId());
		assertEquals(1, task.getTaskId());
		assertEquals("TEST_NAME", task.getName());
		assertEquals("TEST_NOTES", task.getNotes());
		assertEquals(10, task.getEstimate(), 0.0001);
		assertEquals(10, task.getRemains(), 0.0001);
		assertEquals(0, task.getActual(), 0.0001);

		boolean deleteSuccess = task.delete();

		assertTrue(deleteSuccess);
		assertEquals(-1, task.getId());
		assertEquals(-1, task.getTaskId());
		assertEquals(null, TaskDao.getInstance().get(1));
	}

	@Test
	public void testReload() {
		TaskObject task = new TaskObject();
		task.setName("TEST_NAME").setNotes("TEST_NOTES")
			.setEstimate(10).setActual(0).setProjectId(1);
		task.save();

		assertEquals(1, task.getId());
		assertEquals(1, task.getTaskId());
		assertEquals("TEST_NAME", task.getName());
		assertEquals("TEST_NOTES", task.getNotes());
		assertEquals(10, task.getEstimate(), 0.0001);
		assertEquals(10, task.getRemains(), 0.0001);
		assertEquals(0, task.getActual(), 0.0001);

		task.setName("TEST_NAME2").setNotes("TEST_NOTES2").setEstimate(5).setRemains(3).setActual(1);

		assertEquals(1, task.getId());
		assertEquals(1, task.getTaskId());
		assertEquals("TEST_NAME2", task.getName());
		assertEquals("TEST_NOTES2", task.getNotes());
		assertEquals(5, task.getEstimate(), 0.0001);
		assertEquals(3, task.getRemains(), 0.0001);
		assertEquals(1, task.getActual(), 0.0001);

		try {
			task.reload();

			assertEquals(1, task.getId());
			assertEquals(1, task.getTaskId());
			assertEquals("TEST_NAME", task.getName());
			assertEquals("TEST_NOTES", task.getNotes());
			assertEquals(10, task.getEstimate(), 0.0001);
			assertEquals(10, task.getRemains(), 0.0001);
			assertEquals(0, task.getActual(), 0.0001);
		} catch (Exception e) {
		}
	}

	@Test
	public void testGetStatus_WithSpecificDate() {
		// create a task
		TaskObject task = new TaskObject();
		task.setName("TEST_NAME").setEstimate(10).setActual(0).setProjectId(mProjectId);
		task.save();
		// check task status before test
		Date specificDate = DateUtil.dayFillter("2015/02/04", DateUtil._8DIGIT_DATE_1);
		assertEquals(TaskStatus.UNCHECK, task.getStatus(specificDate));
		// create a check task out history
		Date changeStatusDate = DateUtil.dayFillter("2015/02/04-13:14:01", DateUtil._16DIGIT_DATE_TIME);
		HistoryObject history = new HistoryObject();
		history.setIssueObjectId(task.getId()).setIssueType(IssueType.TASK)
				.setHistoryType(HistoryType.STATUS)
				.setOldValue(String.valueOf(task.getStatus()))
				.setNewValue(String.valueOf(TaskStatus.CHECKOUT))
				.setCreateTime(changeStatusDate.getTime());
		history.save();
		// check task status after add a history
		assertEquals(TaskStatus.CHECKOUT, task.getStatus(specificDate));
	}
	
	@Test
	public void testGetStatus_WithSpecificDateChangeStatusTwoTimes() {
		// create a task
		TaskObject task = new TaskObject();
		task.setName("TEST_NAME").setEstimate(10).setActual(0).setProjectId(mProjectId);
		task.save();
		// check task status before test
		Date specificDate = DateUtil.dayFillter("2015/02/04", DateUtil._8DIGIT_DATE_1);
		assertEquals(TaskStatus.UNCHECK, task.getStatus(specificDate));
		// create check task out history1
		Date changeStatusDate1 = DateUtil.dayFillter("2015/02/04-13:14:01", DateUtil._16DIGIT_DATE_TIME);
		HistoryObject history1 = new HistoryObject();
		history1.setIssueObjectId(task.getId()).setIssueType(IssueType.TASK)
				.setHistoryType(HistoryType.STATUS)
				.setOldValue(String.valueOf(task.getStatus()))
				.setNewValue(String.valueOf(TaskStatus.CHECKOUT))
				.setCreateTime(changeStatusDate1.getTime());
		history1.save();
		// create check task out history2
		Date changeStatusDate2 = DateUtil.dayFillter("2015/02/04-16:14:01", DateUtil._16DIGIT_DATE_TIME);
		HistoryObject history2 = new HistoryObject();
		history2.setIssueObjectId(task.getId()).setIssueType(IssueType.TASK)
				.setHistoryType(HistoryType.STATUS)
				.setOldValue(String.valueOf(task.getStatus()))
				.setNewValue(String.valueOf(TaskStatus.DONE))
				.setCreateTime(changeStatusDate2.getTime());
		history2.save();
		// check task status after add two change status histories
		assertEquals(TaskStatus.DONE, task.getStatus(specificDate));
	}

	/*
	 * 之後要拔掉,為了符合目前的IIssue
	 */
	@Test
	public void testGetStatusString() {
		// create a task
		TaskObject task = new TaskObject();
		task.setName("TEST_NAME").setEstimate(10).setActual(0).setProjectId(mProjectId);
		task.save();
		// check task status before test
		task.setStatus(TaskStatus.UNCHECK);
		// check task status after check it out
		task.setStatus(TaskStatus.CHECKOUT);
		// check task status after close it
		task.setStatus(TaskStatus.DONE);
		// check task status after reopen it
		task.setStatus(TaskStatus.UNCHECK);
	}

	@Test
	public void testGetDoneTime() {
		// create a task
		TaskObject task = new TaskObject();
		task.setName("TEST_NAME").setEstimate(10).setActual(0).setProjectId(mProjectId);
		task.save();
		// check task status before test
		assertEquals(0, task.getDoneTime());
		// create a close task history
		Date specificDate = DateUtil.dayFillter("2015/02/04-13:15:01", DateUtil._16DIGIT_DATE_TIME);
		HistoryObject history = new HistoryObject();
		history.setIssueObjectId(task.getId()).setIssueType(IssueType.TASK)
				.setHistoryType(HistoryType.STATUS)
				.setOldValue(String.valueOf(task.getStatus()))
				.setNewValue(String.valueOf(TaskStatus.DONE))
				.setCreateTime(specificDate.getTime());
		history.save();
		// check task status after close task
		assertEquals(specificDate.getTime(), task.getDoneTime());
	}

	@Test
	public void testGetDoneTime_WithTwoDoneHistoriesInSameDay() {
		// create a task
		TaskObject task = new TaskObject();
		task.setName("TEST_NAME").setEstimate(10).setActual(0).setProjectId(mProjectId);
		task.save();
		// check task status before test
		assertEquals(0, task.getDoneTime());
		// create a close task history
		Date specificDate1 = DateUtil.dayFillter("2015/02/04-13:15:01", DateUtil._16DIGIT_DATE_TIME);
		HistoryObject history1 = new HistoryObject();
		history1.setIssueObjectId(task.getId()).setIssueType(IssueType.TASK)
				.setHistoryType(HistoryType.STATUS)
				.setOldValue(String.valueOf(task.getStatus()))
				.setNewValue(String.valueOf(TaskStatus.DONE))
				.setCreateTime(specificDate1.getTime());
		history1.save();
		// create a close task history
		Date specificDate2 = DateUtil.dayFillter("2015/02/04-13:15:02", DateUtil._16DIGIT_DATE_TIME);
		HistoryObject history2 = new HistoryObject();
		history2.setIssueObjectId(task.getId()).setIssueType(IssueType.TASK)
				.setHistoryType(HistoryType.STATUS)
				.setOldValue(String.valueOf(task.getStatus()))
				.setNewValue(String.valueOf(TaskStatus.DONE))
				.setCreateTime(specificDate2.getTime());
		history2.save();
		// check task status after close task
		assertEquals(specificDate2.getTime(), task.getDoneTime());
	}

	@Test
	public void testGetDoneTime_WithTwoDoneHistoriesInDifferentDay() {
		// create a task
		TaskObject task = new TaskObject();
		task.setName("TEST_NAME").setEstimate(10).setActual(0).setProjectId(mProjectId);
		task.save();
		// check task status before test
		assertEquals(0, task.getDoneTime());
		// create a close task history
		Date specificDate1 = DateUtil.dayFillter("2015/02/04-13:15:01", DateUtil._16DIGIT_DATE_TIME);
		HistoryObject history1 = new HistoryObject();
		history1.setIssueObjectId(task.getId()).setIssueType(IssueType.TASK)
				.setHistoryType(HistoryType.STATUS)
				.setOldValue(String.valueOf(task.getStatus()))
				.setNewValue(String.valueOf(TaskStatus.DONE))
				.setCreateTime(specificDate1.getTime());
		history1.save();
		// create a close task history
		Date specificDate2 = DateUtil.dayFillter("2015/02/06-09:05:01", DateUtil._16DIGIT_DATE_TIME);
		HistoryObject history2 = new HistoryObject();
		history2.setIssueObjectId(task.getId()).setIssueType(IssueType.TASK)
				.setHistoryType(HistoryType.STATUS)
				.setOldValue(String.valueOf(task.getStatus()))
				.setNewValue(String.valueOf(TaskStatus.DONE))
				.setCreateTime(specificDate2.getTime());
		history2.save();
		// check task status after close task
		assertEquals(specificDate2.getTime(), task.getDoneTime());
	}

	@Test
	public void testGetRemains_WithSpecificDate() {
		// create a task
		TaskObject task = new TaskObject();
		task.setName("TEST_NAME").setEstimate(10).setActual(0).setProjectId(mProjectId);
		task.save();
		// check task status before test
		Date specificDate = DateUtil.dayFillter("2015/02/04", DateUtil._8DIGIT_DATE_1);
		assertEquals(10, task.getRemains(specificDate));
		// create a update task remains history
		Date changeStatusDate = DateUtil.dayFillter("2015/02/04-13:14:01", DateUtil._16DIGIT_DATE_TIME);
		HistoryObject history = new HistoryObject();
		history.setIssueObjectId(task.getId()).setIssueType(IssueType.TASK)
				.setHistoryType(HistoryType.REMAINS)
				.setOldValue(String.valueOf(task.getRemains()))
				.setNewValue(String.valueOf(5))
				.setCreateTime(changeStatusDate.getTime());
		history.save();
		// check task remains after add a update task remains history
		assertEquals(5, task.getRemains(specificDate));
	}
	
	@Test
	public void testGetRemains_WithSpecificDateChangeRemainsTwoTimes() {
		// create a task
		TaskObject task = new TaskObject();
		task.setName("TEST_NAME").setEstimate(10).setActual(0).setProjectId(mProjectId);
		task.save();
		// check task status before test
		Date specificDate = DateUtil.dayFillter("2015/02/04", DateUtil._8DIGIT_DATE_1);
		assertEquals(10, task.getRemains(specificDate));
		// create a update task remains history1
		Date changeRemainsDate1 = DateUtil.dayFillter("2015/02/04-13:14:01", DateUtil._16DIGIT_DATE_TIME);
		HistoryObject history1 = new HistoryObject();
		history1.setIssueObjectId(task.getId()).setIssueType(IssueType.TASK)
				.setHistoryType(HistoryType.REMAINS)
				.setOldValue(String.valueOf(task.getRemains()))
				.setNewValue(String.valueOf(5))
				.setCreateTime(changeRemainsDate1.getTime());
		history1.save();
		// create a update task remains history2
		Date changeRemainsDate2 = DateUtil.dayFillter("2015/02/04-16:14:01", DateUtil._16DIGIT_DATE_TIME);
		HistoryObject history2 = new HistoryObject();
		history2.setIssueObjectId(task.getId()).setIssueType(IssueType.TASK)
				.setHistoryType(HistoryType.REMAINS)
				.setOldValue(String.valueOf(5))
				.setNewValue(String.valueOf(8))
				.setCreateTime(changeRemainsDate2.getTime());
		history2.save();
		// check task remains after add two change remains histories
		assertEquals(8, task.getRemains(specificDate));
	}
	
	@Test
	public void testGetRemains_WithChangeRemainsInFiveDates() {
		// create a task
		TaskObject task = new TaskObject();
		task.setName("TEST_NAME").setEstimate(10).setActual(0).setProjectId(mProjectId);
		task.save();
		// check task status before test
		Date firstDate = DateUtil.dayFillter("2015/02/04", DateUtil._8DIGIT_DATE_1);
		assertEquals(10, task.getRemains(firstDate));
		// create a update task remains history1
		Date changeRemainsDate1 = DateUtil.dayFillter("2015/02/05", DateUtil._8DIGIT_DATE_1);
		HistoryObject history1 = new HistoryObject();
		history1.setIssueObjectId(task.getId()).setIssueType(IssueType.TASK)
				.setHistoryType(HistoryType.REMAINS)
				.setOldValue(String.valueOf(10))
				.setNewValue(String.valueOf(9))
				.setCreateTime(changeRemainsDate1.getTime());
		history1.save();
		// create a update task remains history2
		Date changeRemainsDate2 = DateUtil.dayFillter("2015/02/06", DateUtil._8DIGIT_DATE_1);
		HistoryObject history2 = new HistoryObject();
		history2.setIssueObjectId(task.getId()).setIssueType(IssueType.TASK)
				.setHistoryType(HistoryType.REMAINS)
				.setOldValue(String.valueOf(9))
				.setNewValue(String.valueOf(8))
				.setCreateTime(changeRemainsDate2.getTime());
		history2.save();
		// create a update task remains history3
		Date changeRemainsDate3 = DateUtil.dayFillter("2015/02/07", DateUtil._8DIGIT_DATE_1);
		HistoryObject history3 = new HistoryObject();
		history3.setIssueObjectId(task.getId()).setIssueType(IssueType.TASK)
				.setHistoryType(HistoryType.REMAINS)
				.setOldValue(String.valueOf(8))
				.setNewValue(String.valueOf(7))
				.setCreateTime(changeRemainsDate3.getTime());
		history3.save();
		// create a update task remains history4
		Date changeRemainsDate4 = DateUtil.dayFillter("2015/02/08", DateUtil._8DIGIT_DATE_1);
		HistoryObject history4 = new HistoryObject();
		history4.setIssueObjectId(task.getId()).setIssueType(IssueType.TASK)
				.setHistoryType(HistoryType.REMAINS)
				.setOldValue(String.valueOf(7))
				.setNewValue(String.valueOf(6))
				.setCreateTime(changeRemainsDate4.getTime());
		history4.save();
		// check task remains after add five change remains histories
		assertEquals(10, task.getRemains(firstDate));
		assertEquals(9, task.getRemains(changeRemainsDate1));
		assertEquals(8, task.getRemains(changeRemainsDate2));
		assertEquals(7, task.getRemains(changeRemainsDate3));
		assertEquals(6, task.getRemains(changeRemainsDate4));
	}
	
	@Test
	public void testGetRemains_WithChangeRemainsThreeTimesInSixDates() {
		// create a task
		TaskObject task = new TaskObject();
		task.setName("TEST_NAME").setEstimate(13).setActual(0).setProjectId(mProjectId);
		task.save();
		// check task status before test
		assertEquals(13, task.getRemains(DateUtil.dayFillter("2015/02/01", DateUtil._8DIGIT_DATE_1)));
		// create a update task remains history1
		Date changeRemainsDate1 = DateUtil.dayFillter("2015/02/03", DateUtil._8DIGIT_DATE_1);
		HistoryObject history1 = new HistoryObject();
		history1.setIssueObjectId(task.getId()).setIssueType(IssueType.TASK)
				.setHistoryType(HistoryType.REMAINS)
				.setOldValue(String.valueOf(13))
				.setNewValue(String.valueOf(8))
				.setCreateTime(changeRemainsDate1.getTime());
		history1.save();
		// create a update task remains history2
		Date changeRemainsDate2 = DateUtil.dayFillter("2015/02/05", DateUtil._8DIGIT_DATE_1);
		HistoryObject history2 = new HistoryObject();
		history2.setIssueObjectId(task.getId()).setIssueType(IssueType.TASK)
				.setHistoryType(HistoryType.REMAINS)
				.setOldValue(String.valueOf(8))
				.setNewValue(String.valueOf(6))
				.setCreateTime(changeRemainsDate2.getTime());
		history2.save();
		// create a update task remains history3
		Date changeRemainsDate3 = DateUtil.dayFillter("2015/02/06", DateUtil._8DIGIT_DATE_1);
		HistoryObject history3 = new HistoryObject();
		history3.setIssueObjectId(task.getId()).setIssueType(IssueType.TASK)
				.setHistoryType(HistoryType.REMAINS)
				.setOldValue(String.valueOf(6))
				.setNewValue(String.valueOf(3))
				.setCreateTime(changeRemainsDate3.getTime());
		history3.save();
		// check task remains after add three change remains histories
		assertEquals(13, task.getRemains(DateUtil.dayFillter("2015/02/01", DateUtil._8DIGIT_DATE_1)));
		assertEquals(13, task.getRemains(DateUtil.dayFillter("2015/02/02", DateUtil._8DIGIT_DATE_1)));
		assertEquals(8, task.getRemains(DateUtil.dayFillter("2015/02/03", DateUtil._8DIGIT_DATE_1)));
		assertEquals(8, task.getRemains(DateUtil.dayFillter("2015/02/04", DateUtil._8DIGIT_DATE_1)));
		assertEquals(6, task.getRemains(DateUtil.dayFillter("2015/02/05", DateUtil._8DIGIT_DATE_1)));
		assertEquals(3, task.getRemains(DateUtil.dayFillter("2015/02/06", DateUtil._8DIGIT_DATE_1)));
	}
}
