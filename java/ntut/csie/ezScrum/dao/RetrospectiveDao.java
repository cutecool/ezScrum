package ntut.csie.ezScrum.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import ntut.csie.ezScrum.dao.consts.RetrospectiveFieldConsts;
import ntut.csie.ezScrum.dao.exception.DaoCheckException;
import ntut.csie.ezScrum.dao.vo.RetrospectiveObject;
import ntut.csie.ezScrum.issue.sql.service.core.IQueryValueSet;
import ntut.csie.ezScrum.issue.sql.service.internal.MySQLQuerySet;

public class RetrospectiveDao extends
		AbstractDao<RetrospectiveObject, RetrospectiveObject> {

	private static RetrospectiveDao sInstance = null;

	public static RetrospectiveDao getInstance() {
		if (sInstance == null) {
			sInstance = new RetrospectiveDao();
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

		return executeInsert(valueSet.getPreparedInsertQuery());
	}

	@Override
	public RetrospectiveObject get(long id) throws DaoCheckException {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(RetrospectiveFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(RetrospectiveFieldConsts.ID, id);

		return executeQuery(valueSet.getPreparedSelectQuery(), result -> {
			if (result.next()) {
				return convert(result);
			}
			return null;
		});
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

		return executeUpdateSafe(valueSet.getPreparedUpdateQuery());
	}

	@Override
	public boolean delete(long id) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(RetrospectiveFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(RetrospectiveFieldConsts.ID, id);

		return executeUpdateSafe(valueSet.getPreparedDeleteQuery());
	}
	
	public List<RetrospectiveObject> getRetrospectivesBySprintId(long sprintId) throws DaoCheckException {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(RetrospectiveFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(RetrospectiveFieldConsts.SPRINT_ID, sprintId);
		
		return executeQuery(valueSet.getPreparedSelectQuery(), result -> {
			List<RetrospectiveObject> retrospectives = new ArrayList<>();
			while (result.next()) {
				retrospectives.add(convert(result));
			}
			return retrospectives;
		});
	}

	public List<RetrospectiveObject> getRetrospectivesByProjectId(long projectId) throws DaoCheckException {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(RetrospectiveFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(RetrospectiveFieldConsts.PROJECT_ID, projectId);
		valueSet.setOrderBy(RetrospectiveFieldConsts.SPRINT_ID, IQueryValueSet.DESC_ORDER);

		return executeQuery(valueSet.getPreparedSelectQuery(), result -> {
			List<RetrospectiveObject> retrospectives = new ArrayList<>();
			while (result.next()) {
				retrospectives.add(convert(result));
			}
			return retrospectives;
		});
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
