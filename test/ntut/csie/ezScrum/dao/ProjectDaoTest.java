package ntut.csie.ezScrum.dao;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TestName;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ntut.csie.ezScrum.issue.sql.service.core.Configuration;
import ntut.csie.ezScrum.issue.sql.service.core.IQueryValueSet;
import ntut.csie.ezScrum.issue.sql.service.internal.MySQLQuerySet;
import ntut.csie.ezScrum.pic.core.ScrumRole;
import ntut.csie.ezScrum.test.CreateData.InitialSQL;
import ntut.csie.ezScrum.web.dataObject.ProjectObject;
import ntut.csie.ezScrum.web.dataObject.SequenceObject;
import ntut.csie.ezScrum.web.databaseEnum.ProjectFieldsConsts;
import ntut.csie.ezScrum.web.databaseEnum.RoleEnum;
import ntut.csie.ezScrum.web.databaseEnum.ScrumRoleFieldConsts;
import ntut.csie.ezScrum.web.databaseEnum.SequenceFieldConsts;

public class ProjectDaoTest {
	
	private static Logger logger = LoggerFactory.getLogger(ProjectDaoTest.class);
	
	@Rule
	public TestName testname = new TestName();
	
	private static Configuration mConfig;
	private static InitialSQL initialSql;

	@BeforeClass
	public static void beforeClass() {
		mConfig = new Configuration();
		mConfig.setTestMode(true);
		mConfig.setDBName("unit_test");
		mConfig.save();
		
		initialSql = new InitialSQL(mConfig);
		initialSql.exe();
	}
	
	@AfterClass
	public static void afterClass() {
		if (mConfig != null) {
			mConfig.setTestMode(false);
			mConfig.setDBName("test");
			mConfig.save();
		}
	}
	
	@Before
	public void setUp() throws SQLException {
		logger.debug(">>>>>>>>>>>>>> test: {}", testname.getMethodName());
		initialSql.clearProjectData();
	}

