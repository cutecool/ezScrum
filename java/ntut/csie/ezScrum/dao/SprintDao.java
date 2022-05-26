package ntut.csie.ezScrum.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import ntut.csie.ezScrum.dao.exception.DaoCheckException;
import ntut.csie.ezScrum.issue.sql.service.core.IQueryValueSet;
import ntut.csie.ezScrum.issue.sql.service.internal.MySQLQuerySet;
import ntut.csie.ezScrum.util.DateUtil;
import ntut.csie.ezScrum.web.dataObject.SprintObject;
import ntut.csie.ezScrum.web.databaseEnum.SprintFieldConsts;

public class SprintDao extends AbstractDao<SprintObject, SprintObject> {

	private static SprintDao sInstance = null;

	public static SprintDao getInstance() {
		if (sInstance == null) {
			sInstance = new SprintDao();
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

		String query = valueSet.getInsertQuery();
		return mControl.executeInsert(query);
	}
	
	@Override
	public SprintObject get(long id) throws DaoCheckException {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(SprintFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(SprintFieldConsts.ID, id);

		String query = valueSet.getSelectQuery();
		SprintObject sprint = null;
		try (ResultSet result = mControl.executeQuery(query)) {
			if (result.next()) {
				sprint = convert(result);
			}
		} catch (SQLException ex) {
			throw new DaoCheckException(ex);
		}
		return sprint;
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
		
		String query = valueSet.getUpdateQuery();
		return mControl.executeUpdate(query);
	}

	public boolean updateSprintId(long sprintId, long newSprintId) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(SprintFieldConsts.TABLE_NAME);
		valueSet.addInsertValue(SprintFieldConsts.SPRINT_ID, newSprintId);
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

	public List<SprintObject> getSprintsByProjectId(long projectId) throws DaoCheckException {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(SprintFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(SprintFieldConsts.PROJECT_ID, projectId);
		
		String query = valueSet.getSelectQuery();
		List<SprintObject> sprints = new ArrayList<>();
		try (ResultSet result = mControl.executeQuery(query)) {
			while (result.next()) {
				sprints.add(convert(result));
			}
		} catch (SQLException ex) {
			throw new DaoCheckException(ex);
		}
		return sprints;
	}
	
	public List<SprintObject> getDurationSprints(long projectId, Date startDate, Date endDate) throws DaoCheckException {
		String start = DateUtil.dateToString(startDate);
		String end = DateUtil.dateToString(endDate);
		List<SprintObject> sprints = new ArrayList<>();
		
		String query = String.format("select * from %s where %s=%d and %s>='%s' and %s<='%s'", 
				SprintFieldConsts.TABLE_NAME, SprintFieldConsts.PROJECT_ID, projectId,
				SprintFieldConsts.START_DATE, start, SprintFieldConsts.END_DATE, end);
		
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
		String query = String.format("select * from %s where %s=%d order by %s desc limit 1", 
				SprintFieldConsts.TABLE_NAME, SprintFieldConsts.PROJECT_ID, projectId,
				SprintFieldConsts.SPRINT_ID);
		
		try (ResultSet result = mControl.executeQuery(query)) {
			while (result.next()) {
				return convert(result);
			}
		} catch (SQLException ex) {
			throw new DaoCheckException(ex);
		}
		return null;
	}
	
	public SprintObject getCurrentSprintByProjectId(long projectId, Date currentDate) throws DaoCheckException {
		String dateStr = DateUtil.dateToString(currentDate);
		String query = String.format("select * from %s where %s=%d and %s<='%s' and %s>='%s'", 
				SprintFieldConsts.TABLE_NAME, SprintFieldConsts.PROJECT_ID, projectId,
				SprintFieldConsts.START_DATE, dateStr, SprintFieldConsts.END_DATE, dateStr);

		try (ResultSet result = mControl.executeQuery(query)) {
			while (result.next()) {
				return convert(result);
			}
		} catch (SQLException ex) {
			throw new DaoCheckException(ex);
		}
		return null;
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
