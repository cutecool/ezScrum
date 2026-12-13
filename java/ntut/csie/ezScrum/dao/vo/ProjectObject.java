package ntut.csie.ezScrum.dao.vo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import org.codehaus.jettison.json.JSONException;
import org.codehaus.jettison.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ntut.csie.ezScrum.dao.AccountDao;
import ntut.csie.ezScrum.dao.ProjectDao;
import ntut.csie.ezScrum.dao.ReleaseDao;
import ntut.csie.ezScrum.dao.RetrospectiveDao;
import ntut.csie.ezScrum.dao.SprintDao;
import ntut.csie.ezScrum.dao.StoryDao;
import ntut.csie.ezScrum.dao.TagDao;
import ntut.csie.ezScrum.dao.TaskDao;
import ntut.csie.ezScrum.dao.UnplannedDao;
import ntut.csie.ezScrum.dao.consts.ProjectFieldsConsts;
import ntut.csie.ezScrum.dao.enums.RoleEnum;
import ntut.csie.ezScrum.dao.exception.DaoCheckException;
import ntut.csie.ezScrum.pic.core.ScrumRole;

/**
 * 舊的 table 中的 pid 即為新的 table 的 name
 * 舊的 table 中的 name 即為新的 table 的 displayname
 * 
 * @author cutecool
 * 
 */
public class ProjectObject implements IBaseObject {
	
	private static Logger logger = LoggerFactory.getLogger(ProjectObject.class);
	
	private static final int DEFAULT_VALUE = -1;
	private static final int DEFAULT_FILE_SIZE = 2;
	private long mId = DEFAULT_VALUE;
	private String mName = "";
	private String mComment = "";
	private String mManager = "";
	private long mAttachFileSize = DEFAULT_FILE_SIZE;
	private long mCreateTime = DEFAULT_VALUE;
	private long mUpdateTime = DEFAULT_VALUE;
	
	
	public ProjectObject() {
	}
	
	@Deprecated
	public ProjectObject(String name) {
		mName = name;
	}
	
	public ProjectObject setName(String name) {
		this.mName = name;
		return this;
	}
	
	public String getName() {
		return mName;
	}

	public ProjectObject setComment(String comment) {
		mComment = comment;
		return this;
	}

	public String getComment() {
		return mComment;
	}

	public ProjectObject setManager(String manager) {
		mManager = manager;
		return this;
	}

	public String getManager() {
		return mManager;
	}

	public ProjectObject setAttachFileSize(long attachFileSize) {
		mAttachFileSize = attachFileSize;
		return this;
	}

	public long getAttachFileSize() {
		return mAttachFileSize;
	}
	
	public ProjectObject setId(long id) {
		this.mId = id;
		return this;
	}

	public long getId() {
		return mId;
	}

	public long getCreateTime() {
		return mCreateTime;
	}

	public ProjectObject setCreateTime(long createTime) {
		mCreateTime = createTime;
		return this;
	}

	public long getUpdateTime() {
		return mUpdateTime;
	}

	public ProjectObject setUpdateTime(long updateTime) {
		mUpdateTime = updateTime;
		return this;
	}

	public JSONObject toJSON() throws JSONException {
		JSONObject projectJson = new JSONObject();
		projectJson
		        .put(ProjectFieldsConsts.ID, mId)
		        .put(ProjectFieldsConsts.NAME, mName)
		        .put(ProjectFieldsConsts.COMMENT, mComment)
		        .put(ProjectFieldsConsts.PRODUCT_OWNER, mManager)
		        .put(ProjectFieldsConsts.ATTATCH_MAX_SIZE, mAttachFileSize)
		        .put(ProjectFieldsConsts.CREATE_TIME, mCreateTime)
		        .put(ProjectFieldsConsts.UPDATE_TIME, mUpdateTime);
		return projectJson;
	}
	
	public String toString() {
		try {
			return toJSON().toString();
		} catch (JSONException e) {
			return "JSON Exception";
		}
	}

	/**
	 * Get project by id
	 * 
	 * @param id projectId
	 * @return ProjectObject
	 */
	public static ProjectObject get(long id) {
		return ProjectDao.getInstance().get(id);
	}

	/**
	 * Get project by name
	 * 
	 * @param name projectName
	 * @return ProjectObject
	 */
	public static ProjectObject get(String name) {
		return ProjectDao.getInstance().get(name);
	}

	public static List<ProjectObject> getAllProjects() {
		return ProjectDao.getInstance().getAllProjects();
	}
	
	public List<AccountObject> getProjectMembers() {
		return AccountDao.getInstance().getProjectMembers(mId);
	}
	
	public List<AccountObject> getProjectWorkers() {
		return AccountDao.getInstance().getProjectWorkers(mId);
	}
	
	public List<StoryObject> getStoriesWithNoParent() {
		try {
			return StoryDao.getInstance().getStoriesWithoutSprint(mId);
		} catch (DaoCheckException e) {
			logger.error("Error in ProjectObject: {}", e.getMessage(), e);
		}
		return Collections.emptyList();
	}
	
