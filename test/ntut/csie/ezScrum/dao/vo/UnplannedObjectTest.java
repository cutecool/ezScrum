package ntut.csie.ezScrum.dao.vo;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.codehaus.jettison.json.JSONException;
import org.codehaus.jettison.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import ntut.csie.ezScrum.dao.UnplannedDao;
import ntut.csie.ezScrum.dao.consts.AccountFieldsConsts;
import ntut.csie.ezScrum.dao.consts.UnplannedFieldConsts;
import ntut.csie.ezScrum.dao.enums.UnplannedStatus;
import ntut.csie.ezScrum.dao.exception.DaoCheckException;
import ntut.csie.ezScrum.dao.vo.AccountObject;
import ntut.csie.ezScrum.dao.vo.UnplannedObject;
import ntut.csie.ezScrum.issue.sql.service.core.Configuration;
import ntut.csie.ezScrum.refactoring.manager.ProjectManager;
import ntut.csie.ezScrum.test.CreateData.CreateProject;
import ntut.csie.ezScrum.test.CreateData.CreateSprint;
import ntut.csie.ezScrum.test.CreateData.InitialSQL;

/**
 * @author AllenHuang 2015/08/21
 */

public class UnplannedObjectTest {
	private Configuration mConfig;
	private CreateProject mCP;
	private CreateSprint mCS;
	private static int sProjectCount = 1;
	private static long sProjectId;
	private static long sSprintId;

	@Before
	public void setUp() throws Exception {
		mConfig = new Configuration();
		mConfig.setTestMode(true);
		mConfig.save();

		InitialSQL ini = new InitialSQL(mConfig);
		ini.exe();

		mCP = new CreateProject(sProjectCount);
		mCP.exeCreate();
		
		mCS = new CreateSprint(1, mCP);
		mCS.exe();
		
		sProjectId = mCP.getAllProjects().get(0).getId();
		sSprintId = mCS.getSprints().get(0).getId();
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
		mCS = null;
	}

	@Test
	public void testSetPartnersId() throws DaoCheckException {
		long TEST_UNPLANNED_ID = 1;
		// create a unplanned
		UnplannedObject unplanned = new UnplannedObject();
		unplanned.setName("TEST_NAME").setEstimation(10).setActual(0)
				.setProjectObjectId(sProjectId).setSprintObjectId(sSprintId);
		unplanned.save();
		// before testSetPartnersId
		List<Long> partnersId = UnplannedDao.getInstance().getPartnersIdOfUnplanned(TEST_UNPLANNED_ID);
		assertEquals(0, partnersId.size());
		// set one partner
		List<Long> testPartnersId = new ArrayList<>();
		testPartnersId.add(1L);
		unplanned.setPartnersId(testPartnersId);
		// testSetPartnersId_withOnePartner
		partnersId.clear();
		partnersId = UnplannedDao.getInstance().getPartnersIdOfUnplanned(TEST_UNPLANNED_ID);
		assertEquals(1, partnersId.size());
		assertEquals(1L, partnersId.get(0).longValue());
	}

	@Test
	public void testSetPartnersId_WithTwoPartners() throws DaoCheckException {
		long TEST_UNPLANNED_ID = 1;
		// create a unplanned
		UnplannedObject unplanned = new UnplannedObject();
		unplanned.setName("TEST_NAME").setEstimation(10).setActual(0)
				.setProjectObjectId(sProjectId).setSprintObjectId(sSprintId);
		unplanned.save();
		// before testSetPartnersId
		List<Long> partnersId = UnplannedDao.getInstance().getPartnersIdOfUnplanned(TEST_UNPLANNED_ID);
		assertEquals(0, partnersId.size());
		// set two partners
		List<Long> testPartnersId = new ArrayList<>();
		testPartnersId.add(1L);
		testPartnersId.add(2L);
		unplanned.setPartnersId(testPartnersId);
		// testSetPartnersId_withTwoPartners
		partnersId.clear();
		partnersId = UnplannedDao.getInstance().getPartnersIdOfUnplanned(TEST_UNPLANNED_ID);
		assertEquals(2, partnersId.size());
		assertEquals(1L, partnersId.get(0).longValue());
		assertEquals(2L, partnersId.get(1).longValue());
	}

