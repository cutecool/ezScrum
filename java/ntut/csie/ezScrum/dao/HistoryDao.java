package ntut.csie.ezScrum.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import ntut.csie.ezScrum.dao.consts.HistoryFieldConsts;
import ntut.csie.ezScrum.dao.enums.HistoryType;
import ntut.csie.ezScrum.dao.enums.IssueType;
import ntut.csie.ezScrum.dao.exception.DaoCheckException;
import ntut.csie.ezScrum.dao.vo.HistoryObject;
import ntut.csie.ezScrum.issue.sql.service.core.IQueryValueSet;
import ntut.csie.ezScrum.issue.sql.service.internal.MySQLQuerySet;

public class HistoryDao extends AbstractDao<HistoryObject, HistoryObject> {

	private static volatile HistoryDao sInstance = null;
	
	public static HistoryDao getInstance() {
		if (sInstance == null) {
			synchronized (HistoryDao.class) {
				if (sInstance == null) {
					sInstance = new HistoryDao();
				}
			}
		}
		return sInstance;
	}

	@Override
	public long create(HistoryObject historyInfo) {
		long currentTime = System.currentTimeMillis();
		
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(HistoryFieldConsts.TABLE_NAME);
		valueSet.addInsertValue(HistoryFieldConsts.ISSUE_OBJECT_ID, historyInfo.getIssueObjectId());
		valueSet.addInsertValue(HistoryFieldConsts.ISSUE_TYPE, historyInfo.getIssueType().getIndex());
		valueSet.addInsertValue(HistoryFieldConsts.HISTORY_TYPE, historyInfo.getHistoryType().getIndex());
		valueSet.addInsertValue(HistoryFieldConsts.NEW_VALUE, historyInfo.getNewValue());
		valueSet.addInsertValue(HistoryFieldConsts.PROJECT_OBJECT_ID, historyInfo.getProjectObjectId());
		valueSet.addInsertValue(HistoryFieldConsts.ACCOUNT_OBJECT_ID, historyInfo.getAccountObjectId());
		valueSet.addInsertValue(HistoryFieldConsts.CREATE_TIME, currentTime);

		return executeInsertSafe(valueSet.getPreparedInsertQuery());
	}

	@Override
	public HistoryObject get(long historyObjectId) throws DaoCheckException {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(HistoryFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(HistoryFieldConsts.OBJECT_ID, historyObjectId);

		return executeQuery(valueSet.getPreparedSelectQuery(), result -> {
			if (result.next()) {
				return convert(result);
			}
			return null;
		});
	}

	@Override
	public boolean update(HistoryObject object) {
		throw new UnsupportedOperationException();
	}

	@Override
	public boolean delete(long historyObjectId) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(HistoryFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(HistoryFieldConsts.OBJECT_ID, historyObjectId);
		
		return executeUpdateSafe(valueSet.getPreparedDeleteQuery());
	}

	public List<HistoryObject> getByIssue(long issueObjectId, IssueType issueType) throws DaoCheckException {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(HistoryFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(HistoryFieldConsts.ISSUE_OBJECT_ID, issueObjectId);
		valueSet.addEqualCondition(HistoryFieldConsts.ISSUE_TYPE, issueType.getIndex());
		valueSet.setOrderBy(HistoryFieldConsts.CREATE_TIME, IQueryValueSet.ASC_ORDER);
		
		return executeQuery(valueSet.getPreparedSelectQuery(), result -> {
			List<HistoryObject> histories = new ArrayList<>();
			while (result.next()) {
				histories.add(convert(result));
			}
			return histories;
		});
	}
	
	public boolean deleteByIssue(long issueObjectId, IssueType issueType) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(HistoryFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(HistoryFieldConsts.ISSUE_OBJECT_ID, issueObjectId);
		valueSet.addEqualCondition(HistoryFieldConsts.ISSUE_TYPE, issueType.getIndex());
		
		return executeUpdateSafe(valueSet.getPreparedDeleteQuery());
	}

	private HistoryObject convert(ResultSet result) throws SQLException {
		HistoryObject history = new HistoryObject();
		history.setObjectId(result.getLong(HistoryFieldConsts.OBJECT_ID))
				.setIssueObjectId(result.getLong(HistoryFieldConsts.ISSUE_OBJECT_ID))
				.setIssueType(IssueType.getTypeByIndex(result.getInt(HistoryFieldConsts.ISSUE_TYPE)))
				.setHistoryType(HistoryType.getTypeByIndex(result.getInt(HistoryFieldConsts.HISTORY_TYPE)))
				.setNewValue(result.getString(HistoryFieldConsts.NEW_VALUE))
				.setProjectObjectId(result.getLong(HistoryFieldConsts.PROJECT_OBJECT_ID))
				.setAccountObjectId(result.getLong(HistoryFieldConsts.ACCOUNT_OBJECT_ID))
				.setCreateTime(result.getLong(HistoryFieldConsts.CREATE_TIME));
		return history;
	}
}
