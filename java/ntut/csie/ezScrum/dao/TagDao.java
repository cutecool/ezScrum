package ntut.csie.ezScrum.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import ntut.csie.ezScrum.dao.consts.StoryTagRelationFieldConsts;
import ntut.csie.ezScrum.dao.consts.TagFieldConsts;
import ntut.csie.ezScrum.dao.exception.DaoCheckException;
import ntut.csie.ezScrum.dao.vo.TagObject;
import ntut.csie.ezScrum.issue.sql.service.core.IQueryValueSet;
import ntut.csie.ezScrum.issue.sql.service.internal.MySQLQuerySet;

public class TagDao extends AbstractDao<TagObject, TagObject> {
	
	private static TagDao sInstance = null;

	public static TagDao getInstance() {
		if (sInstance == null) {
			sInstance = new TagDao();
		}
		return sInstance;
	}

	@Override
	public long create(TagObject tag) throws DaoCheckException {
		long currentTime = System.currentTimeMillis();
		long tagId = SequenceDao.getInstance().increaseTagId(tag.getProjectId());

		IQueryValueSet valueSet = new MySQLQuerySet();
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
		IQueryValueSet valueSet = new MySQLQuerySet();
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
		
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(TagFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(TagFieldConsts.OBJECT_ID, tag.getObjectId());
		valueSet.addInsertValue(TagFieldConsts.NAME, tag.getName());
		valueSet.addInsertValue(TagFieldConsts.UPDATE_TIME, updateTime);
		
		return executeUpdateSafe(valueSet.getPreparedUpdateQuery());
	}

	@Override
	public boolean delete(long id) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(TagFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(TagFieldConsts.OBJECT_ID, id);
		
		return executeUpdateSafe(valueSet.getPreparedDeleteQuery());
	}
	
	public TagObject getTagByNameInSpecificProject(long projectId, String name) throws DaoCheckException {
		IQueryValueSet valueSet = new MySQLQuerySet();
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
		IQueryValueSet valueSet = new MySQLQuerySet();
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
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(StoryTagRelationFieldConsts.TABLE_NAME);
		valueSet.addInsertValue(StoryTagRelationFieldConsts.STORY_OBJECT_ID, storyObjectId);
		valueSet.addInsertValue(StoryTagRelationFieldConsts.TAG_OBJECT_ID, tagObjectId);
		valueSet.addInsertValue(StoryTagRelationFieldConsts.PROJECT_OBJECT_ID, projectObjectId);
		
		executeInsertSafe(valueSet.getPreparedInsertQuery());
	}
	
	public boolean removeTagFromStory(long storyObjectId, long tagObjectId) {
		IQueryValueSet valueSet = new MySQLQuerySet();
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
