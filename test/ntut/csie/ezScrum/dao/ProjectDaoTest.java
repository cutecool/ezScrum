package ntut.csie.ezScrum.dao;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TestName;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ntut.csie.ezScrum.dao.exception.DaoCheckException;
import ntut.csie.ezScrum.pic.core.ScrumRole;
import ntut.csie.ezScrum.web.dataObject.ProjectObject;
import ntut.csie.ezScrum.web.dataObject.SequenceObject;
import ntut.csie.ezScrum.web.databaseEnum.RoleEnum;

public class ProjectDaoTest extends BaseDaoTest {
	
	private static Logger logger = LoggerFactory.getLogger(ProjectDaoTest.class);
	
	@Rule
	public TestName testname = new TestName();
	
	@Before
	public void setUp() throws SQLException {
		logger.debug("[test] ==> {}", testname.getMethodName());
		initialSql.clearAllData();
	}

	@Test
	public void Should_CreateSuccessAndInitData_When_CreateProject() throws DaoCheckException {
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
		assertEquals(0, actualSequence.getSprintIndex());
		assertEquals(0, actualSequence.getIssueIndex());
		assertEquals(0, actualSequence.getTagIndex());
		assertEquals(1, actualSequence.getIncrement());
	}
	
	@Test
	public void Should_GetOneProject_When_GetProjectById() throws SQLException {
		// Given
		final long PROJECT_ID = 2;
		initialSql.createProjectData();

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
		initialSql.createProjectData();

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
		initialSql.createProjectData();

		// When
		List<ProjectObject> projects = ProjectDao.getInstance().getAllProjects();

		// Then
		assertEquals(3, projects.size());
	}

	@Test
	public void Should_UpdateSuccess_When_UpdateThirdProject() throws SQLException, InterruptedException {
		// Given
		initialSql.createProjectData();
		
		// When
		ProjectObject project = ProjectDao.getInstance().get(3);
		Thread.sleep(100);
		project.setComment("COMMENT")
		        .setManager("QAQ")
		        .setAttachFileSize(3);
		boolean result = ProjectDao.getInstance().update(project);
		assertTrue(result);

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
		initialSql.createProjectData();

		// When
		boolean result = ProjectDao.getInstance().delete(2);
		
		// Then
		assertTrue(result);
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

}
