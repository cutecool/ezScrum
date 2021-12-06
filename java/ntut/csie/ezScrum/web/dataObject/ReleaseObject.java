package ntut.csie.ezScrum.web.dataObject;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang.time.DateUtils;
import org.codehaus.jettison.json.JSONArray;
import org.codehaus.jettison.json.JSONException;
import org.codehaus.jettison.json.JSONObject;

import ntut.csie.ezScrum.dao.ReleaseDAO;
import ntut.csie.ezScrum.web.databaseEnum.ReleaseFieldConsts;
import ntut.csie.jcis.core.util.DateUtil;

public class ReleaseObject implements IBaseObject {
	private static final int DEFAULT_VALUE = -1;

	private long mId = DEFAULT_VALUE;
	private long mSerialId = DEFAULT_VALUE;
	private long mProjectId = DEFAULT_VALUE;

	private String mName = "";
	private String mDescription = "";
	private Date mStartDate = new Date();
	private Date mDueDate = new Date();

	private long mCreateTime = 0;
	private long mUpdateTime = 0;

	public ReleaseObject(long projectId) {
		mProjectId = projectId;
	}

	public ReleaseObject(long id, Long serialId, long projectId) {
		mId = id;
		mSerialId = serialId;
		mProjectId = projectId;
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
		mDueDate = DateUtil.dayFilter(dueDateString);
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
		return mId;
	}

	public long getSerialId() {
		return mSerialId;
	}

	public long getProjectId() {
		return mProjectId;
	}

	public String getName() {
		return mName;
	}

	public String getDescription() {
		return mDescription;
	}

	public String getStartDateString() {
		return DateUtil.formatBySlashForm(mStartDate);
	}

	public String getDueDateString() {
		return DateUtil.formatBySlashForm(mDueDate);
	}

	public long getCreateTime() {
		return mCreateTime;
	}

	public long getUpdateTime() {
		return mUpdateTime;
	}

	public static ReleaseObject get(long id) {
		return ReleaseDAO.getInstance().get(id);
	}

	@Override
	public void save() {
		if (exists()) {
			doUpdate();
		} else {
			doCreate();
		}
	}

	@Override
	public void reload() {
		if (exists()) {
			ReleaseObject sprint = ReleaseDAO.getInstance().get(mId);
			resetData(sprint);
		}
	}

	@Override
	public boolean delete() {
		boolean success = ReleaseDAO.getInstance().delete(mId);
		if (success) {
			mId = DEFAULT_VALUE;
			mSerialId = DEFAULT_VALUE;
			mProjectId = DEFAULT_VALUE;
		}
		return success;
	}

	public boolean containsSprint(SprintObject sprint) {
		Date sprintStartDate = DateUtil.dayFilter(sprint.getStartDateString());
		Date sprintDueDate = DateUtil.dayFilter(sprint.getDueDateString());
		boolean isContains = sprintStartDate.after(mStartDate)
				|| DateUtils.isSameDay(sprintStartDate, mStartDate);
		isContains &= sprintDueDate.before(mDueDate)
				|| DateUtils.isSameDay(sprintDueDate, mDueDate);
		return isContains;
	}

	public List<SprintObject> getSprintsByRelease() {
		List<SprintObject> sprints = new ArrayList<>();
		ProjectObject project = ProjectObject.get(mProjectId);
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
		return date.after(mStartDate) && date.before(mDueDate);
	}

	private void doCreate() {
		mId = ReleaseDAO.getInstance().create(this);
		reload();
	}

	private void doUpdate() {
		mUpdateTime = System.currentTimeMillis();
		ReleaseDAO.getInstance().update(this);
	}

	private void resetData(ReleaseObject release) {
		mId = release.getId();
		mProjectId = release.getProjectId();
		mSerialId = release.getSerialId();

		setName(release.getName());
		setDescription(release.getDescription());
		setStartDate(release.getStartDateString());
		setDueDate(release.getDueDateString());
		setCreateTime(release.getCreateTime());
		setUpdateTime(release.getUpdateTime());
	}

	private boolean exists() {
		ReleaseObject release = ReleaseDAO.getInstance().get(mId);
		return release != null;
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
		
		releaseJson.put(ReleaseFieldConsts.ID, mId)
				   .put(ReleaseFieldConsts.RELEASE_ID, mSerialId)
				   .put(ReleaseFieldConsts.PROJECT_ID, mProjectId)
				   .put(ReleaseFieldConsts.NAME, mName)
				   .put(ReleaseFieldConsts.DESCRIPTION, mDescription)
				   .put(ReleaseFieldConsts.START_DATE, getStartDateString())
				   .put(ReleaseFieldConsts.DEMO_DATE, getDueDateString())
				   .put(ReleaseFieldConsts.CREATE_TIME, mCreateTime)
				   .put(ReleaseFieldConsts.UPDATE_TIME, mUpdateTime)
				   .put("sprints", sprintJsonArray);
		return releaseJson;
	}

}
