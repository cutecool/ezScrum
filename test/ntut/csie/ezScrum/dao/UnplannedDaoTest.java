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

public class UnplannedDaoTest extends BaseDaoTest {
	
	private static Logger logger = LoggerFactory.getLogger(UnplannedDaoTest.class);
	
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
		unplanned.setProjectObjectId(projectId)
				.setSprintObjectId(sprintId)
				.setName(name)
				.setNotes(note)
				.setEstimation(estimation)
				.setActual(actual);
		
		// When
		long id = UnplannedDao.getInstance().create(unplanned);

		// Then
		UnplannedObject unplannedFromDB = getUnplannedById(id);
		Objects.requireNonNull(unplannedFromDB);
		
		assertEquals(1, unplannedFromDB.getObjectId());
		assertEquals(1, unplannedFromDB.getViewId());
		assertEquals(projectId, unplannedFromDB.getProjectObjectId());
		assertEquals(sprintId, unplannedFromDB.getSprintObjectId());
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
		UnplannedObject unplanned = UnplannedDao.getInstance().get(ID);
				
		// Then
		assertEquals(ID, unplanned.getObjectId());
		assertEquals(222, unplanned.getViewId());
		assertEquals("UNPLANNED_2", unplanned.getName());
		assertEquals("TEST_NOTE", unplanned.getNotes());
		assertEquals(2, unplanned.getHandlerId());
		assertEquals(1, unplanned.getProjectObjectId());
		assertEquals(1,unplanned.getSprintObjectId());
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
		UnplannedObject unplanned = UnplannedDao.getInstance().get(ID);
		Thread.sleep(100);
		unplanned.setName(name)
		        .setNotes(note)
		        .setEstimation(estimation)
		        .setActual(actual);
		boolean result = UnplannedDao.getInstance().update(unplanned);
		assertEquals(true, result);

		// Then
		UnplannedObject unplannedFromDB = UnplannedDao.getInstance().get(ID);
		assertEquals(ID, unplannedFromDB.getObjectId());
		assertEquals(unplanned.getViewId(), unplannedFromDB.getViewId());
		assertEquals(name, unplannedFromDB.getName());
		assertEquals(note, unplannedFromDB.getNotes());
		assertEquals(unplanned.getProjectObjectId(), unplannedFromDB.getProjectObjectId());
		assertEquals(unplanned.getSprintObjectId(), unplannedFromDB.getSprintObjectId());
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
		boolean result = UnplannedDao.getInstance().delete(1);
		
		// Then
		assertTrue(result);
		UnplannedObject unplanned = UnplannedDao.getInstance().get(1);
		assertNull(unplanned);
	}

	@Test
	public void Should_GetThreeUnplanneds_WhenGetPlanInSpecificSprint() throws SQLException, DaoCheckException {
		// Given
		initialSql.create9UnplannedData();
		final Long sprintUniqueId = 1L;
		
		// When
		List<UnplannedObject> unplanneds = UnplannedDao.getInstance().getUnplannedBySprintId(sprintUniqueId);
		
		// Then
		assertEquals(3, unplanneds.size());
		assertEquals(1, unplanneds.get(0).getObjectId());
		assertEquals(3, unplanneds.get(1).getObjectId());
		assertEquals(9, unplanneds.get(2).getObjectId());
	}
	
	@Test
	public void Should_GetSixUnplanneds_WhenGetAllPlansInSpecificProject() throws SQLException, DaoCheckException {
		// Given
		initialSql.create9UnplannedData();
		final Long projectId = 1L;
		
		// When
		List<UnplannedObject> unplanneds = UnplannedDao.getInstance().getUnplannedsInProject(projectId);
		
		// Then
		assertEquals(6, unplanneds.size());
		assertEquals(1, unplanneds.get(0).getObjectId());
		assertEquals(2, unplanneds.get(1).getObjectId());
		assertEquals(3, unplanneds.get(2).getObjectId());
		assertEquals(7, unplanneds.get(3).getObjectId());
		assertEquals(8, unplanneds.get(4).getObjectId());
		assertEquals(9, unplanneds.get(5).getObjectId());
	}
	
	@Test
	public void Should_GetTwoPartnersId_WhenGetPartnersIdOfUnplanned() throws SQLException, DaoCheckException {
		// Given
		initialSql.createIssuePartnersData();
		final long unplannedUniqueId = 444;
		
		// When
		List<Long> partnersId = UnplannedDao.getInstance().getPartnersIdOfUnplanned(unplannedUniqueId);
		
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
		UnplannedDao.getInstance().addPartner(issueId, partner1Id, projectId);
		UnplannedDao.getInstance().addPartner(issueId, partner2Id, projectId);
		
		// Then
		List<Long> partnerIds = UnplannedDao.getInstance().getPartnersIdOfUnplanned(issueId);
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
		boolean result = UnplannedDao.getInstance().removePartner(issueId, partnerId);
		
		// Then
		assertTrue(result);
		List<Long> ids = UnplannedDao.getInstance().getPartnersIdOfUnplanned(issueId);
		assertFalse(ids.contains(partnerId));
	}

	@Test
	public void Should_CheckSuccess_WhenPartnerExists() throws SQLException, DaoCheckException {
		// Given
		initialSql.createIssuePartnersData();
		final long issueId = 444;
		final long projectId = 1;
		
		// When
		boolean result = UnplannedDao.getInstance().partnerExists(issueId, 3, projectId);
		
		// Then
		assertTrue(result);
		
		// When
		result = UnplannedDao.getInstance().partnerExists(issueId, 1, projectId);
		assertFalse(result);
	}
}