	@Test
	public void testSetPartnersId_WithTwoPartnersAddOneAndRemoveOnePartner() throws DaoCheckException {
		long TEST_UNPLANNED_ID = 1;
		// create a unplanned
		UnplannedObject unplanned = new UnplannedObject();
		unplanned.setName("TEST_NAME").setEstimation(10).setActual(0)
				.setProjectObjectId(sProjectId).setSprintObjectId(sSprintId);
		unplanned.save();
		// set two partners
		List<Long> oldPartnersId = new ArrayList<>();
		oldPartnersId.add(1L);
		oldPartnersId.add(2L);
		unplanned.setPartnersId(oldPartnersId);
		// testSetPartnersId_withTwoPartnersAddOneAndRemoveOnePartner
		List<Long> newPartnersId = new ArrayList<>();
		newPartnersId.add(2L);
		newPartnersId.add(3L);
		unplanned.setPartnersId(newPartnersId);
		List<Long> partnersId = UnplannedDao.getInstance().getPartnersIdOfUnplanned(TEST_UNPLANNED_ID);
		partnersId.clear();
		partnersId = UnplannedDao.getInstance().getPartnersIdOfUnplanned(TEST_UNPLANNED_ID);
		assertEquals(2, partnersId.size());
		assertEquals(2L, partnersId.get(0).longValue());
		assertEquals(3L, partnersId.get(1).longValue());
	}

	@Test
	public void testAddPartner() throws DaoCheckException {
		long TEST_UNPLANNED_ID = 1;
		// create a unplanned
		UnplannedObject unplanned = new UnplannedObject();
		unplanned.setName("TEST_NAME").setEstimation(10).setActual(0)
				.setProjectObjectId(sProjectId).setSprintObjectId(sSprintId);
		unplanned.save();
		// check status before add partner
		List<Long> partnersId = UnplannedDao.getInstance().getPartnersIdOfUnplanned(TEST_UNPLANNED_ID);
		assertEquals(0, partnersId.size());
		// testAddPartner
		unplanned.addPartner(1);
		partnersId.clear();
		partnersId = UnplannedDao.getInstance().getPartnersIdOfUnplanned(TEST_UNPLANNED_ID);
		assertEquals(1, partnersId.size());
		assertEquals(1L, partnersId.get(0).longValue());
	}

	@Test
	public void testAddPartner_WithExistPartner() throws DaoCheckException {
		long TEST_UNPLANNED_ID = 1;
		// create a unplanned
		UnplannedObject unplanned = new UnplannedObject();
		unplanned.setName("TEST_NAME").setEstimation(10).setActual(0)
				.setProjectObjectId(sProjectId).setSprintObjectId(sSprintId);
		unplanned.save();
		unplanned.addPartner(1);
		// check status before test
		List<Long> partnersId = UnplannedDao.getInstance().getPartnersIdOfUnplanned(TEST_UNPLANNED_ID);
		assertEquals(1, partnersId.size());
		assertEquals(1L, partnersId.get(0).longValue());
		// testAddPartner_withExistPartner
		unplanned.addPartner(1);
		partnersId.clear();
		partnersId = UnplannedDao.getInstance().getPartnersIdOfUnplanned(TEST_UNPLANNED_ID);
		assertEquals(1, partnersId.size());
		assertEquals(1L, partnersId.get(0).longValue());
	}

	@Test
	public void testRemovePartner() throws DaoCheckException {
		long TEST_UNPLANNED_ID = 1;
		// create a unplanned
		UnplannedObject unplanned = new UnplannedObject();
		unplanned.setName("TEST_NAME").setEstimation(10).setActual(0)
				.setProjectObjectId(sProjectId).setSprintObjectId(sSprintId);
		unplanned.save();
		// add a partner
		UnplannedDao.getInstance().addPartner(TEST_UNPLANNED_ID, 1, sProjectId);
		// check status before test
		List<Long> partnersId = UnplannedDao.getInstance().getPartnersIdOfUnplanned(TEST_UNPLANNED_ID);
		assertEquals(1, partnersId.size());
		assertEquals(1L, partnersId.get(0).longValue());
		// testRemovePartner
		unplanned.removePartner(1);
		partnersId.clear();
		partnersId = UnplannedDao.getInstance().getPartnersIdOfUnplanned(TEST_UNPLANNED_ID);
		assertEquals(0, partnersId.size());
	}

