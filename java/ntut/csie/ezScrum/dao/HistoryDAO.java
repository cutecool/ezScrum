package ntut.csie.ezScrum.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ntut.csie.ezScrum.issue.sql.service.core.IQueryValueSet;
import ntut.csie.ezScrum.issue.sql.service.internal.MySQLQuerySet;
import ntut.csie.ezScrum.web.dataObject.HistoryObject;
import ntut.csie.ezScrum.web.databaseEnum.HistoryFieldConsts;
import ntut.csie.ezScrum.web.databaseEnum.IssueType;

public class HistoryDAO extends AbstractDao<HistoryObject, HistoryObject> {

	private static Logger logger = LoggerFactory.getLogger(HistoryDAO.class);
	private static HistoryDAO sInstance = null;
	
	public static HistoryDAO getInstance() {
		if (sInstance == null) {
			sInstance = new HistoryDAO();
		}
		return sInstance;
	}

	@Override
	public long create(HistoryObject historyInfo) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(HistoryFieldConsts.TABLE_NAME);
		valueSet.addInsertValue(HistoryFieldConsts.ISSUE_ID, historyInfo.getIssueId());
		valueSet.addInsertValue(HistoryFieldConsts.ISSUE_TYPE,
				historyInfo.getIssueType().getIndex());
		valueSet.addInsertValue(HistoryFieldConsts.HISTORY_TYPE,
				historyInfo.getHistoryType());
		valueSet.addInsertValue(HistoryFieldConsts.PROJECT_ID, historyInfo.getOldValue());
		valueSet.addInsertValue(HistoryFieldConsts.NEW_VALUE, historyInfo.getNewValue());
		valueSet.addInsertValue(HistoryFieldConsts.CREATE_TIME,
				historyInfo.getCreateTime());
		String query = valueSet.getInsertQuery();

		return mControl.executeInsert(query);
	}

	@Override
	public HistoryObject get(long id) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(HistoryFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(HistoryFieldConsts.ID, id);
		String query = valueSet.getSelectQuery();

		ResultSet result = mControl.executeQuery(query);

		HistoryObject history = null;
		try {
			if (result.next()) {
				history = convert(result);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return history;
	}

	@Override
	public boolean update(HistoryObject object) {
		return false;
	}

	@Override
	public boolean delete(long id) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(HistoryFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(HistoryFieldConsts.ID, id);
		String query = valueSet.getDeleteQuery();
		return mControl.execute(query);
	}

	public List<HistoryObject> getHistoriesByIssue(long issueId, IssueType issueType) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(HistoryFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(HistoryFieldConsts.ISSUE_ID, issueId);
		valueSet.addEqualCondition(HistoryFieldConsts.ISSUE_TYPE, issueType.getIndex());
		valueSet.setOrderBy(HistoryFieldConsts.CREATE_TIME, MySQLQuerySet.ASC_ORDER);
		String query = valueSet.getSelectQuery();
		
		List<HistoryObject> histories = new ArrayList<>();
		try (ResultSet result = mControl.executeQuery(query)) {
			while (result.next()) {
				histories.add(convert(result));
			}
		} catch (SQLException ex) {
			logger.error("ex: {}", ex.getMessage(), ex);
		}
		return histories;
	}
	
	public boolean deleteByIssue(long issueId, IssueType issueType) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(HistoryFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(HistoryFieldConsts.ISSUE_ID, issueId);
		valueSet.addEqualCondition(HistoryFieldConsts.ISSUE_TYPE, issueType.getIndex());
		String query = valueSet.getDeleteQuery();
		return mControl.execute(query);
	}

	private HistoryObject convert(ResultSet result) throws SQLException {
		HistoryObject history = new HistoryObject();
		history.setId(result.getLong(HistoryFieldConsts.ID))
				.setIssueId(result.getLong(HistoryFieldConsts.ISSUE_ID))
				.setUserId(result.getLong(HistoryFieldConsts.USER_ID))
				.setFieldName(result.getString(HistoryFieldConsts.FIELD_NAME))
				.setNewValue(result.getString(HistoryFieldConsts.NEW_VALUE))
				.setIssueType(IssueType.getTypeByIndex(result.getInt(HistoryFieldConsts.ISSUE_TYPE)))
				.setHistoryType(result.getInt(HistoryFieldConsts.HISTORY_TYPE))
				.setProjectId(result.getLong(HistoryFieldConsts.PROJECT_ID))
				.setCreateTime(result.getLong(HistoryFieldConsts.CREATE_TIME));
		return history;
	}
}
