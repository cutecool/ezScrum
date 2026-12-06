package ntut.csie.ezScrum.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import ntut.csie.ezScrum.dao.consts.IssuePartnerRelationConsts;
import ntut.csie.ezScrum.dao.consts.UnplannedFieldConsts;
import ntut.csie.ezScrum.dao.enums.IssueType;
import ntut.csie.ezScrum.dao.enums.UnplannedStatus;
import ntut.csie.ezScrum.dao.exception.DaoCheckException;
import ntut.csie.ezScrum.dao.vo.UnplannedObject;
import ntut.csie.ezScrum.issue.sql.service.core.IQueryValueSet;
import ntut.csie.ezScrum.issue.sql.service.internal.MySQLQuerySet;

public class UnplannedDao extends AbstractDao<UnplannedObject, UnplannedObject> {

	private static UnplannedDao sInstance = null;
	
	public static UnplannedDao getInstance() {
		if (sInstance == null) {
			sInstance = new UnplannedDao();
		}
		return sInstance;
	}
	
	@Override
    public long create(UnplannedObject unplanned) throws DaoCheckException {
		long currentTime = System.currentTimeMillis();
		long unplannedId = SequenceDao.getInstance().increaseIssueId(unplanned.getProjectObjectId());

		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(UnplannedFieldConsts.TABLE_NAME);
		valueSet.addInsertValue(UnplannedFieldConsts.UNPLANNED_ID, unplannedId);
		valueSet.addInsertValue(UnplannedFieldConsts.NAME, unplanned.getName());
		valueSet.addInsertValue(UnplannedFieldConsts.HANDLER_ID, Math.max(0L, unplanned.getHandlerId()));
		valueSet.addInsertValue(UnplannedFieldConsts.ESTIMATION, unplanned.getEstimation());
		valueSet.addInsertValue(UnplannedFieldConsts.ACTUAL, unplanned.getActual());
		valueSet.addInsertValue(UnplannedFieldConsts.NOTES, unplanned.getNotes() != null ? unplanned.getNotes() : "");
		UnplannedStatus status = unplanned.getStatus() != null ? unplanned.getStatus() : UnplannedStatus.NEW;
		valueSet.addInsertValue(UnplannedFieldConsts.STATUS, status.getName());
		valueSet.addInsertValue(UnplannedFieldConsts.PROJECT_ID, unplanned.getProjectObjectId());
		valueSet.addInsertValue(UnplannedFieldConsts.SPRINT_ID, Math.max(0L, unplanned.getSprintObjectId()));
		valueSet.addInsertValue(UnplannedFieldConsts.CREATE_TIME, currentTime);
		valueSet.addInsertValue(UnplannedFieldConsts.UPDATE_TIME, currentTime);
		
		return executeInsert(valueSet.getPreparedInsertQuery());
    }

