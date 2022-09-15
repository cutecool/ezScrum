package ntut.csie.ezScrum.web.mapper;

import static org.junit.Assert.assertEquals;

import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import ntut.csie.ezScrum.dao.enums.HistoryType;
import ntut.csie.ezScrum.dao.enums.UnplannedStatus;
import ntut.csie.ezScrum.dao.po.HistoryObject;
import ntut.csie.ezScrum.dao.po.ProjectObject;
import ntut.csie.ezScrum.dao.po.UnplannedObject;
import ntut.csie.ezScrum.issue.sql.service.core.Configuration;
import ntut.csie.ezScrum.refactoring.manager.ProjectManager;
import ntut.csie.ezScrum.test.CreateData.CreateProject;
import ntut.csie.ezScrum.test.CreateData.CreateSprint;
import ntut.csie.ezScrum.test.CreateData.CreateUnplannedItem;
import ntut.csie.ezScrum.test.CreateData.InitialSQL;
import ntut.csie.ezScrum.web.dataInfo.UnplannedInfo;

public class UnplannedItemMapperTest {
	private CreateProject mCP;
	private CreateSprint mCS;
	private CreateUnplannedItem mCUI;
	private Configuration mConfig;
	private ProjectObject mProject;
	private UnplannedItemMapper mUnplannedMapper;
	private static long sProjectId;
	private static long sSprintId;

	@Before
	public void setUp() throws InterruptedException {
		mConfig = new Configuration();
		mConfig.setTestMode(true);
		mConfig.save();

		// 初始化 SQL
		InitialSQL ini = new InitialSQL(mConfig);
		ini.exe();

		// 新增 Project
		mCP = new CreateProject(1);
		mCP.exeCreate();

		// 新增 Sprint
		mCS = new CreateSprint(1, mCP);
		mCS.exe();
		
		mProject = mCP.getAllProjects().get(0);
		mUnplannedMapper = new UnplannedItemMapper(mProject);
		sProjectId = mProject.getId();
		sSprintId = mCS.getSprints().get(0).getId();
		
		// 為了使 Story 建立時間與修改時間分開而停下
		Thread.sleep(1000);
	}
	
	@After
	public void tearDown() {
		// 初始化 SQL
		InitialSQL ini = new InitialSQL(mConfig);
		ini.exe();
		
		// 刪除外部檔案
		ProjectManager projectManager = new ProjectManager();
		projectManager.deleteAllProject();
		
		// 讓 config 回到  Production 模式
		mConfig.setTestMode(false);
		mConfig.save();
	}
	
	@Test
	public void testGetUnplanned() {
		// 新增 1 Unplanned
		mCUI = new CreateUnplannedItem(1, mCP, mCS);
		mCUI.exe();
		UnplannedObject unplanned = mCUI.getUnplanneds().get(0);
		
		assertEquals(1, unplanned.getObjectId());
		assertEquals(1, unplanned.getViewId());
		assertEquals("TEST_UNPLANNED_1", unplanned.getName());
		assertEquals("TEST_UNPLANNED_NOTES_1", unplanned.getNotes());
		assertEquals(2, unplanned.getEstimation());
		assertEquals(0, unplanned.getActual());
		assertEquals(1, unplanned.getSprintObjectId());
		assertEquals(1, unplanned.getProjectObjectId());
	}
	
