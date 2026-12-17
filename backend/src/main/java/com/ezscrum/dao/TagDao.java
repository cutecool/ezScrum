package com.ezscrum.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.sql.DataSource;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.dao.consts.StoryTagRelationFieldConsts;
import com.ezscrum.dao.consts.TagFieldConsts;
import com.ezscrum.dao.exception.DaoCheckException;
import com.ezscrum.dao.support.MySQLQuerySet;
import com.ezscrum.dao.vo.TagObject;

@Repository
public class TagDao extends AbstractDao<TagObject, TagObject> {

    private final SequenceDao sequenceDao;

    public TagDao(DataSource dataSource, SequenceDao sequenceDao) {
        super(dataSource);
        this.sequenceDao = sequenceDao;
    }

    @Override
    @Transactional(rollbackFor = DaoCheckException.class)
    public long create(TagObject tag) throws DaoCheckException {
        long currentTime = System.currentTimeMillis();
        long tagId = sequenceDao.increaseTagId(tag.getProjectId());

        MySQLQuerySet valueSet = new MySQLQuerySet();
        valueSet.addTableName(TagFieldConsts.TABLE_NAME);
        valueSet.addInsertValue(TagFieldConsts.VIEW_ID, tagId);
        valueSet.addInsertValue(TagFieldConsts.NAME, tag.getName());
        valueSet.addInsertValue(TagFieldConsts.PROJECT_ID, tag.getProjectId());
        valueSet.addInsertValue(TagFieldConsts.CREATE_TIME, currentTime);
        valueSet.addInsertValue(TagFieldConsts.UPDATE_TIME, currentTime);

        return executeInsert(valueSet.getPreparedInsertQuery());
    }

    @Override
    public TagObject get(long id) throws DaoCheckException {
        MySQLQuerySet valueSet = new MySQLQuerySet();
        valueSet.addTableName(TagFieldConsts.TABLE_NAME);
        valueSet.addEqualCondition(TagFieldConsts.OBJECT_ID, id);

        return executeQuery(valueSet.getPreparedSelectQuery(), result -> {
            if (result.next()) {
                return convert(result);
            }
            return null;
        });
    }

    @Override
    public boolean update(TagObject tag) {
        long updateTime = System.currentTimeMillis();

        MySQLQuerySet valueSet = new MySQLQuerySet();
        valueSet.addTableName(TagFieldConsts.TABLE_NAME);
        valueSet.addEqualCondition(TagFieldConsts.OBJECT_ID, tag.getObjectId());
        valueSet.addInsertValue(TagFieldConsts.NAME, tag.getName());
        valueSet.addInsertValue(TagFieldConsts.UPDATE_TIME, updateTime);

        return executeUpdateSafe(valueSet.getPreparedUpdateQuery());
    }

    @Override
    public boolean delete(long id) {
        MySQLQuerySet valueSet = new MySQLQuerySet();
        valueSet.addTableName(TagFieldConsts.TABLE_NAME);
        valueSet.addEqualCondition(TagFieldConsts.OBJECT_ID, id);

        return executeUpdateSafe(valueSet.getPreparedDeleteQuery());
    }

    public TagObject getTagByNameInSpecificProject(long projectId, String name) throws DaoCheckException {
        MySQLQuerySet valueSet = new MySQLQuerySet();
        valueSet.addTableName(TagFieldConsts.TABLE_NAME);
        valueSet.addEqualCondition(TagFieldConsts.PROJECT_ID, projectId);
        valueSet.addTextFieldEqualCondition(TagFieldConsts.NAME, name);

        return executeQuery(valueSet.getPreparedSelectQuery(), result -> {
            if (result.next()) {
                return convert(result);
            }
            return null;
        });
    }

    public List<TagObject> getTagsOfProject(long projectId) throws DaoCheckException {
        MySQLQuerySet valueSet = new MySQLQuerySet();
        valueSet.addTableName(TagFieldConsts.TABLE_NAME);
        valueSet.addEqualCondition(TagFieldConsts.PROJECT_ID, projectId);

        return executeQuery(valueSet.getPreparedSelectQuery(), result -> {
            List<TagObject> tags = new ArrayList<>();
            while (result.next()) {
                tags.add(convert(result));
            }
            return tags;
        });
    }

