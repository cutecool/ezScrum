package ntut.csie.ezScrum.dao;

import java.math.BigInteger;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import ntut.csie.ezScrum.dao.consts.IssuePartnerRelationConsts;
import ntut.csie.ezScrum.dao.consts.TaskFieldConsts;
import ntut.csie.ezScrum.dao.enums.IssueType;
import ntut.csie.ezScrum.dao.enums.TaskStatus;
import ntut.csie.ezScrum.dao.exception.DaoCheckException;
import ntut.csie.ezScrum.dao.vo.TaskObject;
import ntut.csie.ezScrum.issue.sql.service.core.IQueryValueSet;
import ntut.csie.ezScrum.issue.sql.service.internal.MySQLQuerySet;

public class TaskDao extends AbstractDao<TaskObject, TaskObject> {

	private static TaskDao sInstance = null;

	public static TaskDao getInstance() {
		if (sInstance == null) {
			sInstance = new TaskDao();
		}
		return sInstance;
	}

	@Override
	public long create(TaskObject task) throws DaoCheckException {
		long currentTime = System.currentTimeMillis();
		long taskId = SequenceDao.getInstance().increaseIssueId(task.getProjectId());

		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(TaskFieldConsts.TABLE_NAME);
		valueSet.addInsertValue(TaskFieldConsts.TASK_ID, taskId);
		valueSet.addInsertValue(TaskFieldConsts.NAME, task.getName());
		valueSet.addInsertValue(TaskFieldConsts.HANDLER, task.getHandlerId() > 0 ? task.getHandlerId() : null);
		valueSet.addInsertValue(TaskFieldConsts.ESTIMATION, task.getEstimate());
		valueSet.addInsertValue(TaskFieldConsts.REMAIN, task.getRemains());
		valueSet.addInsertValue(TaskFieldConsts.ACTUAL, task.getActual());
		valueSet.addInsertValue(TaskFieldConsts.NOTES, task.getNotes());
		TaskStatus status = task.getStatus() != null ? task.getStatus() : TaskStatus.UNCHECK;
		valueSet.addInsertValue(TaskFieldConsts.STATUS, status.getName());
		valueSet.addInsertValue(TaskFieldConsts.PROJECT_ID, task.getProjectId());
		valueSet.addInsertValue(TaskFieldConsts.STORY_ID, task.getStoryId());
		valueSet.addInsertValue(TaskFieldConsts.CREATE_TIME, currentTime);
		valueSet.addInsertValue(TaskFieldConsts.UPDATE_TIME, currentTime);
		
		String query = valueSet.getInsertQuery();
		return mControl.executeInsert(query);
	}

