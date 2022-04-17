package ntut.csie.ezScrum.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ntut.csie.ezScrum.dao.exception.DaoCheckException;
import ntut.csie.ezScrum.issue.sql.service.core.IQueryValueSet;
import ntut.csie.ezScrum.issue.sql.service.internal.MySQLQuerySet;
import ntut.csie.ezScrum.util.DateUtil;
import ntut.csie.ezScrum.web.dataObject.SerialNumberObject;
import ntut.csie.ezScrum.web.dataObject.SprintObject;
import ntut.csie.ezScrum.web.databaseEnum.SprintFieldConsts;

public class SprintDAO extends AbstractDAO<SprintObject, SprintObject> {

	private static Logger logger = LoggerFactory.getLogger(SprintDAO.class);
	private static SprintDAO sInstance = null;

	public static SprintDAO getInstance() {
		if (sInstance == null) {
			sInstance = new SprintDAO();
		}
		return sInstance;
	}

	@Override
	public long create(SprintObject sprint) {
		long currentTime = System.currentTimeMillis();
		
		Connection connection = mControl.getconnection();
		
		IQueryValueSet valueSet = new MySQLQuerySet();
//		SerialNumberObject serialNumber = SerialNumberDAO.getInstance().get(sprint.getProjectId());

//		long sprintSerialId = serialNumber.getSprintId() + 1;
		valueSet.addTableName(SprintFieldConsts.TABLE_NAME);
//		valueSet.addInsertValue(SprintFieldConsts.SPRINT_ID, sprintSerialId);
		valueSet.addInsertValue(SprintFieldConsts.GOAL, sprint.getGoal());
		valueSet.addInsertValue(SprintFieldConsts.INTERVAL, sprint.getInterval());
		valueSet.addInsertValue(SprintFieldConsts.MEMBERS, sprint.getMembers());
		valueSet.addInsertValue(SprintFieldConsts.AVAILABLE_HOURS, sprint.getAvailableHours());
		valueSet.addInsertValue(SprintFieldConsts.FOCUS_FACTOR, sprint.getFocusFactor());
		valueSet.addInsertValue(SprintFieldConsts.START_DATE, sprint.getStartDate());
//		valueSet.addInsertValue(SprintFieldConsts.DUE_DATE, sprint.getDueDateString());
		valueSet.addInsertValue(SprintFieldConsts.DEMO_DATE, sprint.getDemoDate());
		valueSet.addInsertValue(SprintFieldConsts.DEMO_PLACE, sprint.getDemoPlace());
		valueSet.addInsertValue(SprintFieldConsts.DAILY_INFO, sprint.getDailyInfo());
		valueSet.addInsertValue(SprintFieldConsts.PROJECT_ID, sprint.getProjectId());
		// if no create time
		if (sprint.getCreateTime() > 0) {
			valueSet.addInsertValue(SprintFieldConsts.CREATE_TIME, sprint.getCreateTime());
			valueSet.addInsertValue(SprintFieldConsts.UPDATE_TIME, sprint.getCreateTime());
		} else {
			valueSet.addInsertValue(SprintFieldConsts.CREATE_TIME, currentTime);
			valueSet.addInsertValue(SprintFieldConsts.UPDATE_TIME, currentTime);
		}

		String query = valueSet.getInsertQuery();
		long id = mControl.executeInsert(query);

//		serialNumber.setSprintId(sprintSerialId);
//		serialNumber.save();

		return id;
	}
	
	@Override
	public SprintObject get(long id) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(SprintFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(SprintFieldConsts.ID, id);

		String query = valueSet.getSelectQuery();
		ResultSet result = mControl.executeQuery(query);

		SprintObject sprint = null;
		try {
			if (result.next()) {
				sprint = convert(result);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			closeResultSet(result);
		}
		return sprint;
	}

	@Override
	public boolean update(SprintObject sprint) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(SprintFieldConsts.TABLE_NAME);
		valueSet.addInsertValue(SprintFieldConsts.GOAL, sprint.getGoal());
		valueSet.addInsertValue(SprintFieldConsts.INTERVAL, sprint.getInterval());
		valueSet.addInsertValue(SprintFieldConsts.MEMBERS, sprint.getMembers());
		valueSet.addInsertValue(SprintFieldConsts.AVAILABLE_HOURS, sprint.getAvailableHours());
		valueSet.addInsertValue(SprintFieldConsts.FOCUS_FACTOR, sprint.getFocusFactor());
		valueSet.addInsertValue(SprintFieldConsts.START_DATE, sprint.getStartDate());
//		valueSet.addInsertValue(SprintFieldConsts.DUE_DATE, sprint.getDueDateString());
		valueSet.addInsertValue(SprintFieldConsts.DEMO_DATE, sprint.getDemoDate());
		valueSet.addInsertValue(SprintFieldConsts.DEMO_PLACE, sprint.getDemoPlace());
		valueSet.addInsertValue(SprintFieldConsts.DAILY_INFO, sprint.getDailyInfo());
		valueSet.addInsertValue(SprintFieldConsts.UPDATE_TIME, sprint.getUpdateTime());
		valueSet.addEqualCondition(SprintFieldConsts.ID, sprint.getId());
		String query = valueSet.getUpdateQuery();

		return mControl.executeUpdate(query);
	}

