package ntut.csie.ezScrum.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ntut.csie.ezScrum.issue.sql.service.core.IQueryValueSet;
import ntut.csie.ezScrum.issue.sql.service.internal.MySQLQuerySet;
import ntut.csie.ezScrum.web.dataObject.SerialNumberObject;
import ntut.csie.ezScrum.web.dataObject.TaskObject;
import ntut.csie.ezScrum.web.databaseEnum.IssuePartnerRelationEnum;
import ntut.csie.ezScrum.web.databaseEnum.IssueTypeEnum;
import ntut.csie.ezScrum.web.databaseEnum.TaskFieldConsts;

public class TaskDAO extends AbstractDao<TaskObject, TaskObject> {

	private static Logger logger = LoggerFactory.getLogger(TaskDAO.class);
	private static TaskDAO sInstance = null;

	public static TaskDAO getInstance() {
		if (sInstance == null) {
			sInstance = new TaskDAO();
		}
		return sInstance;
	}

	@Override
	public long create(TaskObject task) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		long currentTime = System.currentTimeMillis();
		SerialNumberObject serialNumber = SerialNumberDAO.getInstance().get(
				task.getProjectId());

		long taskId = serialNumber.getTaskId() + 1;
		valueSet.addTableName(TaskFieldConsts.TABLE_NAME);
		valueSet.addInsertValue(TaskFieldConsts.TASK_ID, taskId);
		valueSet.addInsertValue(TaskFieldConsts.NAME, task.getName());
		valueSet.addInsertValue(TaskFieldConsts.HANDLER, task.getHandlerId());
		valueSet.addInsertValue(TaskFieldConsts.ESTIMATION, task.getEstimate());
		valueSet.addInsertValue(TaskFieldConsts.REMAIN, task.getRemains());
		valueSet.addInsertValue(TaskFieldConsts.ACTUAL, task.getActual());
		valueSet.addInsertValue(TaskFieldConsts.NOTES, task.getNotes());
		valueSet.addInsertValue(TaskFieldConsts.STATUS, task.getStatus());
		valueSet.addInsertValue(TaskFieldConsts.PROJECT_ID, task.getProjectId());
		valueSet.addInsertValue(TaskFieldConsts.STORY_ID, task.getStoryId());
		if (task.getCreateTime() > 0) {
			valueSet.addInsertValue(TaskFieldConsts.CREATE_TIME, task.getCreateTime());
			valueSet.addInsertValue(TaskFieldConsts.UPDATE_TIME, task.getCreateTime());
		} else {
			valueSet.addInsertValue(TaskFieldConsts.CREATE_TIME, currentTime);
			valueSet.addInsertValue(TaskFieldConsts.UPDATE_TIME, currentTime);
		}
		String query = valueSet.getInsertQuery();
		long id = mControl.executeInsert(query);

		serialNumber.setTaskId(taskId);
		serialNumber.save();