	@Override
    public UnplannedObject get(long id) throws DaoCheckException {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(UnplannedFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(UnplannedFieldConsts.ID, id);

		return executeQuery(valueSet.getPreparedSelectQuery(), result -> {
			if (result.next()) {
				return convert(result);
			}
			return null;
		});
    }

	@Override
    public boolean update(UnplannedObject unplanned) {
		long updateTime = System.currentTimeMillis();
		
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(UnplannedFieldConsts.TABLE_NAME);
		valueSet.addInsertValue(UnplannedFieldConsts.NAME, unplanned.getName());
		valueSet.addInsertValue(UnplannedFieldConsts.HANDLER_ID, Math.max(0L, unplanned.getHandlerId()));
		valueSet.addInsertValue(UnplannedFieldConsts.ESTIMATION, unplanned.getEstimation());
		valueSet.addInsertValue(UnplannedFieldConsts.ACTUAL, unplanned.getActual());
		valueSet.addInsertValue(UnplannedFieldConsts.NOTES, unplanned.getNotes() != null ? unplanned.getNotes() : "");
		UnplannedStatus status = unplanned.getStatus() != null ? unplanned.getStatus() : UnplannedStatus.NEW;
		valueSet.addInsertValue(UnplannedFieldConsts.STATUS, status.getName());
		valueSet.addInsertValue(UnplannedFieldConsts.SPRINT_ID, Math.max(0L, unplanned.getSprintObjectId()));
		valueSet.addInsertValue(UnplannedFieldConsts.UPDATE_TIME, updateTime);
		valueSet.addEqualCondition(UnplannedFieldConsts.ID, unplanned.getObjectId());

		return executeUpdateSafe(valueSet.getPreparedUpdateQuery());
    }

	@Override
    public boolean delete(long id) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(UnplannedFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(UnplannedFieldConsts.ID, id);
		
		return executeUpdateSafe(valueSet.getPreparedDeleteQuery());
    }

	public List<UnplannedObject> getUnplannedBySprintId(long sprintUniqueId) throws DaoCheckException {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(UnplannedFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(UnplannedFieldConsts.SPRINT_ID, sprintUniqueId);
		
		return executeQuery(valueSet.getPreparedSelectQuery(), result -> {
			List<UnplannedObject> unplanneds = new ArrayList<>();
			while (result.next()) {
				unplanneds.add(convert(result));
			}
			return unplanneds;
		});
	}
	
	public List<UnplannedObject> getUnplannedsInProject(long projectId) throws DaoCheckException {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(UnplannedFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(UnplannedFieldConsts.PROJECT_ID, projectId);
		
		return executeQuery(valueSet.getPreparedSelectQuery(), result -> {
			ArrayList<UnplannedObject> unplanneds = new ArrayList<>();
			while (result.next()) {
				unplanneds.add(convert(result));
			}
			return unplanneds;
		});
	}
	
	public List<Long> getPartnersIdOfUnplanned(long id) throws DaoCheckException {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(IssuePartnerRelationConsts.TABLE_NAME);
		valueSet.addEqualCondition(IssuePartnerRelationConsts.ISSUE_ID, id);
		valueSet.addEqualCondition(IssuePartnerRelationConsts.ISSUE_TYPE, IssueType.UNPLANNED.getIndex());
		valueSet.setOrderBy(IssuePartnerRelationConsts.ID, IQueryValueSet.ASC_ORDER);

		return executeQuery(valueSet.getPreparedSelectQuery(), result -> {
			List<Long> partnersId = new ArrayList<>();
			while (result.next()) {
				partnersId.add(result.getLong(IssuePartnerRelationConsts.ACCOUNT_ID));
			}
			return partnersId;
		});
	}
	
	public long addPartner(long unplannedId, long partnerId, long projectId) throws DaoCheckException {
		long id = -1;
		if (!partnerExists(unplannedId, partnerId, projectId)) {
			IQueryValueSet valueSet = new MySQLQuerySet();
			valueSet.addTableName(IssuePartnerRelationConsts.TABLE_NAME);
			valueSet.addInsertValue(IssuePartnerRelationConsts.ISSUE_ID, unplannedId);
			valueSet.addInsertValue(IssuePartnerRelationConsts.ACCOUNT_ID, partnerId);
			valueSet.addInsertValue(IssuePartnerRelationConsts.PROJECT_ID, projectId);
			valueSet.addInsertValue(IssuePartnerRelationConsts.ISSUE_TYPE, IssueType.UNPLANNED.getIndex());
			
			id = executeInsert(valueSet.getPreparedInsertQuery());
		}

		return id;
	}
	
	public boolean removePartner(long unplannedId, long partnerId) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(IssuePartnerRelationConsts.TABLE_NAME);
		valueSet.addEqualCondition(IssuePartnerRelationConsts.ISSUE_ID, unplannedId);
		valueSet.addEqualCondition(IssuePartnerRelationConsts.ACCOUNT_ID, partnerId);
		valueSet.addEqualCondition(IssuePartnerRelationConsts.ISSUE_TYPE, IssueType.UNPLANNED.getIndex());
		return executeUpdateSafe(valueSet.getPreparedDeleteQuery());
	}

	public boolean partnerExists(long unplannedId, long partnerId, long projectId) throws DaoCheckException {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(IssuePartnerRelationConsts.TABLE_NAME);
		valueSet.addEqualCondition(IssuePartnerRelationConsts.ISSUE_TYPE, IssueType.UNPLANNED.getIndex());
		valueSet.addEqualCondition(IssuePartnerRelationConsts.ISSUE_ID, unplannedId);
		valueSet.addEqualCondition(IssuePartnerRelationConsts.ACCOUNT_ID, partnerId);
		valueSet.addEqualCondition(IssuePartnerRelationConsts.PROJECT_ID, projectId);

		return executeQuery(valueSet.getPreparedSelectQuery(), result -> result.next());
	}
	
	private UnplannedObject convert(ResultSet result) throws SQLException {
		UnplannedObject unplanned = new UnplannedObject();
		
		UnplannedStatus status = UnplannedStatus.parse(result.getString(UnplannedFieldConsts.STATUS));
		unplanned.setObjectId(result.getLong(UnplannedFieldConsts.ID))
				.setViewId(result.getLong(UnplannedFieldConsts.UNPLANNED_ID))
				.setProjectObjectId(result.getLong(UnplannedFieldConsts.PROJECT_ID))
				.setName(result.getString(UnplannedFieldConsts.NAME))
				.setHandlerId(result.getLong(UnplannedFieldConsts.HANDLER_ID))
				.setEstimation(result.getInt(UnplannedFieldConsts.ESTIMATION))
				.setActual(result.getInt(UnplannedFieldConsts.ACTUAL))
				.setStatus(status)
				.setNotes(result.getString(UnplannedFieldConsts.NOTES))
				.setSprintObjectId(result.getLong(UnplannedFieldConsts.SPRINT_ID))
				.setCreateTime(result.getLong(UnplannedFieldConsts.CREATE_TIME))
				.setUpdateTime(result.getLong(UnplannedFieldConsts.UPDATE_TIME));
		return unplanned;
	}
}
