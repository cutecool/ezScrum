package ntut.csie.ezScrum.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import ntut.csie.ezScrum.dao.consts.SprintFieldConsts;
import ntut.csie.ezScrum.dao.exception.DaoCheckException;
import ntut.csie.ezScrum.dao.vo.SprintObject;
import ntut.csie.ezScrum.issue.sql.service.core.IQueryValueSet;
import ntut.csie.ezScrum.issue.sql.service.internal.MySQLQuerySet;
import ntut.csie.ezScrum.util.DateUtil;

public class SprintDao extends AbstractDao<SprintObject, SprintObject> {

	private static volatile SprintDao sInstance = null;

	public static SprintDao getInstance() {
		if (sInstance == null) {
			synchronized (SprintDao.class) {
				if (sInstance == null) {
					sInstance = new SprintDao();
				}
			}
		}
		return sInstance;
	}

	@Override
	public long create(SprintObject sprint) throws DaoCheckException {
		long currentTime = System.currentTimeMillis();
		long sprintId = SequenceDao.getInstance().increaseSprintId(sprint.getProjectId());
		
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(SprintFieldConsts.TABLE_NAME);
		valueSet.addInsertValue(SprintFieldConsts.SPRINT_ID, sprintId);
		valueSet.addInsertValue(SprintFieldConsts.GOAL, sprint.getGoal());
		valueSet.addInsertValue(SprintFieldConsts.INTERVAL, sprint.getInterval());
		valueSet.addInsertValue(SprintFieldConsts.MEMBERS, sprint.getMembers());
		valueSet.addInsertValue(SprintFieldConsts.AVAILABLE_HOURS, sprint.getAvailableHours());
		valueSet.addInsertValue(SprintFieldConsts.FOCUS_FACTOR, sprint.getFocusFactor());
		valueSet.addInsertValue(SprintFieldConsts.START_DATE, sprint.getStartDate());
		valueSet.addInsertValue(SprintFieldConsts.END_DATE, sprint.getEndDate());
		valueSet.addInsertValue(SprintFieldConsts.DEMO_DATE, sprint.getDemoDate());
		valueSet.addInsertValue(SprintFieldConsts.DEMO_PLACE, sprint.getDemoPlace());
		valueSet.addInsertValue(SprintFieldConsts.DAILY_INFO, sprint.getDailyInfo());
		valueSet.addInsertValue(SprintFieldConsts.PROJECT_ID, sprint.getProjectId());
		valueSet.addInsertValue(SprintFieldConsts.CREATE_TIME, currentTime);
		valueSet.addInsertValue(SprintFieldConsts.UPDATE_TIME, currentTime);

		return executeInsert(valueSet.getPreparedInsertQuery());
	}
	
	@Override
	public SprintObject get(long id) throws DaoCheckException {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(SprintFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(SprintFieldConsts.ID, id);

		return executeQuery(valueSet.getPreparedSelectQuery(), result -> {
			if (result.next()) {
				return convert(result);
			}
			return null;
		});
	}

	@Override
	public boolean update(SprintObject sprint) {
		long updateTime = System.currentTimeMillis();
		
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(SprintFieldConsts.TABLE_NAME);
		valueSet.addInsertValue(SprintFieldConsts.GOAL, sprint.getGoal());
		valueSet.addInsertValue(SprintFieldConsts.INTERVAL, sprint.getInterval());
		valueSet.addInsertValue(SprintFieldConsts.MEMBERS, sprint.getMembers());
		valueSet.addInsertValue(SprintFieldConsts.AVAILABLE_HOURS, sprint.getAvailableHours());
		valueSet.addInsertValue(SprintFieldConsts.FOCUS_FACTOR, sprint.getFocusFactor());
		valueSet.addInsertValue(SprintFieldConsts.START_DATE, sprint.getStartDate());
		valueSet.addInsertValue(SprintFieldConsts.END_DATE, sprint.getEndDate());
		valueSet.addInsertValue(SprintFieldConsts.DEMO_DATE, sprint.getDemoDate());
		valueSet.addInsertValue(SprintFieldConsts.DEMO_PLACE, sprint.getDemoPlace());
		valueSet.addInsertValue(SprintFieldConsts.DAILY_INFO, sprint.getDailyInfo());
		valueSet.addInsertValue(SprintFieldConsts.UPDATE_TIME, updateTime);
		valueSet.addEqualCondition(SprintFieldConsts.ID, sprint.getId());
		
		return executeUpdateSafe(valueSet.getPreparedUpdateQuery());
	}

	public boolean updateSprintId(long sprintId, long newSprintId) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(SprintFieldConsts.TABLE_NAME);
		valueSet.addInsertValue(SprintFieldConsts.SPRINT_ID, newSprintId);
		valueSet.addEqualCondition(SprintFieldConsts.ID, sprintId);
		return executeUpdateSafe(valueSet.getPreparedUpdateQuery());
	}

