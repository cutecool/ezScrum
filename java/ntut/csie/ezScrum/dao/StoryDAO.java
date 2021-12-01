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
import ntut.csie.ezScrum.web.dataObject.StoryObject;
import ntut.csie.ezScrum.web.databaseEnum.StoryFieldConsts;

public class StoryDAO extends AbstractDAO<StoryObject, StoryObject> {
	
	private static Logger logger = LoggerFactory.getLogger(StoryDAO.class);
	private static StoryDAO sInstance = null;

	public static StoryDAO getInstance() {
		if (sInstance == null) {
			sInstance = new StoryDAO();
		}
		return sInstance;
	}

	@Override
	public long create(StoryObject story) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		long currentTime = System.currentTimeMillis();
		SerialNumberObject serialNumber = SerialNumberDAO.getInstance().get(
		        story.getProjectId());

		long storyId = serialNumber.getStoryId() + 1;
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
		long id = mControl.executeInsert(query);
		serialNumber.setStoryId(storyId);
		serialNumber.save();
		return id;
	}

	@Override
	public StoryObject get(long id) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(StoryFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(StoryFieldConsts.ID, id);
		String query = valueSet.getSelectQuery();
		ResultSet result = mControl.executeQuery(query);
		StoryObject story = null;
		try {
			if (result.next()) {
				story = convert(result);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			closeResultSet(result);
		}
		return story;
	}

	@Override
	public boolean update(StoryObject story) {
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
		valueSet.addInsertValue(StoryFieldConsts.UPDATE_TIME, story.getUpdateTime());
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

	public List<StoryObject> getStoriesBySprintId(long sprintId) {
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
			logger.error("ex: {}", ex.getMessage(), ex);
		}
		return stories;
	}

	public List<StoryObject> getStoriesWithNoParent(long projectId) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(StoryFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(StoryFieldConsts.SPRINT_ID, StoryObject.NO_PARENT);
		valueSet.addEqualCondition(StoryFieldConsts.PROJECT_ID, projectId);
		String query = valueSet.getSelectQuery();
		
		List<StoryObject> stories = new ArrayList<>();
		try (ResultSet result = mControl.executeQuery(query)) {
			while (result.next()) {
				stories.add(convert(result));
			}
		} catch (SQLException ex) {
			logger.error("ex: {}", ex.getMessage(), ex);
		}
		return stories;
	}

	public List<StoryObject> getStoriesByProjectId(long projectId) {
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
			logger.error("ex: {}", ex.getMessage(), ex);
		}
		return stories;
	}

	public static StoryObject convert(ResultSet result) throws SQLException {
		StoryObject story = new StoryObject(result.getLong(StoryFieldConsts.ID),
		        result.getLong(StoryFieldConsts.STORY_ID),
		        result.getLong(StoryFieldConsts.PROJECT_ID));
		story.setName(result.getString(StoryFieldConsts.NAME))
		        .setStatus(result.getInt(StoryFieldConsts.STATUS))
		        .setEstimate(result.getInt(StoryFieldConsts.ESTIMATION))
		        .setImportance(result.getInt(StoryFieldConsts.IMPORTANCE))
		        .setValue(result.getInt(StoryFieldConsts.VALUE))
		        .setNotes(result.getString(StoryFieldConsts.NOTES))
		        .setHowToDemo(result.getString(StoryFieldConsts.HOW_TO_DEMO))
		        .setSprintId(result.getLong(StoryFieldConsts.SPRINT_ID))
		        .setCreateTime(result.getLong(StoryFieldConsts.CREATE_TIME))
		        .setUpdateTime(result.getLong(StoryFieldConsts.UPDATE_TIME));
		return story;
	}
}