    public List<TagObject> getTagsOfStory(long storyUniqueId) throws DaoCheckException {
        String sql = "SELECT A.* FROM `" + TagFieldConsts.TABLE_NAME + "` AS A INNER JOIN `"
                + StoryTagRelationFieldConsts.TABLE_NAME + "` AS B ON B.`"
                + StoryTagRelationFieldConsts.STORY_OBJECT_ID + "` = ? AND B.`"
                + StoryTagRelationFieldConsts.TAG_OBJECT_ID + "` = A.`"
                + TagFieldConsts.OBJECT_ID + "` ORDER BY A.`" + TagFieldConsts.OBJECT_ID + "` ASC";

        return executePreparedQuery(sql, ps -> ps.setLong(1, storyUniqueId), result -> {
            List<TagObject> tags = new ArrayList<>();
            while (result.next()) {
                tags.add(convert(result));
            }
            return tags;
        });
    }

    public Map<Long, List<TagObject>> getTagsGroupedByStoryId(long projectId) throws DaoCheckException {
        String sql = "SELECT B.`" + StoryTagRelationFieldConsts.STORY_OBJECT_ID + "`, A.* FROM `"
                + TagFieldConsts.TABLE_NAME + "` AS A INNER JOIN `"
                + StoryTagRelationFieldConsts.TABLE_NAME + "` AS B ON B.`"
                + StoryTagRelationFieldConsts.TAG_OBJECT_ID + "` = A.`"
                + TagFieldConsts.OBJECT_ID + "` WHERE A.`"
                + TagFieldConsts.PROJECT_ID + "` = ? ORDER BY B.`"
                + StoryTagRelationFieldConsts.STORY_OBJECT_ID + "` ASC, A.`"
                + TagFieldConsts.OBJECT_ID + "` ASC";

        return executePreparedQuery(sql, ps -> ps.setLong(1, projectId), result -> {
            Map<Long, List<TagObject>> tagsByStoryId = new HashMap<>();
            while (result.next()) {
                long storyObjectId = result.getLong(StoryTagRelationFieldConsts.STORY_OBJECT_ID);
                tagsByStoryId.computeIfAbsent(storyObjectId, k -> new ArrayList<>()).add(convert(result));
            }
            return tagsByStoryId;
        });
    }

    public void addTagToStory(long storyObjectId, long tagObjectId, long projectObjectId) {
        MySQLQuerySet valueSet = new MySQLQuerySet();
        valueSet.addTableName(StoryTagRelationFieldConsts.TABLE_NAME);
        valueSet.addInsertValue(StoryTagRelationFieldConsts.STORY_OBJECT_ID, storyObjectId);
        valueSet.addInsertValue(StoryTagRelationFieldConsts.TAG_OBJECT_ID, tagObjectId);
        valueSet.addInsertValue(StoryTagRelationFieldConsts.PROJECT_OBJECT_ID, projectObjectId);

        executeInsertSafe(valueSet.getPreparedInsertQuery());
    }

    public boolean removeTagFromStory(long storyObjectId, long tagObjectId) {
        MySQLQuerySet valueSet = new MySQLQuerySet();
        valueSet.addTableName(StoryTagRelationFieldConsts.TABLE_NAME);
        valueSet.addEqualCondition(StoryTagRelationFieldConsts.STORY_OBJECT_ID, storyObjectId);
        valueSet.addEqualCondition(StoryTagRelationFieldConsts.TAG_OBJECT_ID, tagObjectId);

        return executeUpdateSafe(valueSet.getPreparedDeleteQuery());
    }

    private TagObject convert(ResultSet result) throws SQLException {
        TagObject tag = new TagObject();
        tag.setObjectId(result.getLong(TagFieldConsts.OBJECT_ID))
                .setViewId(result.getLong(TagFieldConsts.VIEW_ID))
                .setProjectId(result.getLong(TagFieldConsts.PROJECT_ID))
                .setName(result.getString(TagFieldConsts.NAME))
                .setCreateTime(result.getLong(TagFieldConsts.CREATE_TIME))
                .setUpdateTime(result.getLong(TagFieldConsts.UPDATE_TIME));
        return tag;
    }
}
