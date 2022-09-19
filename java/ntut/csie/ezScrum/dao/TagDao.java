package ntut.csie.ezScrum.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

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

		String query = valueSet.getInsertQuery();
		return mControl.executeInsert(query);
	}

	@Override
    public TagObject get(long id) throws DaoCheckException {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(TagFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(TagFieldConsts.OBJECT_ID, id);
		
		String query = valueSet.getSelectQuery();
		TagObject tag = null;
		try (ResultSet result = mControl.executeQuery(query)) {
			if (result.next()) {
				tag = convert(result);
			}
		} catch (SQLException ex) {
			throw new DaoCheckException(ex);
		}
		return tag;
    }

	@Override
	public boolean update(TagObject tag) {
		long updateTime = System.currentTimeMillis();
		
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(TagFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(TagFieldConsts.OBJECT_ID, tag.getObjectId());
		valueSet.addInsertValue(TagFieldConsts.NAME, tag.getName());
		valueSet.addInsertValue(TagFieldConsts.UPDATE_TIME, updateTime);
		
		String query = valueSet.getUpdateQuery();
		return mControl.executeUpdate(query);
	}

	@Override
	public boolean delete(long id) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(TagFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(TagFieldConsts.OBJECT_ID, id);
		
		String query = valueSet.getDeleteQuery();
		return mControl.executeUpdate(query);
	}
	
	public TagObject getTagByNameInSpecificProject(long projectId, String name) throws DaoCheckException {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(TagFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(TagFieldConsts.PROJECT_ID, projectId);
		valueSet.addTextFieldEqualCondition(TagFieldConsts.NAME, name);
		
		String query = valueSet.getSelectQuery();
		TagObject tag = null;
		try (ResultSet result = mControl.executeQuery(query)) {
			if (result.next()) {
				tag = convert(result);
			}
		} catch (SQLException ex) {
			throw new DaoCheckException(ex);
		}
		return tag;
	}
	
	public List<TagObject> getTagsOfProject(long projectId) throws DaoCheckException {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(TagFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(TagFieldConsts.PROJECT_ID, String.valueOf(projectId));
		
		String query = valueSet.getSelectQuery();
		List<TagObject> tags = new ArrayList<>();
		try (ResultSet result = mControl.executeQuery(query)) {
			while (result.next()) {
				tags.add(convert(result));
			}
		} catch (SQLException ex) {
			throw new DaoCheckException(ex);
		}
		return tags;
	}
	
	public List<TagObject> getTagsOfStory(long storyUniqueId) throws DaoCheckException {
		String query = 
		String.format("select A.* from %s as A inner join %s as B" + 
				" on B.%s=%d and B.%s=A.%s order by A.%s ASC",
				TagFieldConsts.TABLE_NAME, StoryTagRelationFieldConsts.TABLE_NAME,
				StoryTagRelationFieldConsts.STORY_OBJECT_ID, storyUniqueId,
				StoryTagRelationFieldConsts.TAG_OBJECT_ID, TagFieldConsts.OBJECT_ID,
				TagFieldConsts.OBJECT_ID);
		
		List<TagObject> tags = new ArrayList<>();
		try (ResultSet result = mControl.executeQuery(query)) {
			while(result.next()) {
				tags.add(convert(result));
			}
		} catch (SQLException ex) {
			throw new DaoCheckException(ex);
		}
		return tags;
	}
	
	public void addTagToStory(long storyObjectId, long tagObjectId, long projectObjectId) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(StoryTagRelationFieldConsts.TABLE_NAME);
		valueSet.addInsertValue(StoryTagRelationFieldConsts.STORY_OBJECT_ID, storyObjectId);
		valueSet.addInsertValue(StoryTagRelationFieldConsts.TAG_OBJECT_ID, tagObjectId);
		valueSet.addInsertValue(StoryTagRelationFieldConsts.PROJECT_OBJECT_ID, projectObjectId);
		
		String query = valueSet.getInsertQuery();
		mControl.executeInsert(query);
	}
	
	public boolean removeTagFromStory(long storyObjectId, long tagObjectId) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(StoryTagRelationFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(StoryTagRelationFieldConsts.STORY_OBJECT_ID, storyObjectId);
		valueSet.addEqualCondition(StoryTagRelationFieldConsts.TAG_OBJECT_ID, tagObjectId);

		String query = valueSet.getDeleteQuery();
		return mControl.executeUpdate(query);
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
