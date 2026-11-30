package ntut.csie.ezScrum.dao.vo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import org.codehaus.jettison.json.JSONArray;
import org.codehaus.jettison.json.JSONException;
import org.codehaus.jettison.json.JSONObject;

import ntut.csie.ezScrum.dao.RetrospectiveDao;
import ntut.csie.ezScrum.dao.SprintDao;
import ntut.csie.ezScrum.dao.StoryDao;
import ntut.csie.ezScrum.dao.UnplannedDao;
import ntut.csie.ezScrum.dao.consts.SprintFieldConsts;
import ntut.csie.ezScrum.dao.exception.DaoCheckException;
import ntut.csie.ezScrum.util.DateUtil;

public class SprintObject implements IBaseObject {
	private static final Logger logger = LoggerFactory.getLogger(SprintObject.class);
	
	private long id;
	private long sprintId;
	private long projectId;

	private int interval = 0;
	private int members = 0;
	private int availableHours = 0;
	private int focusFactor = 0;
	private String goal = "";
	private Date startDate = new Date();
	private Date demoDate = new Date();
	private Date endDate = new Date();
	private String demoPlace = "";
	private String dailyInfo = "";

	private long createTime = 0;
	private long updateTime = 0;

	public SprintObject() {}
	
	@Deprecated
	public SprintObject(long projectId) {
		this.projectId = projectId;
	}

	public SprintObject setId(long id) {
		this.id = id;
		return this;
	}

	public SprintObject setSprintId(long sprintId) {
		this.sprintId = sprintId;
		return this;
	}

	public SprintObject setProjectId(long projectId) {
		this.projectId = projectId;
		return this;
	}

	public SprintObject setInterval(int interval) {
		this.interval = interval;
		return this;
	}

	public SprintObject setMembers(int members) {
		this.members = members;
		return this;
	}

	public SprintObject setAvailableHours(int availableHours) {
		this.availableHours = availableHours;
		return this;
	}

	public SprintObject setFocusFactor(int focusFactor) {
		this.focusFactor = focusFactor;
		return this;
	}

	public SprintObject setGoal(String goal) {
		this.goal = goal;
		return this;
	}

	public SprintObject setStartDate(Date startDate) {
		this.startDate = startDate;
		return this;
	}

	public SprintObject setEndDate(Date endDate) {
		this.endDate = endDate;
		return this;
	}

	public SprintObject setDemoDate(Date demoDate) {
		this.demoDate = demoDate;
		return this;
	}

	public SprintObject setDemoPlace(String demoPlace) {
		this.demoPlace = demoPlace;
		return this;
	}

	public SprintObject setDailyInfo(String dailyInfo) {
		this.dailyInfo = dailyInfo;
		return this;
	}

	public SprintObject setCreateTime(long createTime) {
		this.createTime = createTime;
		return this;
	}

	public SprintObject setUpdateTime(long updateTime) {
		this.updateTime = updateTime;
		return this;
	}

	public long getId() {
		return id;
	}

	public long getSprintId() {
		return sprintId;
	}

	public long getProjectId() {
		return projectId;
	}

	public int getInterval() {
		return interval;
	}

	public int getMembers() {
		return members;
	}

	public int getAvailableHours() {
		return availableHours;
	}

	public int getFocusFactor() {
		return focusFactor;
	}

	public String getGoal() {
		return goal;
	}

	public Date getStartDate() {
		return startDate;
	}

	public Date getEndDate() {
		return endDate;
	}

	public Date getDemoDate() {
		return demoDate;
	}
	
	public String getStartDateString() {
		return DateUtil.dateToString(startDate);
	}

	public String getEndDateString() {
		return DateUtil.dateToString(endDate);
	}

	public String getDemoDateString() {
		return DateUtil.dateToString(demoDate);
	}

	public String getDemoPlace() {
		return demoPlace;
	}

	public String getDailyInfo() {
		return dailyInfo;
	}

	public long getCreateTime() {
		return createTime;
	}

	public long getUpdateTime() {
		return updateTime;
	}

	public static SprintObject get(long id) {
		try {
			return SprintDao.getInstance().get(id);
		} catch (DaoCheckException e) {
			logger.error("Error in SprintObject: {}", e.getMessage(), e);
			return null;
		}
	}

	public List<StoryObject> getStories() {
		try {
			return StoryDao.getInstance().getStoriesBySprintId(id);
		} catch (DaoCheckException ex) {
			logger.error("Error in SprintObject: {}", ex.getMessage(), ex);
		}
		return Collections.emptyList();
	}
	
