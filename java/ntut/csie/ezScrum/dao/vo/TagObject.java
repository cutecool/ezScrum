package ntut.csie.ezScrum.dao.vo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.codehaus.jettison.json.JSONException;
import org.codehaus.jettison.json.JSONObject;

import ntut.csie.ezScrum.dao.TagDao;
import ntut.csie.ezScrum.dao.consts.TagFieldConsts;
import ntut.csie.ezScrum.dao.exception.DaoCheckException;

public class TagObject implements IBaseObject {
	private static final Logger logger = LoggerFactory.getLogger(TagObject.class);
	
	private long objectId;
	private long viewId;
	private String name;
	private long projectId;
	private long createTime;
	private long updateTime;
	
	public long getObjectId() {
		return objectId;
	}
	
	public TagObject setObjectId(long id) {
		this.objectId = id;
		return this;
	}
	
	public long getViewId() {
		return viewId;
	}
	
	public TagObject setViewId(long viewId) {
		this.viewId = viewId;
		return this;
	}
	
	public long getProjectId() {
		return projectId;
	}
	
	public TagObject setProjectId(long projectId) {
		this.projectId = projectId;
		return this;
	}
	
	public String getName() {
		return name;
	}
	
	public TagObject setName(String tagName) {
		this.name = tagName;
		return this;
	}
	
	public long getCreateTime() {
		return createTime;
	}

	public TagObject setCreateTime(long createTime) {
		this.createTime = createTime;
		return this;
	}
	
	public long getUpdateTime() {
		return updateTime;
	}

	public TagObject setUpdateTime(long updateTime) {
		this.updateTime = updateTime;
		return this;
	}
	
	/**
	 * get Tag by tagId
	 */
	public static TagObject get(long id){
		try {
			return TagDao.getInstance().get(id);
		} catch (DaoCheckException e) {
			logger.error("Error in TagObject: {}", e.getMessage(), e);
		}
		return null;
	}
	
	@Override
    public void save() {
		if (exists()) {
			doUpdate();
		} else {
			try {
				doCreate();
			} catch (DaoCheckException e) {
				logger.error("Error in TagObject: {}", e.getMessage(), e);
			}
		}
    }

	@Override
	public void reload() {
		try {
			TagObject tag = TagDao.getInstance().get(objectId);
			resetData(tag);
		} catch (DaoCheckException ex) {
			logger.error("Error in TagObject: {}", ex.getMessage(), ex);
		}
	}

	@Override
	public boolean delete() {
		return TagDao.getInstance().delete(objectId);
	}

	private boolean exists() {
		try {
			TagObject tag = TagDao.getInstance().get(objectId);
			return tag != null;
		} catch (DaoCheckException ex) {
			logger.error("Error in TagObject: {}", ex.getMessage(), ex);
		}
		return false;
	}
	
	private void resetData(TagObject tag) {
		objectId = tag.getObjectId();
		projectId = tag.getProjectId();
		setName(tag.getName());
		setCreateTime(tag.getCreateTime());
		setUpdateTime(tag.getUpdateTime());
	}
	
	private void doCreate() throws DaoCheckException {
		objectId = TagDao.getInstance().create(this);
		reload();
	}

	private void doUpdate() {
		updateTime = System.currentTimeMillis();
		TagDao.getInstance().update(this);
	}

	@Override
    public JSONObject toJSON() throws JSONException {
		JSONObject tagJson = new JSONObject();
		tagJson.put(TagFieldConsts.OBJECT_ID, objectId);
		tagJson.put(TagFieldConsts.NAME, name);
		tagJson.put(TagFieldConsts.PROJECT_ID, projectId);
		tagJson.put(TagFieldConsts.CREATE_TIME, createTime);
		tagJson.put(TagFieldConsts.UPDATE_TIME, updateTime);
	    return tagJson;
    }

	public String toString() {
		try {
			return toJSON().toString();
		} catch (JSONException e) {
			return "JSON Exception";
		}
	}
}
