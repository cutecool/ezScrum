package ntut.csie.ezScrum.dao;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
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
import ntut.csie.ezScrum.dao.po.UnplannedObject;

public class UnplannedDAOTest extends BaseDaoTest {
	
	private static Logger logger = LoggerFactory.getLogger(UnplannedDAOTest.class);
	
	@Rule
	public TestName testname = new TestName();
	
	@Before
	public void setUp() throws SQLException {
		logger.debug("[test] ==> {}", testname.getMethodName());
		initialSql.clearAllData();
		initialSql.createProjectData();
	}

	@Test
	public void Should_CreateSuccess_When_CreateUnplanned() throws DaoCheckException {
		// Given
		final long projectId = 1;
		final long sprintId = 2;
		final String name = "TEST_TASK";
		final String note = "TEST_NOTE";
		final int estimation = 13;
		final int actual = 0;
		
		UnplannedObject unplanned = new UnplannedObject();
		unplanned.setProject(projectId)
				.setSprintId(sprintId)
				.setName(name)
				.setNotes(note)
				.setEstimation(estimation)
				.setActual(actual);
		
		// When
		long id = UnplannedDAO.getInstance().create(unplanned);

		// Then
		UnplannedObject unplannedFromDB = getUnplannedById(id);
		Objects.requireNonNull(unplannedFromDB);
		
		assertEquals(1, unplannedFromDB.getId());
		assertEquals(1, unplannedFromDB.getUnplannedId());
		assertEquals(projectId, unplannedFromDB.getProjectId());
		assertEquals(sprintId, unplannedFromDB.getSprintId());
		assertEquals(name, unplannedFromDB.getName());
		assertEquals(note, unplannedFromDB.getNotes());
		assertEquals(estimation, unplannedFromDB.getEstimation());
		assertEquals(actual, unplannedFromDB.getActual());
		assertTrue(unplannedFromDB.getCreateTime() > 0);
		assertTrue(unplannedFromDB.getUpdateTime() > 0);
	}

	@Test
	public void Should_GetOneStory_When_GetTaskById() throws SQLException, DaoCheckException {
		// Given
		final long ID = 2;
		initialSql.createUnplannedData();

		// When
		UnplannedObject unplanned = UnplannedDAO.getInstance().get(ID);
				
		// Then
		assertEquals(ID, unplanned.getId());
		assertEquals(222, unplanned.getUnplannedId());
		assertEquals("UNPLANNED_2", unplanned.getName());
		assertEquals("TEST_NOTE", unplanned.getNotes());
		assertEquals(2, unplanned.getHandlerId());
		assertEquals(1, unplanned.getProjectId());
		assertEquals(1,unplanned.getSprintId());
		assertEquals(5, unplanned.getEstimation());
		assertEquals(5, unplanned.getActual());
		assertTrue(unplanned.getCreateTime() > 0);
		assertTrue(unplanned.getUpdateTime() > 0);
	}

	@Test
	public void Should_UpdateSuccess_When_UpdateFirstUnplanned() throws SQLException, DaoCheckException, InterruptedException {
		// Given
		final long ID = 1;
		initialSql.createUnplannedData();
		
		final String name = "Update_Unplanned";
		final String note = "Update_Note";
		final int estimation = 20;
		final int actual = 1;
		
		// When
		UnplannedObject unplanned = UnplannedDAO.getInstance().get(ID);
		Thread.sleep(100);
		unplanned.setName(name)
		        .setNotes(note)
		        .setEstimation(estimation)
		        .setActual(actual);
		boolean result = UnplannedDAO.getInstance().update(unplanned);
		assertEquals(true, result);

		// Then
		UnplannedObject unplannedFromDB = UnplannedDAO.getInstance().get(ID);
		assertEquals(ID, unplannedFromDB.getId());
		assertEquals(unplanned.getUnplannedId(), unplannedFromDB.getUnplannedId());
		assertEquals(name, unplannedFromDB.getName());
		assertEquals(note, unplannedFromDB.getNotes());
		assertEquals(unplanned.getProjectId(), unplannedFromDB.getProjectId());
		assertEquals(unplanned.getSprintId(), unplannedFromDB.getSprintId());
		assertEquals(estimation, unplannedFromDB.getEstimation());
		assertEquals(actual, unplannedFromDB.getActual());
		assertEquals(unplanned.getCreateTime(), unplannedFromDB.getCreateTime());
		assertTrue(unplannedFromDB.getUpdateTime() > unplanned.getUpdateTime());
	}

