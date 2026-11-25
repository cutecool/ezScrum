package ntut.csie.ezScrum.dao;

import java.math.BigInteger;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import ntut.csie.ezScrum.dao.consts.StoryFieldConsts;
import ntut.csie.ezScrum.dao.exception.DaoCheckException;
import ntut.csie.ezScrum.dao.vo.StoryObject;
import ntut.csie.ezScrum.issue.sql.service.core.IQueryValueSet;
import ntut.csie.ezScrum.issue.sql.service.internal.MySQLQuerySet;

public class StoryDao extends AbstractDao<StoryObject, StoryObject> {
	
	private static StoryDao sInstance = null;

	public static StoryDao getInstance() {
		if (sInstance == null) {
			sInstance = new StoryDao();
		}
		return sInstance;
	}

	@Override
	public long create(StoryObject story) throws DaoCheckException {
		long currentTime = System.currentTimeMillis();
		long storyId = SequenceDao.getInstance().increaseIssueId(story.getProjectId());

		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(StoryFieldConsts.TABLE_NAME);
		valueSet.addInsertValue(StoryFieldConsts.STORY_ID, storyId);
		valueSet.addInsertValue(StoryFieldConsts.NAME, story.getName());
		valueSet.addInsertValue(StoryFieldConsts.STATUS, story.getStatus());
		valueSet.addInsertValue(StoryFieldConsts.ESTIMATION, story.getEstimate());
		valueSet.addInsertValue(StoryFieldConsts.IMPORTANCE, story.getImportance());
		valueSet.addInsertValue(StoryFieldConsts.VALUE, story.getValue());
		valueSet.addInsertValue(StoryFieldConsts.NOTES, story.getNotes());
		valueSet.addInsertValue(StoryFieldConsts.HOW_TO_DEMO, story.getHowToDemo());
		valueSet.addInsertValue(StoryFieldConsts.PROJECT_ID, story.getProjectId());
		valueSet.addInsertValue(StoryFieldConsts.SPRINT_ID, story.getSprintId());
		valueSet.addInsertValue(StoryFieldConsts.CREATE_TIME, currentTime);
		valueSet.addInsertValue(StoryFieldConsts.UPDATE_TIME, currentTime);
		
		String query = valueSet.getInsertQuery();
		return mControl.executeInsert(query);
	}