	@Override
	public boolean delete(long id) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(SprintFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(SprintFieldConsts.ID, id);
		return executeUpdateSafe(valueSet.getPreparedDeleteQuery());
	}

	public List<SprintObject> getSprintsByProjectId(long projectId) throws DaoCheckException {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(SprintFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(SprintFieldConsts.PROJECT_ID, projectId);
		
		return executeQuery(valueSet.getPreparedSelectQuery(), result -> {
			List<SprintObject> sprints = new ArrayList<>();
			while (result.next()) {
				sprints.add(convert(result));
			}
			return sprints;
		});
	}
	
	public List<SprintObject> getDurationSprints(long projectId, Date startDate, Date endDate) throws DaoCheckException {
		String start = DateUtil.dateToString(startDate);
		String end = DateUtil.dateToString(endDate);
		String sql = "SELECT * FROM `" + SprintFieldConsts.TABLE_NAME + "` WHERE `"
				+ SprintFieldConsts.PROJECT_ID + "` = ? AND `"
				+ SprintFieldConsts.START_DATE + "` >= ? AND `"
				+ SprintFieldConsts.END_DATE + "` <= ?";
		return executePreparedQuery(sql, ps -> {
			ps.setLong(1, projectId);
			ps.setString(2, start);
			ps.setString(3, end);
		}, result -> {
			List<SprintObject> sprints = new ArrayList<>();
			while (result.next()) {
				sprints.add(convert(result));
			}
			return sprints;
		});
	}
	
	public SprintObject getLatestSprintByProjectId(long projectId) throws DaoCheckException {
		String sql = "SELECT * FROM `" + SprintFieldConsts.TABLE_NAME + "` WHERE `"
				+ SprintFieldConsts.PROJECT_ID + "` = ? ORDER BY `"
				+ SprintFieldConsts.START_DATE + "` DESC, `"
				+ SprintFieldConsts.ID + "` DESC LIMIT 1";
		return executePreparedQuery(sql, ps -> ps.setLong(1, projectId), result -> {
			if (result.next()) {
				return convert(result);
			}
			return null;
		});
	}
	
	public SprintObject getCurrentSprintByProjectId(long projectId, Date currentDate) throws DaoCheckException {
		String dateStr = DateUtil.formatByDate(currentDate);
		String endOfDay = dateStr + " 23:59:59";
		String startOfDay = dateStr + " 00:00:00";
		String sql = "SELECT * FROM `" + SprintFieldConsts.TABLE_NAME + "` WHERE `"
				+ SprintFieldConsts.PROJECT_ID + "` = ? AND `"
				+ SprintFieldConsts.START_DATE + "` <= ? AND `"
				+ SprintFieldConsts.END_DATE + "` >= ? ORDER BY `"
				+ SprintFieldConsts.START_DATE + "` DESC, `"
				+ SprintFieldConsts.ID + "` DESC LIMIT 1";
		return executePreparedQuery(sql, ps -> {
			ps.setLong(1, projectId);
			ps.setString(2, endOfDay);
			ps.setString(3, startOfDay);
		}, result -> {
			if (result.next()) {
				return convert(result);
			}
			return null;
		});
	}
	
	private SprintObject convert(ResultSet result) throws SQLException {
		SprintObject sprint = new SprintObject();
		sprint.setId(result.getLong(SprintFieldConsts.ID))
				.setProjectId(result.getLong(SprintFieldConsts.PROJECT_ID))
				.setSprintId(result.getLong(SprintFieldConsts.SPRINT_ID))
				.setGoal(result.getString(SprintFieldConsts.GOAL))
		        .setInterval(result.getInt(SprintFieldConsts.INTERVAL))
		        .setMembers(result.getInt(SprintFieldConsts.MEMBERS))
		        .setAvailableHours(result.getInt(SprintFieldConsts.AVAILABLE_HOURS))
		        .setFocusFactor(result.getInt(SprintFieldConsts.FOCUS_FACTOR))
		        .setStartDate(toDate(result.getTimestamp(SprintFieldConsts.START_DATE)))
		        .setEndDate(toDate(result.getTimestamp(SprintFieldConsts.END_DATE)))
		        .setDemoDate(toDate(result.getTimestamp(SprintFieldConsts.DEMO_DATE)))
		        .setDemoPlace(result.getString(SprintFieldConsts.DEMO_PLACE))
		        .setDailyInfo(result.getString(SprintFieldConsts.DAILY_INFO))
		        .setCreateTime(result.getLong(SprintFieldConsts.CREATE_TIME))
		        .setUpdateTime(result.getLong(SprintFieldConsts.UPDATE_TIME));
		return sprint;
	}
	
	}