	@Test
	public void Should_DeleteSuccess_When_DeleteOneUnplanned() throws SQLException, DaoCheckException {
		// Given
		initialSql.createUnplannedData();
		
		// When
		boolean result = UnplannedDAO.getInstance().delete(1);
		
		// Then
		assertTrue(result);
		UnplannedObject unplanned = UnplannedDAO.getInstance().get(1);
		assertNull(unplanned);
	}

	@Test
	public void Should_GetThreeUnplanneds_WhenGetPlanInSpecificSprint() throws SQLException, DaoCheckException {
		// Given
		initialSql.create9UnplannedData();
		final Long sprintUniqueId = 1L;
		
		// When
		List<UnplannedObject> unplanneds = UnplannedDAO.getInstance().getUnplannedBySprintId(sprintUniqueId);
		
		// Then
		assertEquals(3, unplanneds.size());
		assertEquals(1, unplanneds.get(0).getId());
		assertEquals(3, unplanneds.get(1).getId());
		assertEquals(9, unplanneds.get(2).getId());
	}
	
	@Test
	public void Should_GetSixUnplanneds_WhenGetAllPlansInSpecificProject() throws SQLException, DaoCheckException {
		// Given
		initialSql.create9UnplannedData();
		final Long projectId = 1L;
		
		// When
		List<UnplannedObject> unplanneds = UnplannedDAO.getInstance().getUnplannedsInProject(projectId);
		
		// Then
		assertEquals(6, unplanneds.size());
		assertEquals(1, unplanneds.get(0).getId());
		assertEquals(2, unplanneds.get(1).getId());
		assertEquals(3, unplanneds.get(2).getId());
		assertEquals(7, unplanneds.get(3).getId());
		assertEquals(8, unplanneds.get(4).getId());
		assertEquals(9, unplanneds.get(5).getId());
	}
	
	@Test
	public void Should_GetTwoPartnersId_WhenGetPartnersIdOfUnplanned() throws SQLException, DaoCheckException {
		// Given
		initialSql.createIssuePartnersData();
		final long unplannedUniqueId = 444;
		
		// When
		List<Long> partnersId = UnplannedDAO.getInstance().getPartnersIdOfUnplanned(unplannedUniqueId);
		
		// Then
		assertEquals(2, partnersId.size());
		assertEquals(4, partnersId.get(0).longValue());
		assertEquals(3, partnersId.get(1).longValue());
	}
	
	@Test
	public void Should_AddSuccess_When_AddPartnerToUnplanned() throws DaoCheckException {
		// Given
		final long issueId = 3;
		final long partner1Id = 123;
		final long partner2Id = 456;
		final long projectId = 1;
		
		// When
		UnplannedDAO.getInstance().addPartner(issueId, partner1Id, projectId);
		UnplannedDAO.getInstance().addPartner(issueId, partner2Id, projectId);
		
		// Then
		List<Long> partnerIds = UnplannedDAO.getInstance().getPartnersIdOfUnplanned(issueId);
		assertEquals(2, partnerIds.size());
		assertEquals(partner1Id, partnerIds.get(0).longValue());
		assertEquals(partner2Id, partnerIds.get(1).longValue());
	}
	
	@Test
	public void Should_RemoveSuccess_When_RemoveUnplannedPartnerById() throws SQLException, DaoCheckException {
		// Given
		initialSql.createIssuePartnersData();
		final long issueId = 444;
		final long partnerId = 3;
		
		// When
		boolean result = UnplannedDAO.getInstance().removePartner(issueId, partnerId);
		
		// Then
		assertTrue(result);
		List<Long> ids = UnplannedDAO.getInstance().getPartnersIdOfUnplanned(issueId);
		assertFalse(ids.contains(partnerId));
	}

	@Test
	public void Should_CheckSuccess_WhenPartnerExists() throws SQLException, DaoCheckException {
		// Given
		initialSql.createIssuePartnersData();
		final long issueId = 444;
		final long projectId = 1;
		
		// When
		boolean result = UnplannedDAO.getInstance().partnerExists(issueId, 3, projectId);
		
		// Then
		assertTrue(result);
		
		// When
		result = UnplannedDAO.getInstance().partnerExists(issueId, 1, projectId);
		assertFalse(result);
	}
}