	@Override
	public StoryObject get(long id) throws DaoCheckException {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(StoryFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(StoryFieldConsts.ID, id);
		
		String query = valueSet.getSelectQuery();
		StoryObject story = null;
		try (ResultSet result = mControl.executeQuery(query)) {
			if (result.next()) {
				story = convert(result);
			}
		} catch (SQLException ex) {
			throw new DaoCheckException(ex);
		}
		return story;
	}

	@Override
	public boolean update(StoryObject story) {
		long updateTime = System.currentTimeMillis();
		
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(StoryFieldConsts.TABLE_NAME);
		valueSet.addInsertValue(StoryFieldConsts.NAME, story.getName());
		valueSet.addInsertValue(StoryFieldConsts.STATUS, story.getStatus());
		valueSet.addInsertValue(StoryFieldConsts.ESTIMATION, story.getEstimate());
		valueSet.addInsertValue(StoryFieldConsts.IMPORTANCE, story.getImportance());
		valueSet.addInsertValue(StoryFieldConsts.VALUE, story.getValue());
		valueSet.addInsertValue(StoryFieldConsts.NOTES, story.getNotes());
		valueSet.addInsertValue(StoryFieldConsts.HOW_TO_DEMO, story.getHowToDemo());
		valueSet.addInsertValue(StoryFieldConsts.SPRINT_ID, story.getSprintId());
		valueSet.addInsertValue(StoryFieldConsts.UPDATE_TIME, updateTime);
		valueSet.addEqualCondition(StoryFieldConsts.ID, story.getId());
		
		String query = valueSet.getUpdateQuery();
		return mControl.executeUpdate(query);
	}

	@Override
	public boolean delete(long id) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(StoryFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(StoryFieldConsts.ID, id);
		
		String query = valueSet.getDeleteQuery();
		return mControl.executeUpdate(query);
	}

	public List<StoryObject> getStoriesBySprintId(long sprintId) throws DaoCheckException {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(StoryFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(StoryFieldConsts.SPRINT_ID, sprintId);
		
		String query = valueSet.getSelectQuery();
		List<StoryObject> stories = new ArrayList<>();
		try (ResultSet result = mControl.executeQuery(query)) {
			while (result.next()) {
				stories.add(convert(result));
			}
		} catch (SQLException ex) {
			throw new DaoCheckException(ex);
		}
		return stories;
	}
	
	public List<StoryObject> getStoriesWithoutSprint(long projectId) throws DaoCheckException {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(StoryFieldConsts.TABLE_NAME);
		valueSet.addNullCondition(StoryFieldConsts.SPRINT_ID);
		valueSet.addEqualCondition(StoryFieldConsts.PROJECT_ID, projectId);
		
		String query = valueSet.getSelectQuery();
		List<StoryObject> stories = new ArrayList<>();
		try (ResultSet result = mControl.executeQuery(query)) {
			while (result.next()) {
				stories.add(convert(result));
			}
		} catch (SQLException ex) {
			throw new DaoCheckException(ex);
		}
		return stories;
	}

	public List<StoryObject> getStoriesByProjectId(long projectId) throws DaoCheckException {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(StoryFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(StoryFieldConsts.PROJECT_ID, projectId);
		String query = valueSet.getSelectQuery();
		
		List<StoryObject> stories = new ArrayList<>();
		try (ResultSet result = mControl.executeQuery(query)) {
			while (result.next()) {
				stories.add(convert(result));
			}
		} catch (SQLException ex) {
			throw new DaoCheckException(ex);
		}
		return stories;
	}

	private StoryObject convert(ResultSet result) throws SQLException {
		StoryObject story = new StoryObject();
		story.setId(result.getLong(StoryFieldConsts.ID))
			.setStoryId(result.getLong(StoryFieldConsts.STORY_ID))
			.setProjectId(result.getLong(StoryFieldConsts.PROJECT_ID))
			.setName(result.getString(StoryFieldConsts.NAME))
	        .setStatus(parseStoryStatus(result.getString(StoryFieldConsts.STATUS)))
	        .setEstimate(result.getInt(StoryFieldConsts.ESTIMATION))
	        .setImportance(result.getInt(StoryFieldConsts.IMPORTANCE))
	        .setValue(result.getInt(StoryFieldConsts.VALUE))
	        .setNotes(result.getString(StoryFieldConsts.NOTES))
	        .setHowToDemo(result.getString(StoryFieldConsts.HOW_TO_DEMO))
	        .setSprintId(toLong((BigInteger)result.getObject(StoryFieldConsts.SPRINT_ID)))
	        .setCreateTime(result.getLong(StoryFieldConsts.CREATE_TIME))
	        .setUpdateTime(result.getLong(StoryFieldConsts.UPDATE_TIME));
		return story;
	}

	private int parseStoryStatus(String rawStatus) {
		if (rawStatus == null) {
			return StoryObject.STATUS_UNCHECK;
		}
		String trimmed = rawStatus.trim();
		if (trimmed.isEmpty()) {
			return StoryObject.STATUS_UNCHECK;
		}
		switch (trimmed.toLowerCase()) {
			case "1":
			case "80":
			case "90":
			case "closed":
			case "done":
			case "resolved":
				return StoryObject.STATUS_DONE;
			case "0":
			case "10":
			case "50":
			case "new":
			case "assigned":
				return StoryObject.STATUS_UNCHECK;
			default:
				try {
					return Integer.parseInt(trimmed) == StoryObject.STATUS_DONE
							? StoryObject.STATUS_DONE
							: StoryObject.STATUS_UNCHECK;
				} catch (NumberFormatException ex) {
					return StoryObject.STATUS_UNCHECK;
				}
		}
	}
}