	@Test
	public void Should_CreateSuccessAndInitData_When_CreateProject() {
		// Given
		final String NAME = "TEST_PROJECT_1";
		final String COMMENT = "TEST_COMMON_1";
		final String MANAGER = "TEST_MANAGER";
		final int ATTACH_FILE_SIZE = 2;
		
		ProjectObject project = new ProjectObject();
		project
			.setName(NAME)
		    .setComment(COMMENT)
		    .setManager(MANAGER)
		    .setAttachFileSize(ATTACH_FILE_SIZE);
		
		// When
		long projectId = ProjectDao.getInstance().create(project);
		assertNotSame(-1, projectId);
		
		// Then assert project info
		ProjectObject actualProject = getProjectByName(NAME);
		Objects.requireNonNull(actualProject);
		assertEquals(1, actualProject.getId());
		assertEquals(NAME, actualProject.getName());
		assertEquals(COMMENT, actualProject.getComment());
		assertEquals(MANAGER, actualProject.getManager());
		assertEquals(ATTACH_FILE_SIZE, actualProject.getAttachFileSize());
		assertTrue(actualProject.getCreateTime() > 0);
		assertTrue(actualProject.getUpdateTime() > 0);
		
		// Then assert scrum role info
		List<ScrumRole> scrumRoles = getScrumRoleByPid(projectId, NAME);
		assertEquals(6, scrumRoles.size());
		// assert ProductOwner role
		assertTrue(scrumRoles.get(0).getAccessProductBacklog());
		assertTrue(scrumRoles.get(0).getAccessReleasePlan());
		assertTrue(scrumRoles.get(0).getAccessRetrospective());
		assertTrue(scrumRoles.get(0).getAccessSprintBacklog());
		assertTrue(scrumRoles.get(0).getAccessSprintPlan());
		assertTrue(scrumRoles.get(0).getAccessTaskBoard());
		assertTrue(scrumRoles.get(0).getAccessUnplannedItem());
		assertTrue(scrumRoles.get(0).getEditProject());
		assertTrue(scrumRoles.get(0).getReadReport());
		// assert ScrumMaster role
		assertTrue(scrumRoles.get(1).getAccessProductBacklog());
		assertTrue(scrumRoles.get(1).getAccessReleasePlan());
		assertTrue(scrumRoles.get(1).getAccessRetrospective());
		assertTrue(scrumRoles.get(1).getAccessSprintBacklog());
		assertTrue(scrumRoles.get(1).getAccessSprintPlan());
		assertTrue(scrumRoles.get(1).getAccessTaskBoard());
		assertTrue(scrumRoles.get(1).getAccessUnplannedItem());
		assertFalse(scrumRoles.get(1).getEditProject());
		assertTrue(scrumRoles.get(1).getReadReport());
		// assert ScrumTeam role
		assertTrue(scrumRoles.get(2).getAccessProductBacklog());
		assertTrue(scrumRoles.get(2).getAccessReleasePlan());
		assertTrue(scrumRoles.get(2).getAccessRetrospective());
		assertTrue(scrumRoles.get(2).getAccessSprintBacklog());
		assertTrue(scrumRoles.get(2).getAccessSprintPlan());
		assertTrue(scrumRoles.get(2).getAccessTaskBoard());
		assertTrue(scrumRoles.get(2).getAccessUnplannedItem());
		assertFalse(scrumRoles.get(2).getEditProject());
		assertTrue(scrumRoles.get(2).getReadReport());
		// assert Stakeholder role
		assertFalse(scrumRoles.get(3).getAccessProductBacklog());
		assertFalse(scrumRoles.get(3).getAccessReleasePlan());
		assertFalse(scrumRoles.get(3).getAccessRetrospective());
		assertFalse(scrumRoles.get(3).getAccessSprintBacklog());
		assertFalse(scrumRoles.get(3).getAccessSprintPlan());
		assertFalse(scrumRoles.get(3).getAccessTaskBoard());
		assertFalse(scrumRoles.get(3).getAccessUnplannedItem());
		assertFalse(scrumRoles.get(3).getEditProject());
		assertTrue(scrumRoles.get(3).getReadReport());
		// assert Guest role
		assertFalse(scrumRoles.get(4).getAccessProductBacklog());
		assertFalse(scrumRoles.get(4).getAccessReleasePlan());
		assertFalse(scrumRoles.get(4).getAccessRetrospective());
		assertFalse(scrumRoles.get(4).getAccessSprintBacklog());
		assertFalse(scrumRoles.get(4).getAccessSprintPlan());
		assertFalse(scrumRoles.get(4).getAccessTaskBoard());
		assertFalse(scrumRoles.get(4).getAccessUnplannedItem());
		assertFalse(scrumRoles.get(4).getEditProject());
		assertFalse(scrumRoles.get(4).getReadReport());
		// assert Disable role
		assertFalse(scrumRoles.get(5).getAccessProductBacklog());
		assertFalse(scrumRoles.get(5).getAccessReleasePlan());
		assertFalse(scrumRoles.get(5).getAccessRetrospective());
		assertFalse(scrumRoles.get(5).getAccessSprintBacklog());
		assertFalse(scrumRoles.get(5).getAccessSprintPlan());
		assertFalse(scrumRoles.get(5).getAccessTaskBoard());
		assertFalse(scrumRoles.get(5).getAccessUnplannedItem());
		assertFalse(scrumRoles.get(5).getEditProject());
		assertFalse(scrumRoles.get(5).getReadReport());
		
		// Then assert sequence info
		SequenceObject actualSequence = getSequenceByPid(projectId);
		Objects.requireNonNull(actualSequence);
		assertEquals(projectId, actualSequence.getProjectId());
		assertEquals(0, actualSequence.getReleaseIndex());
		assertEquals(0, actualSequence.getReleaseIndex());
		assertEquals(0, actualSequence.getSprintIndex());
		assertEquals(0, actualSequence.getIssueIndex());
		assertEquals(0, actualSequence.getTagIndex());
		assertEquals(1, actualSequence.getIncrement());
	}
	
