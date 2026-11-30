package ntut.csie.ezScrum.dao.vo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang.time.DateUtils;
import org.codehaus.jettison.json.JSONArray;
import org.codehaus.jettison.json.JSONException;
import org.codehaus.jettison.json.JSONObject;

import ntut.csie.ezScrum.dao.ReleaseDao;
import ntut.csie.ezScrum.dao.consts.ReleaseFieldConsts;
import ntut.csie.ezScrum.dao.exception.DaoCheckException;
import ntut.csie.ezScrum.util.DateUtil;

public class ReleaseObject implements IBaseObject {
	private static final Logger logger = LoggerFactory.getLogger(ReleaseObject.class);
	private static final int DEFAULT_VALUE = -1;

	private long id = DEFAULT_VALUE;
	private long releaseId;
	private long projectId = DEFAULT_VALUE;

	private String mName = "";
	private String mDescription = "";
	private Date mStartDate = new Date();
	private Date mEndDate = new Date();

	private long mCreateTime = 0;
	private long mUpdateTime = 0;

	public ReleaseObject() {}
	
	@Deprecated
	public ReleaseObject(long projectId) {
		this.projectId = projectId;
	}

	public ReleaseObject setId(long id) {
		this.id = id;
		return this;
	}
	
	public ReleaseObject setReleaseId(long releaseId) {
		this.releaseId = releaseId;
		return this;
	}
	
	public ReleaseObject setProjectId(long projectId) {
		this.projectId = projectId;
		return this;
	}

	public ReleaseObject setName(String name) {
		mName = name;
		return this;
	}

	public ReleaseObject setDescription(String description) {
		mDescription = description;
		return this;
	}

	public ReleaseObject setStartDate(String startDateString) {
		mStartDate = DateUtil.dayFilter(startDateString);
		return this;
	}

	public ReleaseObject setDueDate(String dueDateString) {
		mEndDate = DateUtil.dayFilter(dueDateString);
		return this;
	}

	public ReleaseObject setCreateTime(long createTime) {
		mCreateTime = createTime;
		return this;
	}

	public ReleaseObject setUpdateTime(long updateTime) {
		mUpdateTime = updateTime;
		return this;
	}

	public long getId() {
		return id;
	}

	public long getReleaseId() {
		return releaseId;
	}

	public long getProjectId() {
		return projectId;
	}

	public String getName() {
		return mName;
	}

	public String getDescription() {
		return mDescription;
	}

	public String getStartDateString() {
		return DateUtil.dateToString(mStartDate);
	}

	public String getEndDateString() {
		return DateUtil.dateToString(mEndDate);
	}

	public long getCreateTime() {
		return mCreateTime;
	}

	public long getUpdateTime() {
		return mUpdateTime;
	}

	public static ReleaseObject get(long id) {
		try {
			return ReleaseDao.getInstance().get(id);
		} catch (DaoCheckException e) {
			logger.error("Error in ReleaseObject: {}", e.getMessage(), e);
			return null;
		}
	}

	@Override
	public void save() throws DaoCheckException {
		if (exists()) {
			doUpdate();
		} else {
			doCreate();
		}
	}

	@Override
	public void reload() {
		if (exists()) {
			try {
				ReleaseObject release = ReleaseDao.getInstance().get(id);
				resetData(release);
			} catch (DaoCheckException e) {
				logger.error("Error in ReleaseObject: {}", e.getMessage(), e);
			}
		}
	}

	@Override
	public boolean delete() {
		boolean success = ReleaseDao.getInstance().delete(id);
		if (success) {
			id = DEFAULT_VALUE;
			releaseId = DEFAULT_VALUE;
			projectId = DEFAULT_VALUE;
		}
		return success;
	}

	public boolean containsSprint(SprintObject sprint) {
		Date sprintStartDate = DateUtil.dayFilter(sprint.getStartDateString());
		Date sprintDueDate = DateUtil.dayFilter(sprint.getEndDateString());
		boolean isContains = sprintStartDate.after(mStartDate)
				|| DateUtils.isSameDay(sprintStartDate, mStartDate);
		isContains &= sprintDueDate.before(mEndDate)
				|| DateUtils.isSameDay(sprintDueDate, mEndDate);
		return isContains;
	}

	public List<SprintObject> getSprintsByRelease() {
		List<SprintObject> sprints = new ArrayList<>();
		ProjectObject project = ProjectObject.get(projectId);
		List<SprintObject> allSprints = project.getSprints();
		for (SprintObject sprint : allSprints) {
			if (containsSprint(sprint)) {
				sprints.add(sprint);
			}
		}
		return sprints;
	}

	public List<StoryObject> getStories() {
		List<SprintObject> sprints = getSprintsByRelease();
		List<StoryObject> stories = new ArrayList<>();
		for (SprintObject sprint : sprints) {
			stories.addAll(sprint.getStories());
		}
		return stories;
	}

	// 取得該日期前已完成的Story數量
	public double getDoneStoryByDate(Date date) {
		double count = 0;
		List<StoryObject> stories = getStories();
		for (StoryObject story : stories) {
			// Story Close 的時間
			int status = story.getStatus(date);
			if (status == StoryObject.STATUS_DONE) {
				count++;
			}
		}
		return count;
	}

	public double getDoneStoryAmount() {
		List<StoryObject> stories = getStories();
		double count = 0;
		for (StoryObject story : stories) {
			if (story.getStatus() == StoryObject.STATUS_DONE) {
				count++;
			}
		}
		return count;
	}
	
	public boolean contains(Date date) {
		return date.after(mStartDate) && date.before(mEndDate);
	}

	private void doCreate() throws DaoCheckException {
		id = ReleaseDao.getInstance().create(this);
		reload();
	}

	private void doUpdate() {
		ReleaseDao.getInstance().update(this);
	}

	private void resetData(ReleaseObject release) {
		id = release.getId();
		projectId = release.getProjectId();
		releaseId = release.getReleaseId();

		setName(release.getName());
		setDescription(release.getDescription());
		setStartDate(release.getStartDateString());
		setDueDate(release.getEndDateString());
		setCreateTime(release.getCreateTime());
		setUpdateTime(release.getUpdateTime());
	}

	private boolean exists() {
		try {
			ReleaseObject release = ReleaseDao.getInstance().get(id);
			return release != null;
		} catch (DaoCheckException e) {
			logger.error("Error in ReleaseObject: {}", e.getMessage(), e);
			return false;
		}
	}

	public String toString() {
		try {
			return toJSON().toString();
		} catch (JSONException e) {
			return "JSON Exception";
		}
	}

	@Override
	public JSONObject toJSON() throws JSONException {
		JSONObject releaseJson = new JSONObject();
		
		JSONArray sprintJsonArray = new JSONArray();
		for (SprintObject sprint : getSprintsByRelease()) {
			sprintJsonArray.put(sprint.toJSON());
		}
		
		releaseJson.put(ReleaseFieldConsts.ID, id)
				   .put(ReleaseFieldConsts.RELEASE_ID, releaseId)
				   .put(ReleaseFieldConsts.PROJECT_ID, projectId)
				   .put(ReleaseFieldConsts.NAME, mName)
				   .put(ReleaseFieldConsts.DESCRIPTION, mDescription)
				   .put(ReleaseFieldConsts.START_DATE, getStartDateString())
				   .put(ReleaseFieldConsts.END_DATE, getEndDateString())
				   .put(ReleaseFieldConsts.CREATE_TIME, mCreateTime)
				   .put(ReleaseFieldConsts.UPDATE_TIME, mUpdateTime)
				   .put("sprints", sprintJsonArray);
		return releaseJson;
	}

}