	@Test
	public void testRemovePartner_WithTwoPartners() throws DaoCheckException {
		long TEST_UNPLANNED_ID = 1;
		// create a unplanned
		UnplannedObject unplanned = new UnplannedObject();
		unplanned.setName("TEST_NAME").setEstimation(10).setActual(0)
				.setProjectObjectId(sProjectId).setSprintObjectId(sSprintId);
		unplanned.save();
		// add two partners
		UnplannedDao.getInstance().addPartner(TEST_UNPLANNED_ID, 1, sProjectId);
		UnplannedDao.getInstance().addPartner(TEST_UNPLANNED_ID, 2, sProjectId);
		// check status before test
		List<Long> partnersId = UnplannedDao.getInstance().getPartnersIdOfUnplanned(TEST_UNPLANNED_ID);
		assertEquals(2, partnersId.size());
		assertEquals(1L, partnersId.get(0).longValue());
		assertEquals(2L, partnersId.get(1).longValue());
		// testRemovePartner_withTwoPartners
		unplanned.removePartner(1);
		partnersId.clear();
		partnersId = UnplannedDao.getInstance().getPartnersIdOfUnplanned(TEST_UNPLANNED_ID);
		assertEquals(1, partnersId.size());
		assertEquals(2L, partnersId.get(0).longValue());
	}

	@Test
	public void testGetHandler_UnassignHandler() {
		// create a unplanned
		UnplannedObject unplanned = new UnplannedObject();
		unplanned.setName("TEST_NAME").setEstimation(10).setActual(0)
				.setProjectObjectId(sProjectId).setSprintObjectId(sSprintId);
		unplanned.save();
		// testGetHandler
		assertEquals(null, unplanned.getHandler());
	}

	@Test
	public void testGetHandler() {
		String USERNAME = "test_username";
		String PASSWORD = "test_password";
		boolean ENABLE = true;
		// create a account
		AccountObject account = new AccountObject();
		account.setPassword(PASSWORD).setEnable(ENABLE).setUsername(USERNAME);
		account.save();
		// create a unplanned
		UnplannedObject unplanned = new UnplannedObject();
		unplanned.setName("TEST_NAME").setEstimation(10).setActual(0)
			.setHandlerId(account.getId()).setProjectObjectId(sProjectId).setSprintObjectId(sSprintId);
		unplanned.save();
		// testGetHandler
		assertEquals(account.getId(), unplanned.getHandler().getId());
	}

	@Test
	public void testGetPartnersId() throws DaoCheckException {
		final long TEST_UNPLANNED_ID = 1;
		// create a unplanned
		UnplannedObject unplanned = new UnplannedObject();
		unplanned.setName("TEST_NAME").setEstimation(10).setActual(0)
				.setProjectObjectId(sProjectId).setSprintObjectId(sSprintId);
		unplanned.save();
		// check status before get partners id
		List<Long> partnersId = unplanned.getPartnersId();
		assertEquals(0, partnersId.size());
		// add a partner
		UnplannedDao.getInstance().addPartner(TEST_UNPLANNED_ID, 1, sProjectId);
		// testGetPartnersId
		partnersId.clear();
		partnersId = unplanned.getPartnersId();
		assertEquals(1, partnersId.size());
		assertEquals(1L, partnersId.get(0).longValue());
	}

	@Test
	public void testGetPartnersId_WithTwoPartners() throws DaoCheckException {
		final long TEST_UNPLANNED_ID = 1;
		// create a unplanned
		UnplannedObject unplanned = new UnplannedObject();
		unplanned.setName("TEST_NAME").setEstimation(10).setActual(0)
				.setProjectObjectId(sProjectId).setSprintObjectId(sSprintId);
		unplanned.save();
		// check status before get partners id
		List<Long> partnersId = unplanned.getPartnersId();
		assertEquals(0, partnersId.size());
		// add two partners
		UnplannedDao.getInstance().addPartner(TEST_UNPLANNED_ID, 1, sProjectId);
		UnplannedDao.getInstance().addPartner(TEST_UNPLANNED_ID, 2, sProjectId);
		// testGetPartnersId_withTwoPartners
		partnersId.clear();
		partnersId = unplanned.getPartnersId();
		assertEquals(2, partnersId.size());
		assertEquals(1L, partnersId.get(0).longValue());
		assertEquals(2L, partnersId.get(1).longValue());
	}

