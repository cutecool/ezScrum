package ntut.csie.ezScrum.dao;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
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
import ntut.csie.ezScrum.web.dataObject.ReleaseObject;
import ntut.csie.ezScrum.web.dataObject.SequenceObject;

public class ReleaseDaoTest extends BaseDaoTest {
	
	private static Logger logger = LoggerFactory.getLogger(ReleaseDaoTest.class);
	
	@Rule
	public TestName testname = new TestName();
	
	@Before
	public void setUp() throws SQLException {
		logger.debug("[test] ==> {}", testname.getMethodName());
		initialSql.clearAllData();
		initialSql.createProjectData();
	}

	@Test
	public void Should_CreateSuccess_When_CreateRelease() throws DaoCheckException {
		// Given
		final long releaseId = 1;
		final long projectId = 1;
		final String name = "TEST_RELEASE_NAME";
		final String description = "TEST_RELEASE_DESCRIPTION";
		final String startDate = "2015/05/28";
		final String endDate = "2015/06/11";

		ReleaseObject release = new ReleaseObject();
		release.setProjectId(projectId).setName(name).setDescription(description)
			.setStartDate(startDate).setDueDate(endDate);

		// When
		long id = ReleaseDao.getInstance().create(release);

		// Then
		ReleaseObject actualRelease = getReleaseById(id);
		Objects.requireNonNull(actualRelease);
		assertEquals(id, actualRelease.getId());
		assertEquals(releaseId, actualRelease.getReleaseId());
		assertEquals(projectId, actualRelease.getProjectId());
		assertEquals(name, actualRelease.getName());
		assertEquals(description, actualRelease.getDescription());
		assertEquals(startDate, actualRelease.getStartDateString());
		assertEquals(endDate, actualRelease.getEndDateString());
		assertTrue(actualRelease.getCreateTime() > 0);
		assertTrue(actualRelease.getUpdateTime() > 0);
		
		// Then assert sequence info
		SequenceObject actualSequence = getSequenceByPid(projectId);
		Objects.requireNonNull(actualSequence);
		assertEquals(projectId, actualSequence.getProjectId());
		assertEquals(1, actualSequence.getReleaseIndex());
		assertEquals(0, actualSequence.getSprintIndex());
		assertEquals(0, actualSequence.getIssueIndex());
		assertEquals(0, actualSequence.getTagIndex());
		assertEquals(1, actualSequence.getIncrement());
	}
	
	@Test
	public void Should_GetOneRelease_When_GetReleaseById() throws SQLException, DaoCheckException {
		// Given
		final long ID = 2;
		initialSql.createReleaseData();
		
		// When
		ReleaseObject release = ReleaseDao.getInstance().get(ID);

		// assert
		assertNotNull(release);
		assertEquals(ID, release.getId());
		assertEquals(222, release.getReleaseId());
		assertEquals(2, release.getProjectId());
		assertEquals("TEST_RELEASE_2", release.getName());
		assertEquals("TEST_DESC_2", release.getDescription());
		assertEquals("2022/05/02", release.getStartDateString());
		assertEquals("2023/05/02", release.getEndDateString());
		assertTrue(release.getCreateTime() > 0);
		assertTrue(release.getUpdateTime() > 0);
	}

	@Test
	public void Should_UpdateSuccess_When_UpdateFirstRelease() throws InterruptedException, SQLException, DaoCheckException {
		// Given
		final long ID = 1;
		initialSql.createReleaseData();
		
		// When
		ReleaseObject release = ReleaseDao.getInstance().get(ID);
		Thread.sleep(100);
		release.setName("TEST_RELEASE_NAME_UPDATE")
		       .setDescription("TEST_RELEASE_DESCRIPTION_UPDATE")
		       .setStartDate("2015/06/11")
		       .setDueDate("2015/06/24");
		boolean result = ReleaseDao.getInstance().update(release);
		assertTrue(result);
		
		// Then
		ReleaseObject releaseFromDB = getReleaseById(ID);
		Objects.requireNonNull(releaseFromDB);
		assertEquals(ID, releaseFromDB.getId());
		assertEquals(111, releaseFromDB.getReleaseId());
		assertEquals(1, releaseFromDB.getProjectId());
		assertEquals("TEST_RELEASE_NAME_UPDATE", releaseFromDB.getName());
		assertEquals("TEST_RELEASE_DESCRIPTION_UPDATE", releaseFromDB.getDescription());
		assertEquals("2015/06/11", releaseFromDB.getStartDateString());
		assertEquals("2015/06/24", releaseFromDB.getEndDateString());
		assertEquals(release.getCreateTime(), releaseFromDB.getCreateTime());
		assertTrue(releaseFromDB.getUpdateTime() > release.getUpdateTime());
	}

	@Test
	public void Should_DeleteSuccess_When_DeleteOneRelease() throws SQLException, DaoCheckException {
		// Given
		initialSql.createReleaseData();

		// When
		boolean result = ReleaseDao.getInstance().delete(1);
		
		// Then
		assertTrue(result);
		ReleaseObject release = ReleaseDao.getInstance().get(1);
		assertNull(release);
	}
	
	@Test
	public void Should_GetTwoReleases_When_GetReleasesByProjectId() throws SQLException, DaoCheckException {
		// Given
		final long PROJECT_ID = 1;
		initialSql.createReleaseData();

		// When
		List<ReleaseObject> releases = ReleaseDao.getInstance().getReleasesByProjectId(PROJECT_ID);
		
		// Then
		assertEquals(2, releases.size());
		assertEquals(1, releases.get(0).getId());
		assertEquals(111, releases.get(0).getReleaseId());
		assertEquals(3, releases.get(1).getId());
		assertEquals(333, releases.get(1).getReleaseId());
	}
}