	private ProjectObject getProjectByName(String name) {
		List<ProjectObject> projects = new ArrayList<>();
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(ProjectFieldsConsts.TABLE_NAME);
		String query = valueSet.getSelectQuery();
		try (ResultSet result = initialSql.doSqlQuery(query)) {
			while (result.next()) {
				projects.add(convertProject(result));
			}
		} catch (SQLException ex) {
			logger.error("Failed to get project data. ex: {}", ex.getMessage(), ex);
		}
		
		Optional<ProjectObject> projectOpt = 
				projects.stream()
						.filter(p -> p.getName().equals(name))
						.findAny();
		
		return projectOpt.orElse(null);
	}
	
	private ProjectObject convertProject(ResultSet result) throws SQLException {
		ProjectObject project = new ProjectObject();
		project.setId(result.getLong(ProjectFieldsConsts.ID))
				.setName(result.getString(ProjectFieldsConsts.NAME))
				.setComment(result.getString(ProjectFieldsConsts.COMMENT))
		        .setManager(result.getString(ProjectFieldsConsts.PRODUCT_OWNER))
		        .setAttachFileSize(result.getLong(ProjectFieldsConsts.ATTATCH_MAX_SIZE))
		        .setCreateTime(result.getLong(ProjectFieldsConsts.CREATE_TIME))
		        .setUpdateTime(result.getLong(ProjectFieldsConsts.UPDATE_TIME));
		return project;
	}

