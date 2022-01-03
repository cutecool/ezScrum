package ntut.csie.ezScrum.web.dataObject;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.codehaus.jettison.json.JSONArray;
import org.codehaus.jettison.json.JSONException;
import org.codehaus.jettison.json.JSONObject;

import ntut.csie.ezScrum.dao.RetrospectiveDAO;
import ntut.csie.ezScrum.dao.SprintDAO;
import ntut.csie.ezScrum.dao.StoryDAO;
import ntut.csie.ezScrum.dao.UnplannedDAO;
import ntut.csie.ezScrum.util.DateUtil;
import ntut.csie.ezScrum.web.databaseEnum.SprintFieldConsts;

public class SprintObject implements IBaseObject {
	private static final int DEFAULT_VALUE = -1;

	private long mId = DEFAULT_VALUE;
	private long mSerialId = DEFAULT_VALUE;
	private long mProjectId = DEFAULT_VALUE;

	private int mInterval = 0;
	private int members = 0;
	private int mAvailableHours = 0;
	private int mFocusFactor = 0;
	private String mGoal = "";
	private Date startDate = new Date();
	private Date demoDate = new Date();
	private Date dueDate = new Date();
	private String mDemoPlace = "";
	private String mDailyInfo = "";

	private long mCreateTime = 0;
	private long mUpdateTime = 0;

	public SprintObject(long projectId) {
		mProjectId = projectId;
	}

	public SprintObject(long id, Long serialId, long projectId) {
		mId = id;
		mSerialId = serialId;
		mProjectId = projectId;
	}

	public SprintObject setInterval(int interval) {
		mInterval = interval;
		return this;
	}

	public SprintObject setMembers(int members) {
		this.members = members;
		return this;
	}

	public SprintObject setAvailableHours(int availableHours) {
		mAvailableHours = availableHours;
		return this;
	}

	public SprintObject setFocusFactor(int focusFactor) {
		mFocusFactor = focusFactor;
		return this;
	}

	public SprintObject setGoal(String goal) {
		mGoal = goal;
		return this;
	}

	public SprintObject setStartDate(Date startDate) {
		this.startDate = startDate;
		return this;
	}

	public SprintObject setDueDate(Date dueDate) {
		this.dueDate = dueDate;
		return this;
	}

	public SprintObject setDemoDate(Date demoDate) {
		this.demoDate = demoDate;
		return this;
	}

	public SprintObject setDemoPlace(String demoPlace) {
		mDemoPlace = demoPlace;
		return this;
	}

	public SprintObject setDailyInfo(String dailyInfo) {
		mDailyInfo = dailyInfo;
		return this;
	}

	public SprintObject setCreateTime(long createTime) {
		mCreateTime = createTime;
		return this;
	}

	public SprintObject setUpdateTime(long updateTime) {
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

	public int getInterval() {
		return mInterval;
	}

	public int getMembers() {
		return members;
	}

	public int getAvailableHours() {
		return mAvailableHours;
	}

	public int getFocusFactor() {
		return mFocusFactor;
	}

	public String getGoal() {
		return mGoal;
	}

	public Date getStartDate() {
		return startDate;
	}

	public Date getDueDate() {
		return dueDate;
	}

	public Date getDemoDate() {
		return demoDate;
	}
	
	public String getStartDateString() {
		return DateUtil.dateToString(startDate);
	}

	public String getDueDateString() {
		return DateUtil.dateToString(dueDate);
	}

	public String getDemoDateString() {
		return DateUtil.dateToString(demoDate);
	}

	public String getDemoPlace() {
		return mDemoPlace;
	}

	public String getDailyInfo() {
		return mDailyInfo;
	}

	public long getCreateTime() {
		return mCreateTime;
	}

	public long getUpdateTime() {
		return mUpdateTime;
	}

	public static SprintObject get(long id) {
		return SprintDAO.getInstance().get(id);
	}

	public List<StoryObject> getStories() {
		return StoryDAO.getInstance().getStoriesBySprintId(mId);
	}
	
	public List<RetrospectiveObject> getRetrospectiveByType(String type) {
		ArrayList<RetrospectiveObject> retrospectives = getRetrospectives();
		ArrayList<RetrospectiveObject> filteredRetrospectives = new ArrayList<>();
		for (RetrospectiveObject retrospective : retrospectives) {
			if (retrospective.getType().equals(type)) {
				filteredRetrospectives.add(retrospective);
			}
		}
		return filteredRetrospectives;
	}
	
	private ArrayList<RetrospectiveObject> getRetrospectives() {
		return RetrospectiveDAO.getInstance().getRetrospectivesBySprintId(mId);
	}

    public List<UnplannedObject> getUnplanneds() {
		return UnplannedDAO.getInstance().getUnplannedBySprintId(mId);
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
			SprintObject sprint = SprintDAO.getInstance().get(mId);
			resetData(sprint);
		}
	}

	@Override
	public boolean delete() {
		boolean success = SprintDAO.getInstance().delete(mId);
		if (success) {
			mId = DEFAULT_VALUE;
			mSerialId = DEFAULT_VALUE;
			mProjectId = DEFAULT_VALUE;
		}
		return success;
	}

	private void doCreate() {
		mId = SprintDAO.getInstance().create(this);
		reload();
	}

