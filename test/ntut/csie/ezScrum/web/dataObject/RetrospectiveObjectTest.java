package ntut.csie.ezScrum.web.dataObject;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.codehaus.jettison.json.JSONException;
import org.codehaus.jettison.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import ntut.csie.ezScrum.dao.RetrospectiveDao;
import ntut.csie.ezScrum.dao.consts.RetrospectiveFieldConsts;
import ntut.csie.ezScrum.dao.exception.DaoCheckException;
import ntut.csie.ezScrum.dao.po.RetrospectiveObject;
import ntut.csie.ezScrum.issue.sql.service.core.Configuration;
import ntut.csie.ezScrum.issue.sql.service.tool.internal.MySQLControl;
import ntut.csie.ezScrum.refactoring.manager.ProjectManager;
import ntut.csie.ezScrum.test.CreateData.CreateProject;
import ntut.csie.ezScrum.test.CreateData.CreateSprint;
import ntut.csie.ezScrum.test.CreateData.InitialSQL;

public class RetrospectiveObjectTest {
	private MySQLControl mControl = null;
	private Configuration mConfig = null;
	private CreateProject mCP = null;
	private CreateSprint mCS = null;
	private final int mPROJECT_COUNT = 1;
	private final int mSPRINT_COUNT = 2;
	
	@Before
	public void setUp() {
		// set ini test mode 
		mConfig = new Configuration();
		mConfig.setTestMode(true);
		mConfig.save();
		
		InitialSQL ini = new InitialSQL(mConfig);
		ini.exe();

		mControl = new MySQLControl(mConfig);
		mControl.connect();
		
		// create a project
		mCP = new CreateProject(mPROJECT_COUNT);
		mCP.exeCreate();
		
		// create sprint
		mCS = new CreateSprint(mSPRINT_COUNT, mCP);
		mCS.exe();
	}
	
	@After
	public void tearDown() {
		InitialSQL ini = new InitialSQL(mConfig);
		ini.exe();

		// 刪除外部檔案
		ProjectManager projectManager = new ProjectManager();
		projectManager.deleteAllProject();
		
		mConfig.setTestMode(false);
		mConfig.save();
		
		mConfig = null;
		mControl = null;
		mCP = null;
		mCS = null;
		ini = null;
		projectManager = null;
	}

	@Test
	public void testSaveCreate() throws DaoCheckException {
		// test data 
		String name = "TEST_RETROSPECTIVE_NAME";
		String description = "TEST_RETROSPECTIVE_DESCRIPTION";
		long sprintId = mCS.getSprintsId().get(0);
		long projectId = mCP.getAllProjects().get(0).getId();
		String type = RetrospectiveObject.TYPE_GOOD;
		
		
		RetrospectiveObject retrospective = new RetrospectiveObject();
		retrospective.setName(name)
					 .setSprintId(sprintId)
					 .setDescription(description)
					 .setType(type)
					 .setProjectId(projectId)
					 .save();
		
		// Get RetrospectiveObject By DAO
		RetrospectiveObject retrospectiveCreated = RetrospectiveDao.getInstance().get(retrospective.getId());
		
		assertEquals(name, retrospectiveCreated.getName());
		assertEquals(description, retrospectiveCreated.getDescription());
		assertEquals(type, retrospectiveCreated.getType());
		assertEquals(projectId, retrospectiveCreated.getProjectId());
		assertEquals(sprintId, retrospectiveCreated.getSprintId());
		assertEquals(RetrospectiveObject.STATUS_NEW, retrospectiveCreated.getStatus());
	}
	
	@Test
	public void testSaveUpdate() {
		// test data 
		String name = "TEST_RETROSPECTIVE_NAME";
		String description = "TEST_RETROSPECTIVE_DESCRIPTION";
		long sprintId = mCS.getSprintsId().get(0);
		long projectId = mCP.getAllProjects().get(0).getId();
		String type = RetrospectiveObject.TYPE_GOOD;
		
		String nameUpdate = "TEST_RETROSPECTIVE_NAME_Update";
		String descriptionUpdate = "TEST_RETROSPECTIVE_DESCRIPTION_Update";
		long sprintIdUpdate = mCS.getSprintsId().get(1);
		String statusUpdate = RetrospectiveObject.STATUS_ASSIGNED;
		String typeUpdate = RetrospectiveObject.TYPE_IMPROVEMENT;

		// create retrospective
		RetrospectiveObject retrospective = new RetrospectiveObject();
		retrospective.setName(name)
		             .setSprintId(sprintId)
				     .setDescription(description)
				     .setType(type)
				     .setProjectId(projectId)
				     .save();
		
		// assert 有沒有新增成功
		assertNotSame(-1, retrospective.getId());
		
		// Update retrospective
		retrospective.setName(nameUpdate)
					 .setSprintId(sprintIdUpdate)
					 .setDescription(descriptionUpdate)
					 .setType(typeUpdate)
					 .setStatus(statusUpdate)
					 .save();
		
		assertEquals(nameUpdate, retrospective.getName());
		assertEquals(descriptionUpdate, retrospective.getDescription());
		assertEquals(typeUpdate, retrospective.getType());
		assertEquals(sprintIdUpdate, retrospective.getSprintId());
		assertEquals(statusUpdate, retrospective.getStatus());
	}
	