	public List<StoryObject> getStories() {
		try {
			return StoryDao.getInstance().getStoriesByProjectId(mId);
		} catch (DaoCheckException e) {
			logger.error("Error in ProjectObject: {}", e.getMessage(), e);
		}
		return Collections.emptyList();
	}
	
	public List<UnplannedObject> getUnplanneds() {
		try {
			return UnplannedDao.getInstance().getUnplannedsInProject(mId);
		} catch (DaoCheckException e) {
			logger.error("Error in ProjectObject: {}", e.getMessage(), e);
		}
		return Collections.emptyList();
	}

	public List<RetrospectiveObject> getRetrospectives() {
		try {
			return RetrospectiveDao.getInstance().getRetrospectivesByProjectId(mId);
		} catch (DaoCheckException e) {
			logger.error("Error in ProjectObject: {}", e.getMessage(), e);
		}
		return Collections.emptyList();
	}

	public List<TaskObject> getTasksWithNoParent() {
		try {
			return TaskDao.getInstance().getTasksWithoutStory(mId);
		} catch (DaoCheckException e) {
			logger.error("Error in ProjectObject: {}", e.getMessage(), e);
		}
		return Collections.emptyList();
	}

	public List<SprintObject> getSprints() {
		try {
			return SprintDao.getInstance().getSprintsByProjectId(mId);
		} catch (DaoCheckException e) {
			logger.error("Error in ProjectObject: {}", e.getMessage(), e);
			return new ArrayList<>();
		}
	}
	
	/**
	 * 取得目前時間所在的 sprint
	 * @return
	 */
	public SprintObject getCurrentSprint() {
		try {
			SprintObject sprint = SprintDao.getInstance().getCurrentSprintByProjectId(mId, new Date());
			if (sprint != null)
				return sprint;
		} catch (DaoCheckException ex) {
			logger.error("Failed to get current sprint with pid: {}. ex: {}", mId, ex.getMessage(), ex);
		}
		return getLatestSprint();
	}
	
	public SprintObject getLatestSprint() {
		try {
			return SprintDao.getInstance().getLatestSprintByProjectId(mId);
		} catch (DaoCheckException ex) {
			logger.error("Failed to get latest sprint with pid: {}. ex: {}", mId, ex.getMessage(), ex);
		}
		return null;
	}
	
	public ScrumRole getScrumRole(RoleEnum role) {
		return ProjectDao.getInstance().getScrumRole(mId, mName, role);
	}
	
	public void updateScrumRole(ScrumRole scrumRole) {
		ProjectDao.getInstance().updateScrumRole(mId, 
				RoleEnum.valueOf(scrumRole.getRoleName()), scrumRole);
	}
	
	/**
	 * 透過 Tag Name 取得 Tag
	 * @param name
	 * @param ProjectId
	 * @return
	 */
	public TagObject getTagByName(String name){
		try {
			return TagDao.getInstance().getTagByNameInSpecificProject(mId, name);
		} catch (DaoCheckException e) {
			logger.error("Error in ProjectObject: {}", e.getMessage(), e);
		}
		return null;
	}
	
	public List<TagObject> getTags() {
		try {
			return TagDao.getInstance().getTagsOfProject(mId);
		} catch (DaoCheckException e) {
			logger.error("Error in ProjectObject: {}", e.getMessage(), e);
		}
		return Collections.emptyList();
	}
	
	public List<ReleaseObject> getReleases() {
		try {
			return ReleaseDao.getInstance().getReleasesByProjectId(mId);
		} catch (DaoCheckException e) {
			logger.error("Error in ProjectObject: {}", e.getMessage(), e);
		}
		return Collections.emptyList();
	}
	
	@Override
    public void save() {
		if (exists()) {
			doUpdate();			
		} else {
			try {
				doCreate();
			} catch (DaoCheckException ex) {
				logger.error("Error in ProjectObject: {}", ex.getMessage(), ex);
			}
		}
    }

	@Override
    public void reload() {
		if (exists()) {
			ProjectObject project = ProjectDao.getInstance().get(mId);
			resetData(project);
		}
    }

	@Override
    public boolean delete() {
		boolean success = ProjectDao.getInstance().delete(mId);
		if (success) {
			mId = DEFAULT_VALUE;
		}
		return success;
    }
	
	private boolean exists() {
		ProjectObject projectById = ProjectDao.getInstance().get(mId);
		ProjectObject projectByName = ProjectDao.getInstance().get(mName);
		return projectById != null || projectByName != null;
	}
	
	private void resetData(ProjectObject project) {
		mId = project.getId();
		mName = project.getName();
		mComment = project.getComment();
		mAttachFileSize = project.getAttachFileSize();
		mManager = project.getManager();
		mCreateTime = project.getCreateTime();
		mUpdateTime = project.getUpdateTime();
	}
	
	private void doCreate() throws DaoCheckException {
		mId = ProjectDao.getInstance().create(this);
        reload();
	}
	
	private void doUpdate() {
		mUpdateTime = System.currentTimeMillis();
		ProjectDao.getInstance().update(this);
	}
}