	private List<ScrumRole> getScrumRoleByPid(long pid, String projectName) {
		List<ScrumRole> scrumRoles = new ArrayList<>();
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(ScrumRoleFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(ScrumRoleFieldConsts.PROJECT_ID, pid);
		String query = valueSet.getSelectQuery();
		try (ResultSet result = initialSql.doSqlQuery(query)) {
			for (RoleEnum role : RoleEnum.values()) {
				if (result.next()) {
					scrumRoles.add(convertScrumRole(projectName, role.name(), result));
				}
			}
		} catch (SQLException ex) {
			logger.error("Failed to get scrum role data. ex: {}", ex.getMessage(), ex);
		}
		
		return scrumRoles;
	}
	
	private SequenceObject getSequenceByPid(long pid) {
		List<SequenceObject> sequences = new ArrayList<>();
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(SequenceFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(SequenceFieldConsts.PROJECT_ID, pid);
		String query = valueSet.getSelectQuery();
		try (ResultSet result = initialSql.doSqlQuery(query)) {
			while (result.next()) {
				sequences.add(convertSequence(result));
			}
		} catch (SQLException ex) {
			logger.error("Failed to get sequence data. ex: {}", ex.getMessage(), ex);
		}
		
		return sequences.get(0);
	}
	
	@Test
	public void Should_GetOneProject_When_GetProjectById() throws SQLException {
		// Given
		final long PROJECT_ID = 2;
		List<String> sqlStats = 
		Arrays.asList(
				"INSERT INTO `project` VALUES(1, 'TEST_PROJECT_1', 'TEST_COMMON_1', 'TEST_MANAGER', 2, 1650806920883, 1650806920883);",
				"INSERT INTO `project` VALUES(2, 'TEST_PROJECT_2', 'TEST_COMMON_2', 'TEST_MANAGER', 2, 1650806920884, 1650806920884);",
				"INSERT INTO `project` VALUES(3, 'TEST_PROJECT_3', 'TEST_COMMON_3', 'TEST_MANAGER', 2, 1650806920885, 1650806920885);");
		initialSql.insertDataToDB(sqlStats);

		// When
		ProjectObject project = ProjectDao.getInstance().get(PROJECT_ID);

		// Then
		assertNotNull(project);
		assertEquals(PROJECT_ID, project.getId());
		assertEquals("TEST_PROJECT_2", project.getName());
		assertEquals("TEST_COMMON_2", project.getComment());
		assertEquals("TEST_MANAGER", project.getManager());
		assertEquals(2, project.getAttachFileSize());
		assertTrue(project.getCreateTime() > 0);
		assertTrue(project.getUpdateTime() > 0);
	}
	
	@Test
	public void Should_GetOneProject_When_GetProjectByName() throws SQLException {
		// Given
		final String PROJECT_NAME = "TEST_PROJECT_3";
		List<String> sqlStats = 
		Arrays.asList(
				"INSERT INTO `project` VALUES(1, 'TEST_PROJECT_1', 'TEST_COMMON_1', 'TEST_MANAGER', 2, 1650806920883, 1650806920883);",
				"INSERT INTO `project` VALUES(2, 'TEST_PROJECT_2', 'TEST_COMMON_2', 'TEST_MANAGER', 2, 1650806920884, 1650806920884);",
				"INSERT INTO `project` VALUES(3, 'TEST_PROJECT_3', 'TEST_COMMON_3', 'TEST_MANAGER', 2, 1650806920885, 1650806920885);");
		initialSql.insertDataToDB(sqlStats);

		// When
		ProjectObject project = ProjectDao.getInstance().get(PROJECT_NAME);

		// Then
		assertNotNull(project);
		assertEquals(3, project.getId());
		assertEquals(PROJECT_NAME, project.getName());
		assertEquals("TEST_COMMON_3", project.getComment());
		assertEquals("TEST_MANAGER", project.getManager());
		assertEquals(2, project.getAttachFileSize());
		assertTrue(project.getCreateTime() > 0);
		assertTrue(project.getUpdateTime() > 0);
	}
	
	@Test
	public void Should_GetThreeProjects_When_GetAllProjects() throws SQLException {
		// Given
		List<String> sqlStats = 
		Arrays.asList(
				"INSERT INTO `project` VALUES(1, 'TEST_PROJECT_1', 'TEST_COMMON_1', 'TEST_MANAGER', 2, 1650806920883, 1650806920883);",
				"INSERT INTO `project` VALUES(2, 'TEST_PROJECT_2', 'TEST_COMMON_2', 'TEST_MANAGER', 2, 1650806920884, 1650806920884);",
				"INSERT INTO `project` VALUES(3, 'TEST_PROJECT_3', 'TEST_COMMON_3', 'TEST_MANAGER', 2, 1650806920885, 1650806920885);");
		initialSql.insertDataToDB(sqlStats);

		// When
		List<ProjectObject> projects = ProjectDao.getInstance().getAllProjects();

		// Then
		assertEquals(3, projects.size());
	}

	@Test
	public void Should_UpdateSuccess_When_UpdateThirdProject() throws SQLException, InterruptedException {
		// Given
		List<String> sqlStats = 
		Arrays.asList(
				"INSERT INTO `project` VALUES(1, 'TEST_PROJECT_1', 'TEST_COMMON_1', 'TEST_MANAGER', 2, 1650806920883, 1650806920883);",
				"INSERT INTO `project` VALUES(2, 'TEST_PROJECT_2', 'TEST_COMMON_2', 'TEST_MANAGER', 2, 1650806920884, 1650806920884);",
				"INSERT INTO `project` VALUES(3, 'TEST_PROJECT_3', 'TEST_COMMON_3', 'TEST_MANAGER', 2, 1650806920885, 1650806920885);");
		initialSql.insertDataToDB(sqlStats);
		
		// When
		ProjectObject project = ProjectDao.getInstance().get(3);
		Thread.sleep(100);
		project.setComment("COMMENT")
		        .setManager("QAQ")
		        .setAttachFileSize(3);
		boolean result = ProjectDao.getInstance().update(project);
		assertEquals(true, result);

		// Then
		ProjectObject actualProject = getProjectByName("TEST_PROJECT_3");
		Objects.requireNonNull(actualProject);
		assertEquals(project.getId(), actualProject.getId());
		assertEquals(project.getName(), actualProject.getName());
		assertEquals("COMMENT", actualProject.getComment());
		assertEquals("QAQ", actualProject.getManager());
		assertEquals(3, actualProject.getAttachFileSize());
		assertEquals(project.getCreateTime(), actualProject.getCreateTime());
		assertTrue(actualProject.getUpdateTime() > project.getUpdateTime());
	}
	
	@Test
	public void Should_DeleteSuccess_When_DeleteOneProject() throws SQLException {
		// Given
		List<String> sqlStats = 
		Arrays.asList(
				"INSERT INTO `project` VALUES(1, 'TEST_PROJECT_1', 'TEST_COMMON_1', 'TEST_MANAGER', 2, 1650806920883, 1650806920883);",
				"INSERT INTO `project` VALUES(2, 'TEST_PROJECT_2', 'TEST_COMMON_2', 'TEST_MANAGER', 2, 1650806920884, 1650806920884);",
				"INSERT INTO `project` VALUES(3, 'TEST_PROJECT_3', 'TEST_COMMON_3', 'TEST_MANAGER', 2, 1650806920885, 1650806920885);");
		initialSql.insertDataToDB(sqlStats);

		// When
		boolean success = ProjectDao.getInstance().delete(2);
		
		// Then
		assertEquals(true, success);
		ProjectObject project = ProjectDao.getInstance().get(2);
		assertNull(project);
		List<ProjectObject> projects = ProjectDao.getInstance().getAllProjects();
		assertEquals(2, projects.size());
	}
	
	@Test
	public void testGetScrumRole() throws SQLException {
		// Given
		List<String> sqlStats = 
		Arrays.asList(
				"INSERT INTO `scrum_role` VALUES(1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 2, 0, 1650806920883, 1650806920883);",
				"INSERT INTO `scrum_role` VALUES(2, 1, 0, 1, 0, 1, 0, 1, 0, 1, 2, 2, 1650806920884, 1650806920884);",
				"INSERT INTO `scrum_role` VALUES(3, 1, 0, 0, 0, 0, 0, 0, 0, 1, 2, 4, 1650806920885, 1650806920885);");
		initialSql.insertDataToDB(sqlStats);

		// When
		ScrumRole role = ProjectDao.getInstance().getScrumRole(2, "TEST_PROJECT_1", RoleEnum.values()[0]);
		
		// Then
		assertTrue(role.getAccessProductBacklog());
		assertTrue(role.getAccessReleasePlan());
		assertTrue(role.getAccessRetrospective());
		assertTrue(role.getAccessSprintBacklog());
		assertTrue(role.getAccessSprintPlan());
		assertTrue(role.getAccessTaskBoard());
		assertTrue(role.getAccessUnplannedItem());
		assertTrue(role.getEditProject());
		assertTrue(role.getReadReport());
		
		role = ProjectDao.getInstance().getScrumRole(2, "TEST_PROJECT_1", RoleEnum.values()[2]);
		assertTrue(role.getAccessProductBacklog());
		assertTrue(role.getAccessReleasePlan());
		assertFalse(role.getAccessRetrospective());
		assertFalse(role.getAccessSprintBacklog());
		assertFalse(role.getAccessSprintPlan());
		assertTrue(role.getAccessTaskBoard());
		assertTrue(role.getAccessUnplannedItem());
		assertTrue(role.getEditProject());
		assertFalse(role.getReadReport());
		
		role = ProjectDao.getInstance().getScrumRole(2, "TEST_PROJECT_1", RoleEnum.values()[4]);
		assertTrue(role.getAccessProductBacklog());
		assertFalse(role.getAccessReleasePlan());
		assertFalse(role.getAccessRetrospective());
		assertFalse(role.getAccessSprintBacklog());
		assertFalse(role.getAccessSprintPlan());
		assertFalse(role.getAccessTaskBoard());
		assertFalse(role.getAccessUnplannedItem());
		assertTrue(role.getEditProject());
		assertFalse(role.getReadReport());
	}

	@Test
	public void testUpdateScrumRole() throws SQLException {
		// Given
		List<String> sqlStats = 
		Arrays.asList(
				"INSERT INTO `scrum_role` VALUES(1, 1, 0, 0, 0, 0, 0, 0, 0, 1, 2, 4, 1650806920885, 1650806920885);");
		initialSql.insertDataToDB(sqlStats);

		// When
		ScrumRole role = ProjectDao.getInstance().getScrumRole(2, "TEST_PROJECT_1", RoleEnum.values()[4]);
		role.setAccessProductBacklog(false);
		role.setAccessReleasePlan(false);
		role.setAccessRetrospective(false);
		role.setAccessSprintBacklog(false);
		role.setAccessSprintPlan(false);
		role.setAccessTaskBoard(false);
		role.setAccessUnplannedItem(false);
		role.setEditProject(false);
		role.setReadReport(false);
		ProjectDao.getInstance().updateScrumRole(2, RoleEnum.values()[4], role);
		
		// Then
		assertFalse(role.getAccessProductBacklog());
		assertFalse(role.getAccessReleasePlan());
		assertFalse(role.getAccessRetrospective());
		assertFalse(role.getAccessSprintBacklog());
		assertFalse(role.getAccessSprintPlan());
		assertFalse(role.getAccessTaskBoard());
		assertFalse(role.getAccessUnplannedItem());
		assertFalse(role.getEditProject());
		assertFalse(role.getReadReport());
	}

	private ScrumRole convertScrumRole(String projectName, String role, ResultSet result) throws SQLException {
		ScrumRole scrumRole = new ScrumRole();
		scrumRole.setProjectName(projectName);
		scrumRole.setRoleName(role);
		scrumRole.setisGuest(RoleEnum.Guest == RoleEnum.valueOf(role));
		scrumRole.setAccessProductBacklog(result.getBoolean(ScrumRoleFieldConsts.ACCESS_PRODUCT_BACKLOG));
		scrumRole.setAccessReleasePlan(result.getBoolean(ScrumRoleFieldConsts.ACCESS_RELEASE_PLAN));
		scrumRole.setReadReport(result.getBoolean(ScrumRoleFieldConsts.ACCESS_REPORT));
		scrumRole.setAccessRetrospective(result.getBoolean(ScrumRoleFieldConsts.ACCESS_RETROSPECTIVE));
		scrumRole.setAccessSprintBacklog(result.getBoolean(ScrumRoleFieldConsts.ACCESS_SPRINT_BACKLOG));
		scrumRole.setAccessSprintPlan(result.getBoolean(ScrumRoleFieldConsts.ACCESS_SPRINT_PLAN));
		scrumRole.setAccessUnplannedItem(result.getBoolean(ScrumRoleFieldConsts.ACCESS_UNPLANNED));
		scrumRole.setAccessTaskBoard(result.getBoolean(ScrumRoleFieldConsts.ACCESS_TASKBOARD));
		scrumRole.setEditProject(result.getBoolean(ScrumRoleFieldConsts.ACCESS_EDIT_PROJECT));
		return scrumRole;
	}

	private SequenceObject convertSequence(ResultSet result) throws SQLException {
		SequenceObject sequence = new SequenceObject();
		sequence.setProjectId(result.getLong(SequenceFieldConsts.PROJECT_ID));
		sequence.setReleaseIndex(result.getLong(SequenceFieldConsts.RELEASE_ID));
		sequence.setSprintIndex(result.getLong(SequenceFieldConsts.SPRINT_ID));
		sequence.setIssueIndex(result.getLong(SequenceFieldConsts.ISSUE_ID));
		sequence.setTagIndex(result.getLong(SequenceFieldConsts.TAG_ID));
		sequence.setIncrement(result.getLong(SequenceFieldConsts.INCREMENT));
		return sequence;
	}
}