	public List<RetrospectiveObject> getRetrospectiveByType(String type) {
		List<RetrospectiveObject> retrospectives = getRetrospectives();
		List<RetrospectiveObject> filteredRetrospectives = new ArrayList<>();
		for (RetrospectiveObject retrospective : retrospectives) {
			if (retrospective.getType().equals(type)) {
				filteredRetrospectives.add(retrospective);
			}
		}
		return filteredRetrospectives;
	}
	
	private List<RetrospectiveObject> getRetrospectives() {
		try {
			return RetrospectiveDao.getInstance().getRetrospectivesBySprintId(id);
		} catch (DaoCheckException e) {
			logger.error("Error in SprintObject: {}", e.getMessage(), e);
		}
		return Collections.emptyList();
	}

    public List<UnplannedObject> getUnplanneds() {
		try {
			return UnplannedDao.getInstance().getUnplannedBySprintId(id);
		} catch (DaoCheckException e) {
			logger.error("Error in SprintObject: {}", e.getMessage(), e);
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
				logger.error("Error in SprintObject: {}", ex.getMessage(), ex);
			}
		}
	}

	@Override
	public void reload() {
		try {
			SprintObject sprint = SprintDao.getInstance().get(id);
			resetData(sprint);
		} catch (DaoCheckException e) {
			logger.error("Error in SprintObject: {}", e.getMessage(), e);
		}
	}

	@Override
	public boolean delete() {
		return SprintDao.getInstance().delete(id);
	}

	private void doCreate() throws DaoCheckException {
		id = SprintDao.getInstance().create(this);
		reload();
	}

	private void doUpdate() {
		updateTime = System.currentTimeMillis();
		SprintDao.getInstance().update(this);
	}

	public void updateSprintId(long newSprintId) {
		sprintId = newSprintId;
		SprintDao.getInstance().updateSprintId(id, newSprintId);
	}

	private void resetData(SprintObject sprint) {
		id = sprint.getId();
		projectId = sprint.getProjectId();
		sprintId = sprint.getSprintId();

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
		try {
			SprintObject sprint = SprintDao.getInstance().get(id);
			return sprint != null;
		} catch (DaoCheckException e) {
			logger.error("Error in SprintObject: {}", e.getMessage(), e);
		}
		return false;
	}

	public boolean isBetweenCurrentDate(Date date) {
		return (date.after(startDate) && date.before(endDate));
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
	
	public double getLimitedPoint() {
		// 將判斷 aDay:hours can commit 為 0 時, 計算 sprint 天數 * focus factor
		// 的機制移除改為只計算 aDay:hours can commit * focus factor
		return availableHours* focusFactor * 0.01;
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
		if (startDate == null || endDate == null) {
			return null;
		}
		Date workDate = DateUtil.nearWorkDate(startDate, DateUtil.BACK_DIRECTION);
		if (workDate.getTime() > endDate.getTime())
			return startDate;
		return workDate;
	}
	
	public Date getSprintEndWorkDate() {
		if (startDate == null || endDate == null) {
			return null;
		}
		Date workDate = DateUtil.nearWorkDate(endDate, DateUtil.FRONT_DIRECTION);
		if (workDate.before(startDate))
			return endDate;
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

		sprintJson.put(SprintFieldConsts.ID, id)
				.put(SprintFieldConsts.PROJECT_ID, projectId)
				.put(SprintFieldConsts.SPRINT_ID, sprintId)
				.put(SprintFieldConsts.START_DATE, getStartDate())
				.put(SprintFieldConsts.END_DATE, getEndDateString())
				.put(SprintFieldConsts.INTERVAL, interval)
				.put(SprintFieldConsts.MEMBERS, members)
				.put(SprintFieldConsts.SPRINT_ID, sprintId)
				.put(SprintFieldConsts.GOAL, goal)
				.put(SprintFieldConsts.AVAILABLE_HOURS, availableHours)
				.put(SprintFieldConsts.FOCUS_FACTOR, focusFactor)
				.put(SprintFieldConsts.DEMO_DATE, getDemoDate())
				.put(SprintFieldConsts.DEMO_PLACE, demoPlace)
				.put(SprintFieldConsts.DAILY_INFO, dailyInfo)
				.put(SprintFieldConsts.CREATE_TIME, createTime)
				.put(SprintFieldConsts.UPDATE_TIME, updateTime)
				.put("totalStoryPoint", getTotalStoryPoints())
				.put("stories", storyJsonArray);
		return sprintJson;
	}
}
