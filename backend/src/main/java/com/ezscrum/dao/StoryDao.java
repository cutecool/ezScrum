package com.ezscrum.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.dao.consts.StoryFieldConsts;
import com.ezscrum.dao.exception.DaoCheckException;
import com.ezscrum.dao.support.MySQLQuerySet;
import com.ezscrum.dao.vo.StoryObject;

@Repository
public class StoryDao extends AbstractDao<StoryObject, StoryObject> {

    private final SequenceDao sequenceDao;

    public StoryDao(DataSource dataSource, SequenceDao sequenceDao) {
        super(dataSource);
        this.sequenceDao = sequenceDao;
    }

    @Override
    @Transactional(rollbackFor = DaoCheckException.class)
    public long create(StoryObject story) throws DaoCheckException {
        long currentTime = System.currentTimeMillis();
        long storyId = sequenceDao.increaseIssueId(story.getProjectId());

        MySQLQuerySet valueSet = new MySQLQuerySet();
        valueSet.addTableName(StoryFieldConsts.TABLE_NAME);
        valueSet.addInsertValue(StoryFieldConsts.STORY_ID, storyId);
        valueSet.addInsertValue(StoryFieldConsts.NAME, story.getName());
        valueSet.addInsertValue(StoryFieldConsts.STATUS, story.getStatus());
        valueSet.addInsertValue(StoryFieldConsts.ESTIMATION, story.getEstimate());
        valueSet.addInsertValue(StoryFieldConsts.IMPORTANCE, story.getImportance());
        valueSet.addInsertValue(StoryFieldConsts.VALUE, story.getValue());
        valueSet.addInsertValue(StoryFieldConsts.NOTES, story.getNotes());
        valueSet.addInsertValue(StoryFieldConsts.HOW_TO_DEMO, story.getHowToDemo());
        Long sprintId = (story.getSprintId() != null && story.getSprintId() > 0) ? story.getSprintId() : null;
        valueSet.addInsertValue(StoryFieldConsts.PROJECT_ID, story.getProjectId());
        valueSet.addInsertValue(StoryFieldConsts.SPRINT_ID, sprintId);
        valueSet.addInsertValue(StoryFieldConsts.CREATE_TIME, currentTime);
        valueSet.addInsertValue(StoryFieldConsts.UPDATE_TIME, currentTime);

        return executeInsert(valueSet.getPreparedInsertQuery());
    }

    @Override
    public StoryObject get(long id) throws DaoCheckException {
        MySQLQuerySet valueSet = new MySQLQuerySet();
        valueSet.addTableName(StoryFieldConsts.TABLE_NAME);
        valueSet.addEqualCondition(StoryFieldConsts.ID, id);

        return executeQuery(valueSet.getPreparedSelectQuery(), result -> {
            if (result.next()) {
                return convert(result);
            }
            return null;
        });
    }

    @Override
    public boolean update(StoryObject story) {
        long updateTime = System.currentTimeMillis();

        MySQLQuerySet valueSet = new MySQLQuerySet();
        valueSet.addTableName(StoryFieldConsts.TABLE_NAME);
        valueSet.addInsertValue(StoryFieldConsts.NAME, story.getName());
        valueSet.addInsertValue(StoryFieldConsts.STATUS, story.getStatus());
        valueSet.addInsertValue(StoryFieldConsts.ESTIMATION, story.getEstimate());
        valueSet.addInsertValue(StoryFieldConsts.IMPORTANCE, story.getImportance());
        valueSet.addInsertValue(StoryFieldConsts.VALUE, story.getValue());
        valueSet.addInsertValue(StoryFieldConsts.NOTES, story.getNotes());
        Long sprintId = (story.getSprintId() != null && story.getSprintId() > 0) ? story.getSprintId() : null;
        valueSet.addInsertValue(StoryFieldConsts.HOW_TO_DEMO, story.getHowToDemo());
        valueSet.addInsertValue(StoryFieldConsts.SPRINT_ID, sprintId);
        valueSet.addInsertValue(StoryFieldConsts.UPDATE_TIME, updateTime);
        valueSet.addEqualCondition(StoryFieldConsts.ID, story.getId());

        return executeUpdateSafe(valueSet.getPreparedUpdateQuery());
    }

    @Override
    public boolean delete(long id) {
        MySQLQuerySet valueSet = new MySQLQuerySet();
        valueSet.addTableName(StoryFieldConsts.TABLE_NAME);
        valueSet.addEqualCondition(StoryFieldConsts.ID, id);

        return executeUpdateSafe(valueSet.getPreparedDeleteQuery());
    }

    public List<StoryObject> getStoriesBySprintId(long sprintId) throws DaoCheckException {
        MySQLQuerySet valueSet = new MySQLQuerySet();
        valueSet.addTableName(StoryFieldConsts.TABLE_NAME);
        valueSet.addEqualCondition(StoryFieldConsts.SPRINT_ID, sprintId);

        return executeQuery(valueSet.getPreparedSelectQuery(), result -> {
            List<StoryObject> stories = new ArrayList<>();
            while (result.next()) {
                stories.add(convert(result));
            }
            return stories;
        });
    }

    public List<StoryObject> getStoriesWithoutSprint(long projectId) throws DaoCheckException {
        MySQLQuerySet valueSet = new MySQLQuerySet();
        valueSet.addTableName(StoryFieldConsts.TABLE_NAME);
        valueSet.addNullCondition(StoryFieldConsts.SPRINT_ID);
        valueSet.addEqualCondition(StoryFieldConsts.PROJECT_ID, projectId);

        return executeQuery(valueSet.getPreparedSelectQuery(), result -> {
            List<StoryObject> stories = new ArrayList<>();
            while (result.next()) {
                stories.add(convert(result));
            }
            return stories;
        });
    }

    public List<StoryObject> getStoriesByProjectId(long projectId) throws DaoCheckException {
        MySQLQuerySet valueSet = new MySQLQuerySet();
        valueSet.addTableName(StoryFieldConsts.TABLE_NAME);
        valueSet.addEqualCondition(StoryFieldConsts.PROJECT_ID, projectId);

        return executeQuery(valueSet.getPreparedSelectQuery(), result -> {
            List<StoryObject> stories = new ArrayList<>();
            while (result.next()) {
                stories.add(convert(result));
            }
            return stories;
        });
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
                .setSprintId(toLong(result.getObject(StoryFieldConsts.SPRINT_ID)))
                .setCreateTime(result.getLong(StoryFieldConsts.CREATE_TIME))
                .setUpdateTime(result.getLong(StoryFieldConsts.UPDATE_TIME));
        return story;
    }

    public static int parseStoryStatus(String rawStatus) {
        if (rawStatus == null) {
            return StoryObject.STATUS_UNCHECK;
        }
        String trimmed = rawStatus.trim();
        if (trimmed.isEmpty()) {
            return StoryObject.STATUS_UNCHECK;
        }
        return switch (trimmed.toLowerCase()) {
            case "1", "80", "90", "closed", "done", "resolved" -> StoryObject.STATUS_DONE;
            case "0", "10", "50", "new", "assigned" -> StoryObject.STATUS_UNCHECK;
            default -> {
                try {
                    yield Integer.parseInt(trimmed) == StoryObject.STATUS_DONE
                            ? StoryObject.STATUS_DONE
                            : StoryObject.STATUS_UNCHECK;
                } catch (NumberFormatException ex) {
                    yield StoryObject.STATUS_UNCHECK;
                }
            }
        };
    }
}
