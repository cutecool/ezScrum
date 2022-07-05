package ntut.csie.ezScrum.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import ntut.csie.ezScrum.dao.exception.DaoCheckException;
import ntut.csie.ezScrum.issue.sql.service.core.IQueryValueSet;
import ntut.csie.ezScrum.issue.sql.service.internal.MySQLQuerySet;
import ntut.csie.ezScrum.web.dataObject.RetrospectiveObject;
import ntut.csie.ezScrum.web.databaseEnum.RetrospectiveFieldConsts;

public class RetrospectiveDAO extends
		AbstractDao<RetrospectiveObject, RetrospectiveObject> {

	private static RetrospectiveDAO sInstance = null;

	public static RetrospectiveDAO getInstance() {
		if (sInstance == null) {
			sInstance = new RetrospectiveDAO();
		}
		return sInstance;
	}

	@Override
	public long create(RetrospectiveObject retrospective) throws DaoCheckException {
		long currentTime = System.currentTimeMillis();
		long viewId = SequenceDao.getInstance().increaseIssueId(retrospective.getProjectId());

		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(RetrospectiveFieldConsts.TABLE_NAME);
		valueSet.addInsertValue(RetrospectiveFieldConsts.RETROSPECTIVE_ID, viewId);
		valueSet.addInsertValue(RetrospectiveFieldConsts.NAME, retrospective.getName());
		valueSet.addInsertValue(RetrospectiveFieldConsts.DESCRIPTION, retrospective.getDescription());
		valueSet.addInsertValue(RetrospectiveFieldConsts.TYPE, retrospective.getType());
		valueSet.addInsertValue(RetrospectiveFieldConsts.STATUS, retrospective.getStatus());
		valueSet.addInsertValue(RetrospectiveFieldConsts.SPRINT_ID, retrospective.getSprintId());
		valueSet.addInsertValue(RetrospectiveFieldConsts.PROJECT_ID, retrospective.getProjectId());
		valueSet.addInsertValue(RetrospectiveFieldConsts.CREATE_TIME, currentTime);
		valueSet.addInsertValue(RetrospectiveFieldConsts.UPDATE_TIME, currentTime);

		String query = valueSet.getInsertQuery();
		return mControl.executeInsert(query);
	}

	@Override
	public RetrospectiveObject get(long id) throws DaoCheckException {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(RetrospectiveFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(RetrospectiveFieldConsts.ID, id);

		String query = valueSet.getSelectQuery();
		RetrospectiveObject retrospective = null;
		try (ResultSet result = mControl.executeQuery(query)) {
			if (result.next()) {
				retrospective = convert(result);
			}
		} catch (SQLException ex) {
			throw new DaoCheckException(ex);
		}
		return retrospective;
	}

	@Override
	public boolean update(RetrospectiveObject retrospective) {
		long updateTime = System.currentTimeMillis();
		
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(RetrospectiveFieldConsts.TABLE_NAME);
		valueSet.addInsertValue(RetrospectiveFieldConsts.NAME, retrospective.getName());
		valueSet.addInsertValue(RetrospectiveFieldConsts.DESCRIPTION, retrospective.getDescription());
		valueSet.addInsertValue(RetrospectiveFieldConsts.TYPE, retrospective.getType());
		valueSet.addInsertValue(RetrospectiveFieldConsts.SPRINT_ID, retrospective.getSprintId());
		valueSet.addInsertValue(RetrospectiveFieldConsts.STATUS, retrospective.getStatus());
		valueSet.addInsertValue(RetrospectiveFieldConsts.UPDATE_TIME, updateTime);
		valueSet.addEqualCondition(RetrospectiveFieldConsts.ID, retrospective.getId());

		String query = valueSet.getUpdateQuery();
		return mControl.executeUpdate(query);
	}

	@Override
	public boolean delete(long id) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(RetrospectiveFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(RetrospectiveFieldConsts.ID, id);

		String query = valueSet.getDeleteQuery();
		return mControl.executeUpdate(query);
	}
	
	public List<RetrospectiveObject> getRetrospectivesBySprintId(long sprintId) throws DaoCheckException {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(RetrospectiveFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(RetrospectiveFieldConsts.SPRINT_ID, sprintId);
		
		String query = valueSet.getSelectQuery();
		List<RetrospectiveObject> retrospectives = new ArrayList<>();
		try (ResultSet result = mControl.executeQuery(query)) {
			while (result.next()) {
				retrospectives.add(convert(result));
			}
		} catch (SQLException ex) {
			throw new DaoCheckException(ex);
		}
		return retrospectives;
	}

	private RetrospectiveObject convert(ResultSet result) throws SQLException{
		RetrospectiveObject retrospective = new RetrospectiveObject();
		retrospective.setId(result.getLong(RetrospectiveFieldConsts.ID))
					 .setRetrospectiveId(result.getLong(RetrospectiveFieldConsts.RETROSPECTIVE_ID))
					 .setProjectId(result.getLong(RetrospectiveFieldConsts.PROJECT_ID))
					 .setName(result.getString(RetrospectiveFieldConsts.NAME))
				     .setDescription(result.getString(RetrospectiveFieldConsts.DESCRIPTION))
				     .setType(result.getString(RetrospectiveFieldConsts.TYPE))
				     .setStatus(result.getString(RetrospectiveFieldConsts.STATUS))
				     .setSprintId(result.getLong(RetrospectiveFieldConsts.SPRINT_ID))
				     .setProjectId(result.getLong(RetrospectiveFieldConsts.PROJECT_ID))
				     .setCreateTime(result.getLong(RetrospectiveFieldConsts.CREATE_TIME))
				     .setUpdateTime(result.getLong(RetrospectiveFieldConsts.UPDATE_TIME));
		return retrospective;
	}
}