	@Test
	public void testGetPartners() throws DaoCheckException {
		final long TEST_UNPLANNED_ID = 1;
		final String USERNAME = "test_username";
		final String PASSWORD = "test_password";
		final boolean ENABLE = true;
		// create a unplanned
		UnplannedObject unplanned = new UnplannedObject();
		unplanned.setName("TEST_NAME").setEstimation(10).setActual(0)
				.setProjectObjectId(sProjectId).setSprintObjectId(sSprintId);
		unplanned.save();
		// before add a partner
		assertEquals(0, unplanned.getPartners().size());
		// create a account
		AccountObject account = new AccountObject();
		account.setPassword(PASSWORD).setEnable(ENABLE).setUsername(USERNAME);
		account.save();
		// add partner
		UnplannedDao.getInstance().addPartner(TEST_UNPLANNED_ID, account.getId(), sProjectId);
		// testGetPartners
		assertEquals(1, unplanned.getPartners().size());
		assertEquals(account.getId(), unplanned.getPartners().get(0).getId());
	}

	@Test
	public void testGetPartners_WithTwoPartners() throws DaoCheckException {
		long TEST_UNPLANNED_ID = 1;
		String FIRST_USERNAME = "test_first_username";
		String SECOND_USERNAME = "test_second_username";
		String PASSWORD = "test_password";
		boolean ENABLE = true;
		// create a unplanned
		UnplannedObject unplanned = new UnplannedObject();
		unplanned.setName("TEST_NAME").setEstimation(10).setActual(0)
				.setProjectObjectId(sProjectId).setSprintObjectId(sSprintId);
		unplanned.save();
		// before add partners
		assertEquals(0, unplanned.getPartners().size());
		// create first account
		AccountObject firstAccount = new AccountObject();
		firstAccount.setPassword(PASSWORD).setEnable(ENABLE).setUsername(FIRST_USERNAME);
		firstAccount.save();
		// create first account
		AccountObject secondAccount = new AccountObject();
		secondAccount.setPassword(PASSWORD).setEnable(ENABLE).setUsername(SECOND_USERNAME);
		secondAccount.save();
		// add two partners
		UnplannedDao.getInstance().addPartner(TEST_UNPLANNED_ID, firstAccount.getId(), sProjectId);
		UnplannedDao.getInstance().addPartner(TEST_UNPLANNED_ID, secondAccount.getId(), sProjectId);
		// testGetPartners
		assertEquals(2, unplanned.getPartners().size());
		assertEquals(firstAccount.getId(), unplanned.getPartners().get(0).getId());
		assertEquals(secondAccount.getId(), unplanned.getPartners().get(1).getId());
	}

	@Test
	public void testGetPartnersUsername() throws DaoCheckException {
		long TEST_UNPLANNED_ID = 1;
		String USERNAME = "test_username";
		String PASSWORD = "test_password";
		boolean ENABLE = true;
		// create a unplanned
		UnplannedObject unplanned = new UnplannedObject();
		unplanned.setName("TEST_NAME").setEstimation(10).setActual(0)
				.setProjectObjectId(sProjectId).setSprintObjectId(sSprintId);
		unplanned.save();
		// before add a partner get partners username
		assertEquals("", unplanned.getPartnersUsername());
		// create a account
		AccountObject account = new AccountObject();
		account.setPassword(PASSWORD).setEnable(ENABLE).setUsername(USERNAME);
		account.save();
		// add partner
		UnplannedDao.getInstance().addPartner(TEST_UNPLANNED_ID, account.getId(), sProjectId);
		// testGetPartnersUsername
		assertEquals("test_username", unplanned.getPartnersUsername());
	}

	@Test
	public void testGetPartnersUsername_WithTwoPartners() throws DaoCheckException {
		long TEST_UNPLANNED_ID = 1;
		String FIRST_USERNAME = "test_first_username";
		String SECOND_USERNAME = "test_second_username";
		String PASSWORD = "test_password";
		boolean ENABLE = true;
		// create a unplanned
		UnplannedObject unplanned = new UnplannedObject();
		unplanned.setName("TEST_NAME").setEstimation(10).setActual(0)
				.setProjectObjectId(sProjectId).setSprintObjectId(sSprintId);
		unplanned.save();
		// before add partners
		assertEquals("", unplanned.getPartnersUsername());
		// create first account
		AccountObject firstAccount = new AccountObject();
		firstAccount.setPassword(PASSWORD).setEnable(ENABLE).setUsername(FIRST_USERNAME);
		firstAccount.save();
		// create first account
		AccountObject secondAccount = new AccountObject();
		secondAccount.setPassword(PASSWORD).setEnable(ENABLE).setUsername(SECOND_USERNAME);
		secondAccount.save();
		// add two partners
		UnplannedDao.getInstance().addPartner(TEST_UNPLANNED_ID, firstAccount.getId(), sProjectId);
		UnplannedDao.getInstance().addPartner(TEST_UNPLANNED_ID, secondAccount.getId(), sProjectId);
		// testGetPartnersUsername_withTwoPartners
		assertEquals("test_first_username;test_second_username", unplanned.getPartnersUsername());
	}

