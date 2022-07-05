package ntut.csie.ezScrum.dao;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.sql.SQLException;
import java.util.List;
import java.util.Objects;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TestName;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ntut.csie.ezScrum.dao.exception.DaoCheckException;
import ntut.csie.ezScrum.web.dataObject.RetrospectiveObject;

public class RetrospectiveDaoTest extends BaseDaoTest {
	
	private static Logger logger = LoggerFactory.getLogger(RetrospectiveDaoTest.class);

	@Rule
	public TestName testname = new TestName();
	
	@Before
	public void setUp() throws SQLException {
		logger.debug("[test] ==> {}", testname.getMethodName());
		initialSql.clearAllData();
		initialSql.createProjectData();
	}

	@Test
	public void Should_CreateSuccess_When_CreateRetrospective() throws DaoCheckException {
		// Given
		final long projectId = 1;
		final long sprintId = 2;
		final String name = "TEST_RETROSPECTIVE_NAME";
		final String description = "TEST_RETROSPECTIVE_DESCRIPTION";
		final String type = RetrospectiveObject.TYPE_GOOD;
		final String status = RetrospectiveObject.STATUS_NEW;

		RetrospectiveObject retrospective = new RetrospectiveObject();
		retrospective.setName(name).setDescription(description)
				     .setType(type).setStatus(status).setSprintId(sprintId)
				     .setProjectId(projectId);

		// When
		long id = RetrospectiveDAO.getInstance().create(retrospective);
		
		// Then
		RetrospectiveObject retrospectiveFromDB = getRetrospectiveById(id);
		Objects.requireNonNull(retrospectiveFromDB);

		assertEquals(1, retrospectiveFromDB.getId());
		assertEquals(1, retrospectiveFromDB.getRetrospectiveId());
		assertEquals(projectId, retrospectiveFromDB.getProjectId());
		assertEquals(sprintId, retrospectiveFromDB.getSprintId());
		assertEquals(name, retrospectiveFromDB.getName());
		assertEquals(description, retrospectiveFromDB.getDescription());
		assertEquals(type, retrospectiveFromDB.getType());
		assertEquals(status, retrospectiveFromDB.getStatus());
		assertTrue(retrospectiveFromDB.getCreateTime() > 0);
		assertTrue(retrospectiveFromDB.getUpdateTime() > 0);
	}

	@Test
	public void Should_GetOneRetrospective_When_GetRetrospectiveById() throws DaoCheckException, SQLException {
		// Given
		final long ID = 2;
		initialSql.createRetrospectiveData();
		
		// When
		RetrospectiveObject retrospective = RetrospectiveDAO.getInstance().get(ID);

		// assert
		assertEquals(ID, retrospective.getId());
		assertEquals(222, retrospective.getRetrospectiveId());
		assertEquals(1, retrospective.getProjectId());
		assertEquals(1, retrospective.getSprintId());
		assertEquals("RETROSPECTIVE_2", retrospective.getName());
		assertEquals("TEST_DESC", retrospective.getDescription());
		assertEquals(RetrospectiveObject.TYPE_GOOD, retrospective.getType());
		assertEquals(RetrospectiveObject.STATUS_CLOSED, retrospective.getStatus());
		assertTrue(retrospective.getCreateTime() > 0);
		assertTrue(retrospective.getUpdateTime() > 0);
	}
		
	@Test
	public void Should_UpdateSuccess_When_UpdateFirstRetrospective() throws DaoCheckException, SQLException, InterruptedException {
		// Given
		final long ID = 1;
		initialSql.createRetrospectiveData();
		
		final String name = "Update_Retrospective";
		final String description = "Update_Description";
		final String type = RetrospectiveObject.TYPE_IMPROVEMENT;
		final String status = RetrospectiveObject.STATUS_CLOSED;
		
		// When
		RetrospectiveObject retrospective = RetrospectiveDAO.getInstance().get(ID);
		Thread.sleep(100);
		retrospective.setName(name).setDescription(description)
				.setType(type).setStatus(status);
		boolean result = RetrospectiveDAO.getInstance().update(retrospective);
		assertTrue(result);
		
		// Then
		RetrospectiveObject retrospectiveFromDB = RetrospectiveDAO.getInstance().get(ID);
		assertEquals(ID, retrospectiveFromDB.getId());
		assertEquals(retrospective.getRetrospectiveId(), retrospectiveFromDB.getRetrospectiveId());
		assertEquals(retrospective.getProjectId(), retrospectiveFromDB.getProjectId());
		assertEquals(retrospective.getSprintId(), retrospectiveFromDB.getSprintId());
		assertEquals(name, retrospectiveFromDB.getName());
		assertEquals(description, retrospectiveFromDB.getDescription());
		assertEquals(type, retrospectiveFromDB.getType());
		assertEquals(status, retrospectiveFromDB.getStatus());
		assertEquals(retrospective.getCreateTime(), retrospectiveFromDB.getCreateTime());
		assertTrue(retrospectiveFromDB.getUpdateTime() > retrospective.getUpdateTime());
	}

	@Test
	public void Should_DeleteSuccess_When_DeleteOneRetrospective() throws SQLException, DaoCheckException {
		// Given
		initialSql.createRetrospectiveData();
		
		// When
		boolean result = RetrospectiveDAO.getInstance().delete(1);
		
		// Then
		assertTrue(result);
		RetrospectiveObject retrospective = RetrospectiveDAO.getInstance().get(1);
		assertNull(retrospective);
	}
	
	@Test
	public void Should_GetTwoRetrospectives_WhenGetRetrospectiveInSpecificSprint() throws SQLException, DaoCheckException {
		// Given
		initialSql.createRetrospectiveData();
		final long storyUniqueId = 1;
		
		// When
		List<RetrospectiveObject> retrospectives = RetrospectiveDAO.getInstance().getRetrospectivesBySprintId(storyUniqueId);
	
		// Then
		assertEquals(2, retrospectives.size());
		assertEquals(1, retrospectives.get(0).getId());
		assertEquals(2, retrospectives.get(1).getId());
	}
	
}
