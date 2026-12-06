package ntut.csie.ezScrum.dao.vo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.codehaus.jettison.json.JSONException;
import org.codehaus.jettison.json.JSONObject;

import ntut.csie.ezScrum.dao.RetrospectiveDao;
import ntut.csie.ezScrum.dao.consts.RetrospectiveFieldConsts;
import ntut.csie.ezScrum.dao.exception.DaoCheckException;

public class RetrospectiveObject implements IBaseObject {
	private static final Logger logger = LoggerFactory.getLogger(RetrospectiveObject.class);
	public static final String TYPE_GOOD = "Good";
	public static final String TYPE_IMPROVEMENT = "Improvement";
	public static final String STATUS_NEW = "new";
	public static final String STATUS_CLOSED = "closed";
	public static final String STATUS_RESOLVED = "resolved";
	public static final String STATUS_ASSIGNED = "assigned";

	private long id;
	private long viewId;
	private long projectId;
	private long sprintId;
	private String name = "";
	private String description = "";
	private String type = "";
	private String status = "";
	private long createTime = 0;
	private long updateTime = 0;

	public RetrospectiveObject() {}
	
	@Deprecated
	public RetrospectiveObject(long projectId) {
		this.projectId = projectId;
	}

	@Deprecated
	public RetrospectiveObject(long id, Long serialId, long projectId) {
		this.id = id;
		this.viewId = serialId;
		this.projectId = projectId;
	}
	
	public static RetrospectiveObject get(long retrospectiveId) {
		try {
			return RetrospectiveDao.getInstance().get(retrospectiveId);
		} catch (DaoCheckException e) {
			logger.error("Error in RetrospectiveObject: {}", e.getMessage(), e);
		}
		
		return null;
	}
	
	public RetrospectiveObject setId(long id) {
		this.id = id;
		return this;
	}
	
	public RetrospectiveObject setRetrospectiveId(long retrospectiveId) {
		this.viewId = retrospectiveId;
		return this;
	}

	public RetrospectiveObject setName(String name) {
		this.name = name;
		return this;
	}

	public RetrospectiveObject setDescription(String description) {
		this.description = description;
		return this;
	}
	
	public RetrospectiveObject setType(String typeString) {
		this.type = typeString;
		return this;
	}

	public RetrospectiveObject setStatus(String statusString) {
		this.status = statusString;
		return this;
	}

	public RetrospectiveObject setSprintId(long sprintId) {
		this.sprintId = sprintId;
		return this;
	}

	public RetrospectiveObject setProjectId(Long projectId) {
		this.projectId = projectId;
		return this;
	}

	public RetrospectiveObject setCreateTime(long createTime) {
		this.createTime = createTime;
		return this;
	}

	public RetrospectiveObject setUpdateTime(long updateTime) {
		this.updateTime = updateTime;
		return this;
	}

	public long getId() {
		return id;
	}

	public long getRetrospectiveId() {
		return viewId;
	}

	public long getProjectId() {
		return projectId;
	}

	public String getName() {
		return name;
	}

	public String getDescription() {
		return description;
	}

	public String getType() {
		return type;
	}

	public String getStatus() {
		return status;
	}

	public long getSprintId() {
		return sprintId;
	}

	public long getCreateTime() {
		return createTime;
	}

	public long getUpdateTime() {
		return updateTime;
	}

	@Override
	public void save() {
		if (exists()) {
			doUpdate();
		} else {
			try {
				doCreate();
			} catch (DaoCheckException e) {
				logger.error("Error in RetrospectiveObject: {}", e.getMessage(), e);
			}
		}
	}

	@Override
	public void reload() {
		try {
			RetrospectiveObject sprint = RetrospectiveDao.getInstance().get(id);
			resetData(sprint);
		} catch (DaoCheckException e) {
			logger.error("Error in RetrospectiveObject: {}", e.getMessage(), e);
		}
	}

	@Override
	public boolean delete() {
		return RetrospectiveDao.getInstance().delete(id);
	}

	private void doCreate() throws DaoCheckException {
		id = RetrospectiveDao.getInstance().create(this);
		reload();
	}

	private void doUpdate() {
		updateTime = System.currentTimeMillis();
		RetrospectiveDao.getInstance().update(this);
	}

	private void resetData(RetrospectiveObject retrospective) {
		id = retrospective.getId();
		projectId = retrospective.getProjectId();
		viewId = retrospective.getRetrospectiveId();

		setName(retrospective.getName());
		setDescription(retrospective.getDescription());
		setType(retrospective.getType());
		setStatus(retrospective.getStatus());
		setSprintId(retrospective.getSprintId());
		setCreateTime(retrospective.getCreateTime());
		setUpdateTime(retrospective.getUpdateTime());
	}

	private boolean exists() {
		try {
			RetrospectiveObject retrospective = RetrospectiveDao.getInstance().get(id);
			return retrospective != null;
		} catch (DaoCheckException e) {
			logger.error("Error in RetrospectiveObject: {}", e.getMessage(), e);
		}
		return false;
	}
	
	public String toString() {
		try {
			return toJSON().toString();			
		} catch(JSONException e) {
			return "JSON Exception";
		}
	}

	@Override
	public JSONObject toJSON() throws JSONException {
		JSONObject retrspectiveJson = new JSONObject();
		retrspectiveJson.put(RetrospectiveFieldConsts.ID, id)
		                .put(RetrospectiveFieldConsts.RETROSPECTIVE_ID, viewId)
		                .put(RetrospectiveFieldConsts.NAME, name)
		                .put(RetrospectiveFieldConsts.DESCRIPTION, description)
		                .put(RetrospectiveFieldConsts.TYPE, type)
		                .put(RetrospectiveFieldConsts.STATUS, status)
		                .put(RetrospectiveFieldConsts.SPRINT_ID, sprintId)
		                .put(RetrospectiveFieldConsts.PROJECT_ID, projectId)
		                .put(RetrospectiveFieldConsts.CREATE_TIME, createTime)
		                .put(RetrospectiveFieldConsts.UPDATE_TIME, updateTime);
		return retrspectiveJson;
	}

}