	@Test
	public void testGetHistories() {
		String TEST_NAME = "TEST_NAME", TEST_NAME_NEW = "TEST_NAME_NEW";
		String TEST_NOTE = "TEST_NOTE", TEST_NOTE_NEW = "TEST_NOTE_NEW";
		int TEST_ESTIMATE = 1, TEST_ESTIMATE_NEW = 2;
		int TEST_ACTUAL = 3, TEST_ACTUAL_NEW = 4;
		UnplannedStatus TEST_STATUS = UnplannedStatus.NEW;
		UnplannedStatus TEST_STATUS_NEW = UnplannedStatus.CLOSED;
		long TEST_HANDLER_ID = 1;
		long TEST_SPRINT_ID = 2;

		UnplannedObject unplanned = new UnplannedObject();
		unplanned.setName(TEST_NAME).setNotes(TEST_NOTE).setEstimation(TEST_ESTIMATE)
				.setActual(TEST_ACTUAL).setStatus(TEST_STATUS)
				.setProjectObjectId(sProjectId).setSprintObjectId(sSprintId).save();

		unplanned.setName(TEST_NAME_NEW).setNotes(TEST_NOTE_NEW)
				.setEstimation(TEST_ESTIMATE_NEW).setActual(TEST_ACTUAL_NEW)
				.setStatus(TEST_STATUS_NEW).setHandlerId(TEST_HANDLER_ID)
				.setSprintObjectId(TEST_SPRINT_ID).save();

		assertEquals(8, unplanned.getHistories().size());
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
		long TEST_PROJECT = 1;
		long TEST_SPRINT_ID = 5;

		UnplannedObject unplanned = new UnplannedObject();
		unplanned.setName(TEST_NAME).setNotes(TEST_NOTE).setEstimation(TEST_ESTIMATE)
				.setActual(TEST_ACTUAL).setStatus(UnplannedStatus.CLOSED)
				.setHandlerId(handler.getId()).setSprintObjectId(TEST_SPRINT_ID)
				.setProjectObjectId(TEST_PROJECT).setSprintObjectId(TEST_SPRINT_ID).save();
		List<Long> partners = new ArrayList<>();
		partners.add(partner.getId());
		unplanned.addPartner(partner.getId());

		// assert json object
		JSONObject json = unplanned.toJSON();
		assertEquals(TEST_NAME, json.getString(UnplannedFieldConsts.NAME));
		assertEquals(TEST_NOTE, json.getString(UnplannedFieldConsts.NOTES));
		assertEquals(TEST_ESTIMATE, json.getInt(UnplannedFieldConsts.ESTIMATION));
		assertEquals(TEST_ACTUAL, json.getInt(UnplannedFieldConsts.ACTUAL));
		assertEquals(TEST_PROJECT, json.getInt(UnplannedFieldConsts.PROJECT_ID));
		assertEquals(TEST_SPRINT_ID, json.getInt(UnplannedFieldConsts.SPRINT_ID));

		JSONObject handlerJson = json.getJSONObject(UnplannedFieldConsts.HANDLER);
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
	 * 測試新增一個 unplanned
	 */
	@Test
	public void testSave_CreateANewUnplanned() {
		UnplannedObject unplanned = new UnplannedObject();
		unplanned.setName("TEST_NAME").setNotes("TEST_NOTES").setEstimation(10)
			.setSprintObjectId(sSprintId).setProjectObjectId(sProjectId).setActual(0).save();

		assertEquals(1, unplanned.getObjectId());
		assertEquals(1, unplanned.getViewId());
		assertEquals("TEST_NAME", unplanned.getName());
		assertEquals("TEST_NOTES", unplanned.getNotes());
		assertEquals(10, unplanned.getEstimation());
		assertEquals(0, unplanned.getActual());
		assertEquals(sSprintId, unplanned.getSprintObjectId());
		assertEquals(sProjectId, unplanned.getProjectObjectId());
	}

	/**
	 * 測試一個已存在的 unplanned
	 */
	@Test
	public void testSave_UpdateUnplanned() {
		UnplannedObject unplanned = new UnplannedObject();
		unplanned.setName("TEST_NAME").setNotes("TEST_NOTES").setEstimation(10)
		.setSprintObjectId(sSprintId).setProjectObjectId(sProjectId).setActual(0).save();

		assertEquals(1, unplanned.getObjectId());
		assertEquals(1, unplanned.getViewId());
		assertEquals("TEST_NAME", unplanned.getName());
		assertEquals("TEST_NOTES", unplanned.getNotes());
		assertEquals(10, unplanned.getEstimation());
		assertEquals(0, unplanned.getActual());
		assertEquals(sSprintId, unplanned.getSprintObjectId());
		assertEquals(sProjectId, unplanned.getProjectObjectId());

		unplanned.setName("TEST_NAME2").setNotes("TEST_NOTES2").setEstimation(3)
			.setActual(1).setSprintObjectId(3).save();

		assertEquals(1, unplanned.getObjectId());
		assertEquals(1, unplanned.getViewId());
		assertEquals("TEST_NAME2", unplanned.getName());
		assertEquals("TEST_NOTES2", unplanned.getNotes());
		assertEquals(3, unplanned.getEstimation());
		assertEquals(1, unplanned.getActual());
		assertEquals(3, unplanned.getSprintObjectId());
		assertEquals(sProjectId, unplanned.getProjectObjectId());
	}

	@Test
	public void testDelete() throws DaoCheckException {
		UnplannedObject unplanned = new UnplannedObject();
		unplanned.setName("TEST_NAME").setNotes("TEST_NOTES").setEstimation(10)
			.setSprintObjectId(sSprintId).setProjectObjectId(sProjectId).setActual(0).save();

		assertEquals(1, unplanned.getObjectId());
		assertEquals(1, unplanned.getViewId());
		assertEquals("TEST_NAME", unplanned.getName());
		assertEquals("TEST_NOTES", unplanned.getNotes());
		assertEquals(10, unplanned.getEstimation());
		assertEquals(0, unplanned.getActual());

		boolean deleteSuccess = unplanned.delete();

		assertTrue(deleteSuccess);
		assertEquals(-1, unplanned.getObjectId());
		assertEquals(-1, unplanned.getViewId());
		assertEquals(null, UnplannedDao.getInstance().get(1));
	}

	@Test
	public void testReload() {
		UnplannedObject unplanned = new UnplannedObject();
		unplanned.setName("TEST_NAME").setNotes("TEST_NOTES").setEstimation(10)
			.setSprintObjectId(sSprintId).setProjectObjectId(sProjectId).setActual(0).save();

		assertEquals(1, unplanned.getObjectId());
		assertEquals(1, unplanned.getViewId());
		assertEquals("TEST_NAME", unplanned.getName());
		assertEquals("TEST_NOTES", unplanned.getNotes());
		assertEquals(10, unplanned.getEstimation());
		assertEquals(0, unplanned.getActual());

		unplanned.setName("TEST_NAME2").setNotes("TEST_NOTES2").setEstimation(5)
			.setActual(1);

		assertEquals(1, unplanned.getObjectId());
		assertEquals(1, unplanned.getViewId());
		assertEquals("TEST_NAME2", unplanned.getName());
		assertEquals("TEST_NOTES2", unplanned.getNotes());
		assertEquals(5, unplanned.getEstimation());
		assertEquals(1, unplanned.getActual());

		try {
			unplanned.reload();

			assertEquals(1, unplanned.getObjectId());
			assertEquals(1, unplanned.getViewId());
			assertEquals("TEST_NAME", unplanned.getName());
			assertEquals("TEST_NOTES", unplanned.getNotes());
			assertEquals(10, unplanned.getEstimation());
			assertEquals(0, unplanned.getActual());
		} catch (Exception e) {
		}
	}

	/**
	 * 之後要拔掉,為了符合目前的 IIssue
	 */
	@Test
	public void testGetStatusString() {
		// create a unplanned
		UnplannedObject unplanned = new UnplannedObject();
		unplanned.setName("TEST_NAME").setNotes("TEST_NOTES").setEstimation(10)
			.setSprintObjectId(sSprintId).setProjectObjectId(sProjectId).setActual(0).save();
		
		// check unplanned status before test
		assertEquals("new", unplanned.getStatus().getName());
		// check unplanned status after check it out
		unplanned.setStatus(UnplannedStatus.ASSIGNED);
		assertEquals("assigned", unplanned.getStatus().getName());
		// check unplanned status after close it
		unplanned.setStatus(UnplannedStatus.CLOSED);
		assertEquals("closed", unplanned.getStatus().getName());
		// check unplanned status after reopen it
		unplanned.setStatus(UnplannedStatus.NEW);
		assertEquals("new", unplanned.getStatus().getName());
	}
}