	@Test
	public void testGetUnplannedsInSprint() {
		// 新增 3 Unplanned
		mCUI = new CreateUnplannedItem(3, mCP, mCS);
		mCUI.exe();
		
		List<UnplannedObject> expectUnplanneds = mCUI.getUnplanneds();
		List<UnplannedObject> actualUnplanneds = mUnplannedMapper.getUnplannedsInSprint(sSprintId);
		assertEquals(expectUnplanneds.size(), actualUnplanneds.size());
		for (int i = 0; i < 3; i++) {
			UnplannedObject actualUnplanned = actualUnplanneds.get(i);
			UnplannedObject expectUnplanned = expectUnplanneds.get(i);
			assertEquals(expectUnplanned.getObjectId(), actualUnplanned.getObjectId());
			assertEquals(expectUnplanned.getViewId(), actualUnplanned.getViewId());
			assertEquals(expectUnplanned.getName(), actualUnplanned.getName());
			assertEquals(expectUnplanned.getNotes(), actualUnplanned.getNotes());
			assertEquals(expectUnplanned.getEstimation(), actualUnplanned.getEstimation());
			assertEquals(expectUnplanned.getActual(), actualUnplanned.getActual());
			assertEquals(expectUnplanned.getSprintObjectId(), actualUnplanned.getSprintObjectId());
			assertEquals(expectUnplanned.getProjectObjectId(), actualUnplanned.getProjectObjectId());
		}
	}
	
	@Test
	public void testGetAllUnplanneds() {
		// 新增 3 Unplanned
		mCUI = new CreateUnplannedItem(3, mCP, mCS);
		mCUI.exe();
		
		List<UnplannedObject> expectUnplanneds = mCUI.getUnplanneds();
		List<UnplannedObject> actualUnplanneds = mUnplannedMapper.getAllUnplanneds();
		assertEquals(expectUnplanneds.size(), actualUnplanneds.size());
	}
	
	@Test
	public void testAddUnplanned() {
		UnplannedInfo unplannedInfo = new UnplannedInfo();
		unplannedInfo.name = "TEST_NAME";
		unplannedInfo.notes = "TEST_NOTES";
		unplannedInfo.estimate = 10;
		unplannedInfo.actual = 0;
		
		long id = mUnplannedMapper.addUnplanned(sProjectId, sSprintId, unplannedInfo);
		UnplannedObject unplanned = UnplannedObject.get(id);
		
		assertEquals(unplannedInfo.name, unplanned.getName());
		assertEquals(unplannedInfo.notes, unplanned.getNotes());
		assertEquals(unplannedInfo.estimate, unplanned.getEstimation());
		assertEquals(unplannedInfo.actual, unplanned.getActual());
		assertEquals(UnplannedStatus.NEW, unplanned.getStatus());
		assertEquals(1, unplanned.getViewId());
		assertEquals(sProjectId, unplanned.getProjectObjectId());
		assertEquals(sSprintId, unplanned.getSprintObjectId());
		assertEquals(1, unplanned.getHistories().size());
	}
	
	@Test
	public void testUpdateUnplanned() {
		// 新增 1 Unplanned
		mCUI = new CreateUnplannedItem(1, mCP, mCS);
		mCUI.exe();
		UnplannedObject unplanned = mCUI.getUnplanneds().get(0);
		
		assertEquals(1, unplanned.getObjectId());
		assertEquals(1, unplanned.getViewId());
		assertEquals("TEST_UNPLANNED_1", unplanned.getName());
		assertEquals("TEST_UNPLANNED_NOTES_1", unplanned.getNotes());
		assertEquals(2, unplanned.getEstimation());
		assertEquals(0, unplanned.getActual());
		assertEquals(sSprintId, unplanned.getSprintObjectId());
		assertEquals(sProjectId, unplanned.getProjectObjectId());
		
		UnplannedInfo unplannedInfo = new UnplannedInfo();
		unplannedInfo.id = unplanned.getObjectId();
		unplannedInfo.name = "亨利欺負學長";
		unplannedInfo.notes = "亨利快衝阿";
		unplannedInfo.estimate = 888;
		unplannedInfo.actual = 456;
		unplannedInfo.sprintId = 2;
		unplannedInfo.status = UnplannedStatus.CLOSED;
		
		mUnplannedMapper.updateUnplanned(unplanned.getObjectId(), unplannedInfo);
		
		unplanned.reload();
		assertEquals(1, unplanned.getObjectId());
		assertEquals(1, unplanned.getViewId());
		assertEquals("亨利欺負學長", unplanned.getName());
		assertEquals("亨利快衝阿", unplanned.getNotes());
		assertEquals(888, unplanned.getEstimation());
		assertEquals(456, unplanned.getActual());
		assertEquals(2, unplanned.getSprintObjectId());
		assertEquals(sProjectId, unplanned.getProjectObjectId());
	}
	
