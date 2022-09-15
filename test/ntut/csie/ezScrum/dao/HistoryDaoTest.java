package ntut.csie.ezScrum.dao;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;

import java.sql.SQLException;
import java.util.List;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TestName;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ntut.csie.ezScrum.dao.enums.HistoryType;
import ntut.csie.ezScrum.dao.enums.IssueType;
import ntut.csie.ezScrum.dao.exception.DaoCheckException;
import ntut.csie.ezScrum.dao.po.HistoryObject;

public class HistoryDaoTest extends BaseDaoTest {
	
	private static Logger logger = LoggerFactory.getLogger(HistoryDaoTest.class);
	
	@Rule
	public TestName testname = new TestName();
	
	private HistoryDAO historyDao = HistoryDAO.getInstance();
	
	@Before
	public void setUp() throws SQLException {
		logger.debug("[test] ==> {}", testname.getMethodName());
		initialSql.clearAllData();
		initialSql.createProjectData();
	}

	@Test
	public void Should_CreateSuccess_When_CreateHistory() {
		// Given
		final HistoryType historyType = HistoryType.CREATE_TASK;
		final IssueType issueType = IssueType.TASK;
		final long issueObjectId = 123;
		final long accountObjectId = 555;
		final long projectObjectId = 1;
		final long createTime = System.currentTimeMillis();

		HistoryObject history = new HistoryObject();
		history.setHistoryType(historyType).setIssueType(issueType)
			.setIssueObjectId(issueObjectId).setProjectObjectId(projectObjectId)
			.setAccountObjectId(accountObjectId).setCreateTime(createTime);

		// When
		long id = HistoryDAO.getInstance().create(history);

		
		// Then
		HistoryObject historyFromDB = getHistoryById(id);
		
		assertEquals(1, historyFromDB.getObjectId());
		assertEquals(issueObjectId, historyFromDB.getIssueObjectId());
		assertEquals(issueType, historyFromDB.getIssueType());
		assertEquals(historyType, historyFromDB.getHistoryType());
		assertEquals(null, historyFromDB.getNewValue());
		assertEquals(projectObjectId, historyFromDB.getProjectObjectId());
		assertEquals(accountObjectId, historyFromDB.getAccountObjectId());
		assertEquals(createTime, historyFromDB.getCreateTime());
	}

	@Test
	public void Should_GetOneHistory_When_GetHistoryById() throws SQLException, DaoCheckException  {
		// Given
		final long ID = 2;
		initialSql.createHistoryData();
		
		// When
		HistoryObject history = HistoryDAO.getInstance().get(ID);
		
		// Then
		assertEquals(ID, history.getObjectId());
		assertEquals(11, history.getIssueObjectId());
		assertEquals(IssueType.TASK, history.getIssueType());
		assertEquals(HistoryType.ESTIMATION, history.getHistoryType());
		assertEquals("13", history.getNewValue());
		assertEquals(1, history.getProjectObjectId());
		assertEquals(123, history.getAccountObjectId());
		assertTrue(history.getCreateTime() > 0);
	}

	@Test(expected = UnsupportedOperationException.class)
	public void Should_ThrowException_When_UpdateHistory() {
		// Given
		HistoryObject history = mock(HistoryObject.class);
		
		// When
		HistoryDAO.getInstance().update(history);
	}
	
	@Test
	public void Should_DeleteSuccess_When_DeleteOneHistory() throws SQLException, DaoCheckException {
		// Given
		initialSql.createHistoryData();

		// When
		boolean result = historyDao.delete(1);
		
		// Then
		assertTrue(result);
		HistoryObject history = historyDao.get(1);
		assertNull(history);
	}
	
	@Test
	public void Should_GetExpectHistories_When_QueryByIssueIdAndType() throws SQLException, DaoCheckException {
		// Given
		final long ISSUE_ID = 11;
		initialSql.createHistoryData();
		
		// When
		List<HistoryObject> histories = historyDao.getByIssue(ISSUE_ID, IssueType.TASK);

		// Then
		assertEquals(3, histories.size());
		assertEquals(HistoryType.CREATE_TASK, histories.get(0).getHistoryType());
		assertEquals(HistoryType.ESTIMATION, histories.get(1).getHistoryType());
		assertEquals("13", histories.get(1).getNewValue());
		assertEquals(HistoryType.ACTUAL, histories.get(2).getHistoryType());
		assertEquals("13", histories.get(2).getNewValue());
		
		// When
		List<HistoryObject> notExistHistories = historyDao.getByIssue(ISSUE_ID, IssueType.STORY); 
		
		// Then
		assertEquals(0, notExistHistories.size());
	}

	@Test
	public void Should_GetEmptyHistory_When_DeleteByIssue() throws SQLException, DaoCheckException {
		// Given
		final long ISSUE_ID = 11;
		initialSql.createHistoryData();

		// When
		boolean result = historyDao.deleteByIssue(ISSUE_ID, IssueType.TASK);
		
		// Then
		assertTrue(result);
		List<HistoryObject> histories = historyDao.getByIssue(ISSUE_ID, IssueType.TASK);
		assertEquals(0, histories.size());
	}
}