	@Override
	public TaskObject get(long id) throws DaoCheckException {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(TaskFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(TaskFieldConsts.ID, id);

		String query = valueSet.getSelectQuery();
		TaskObject task = null;
		try (ResultSet result = mControl.executeQuery(query)) {
			if (result.next()) {
				task = convert(result);
			}
		} catch (SQLException ex) {
			throw new DaoCheckException(ex);
		}
		return task;
	}

	@Override
	public boolean update(TaskObject task) {
		long updateTime = System.currentTimeMillis();
		
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(TaskFieldConsts.TABLE_NAME);
		valueSet.addInsertValue(TaskFieldConsts.NAME, task.getName());
		valueSet.addInsertValue(TaskFieldConsts.HANDLER, task.getHandlerId() > 0 ? task.getHandlerId() : null);
		valueSet.addInsertValue(TaskFieldConsts.ESTIMATION, task.getEstimate());
		valueSet.addInsertValue(TaskFieldConsts.REMAIN, task.getRemains());
		valueSet.addInsertValue(TaskFieldConsts.ACTUAL, task.getActual());
		valueSet.addInsertValue(TaskFieldConsts.NOTES, task.getNotes());
		TaskStatus status = task.getStatus() != null ? task.getStatus() : TaskStatus.UNCHECK;
		valueSet.addInsertValue(TaskFieldConsts.STATUS, status.getName());
		valueSet.addInsertValue(TaskFieldConsts.STORY_ID, task.getStoryId());
		valueSet.addInsertValue(TaskFieldConsts.UPDATE_TIME, updateTime);
		valueSet.addEqualCondition(TaskFieldConsts.ID, task.getId());

		String query = valueSet.getUpdateQuery();
		return mControl.executeUpdate(query);
	}

	@Override
	public boolean delete(long id) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(TaskFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(TaskFieldConsts.ID, id);
		
		String query = valueSet.getDeleteQuery();
		return mControl.executeUpdate(query);
	}

	public List<TaskObject> getTasksByStoryId(long id) throws DaoCheckException {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(TaskFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(TaskFieldConsts.STORY_ID, id);
		
		String query = valueSet.getSelectQuery();
		List<TaskObject> tasks = new ArrayList<>();
		try (ResultSet result = mControl.executeQuery(query)) {
			while (result.next()) {
				tasks.add(convert(result));
			}
		} catch (SQLException ex) {
			throw new DaoCheckException(ex);
		}
		return tasks;
	}
	
	public List<TaskObject> getTasksWithoutStory(long projectId) throws DaoCheckException {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(TaskFieldConsts.TABLE_NAME);
		valueSet.addNullCondition(TaskFieldConsts.STORY_ID);
		valueSet.addEqualCondition(TaskFieldConsts.PROJECT_ID, projectId);

		String query = valueSet.getSelectQuery();
		List<TaskObject> tasks = new ArrayList<>();
		try (ResultSet result = mControl.executeQuery(query)) {
			while (result.next()) {
				tasks.add(convert(result));
			}
		} catch (SQLException ex) {
			throw new DaoCheckException(ex);
		}
		
		return tasks;
	}

	public List<Long> getPartnersIdOfTask(long id) throws DaoCheckException {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(IssuePartnerRelationConsts.TABLE_NAME);
		valueSet.addEqualCondition(IssuePartnerRelationConsts.ISSUE_ID, id);
		valueSet.addEqualCondition(IssuePartnerRelationConsts.ISSUE_TYPE, IssueType.TASK.getIndex());
		valueSet.setOrderBy(IssuePartnerRelationConsts.ID, IQueryValueSet.ASC_ORDER);

		String query = valueSet.getSelectQuery();
		List<Long> partnersId = new ArrayList<>();
		try (ResultSet result = mControl.executeQuery(query)) {
			while (result.next()) {
				partnersId.add(result.getLong(IssuePartnerRelationConsts.ACCOUNT_ID));
			}
		} catch (SQLException ex) {
			throw new DaoCheckException(ex);
		}
		return partnersId;
	}

	public long addPartner(long taskId, long partnerId, long projectId) throws DaoCheckException {
		long id = -1;
		if (!partnerExists(taskId, partnerId, projectId)) {
			IQueryValueSet valueSet = new MySQLQuerySet();
			valueSet.addTableName(IssuePartnerRelationConsts.TABLE_NAME);
			valueSet.addInsertValue(IssuePartnerRelationConsts.ISSUE_ID, taskId);
			valueSet.addInsertValue(IssuePartnerRelationConsts.ACCOUNT_ID, partnerId);
			valueSet.addInsertValue(IssuePartnerRelationConsts.PROJECT_ID, projectId);
			valueSet.addInsertValue(IssuePartnerRelationConsts.ISSUE_TYPE, IssueType.TASK.getIndex());
			
			String query = valueSet.getInsertQuery();
			id = mControl.executeInsert(query);
		}

		return id;
	}
	
	public boolean removePartner(long taskId, long partnerId) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(IssuePartnerRelationConsts.TABLE_NAME);
		valueSet.addEqualCondition(IssuePartnerRelationConsts.ISSUE_ID, taskId);
		valueSet.addEqualCondition(IssuePartnerRelationConsts.ACCOUNT_ID, partnerId);
		valueSet.addEqualCondition(IssuePartnerRelationConsts.ISSUE_TYPE, IssueType.TASK.getIndex());
		
		String query = valueSet.getDeleteQuery();
		return mControl.executeUpdate(query);
	}

	public boolean partnerExists(long taskId, long partnerId, long projectId) throws DaoCheckException {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(IssuePartnerRelationConsts.TABLE_NAME);
		valueSet.addEqualCondition(IssuePartnerRelationConsts.ISSUE_TYPE, IssueType.TASK.getIndex());
		valueSet.addEqualCondition(IssuePartnerRelationConsts.ISSUE_ID, taskId);
		valueSet.addEqualCondition(IssuePartnerRelationConsts.ACCOUNT_ID, partnerId);
		valueSet.addEqualCondition(IssuePartnerRelationConsts.PROJECT_ID, projectId);

		String query = valueSet.getSelectQuery();
		int size = 0;
		try (ResultSet result = mControl.executeQuery(query)) {
			while (result.next()) {
				size++;
			}
		} catch (SQLException ex) {
			throw new DaoCheckException(ex);
		}
		return size > 0;
	}

	private TaskObject convert(ResultSet result) throws SQLException {
		TaskObject task = new TaskObject();
		task.setId(result.getLong(TaskFieldConsts.ID))
			.setTaskId(result.getLong(TaskFieldConsts.TASK_ID))
			.setProjectId(result.getLong(TaskFieldConsts.PROJECT_ID))
			.setName(result.getString(TaskFieldConsts.NAME))
			.setHandlerId(result.getLong(TaskFieldConsts.HANDLER))
			.setEstimate(result.getDouble(TaskFieldConsts.ESTIMATION))
			.setRemains(result.getDouble(TaskFieldConsts.REMAIN))
			.setActual(result.getDouble(TaskFieldConsts.ACTUAL))
			.setStatus(TaskStatus.parse(result.getString(TaskFieldConsts.STATUS)))
			.setNotes(result.getString(TaskFieldConsts.NOTES))
			.setStoryId(toLong((BigInteger)result.getObject(TaskFieldConsts.STORY_ID)))
			.setCreateTime(result.getLong(TaskFieldConsts.CREATE_TIME))
			.setUpdateTime(result.getLong(TaskFieldConsts.UPDATE_TIME));
		return task;
	}
}