	/**
	 * Update SerialId for SprintObject
	 */
	public boolean updateSerialId(long sprintId, long newSerialNumber) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(SprintFieldConsts.TABLE_NAME);
		valueSet.addInsertValue(SprintFieldConsts.SPRINT_ID, newSerialNumber);
		valueSet.addEqualCondition(SprintFieldConsts.ID, sprintId);
		String query = valueSet.getUpdateQuery();

		return mControl.executeUpdate(query);
	}

	@Override
	public boolean delete(long id) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(SprintFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(SprintFieldConsts.ID, id);
		String query = valueSet.getDeleteQuery();
		return mControl.executeUpdate(query);
	}

	public List<SprintObject> getSprintsByProjectId(long projectId) {
		List<SprintObject> sprints = new ArrayList<>();

		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(SprintFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(SprintFieldConsts.PROJECT_ID, projectId);
		String query = valueSet.getSelectQuery();
		

		try (ResultSet result = mControl.executeQuery(query)) {
			while (result.next()) {
				sprints.add(convert(result));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return sprints;
	}
	
	public List<SprintObject> getDurationSprints(long projectId, Date startDate, Date endDate) throws DaoCheckException {
		String start = DateUtil.dateToString(startDate);
		String end = DateUtil.dateToString(endDate);
		List<SprintObject> sprints = new ArrayList<>();
		
		String query = String.format("select * from %s where %s=%d and %s<='%s' and %s>='%s'", 
				SprintFieldConsts.TABLE_NAME, SprintFieldConsts.PROJECT_ID, projectId,
				SprintFieldConsts.START_DATE, start, SprintFieldConsts.DEMO_DATE, end);
		loggerQuerySql(query);
		
		try (ResultSet result = mControl.executeQuery(query)) {
			while (result.next()) {
				sprints.add(convert(result));
			}
		} catch (SQLException ex) {
			throw new DaoCheckException(ex);
		}
		
		return sprints;
	}
	
	public SprintObject getLatestSprintByProjectId(long projectId) throws DaoCheckException {
//		select * from sprint where project_id=2
//		order by sprint_id desc
//		limit 1
		String query = String.format("select * from %s where %s=%d order by %s desc limit 1", 
				SprintFieldConsts.TABLE_NAME, SprintFieldConsts.PROJECT_ID, projectId,
				SprintFieldConsts.SPRINT_ID);
		loggerQuerySql(query);
		
		try (ResultSet result = mControl.executeQuery(query)) {
			while (result.next()) {
				return convert(result);
			}
		} catch (SQLException ex) {
			throw new DaoCheckException(ex);
		}
		return null;
	}
	
	public SprintObject getCurrentSprintByProjectId(long projectId) throws DaoCheckException {
		Date now = new Date();
		String dateStr = DateUtil.dateToString(now);
		String query = String.format("select * from %s where %s=%d and %s<='%s' and %s>='%s'", 
				SprintFieldConsts.TABLE_NAME, SprintFieldConsts.PROJECT_ID, projectId,
				SprintFieldConsts.START_DATE, dateStr, SprintFieldConsts.DEMO_DATE, dateStr);
		loggerQuerySql(query);

		try (ResultSet result = mControl.executeQuery(query)) {
			while (result.next()) {
				return convert(result);
			}
		} catch (SQLException ex) {
			throw new DaoCheckException(ex);
		}
		return null;
	}
	
	public long getNextSprintId() {
		// Get next sprint id for action GetOneSprintPlanAction (when project has no sprint)
		String query = "show table status from ezscrum where Name = 'sprint'";
		ResultSet result = mControl.executeQuery(query);
		long nextSprintId = 0;
		try {
			if (result.next()) {
				nextSprintId = result.getLong("Auto_increment");
			}
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			closeResultSet(result);
		}
		return nextSprintId;
	}

	public static SprintObject convert(ResultSet result) throws SQLException {
		SprintObject sprint = new SprintObject(result.getLong(SprintFieldConsts.ID),
		        result.getLong(SprintFieldConsts.SPRINT_ID),
		        result.getLong(SprintFieldConsts.PROJECT_ID));
		sprint.setGoal(result.getString(SprintFieldConsts.GOAL))
		        .setInterval(result.getInt(SprintFieldConsts.INTERVAL))
		        .setMembers(result.getInt(SprintFieldConsts.MEMBERS))
		        .setAvailableHours(result.getInt(SprintFieldConsts.AVAILABLE_HOURS))
		        .setFocusFactor(result.getInt(SprintFieldConsts.FOCUS_FACTOR))
		        .setStartDate(DateUtil.convertDBDateToJavaDate(result.getDate(SprintFieldConsts.START_DATE)))
//		        .setDueDate(new SimpleDateFormat(DateUtil._8DIGIT_DATE_1).format(result.getDate(SprintFieldConsts.DUE_DATE)))
		        .setDemoDate(DateUtil.convertDBDateToJavaDate(result.getDate(SprintFieldConsts.DEMO_DATE)))
		        .setDemoPlace(result.getString(SprintFieldConsts.DEMO_PLACE))
		        .setDailyInfo(result.getString(SprintFieldConsts.DAILY_INFO))
		        .setCreateTime(result.getLong(SprintFieldConsts.CREATE_TIME))
		        .setUpdateTime(result.getLong(SprintFieldConsts.UPDATE_TIME));
		return sprint;
	}
	
	private void loggerQuerySql(String sql) {
		if (logger.isTraceEnabled()) {
			logger.debug("query: {}", sql);
		}
	}
}
