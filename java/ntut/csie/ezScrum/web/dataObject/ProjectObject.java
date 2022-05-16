package ntut.csie.ezScrum.web.dataObject;

import java.util.List;

import org.codehaus.jettison.json.JSONException;
import org.codehaus.jettison.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import edu.emory.mathcs.backport.java.util.Collections;
import ntut.csie.ezScrum.dao.AccountDao;
import ntut.csie.ezScrum.dao.ProjectDao;
import ntut.csie.ezScrum.dao.ReleaseDao;
import ntut.csie.ezScrum.dao.SprintDAO;
import ntut.csie.ezScrum.dao.StoryDAO;
import ntut.csie.ezScrum.dao.TagDAO;
import ntut.csie.ezScrum.dao.TaskDAO;
import ntut.csie.ezScrum.dao.UnplannedDAO;
import ntut.csie.ezScrum.dao.exception.DaoCheckException;
import ntut.csie.ezScrum.pic.core.ScrumRole;
import ntut.csie.ezScrum.web.databaseEnum.ProjectFieldsConsts;
import ntut.csie.ezScrum.web.databaseEnum.RoleEnum;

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
	
	@Deprecated
	public ProjectObject(long id, String name) {
		mId = id;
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
		return StoryDAO.getInstance().getStoriesWithNoParent(mId);
	}
	
	// get all stories
	public List<StoryObject> getStories() {
		return StoryDAO.getInstance().getStoriesByProjectId(mId);
	}
	
	//get all unplanneds
	public List<UnplannedObject> getUnplanneds() {
		return UnplannedDAO.getInstance().getUnplannedsByProjectId(mId);
	}

	public List<TaskObject> getTasksWithNoParent() {
		return TaskDAO.getInstance().getTasksWithNoParent(mId);
	}

	public List<SprintObject> getSprints() {
		return SprintDAO.getInstance().getSprintsByProjectId(mId);
	}
	
	/**
	 * 取得目前時間所在的 sprint
	 * @return
	 */
	public SprintObject getCurrentSprint() {
		try {
			SprintObject sprint = SprintDAO.getInstance().getCurrentSprintByProjectId(mId);
			if (sprint != null)
				return sprint;
		} catch (DaoCheckException ex) {
			logger.error("Failed to get current sprint with pid: {}. ex: {}", mId, ex.getMessage(), ex);
		}
		return getLatestSprint();
	}
	
	/**
	 * 取得最新的 sprint (目前的時間點可能沒有 sprint)
	 * @return
	 */
	public SprintObject getLatestSprint() {
		try {
			SprintObject sprint = SprintDAO.getInstance().getLatestSprintByProjectId(mId);
			if (sprint != null)
				return sprint;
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
		return TagDAO.getInstance().getTagInProjectByName(mId, name);
	}
	
	public List<TagObject> getTags() {
		return TagDAO.getInstance().getTagsByProjectId(mId);
	}
	
	public List<ReleaseObject> getReleases() {
		try {
			return ReleaseDao.getInstance().getReleasesByProjectId(mId);
		} catch (DaoCheckException e) {
			e.printStackTrace();
			return Collections.emptyList();
		}
	}
	
	@Override
    public void save() {
		if (exists()) {
			doUpdate();			
		} else {
			try {
				doCreate();
			} catch (DaoCheckException ex) {
				ex.printStackTrace();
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