    @Test
	public void testUpdateUnplanned_History() {
		// 新增 1 Unplanned
		mCUI = new CreateUnplannedItem(1, mCP, mCS);
		mCUI.exe();
		UnplannedObject unplanned = mCUI.getUnplanneds().get(0);
		
		UnplannedInfo unplannedInfo = new UnplannedInfo();
		unplannedInfo.id = unplanned.getObjectId();
		unplannedInfo.name = "亨利欺負學長";
		unplannedInfo.notes = "亨利快衝阿";
		unplannedInfo.estimate = 888;
		unplannedInfo.actual = 456;
		unplannedInfo.sprintId = 2;
		unplannedInfo.status = UnplannedStatus.CLOSED;
		
		mUnplannedMapper.updateUnplanned(unplanned.getObjectId(), unplannedInfo);
		
		unplanned.reload();
		assertEquals(1, unplanned.getObjectId());
		assertEquals(1, unplanned.getViewId());
		assertEquals("亨利欺負學長", unplanned.getName());
		assertEquals("亨利快衝阿", unplanned.getNotes());
		assertEquals(888, unplanned.getEstimation());
		assertEquals(456, unplanned.getActual());
		assertEquals(2, unplanned.getSprintObjectId());
		assertEquals(sProjectId, unplanned.getProjectObjectId());
		
		// get histories
		List<HistoryObject> histories = unplanned.getHistories();
		// check histories size
		assertEquals(7, histories.size());
		// check 1th history
		assertEquals(HistoryType.CREATE_UNPLANNED, histories.get(0).getHistoryType());
		assertEquals("Create Unplanned #1", histories.get(0).getDescription());
		// check 2th history
		assertEquals(HistoryType.NAME, histories.get(1).getHistoryType());
		assertEquals("\"TEST_UNPLANNED_1\" => \"亨利欺負學長\"", histories.get(1).getDescription());
		// check 3th history
		assertEquals(HistoryType.NOTE, histories.get(2).getHistoryType());
		assertEquals("\"TEST_UNPLANNED_NOTES_1\" => \"亨利快衝阿\"", histories.get(2).getDescription());
		// check 4th history
		assertEquals(HistoryType.STATUS, histories.get(3).getHistoryType());
		assertEquals("Not Check Out => Done", histories.get(3).getDescription());
		// check 5th history
		assertEquals(HistoryType.ESTIMATION, histories.get(4).getHistoryType());
		assertEquals("2 => 888", histories.get(4).getDescription());
		// check 6th history
		assertEquals(HistoryType.ACTUAL, histories.get(5).getHistoryType());
		assertEquals("0 => 456", histories.get(5).getDescription());
		// check 7th history
		assertEquals(HistoryType.SPRINTID, histories.get(6).getHistoryType());
		assertEquals("Sprint #1 => Sprint #2", histories.get(6).getDescription());
	}
	
	@Test
	public void testDeleteUnplanned() {
		// 新增 3 Unplanned
		mCUI = new CreateUnplannedItem(3, mCP, mCS);
		mCUI.exe();
		List<Long> unplannedsId = mCUI.getUnplannedsId();
		
		// delete the unplanneds
		for (long unplannedId : unplannedsId) {
			mUnplannedMapper.deleteUnplanned(unplannedId);
		}
		
		// all unplanneds should be deleted
		for (long unplannedId : unplannedsId) {
			UnplannedObject unplanned = UnplannedObject.get(unplannedId);
			assertEquals(null, unplanned);
		}
	}
}