	@Test
	public void testDelete() throws DaoCheckException {
		// test data
		String name = "TEST_RETROSPECTIVE_NAME";
		String description = "TEST_RETROSPECTIVE_DESCRIPTION";
		long sprintId = mCS.getSprintsId().get(0);
		long projectId = mCP.getAllProjects().get(0).getId();
		String type = RetrospectiveObject.TYPE_GOOD;
		
		// create retrospective
		RetrospectiveObject retrospective = new RetrospectiveObject();
		retrospective.setName(name)
				     .setSprintId(sprintId)
					 .setDescription(description)
					 .setType(type)
					 .setProjectId(projectId)
					 .save();
		
		// assert 有沒有新增成功
		assertNotSame(-1, retrospective.getId());
		
		// delete
		boolean isDeleteSuccess = retrospective.delete();
		
		assertTrue(isDeleteSuccess);
		
		// Get RetrospectiveObject By DAO
		RetrospectiveObject retrospectiveCreated = RetrospectiveDao.getInstance().get(retrospective.getId());
		
		assertNull(retrospectiveCreated);
	}
	
	@Test
	public void testToJSON() throws JSONException {
		// test data
		String name = "TEST_RETROSPECTIVE_NAME";
		String description = "TEST_RETROSPECTIVE_DESCRIPTION";
		long sprintId = mCS.getSprintsId().get(0);
		long projectId = mCP.getAllProjects().get(0).getId();
		String type = RetrospectiveObject.TYPE_GOOD;

		// create retrospective
		RetrospectiveObject retrospective = new RetrospectiveObject();
		retrospective.setName(name)
		             .setSprintId(sprintId)
		             .setDescription(description)
		             .setType(type)
		             .setProjectId(projectId)
		             .save();
		
		// Get JSON
		JSONObject retrospectiveJson = retrospective.toJSON();
		
		// Assert
		assertEquals(retrospective.getId(), retrospectiveJson.get(RetrospectiveFieldConsts.ID));
		assertEquals(name, retrospectiveJson.get(RetrospectiveFieldConsts.NAME));
		assertEquals(description, retrospectiveJson.get(RetrospectiveFieldConsts.DESCRIPTION));
		assertEquals(sprintId, retrospectiveJson.get(RetrospectiveFieldConsts.SPRINT_ID));
		assertEquals(type, retrospectiveJson.get(RetrospectiveFieldConsts.TYPE));
		assertEquals(RetrospectiveObject.STATUS_NEW, retrospectiveJson.get(RetrospectiveFieldConsts.STATUS));
		assertEquals(projectId, retrospectiveJson.get(RetrospectiveFieldConsts.PROJECT_ID));
		
	}
	
	@Test
	public void testGetType() {
		long projectId = mCP.getAllProjects().get(0).getId();
		RetrospectiveObject retrospective = new RetrospectiveObject();
		retrospective.setProjectId(projectId).setType(RetrospectiveObject.TYPE_GOOD);
		assertEquals("Good", retrospective.getType());
		retrospective.setType(RetrospectiveObject.TYPE_IMPROVEMENT);
		assertEquals("Improvement", retrospective.getType());
	}

	@Test
	public void testGetStatus() {
		long projectId = mCP.getAllProjects().get(0).getId();
		RetrospectiveObject retrospective = new RetrospectiveObject();
		retrospective.setProjectId(projectId).setStatus(RetrospectiveObject.STATUS_NEW);
		assertEquals("new", retrospective.getStatus());
		retrospective.setStatus(RetrospectiveObject.STATUS_ASSIGNED);
		assertEquals("assigned", retrospective.getStatus());
		retrospective.setStatus(RetrospectiveObject.STATUS_RESOLVED);
		assertEquals("resolved", retrospective.getStatus());
		retrospective.setStatus(RetrospectiveObject.STATUS_CLOSED);
		assertEquals("closed", retrospective.getStatus());
	}
}