	private void doUpdate() {
		mUpdateTime = System.currentTimeMillis();
		SprintDAO.getInstance().update(this);
	}

	public void updateSerialId(long newSerialId) {
		mSerialId = newSerialId;
		SprintDAO.getInstance().updateSerialId(mId, newSerialId);
	}

	private void resetData(SprintObject sprint) {
		mId = sprint.getId();
		mProjectId = sprint.getProjectId();
		mSerialId = sprint.getSerialId();

		setInterval(sprint.getInterval());
		setMembers(sprint.getMembers());
		setAvailableHours(sprint.getAvailableHours());
		setFocusFactor(sprint.getFocusFactor());
		setGoal(sprint.getGoal());
		setStartDate(sprint.getStartDate());
		setDemoDate(sprint.getDemoDate());
		setDemoPlace(sprint.getDemoPlace());
		setDailyInfo(sprint.getDailyInfo());
		setCreateTime(sprint.getCreateTime());
		setUpdateTime(sprint.getUpdateTime());
	}

	private boolean exists() {
		SprintObject sprint = SprintDAO.getInstance().get(mId);
		return sprint != null;
	}

	public boolean isBetweenCurrentDate(Date date) {
		return (date.after(startDate) && date.before(dueDate));
	}

	public boolean containsStory(StoryObject story) {
		boolean isContainsStory = false;
		List<StoryObject> stories = getStories();
		for (StoryObject currentStory : stories) {
			if (currentStory.getId() == story.getId()) {
				isContainsStory = true;
			}
		}
		return isContainsStory;
	}

	public boolean containsTask(TaskObject task) {
		boolean isContainsTask = false;
		List<StoryObject> stories = getStories();
		for (StoryObject story : stories) {
			if (story.containsTask(task)) {
				isContainsTask = true;
			}
		}
		return isContainsTask;
	}
	
	public static long getNextSprintId() {
		return SprintDAO.getInstance().getNextSprintId();
	}
	
	public double getLimitedPoint() {
		// 將判斷 aDay:hours can commit 為 0 時, 計算 sprint 天數 * focus factor
		// 的機制移除改為只計算 aDay:hours can commit * focus factor
		return mAvailableHours* mFocusFactor * 0.01;
	}
	
	public double getTotalStoryPoints() {
		List<StoryObject> stories = getStories();
		double point = 0;
		for (StoryObject story : stories) {
			point += story.getEstimate();
		}
		return point;
	}
	
	public double getStoryUnclosedPoints() {
		List<StoryObject> stories = getStories();
		double point = 0;
		for (StoryObject story : stories) {
			if (story.getStatus() == StoryObject.STATUS_DONE) {
				continue;
			}
			point += story.getEstimate();
		}
		return point;
	}
	
	public double getTotalTaskPoints() {
		List<StoryObject> stories = getStories();
		double point = 0;
		for (StoryObject story : stories) {
			point += story.getTotalTaskPoints();
		}
		return point;
	}
	
	public double getTaskRemainsPoints() {
		List<StoryObject> stories = getStories();
		double point = 0;
		for (StoryObject story : stories) {
			point += story.getTaskRemainsPoints();
		}
		return point;
	}
	
	public Date getSprintStartWorkDate() {
		if (startDate == null || dueDate == null) {
			return null;
		}
		Date workDate = DateUtil.nearWorkDate(startDate, DateUtil.BACK_DIRECTION);
		if (workDate.getTime() > dueDate.getTime())
			return startDate;
		return workDate;
	}
	
	public Date getSprintEndWorkDate() {
		if (startDate == null || dueDate == null) {
			return null;
		}
		Date workDate = DateUtil.nearWorkDate(dueDate, DateUtil.FRONT_DIRECTION);
		if (workDate.before(startDate))
			return dueDate;
		return workDate;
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
		JSONObject sprintJson = new JSONObject();
		JSONArray storyJsonArray = new JSONArray();

		// sprint toJSON including stories to JSON
		for (StoryObject story : getStories()) {
			storyJsonArray.put(story.toJSON());
		}

		sprintJson.put(SprintFieldConsts.ID, mId).put(SprintFieldConsts.PROJECT_ID, mProjectId)
				.put(SprintFieldConsts.SPRINT_ID, mSerialId)
				.put(SprintFieldConsts.START_DATE, getStartDate())
//				.put(SprintFieldConsts.DUE_DATE, getDueDateString())
				.put(SprintFieldConsts.INTERVAL, mInterval)
				.put(SprintFieldConsts.MEMBERS, members)
				.put(SprintFieldConsts.SPRINT_ID, mSerialId)
				.put(SprintFieldConsts.GOAL, mGoal)
				.put(SprintFieldConsts.AVAILABLE_HOURS, mAvailableHours)
				.put(SprintFieldConsts.FOCUS_FACTOR, mFocusFactor)
				.put(SprintFieldConsts.DEMO_DATE, getDemoDate())
				.put(SprintFieldConsts.DEMO_PLACE, mDemoPlace)
				.put(SprintFieldConsts.DAILY_INFO, mDailyInfo)
				.put(SprintFieldConsts.CREATE_TIME, mCreateTime)
				.put(SprintFieldConsts.UPDATE_TIME, mUpdateTime)
				.put("totalStoryPoint", getTotalStoryPoints())
				.put("stories", storyJsonArray);
		return sprintJson;
	}
}