		return id;
	}

	@Override
	public TaskObject get(long id) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(TaskFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(TaskFieldConsts.ID, id);
		String query = valueSet.getSelectQuery();

		ResultSet result = mControl.executeQuery(query);

		TaskObject task = null;
		try {
			if (result.next()) {
				task = convert(result);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			closeResultSet(result);
		}
		return task;
	}

	@Override
	public boolean update(TaskObject task) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(TaskFieldConsts.TABLE_NAME);
		valueSet.addInsertValue(TaskFieldConsts.NAME, task.getName());
		valueSet.addInsertValue(TaskFieldConsts.HANDLER, task.getHandlerId());
		valueSet.addInsertValue(TaskFieldConsts.ESTIMATION, task.getEstimate());
		valueSet.addInsertValue(TaskFieldConsts.REMAIN, task.getRemains());
		valueSet.addInsertValue(TaskFieldConsts.ACTUAL, task.getActual());
		valueSet.addInsertValue(TaskFieldConsts.NOTES, task.getNotes());
		valueSet.addInsertValue(TaskFieldConsts.STATUS, task.getStatus());
		valueSet.addInsertValue(TaskFieldConsts.STORY_ID, task.getStoryId());
		valueSet.addInsertValue(TaskFieldConsts.UPDATE_TIME, task.getUpdateTime());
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

	public List<TaskObject> getTasksByStoryId(long storyId) {
		List<TaskObject> tasks = new ArrayList<>();
		
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(TaskFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(TaskFieldConsts.STORY_ID, storyId);
		String query = valueSet.getSelectQuery();
		loggerQuerySql(query);
		
		try (ResultSet result = mControl.executeQuery(query)) {
			while (result.next()) {
				tasks.add(convert(result));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return tasks;
	}

	/**
	 * Get the tasks which do not have story id.
	 * 
	 * @param projectId
	 * @return All tasks which no parent in this project
	 */
	public List<TaskObject> getTasksWithNoParent(long projectId) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(TaskFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(TaskFieldConsts.STORY_ID, TaskObject.NO_PARENT);
		valueSet.addEqualCondition(TaskFieldConsts.PROJECT_ID, projectId);
		String query = valueSet.getSelectQuery();
		ResultSet result = mControl.executeQuery(query);

		ArrayList<TaskObject> tasks = new ArrayList<>();
		try {
			while (result.next()) {
				tasks.add(convert(result));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			closeResultSet(result);
		}
		
		return tasks;
	}

	public List<Long> getPartnersId(long taskId) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(IssuePartnerRelationEnum.TABLE_NAME);
		valueSet.addEqualCondition(IssuePartnerRelationEnum.ISSUE_ID,
				Long.toString(taskId));
		valueSet.addEqualCondition(IssuePartnerRelationEnum.ISSUE_TYPE,
				IssueTypeEnum.TYPE_TASK);
		valueSet.setOrderBy(IssuePartnerRelationEnum.ID, IQueryValueSet.ASC_ORDER);
		String query = valueSet.getSelectQuery();

		ArrayList<Long> partnersId = new ArrayList<>();
		ResultSet result = mControl.executeQuery(query);
		try {
			while (result.next()) {
				partnersId.add(result
						.getLong(IssuePartnerRelationEnum.ACCOUNT_ID));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			closeResultSet(result);
		}
		return partnersId;
	}

	public long addPartner(long taskId, long partnerId) {
		long id = -1;
		if (!partnerExists(taskId, partnerId)) {
			IQueryValueSet valueSet = new MySQLQuerySet();
			valueSet.addTableName(IssuePartnerRelationEnum.TABLE_NAME);
			valueSet.addInsertValue(IssuePartnerRelationEnum.ISSUE_ID, taskId);
			valueSet.addInsertValue(IssuePartnerRelationEnum.ACCOUNT_ID,
					partnerId);
			valueSet.addInsertValue(IssuePartnerRelationEnum.ISSUE_TYPE,
					IssueTypeEnum.TYPE_TASK);
			String query = valueSet.getInsertQuery();
			id = mControl.executeInsert(query);
		}

		return id;
	}
	
	public boolean removePartner(long taskId, long partnerId) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(IssuePartnerRelationEnum.TABLE_NAME);
		valueSet.addEqualCondition(IssuePartnerRelationEnum.ISSUE_ID, taskId);
		valueSet.addEqualCondition(IssuePartnerRelationEnum.ACCOUNT_ID, partnerId);
		valueSet.addEqualCondition(IssuePartnerRelationEnum.ISSUE_TYPE, IssueTypeEnum.TYPE_TASK);
		String query = valueSet.getDeleteQuery();
		return mControl.executeUpdate(query);
	}

	public boolean partnerExists(long taskId, long partnerId) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(IssuePartnerRelationEnum.TABLE_NAME);
		valueSet.addEqualCondition(IssuePartnerRelationEnum.ISSUE_TYPE,
				IssueTypeEnum.TYPE_TASK);
		valueSet.addEqualCondition(IssuePartnerRelationEnum.ISSUE_ID, taskId);
		valueSet.addEqualCondition(IssuePartnerRelationEnum.ACCOUNT_ID,
				partnerId);
		String query = valueSet.getSelectQuery();

		int size = 0;
		ResultSet result = mControl.executeQuery(query);
		try {
			while (result.next()) {
				size++;
			}
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			closeResultSet(result);
		}
		return size > 0;
	}

	public static TaskObject convert(ResultSet result) throws SQLException {
		TaskObject task = new TaskObject(result.getLong(TaskFieldConsts.ID),
				result.getLong(TaskFieldConsts.TASK_ID),
				result.getLong(TaskFieldConsts.PROJECT_ID));
		task.setName(result.getString(TaskFieldConsts.NAME))
				.setHandlerId(result.getLong(TaskFieldConsts.HANDLER))
				.setEstimate(result.getInt(TaskFieldConsts.ESTIMATION))
				.setRemains(result.getInt(TaskFieldConsts.REMAIN))
				.setActual(result.getInt(TaskFieldConsts.ACTUAL))
				.setStatus(convertStatus(result.getString(TaskFieldConsts.STATUS)))
				.setNotes(result.getString(TaskFieldConsts.NOTES))
				.setStoryId(result.getLong(TaskFieldConsts.STORY_ID))
				.setCreateTime(result.getLong(TaskFieldConsts.CREATE_TIME))
				.setUpdateTime(result.getLong(TaskFieldConsts.UPDATE_TIME));
		return task;
	}
	
	private static int convertStatus(String statusStr) {
		try {
			return Integer.valueOf(statusStr);
		} catch (NumberFormatException ex) {
			return 0;
		}
	}
	
	private void loggerQuerySql(String sql) {
		if (logger.isTraceEnabled()) {
			logger.debug("query: {}", sql);
		}
	}
}
