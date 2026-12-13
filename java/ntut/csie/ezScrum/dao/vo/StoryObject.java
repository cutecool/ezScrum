package ntut.csie.ezScrum.dao.vo;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import org.apache.commons.collections.CollectionUtils;
import org.codehaus.jettison.json.JSONArray;
import org.codehaus.jettison.json.JSONException;
import org.codehaus.jettison.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ntut.csie.ezScrum.dao.AttachFileDao;
import ntut.csie.ezScrum.dao.HistoryDao;
import ntut.csie.ezScrum.dao.StoryDao;
import ntut.csie.ezScrum.dao.TagDao;
import ntut.csie.ezScrum.dao.TaskDao;
import ntut.csie.ezScrum.dao.consts.StoryFieldConsts;
import ntut.csie.ezScrum.dao.enums.HistoryType;
import ntut.csie.ezScrum.dao.enums.IssueType;
import ntut.csie.ezScrum.dao.enums.TaskStatus;
import ntut.csie.ezScrum.dao.exception.DaoCheckException;

public class StoryObject implements IBaseObject {
	
	private static Logger logger = LoggerFactory.getLogger(StoryObject.class);
	
	public static final int STATUS_UNCHECK = 0;
	public static final int STATUS_DONE = 1;
	public static final int NO_PARENT = -1;
	public static final int DEFAULT_VALUE = -1;
	
	private long storyObjectId = DEFAULT_VALUE;
	private long storyId = DEFAULT_VALUE;
	private long projectId = DEFAULT_VALUE;
	private Long sprintId;
	
	private String mName = "";
	private String mNotes = "";
	private String mHowToDemo = "";
	
	private int mImportance = 0;
	private int mValue = 0;
	private int mEstimate = 0;
	private int mStatus = STATUS_UNCHECK;
	
	private long mCreateTime = 0;
	private long mUpdateTime = 0;
	
	private List<Long> mCacheTagsId = new ArrayList<>();
	private boolean mUpdateTags = false;
	
	private List<HistoryObject> histories;
	
	public static StoryObject get(long id) {
		try {
			return StoryDao.getInstance().get(id);
		} catch (DaoCheckException e) {
			logger.error("Error in StoryObject: {}", e.getMessage(), e);
		}
		return null;
	}
	
	public StoryObject setId(long id) {
		this.storyObjectId = id;
		return this;
	}
	
	public StoryObject setStoryId(long storyId) {
		this.storyId = storyId;
		return this;
	}
	
	public StoryObject setProjectId(long projectId) {
		this.projectId = projectId;
		return this;
	}
	
	public StoryObject setName(String name) {
		mName = handleSpecialChar(name);
		return this;
	}
	
	public StoryObject setNotes(String notes) {
		mNotes = handleSpecialChar(notes);
		return this;
	}
	
	public StoryObject setHowToDemo(String howToDemo) {
		mHowToDemo = handleSpecialChar(howToDemo);
		return this;
	}
	
	public StoryObject setImportance(int importance) {
		mImportance= importance;
		return this;
	}
	
	public StoryObject setValue(int value) {
		mValue = value;
		return this;
	}
	
	public StoryObject setEstimate(int estimate) {
		mEstimate = estimate;
		return this;
	}
	
	public StoryObject setStatus(int status) {
		mStatus = status;
		return this;
	}
	
	public StoryObject setSprintId(Long sprintId) {
		this.sprintId = sprintId;
		return this;
	}
	
	public StoryObject setCreateTime(long createTime) {
		mCreateTime = createTime;
		return this;
	}
	
	public StoryObject setUpdateTime(long updateTime) {
		mUpdateTime = updateTime;
		return this;
	}
	
	public long getId() {
		return storyObjectId;
	}
	
	public long getProjectId() {
		return projectId;
	}
	
	public long getStoryId() {
		return storyId;
	}
	
	public String getName() {
		return mName;
	}
	
	public String getNotes() {
		return mNotes;
	}
	
	public String getHowToDemo() {
		return mHowToDemo;
	}
	
	public int getImportance() {
		return mImportance;
	}
	
	public int getEstimate() {
		return mEstimate;
	}
	
	public int getValue() {
		return mValue;
	}
	
	public int getStatus() {
		return mStatus;
	}
	
	public int getStatus(Date date) {
		long lastSecondOfTheDate = getLastMillisecondOfDate(date);
		int status = STATUS_UNCHECK;
		List<HistoryObject> histories = getHistories();
		for (HistoryObject history : histories) {
			long historyTime = history.getCreateTime();
			HistoryType historyType = history.getHistoryType();
			if (historyType == HistoryType.STATUS
					&& historyTime <= lastSecondOfTheDate) {
				String statusInHistory = history.getNewValue();
				if (statusInHistory != null && !statusInHistory.trim().isEmpty()) {
					status = StoryDao.parseStoryStatus(statusInHistory);
				}
			}
		}
		return status;
	}
	
	private long getLastMillisecondOfDate(Date date) {
		if (date == null) {
			date = new Date();
		}
		Calendar calendar = Calendar.getInstance();
		calendar.setTime(date);
		calendar.set(Calendar.HOUR_OF_DAY,
				calendar.getMaximum(Calendar.HOUR_OF_DAY));
		calendar.set(Calendar.MINUTE, calendar.getMaximum(Calendar.MINUTE));
		calendar.set(Calendar.SECOND, calendar.getMaximum(Calendar.SECOND));
		calendar.set(Calendar.MILLISECOND,
				calendar.getMaximum(Calendar.MILLISECOND));
		Date endOfDate = calendar.getTime();
		return endOfDate.getTime();
	}
	
	public String getStatusString() {
		if (mStatus == STATUS_UNCHECK) {
			return "new";
		} else {
			return "closed";
		}
	}
	
	public Long getSprintId() {
		return sprintId;
	}
	
	public long getCreateTime() {
		return mCreateTime;
	}
	
	public long getUpdateTime() {
		return mUpdateTime;
	}
	
	public List<TaskObject> getTasksBySpecificStory() {
		try {
			return TaskDao.getInstance().getTasksByStoryId(storyObjectId);
		} catch (DaoCheckException e) {
			logger.error("Error in StoryObject: {}", e.getMessage(), e);
		}
		return Collections.emptyList();
	}
	
	public List<HistoryObject> getHistories() {
		if (histories == null) {
			histories = new ArrayList<>();
			try {
				histories.addAll(HistoryDao.getInstance().getByIssue(storyObjectId, IssueType.STORY));
			} catch (DaoCheckException ex) {
				logger.error("Error in StoryObject: {}", ex.getMessage(), ex);
			}
		}
		return histories;
	}
	
	public List<AttachFileObject> getAttachFiles() {
		try {
			return AttachFileDao.getInstance().getAttachFilesByStoryId(storyObjectId);
		} catch (DaoCheckException e) {
			logger.error("Error in StoryObject: {}", e.getMessage(), e);
		}
		return Collections.emptyList();
	}
	
	public List<TagObject> getTags() {
		try {
			return TagDao.getInstance().getTagsOfStory(storyObjectId);
		} catch (DaoCheckException e) {
			logger.error("Error in StoryObject: {}", e.getMessage(), e);
		}
		return Collections.emptyList();
	}
	
	public List<Long> getTagsId() {
		ArrayList<Long> tagsId = new ArrayList<>();
		for (TagObject tag : getTags()) {
			tagsId.add(tag.getObjectId());
		}
		return tagsId;
	}
	
	public double getTotalTaskPoints() {
		List<TaskObject> tasks = getTasksBySpecificStory();
		double point = 0;
		for (TaskObject task : tasks) {
			point += task.getEstimate();
		}
		return point;
	}
	
	public double getTaskRemainsPoints() {
		List<TaskObject> tasks = getTasksBySpecificStory();
		double point = 0;
		for (TaskObject task : tasks) {
			if (task.getStatus() == TaskStatus.DONE) {
				continue;
			}
			point += task.getRemains();
		}
		return point;
	}
	
	public void removeTag(long tagId) {
		if (mCacheTagsId.isEmpty()) {
			mCacheTagsId = getTagsId();
		}
		
		for (int i = 0; i < mCacheTagsId.size(); i++) {
			long cacheTagId = mCacheTagsId.get(i);
			if (cacheTagId == tagId) {
				mCacheTagsId.remove(i);
				mUpdateTags = true;
			}
		}
	}
	
	public void addTag(long tagId) {
		if (mCacheTagsId.isEmpty()) {
			mCacheTagsId = getTagsId();
		}
		
		for (int i = 0; i < mCacheTagsId.size(); i++) {
			long cacheTagId = mCacheTagsId.get(i);
			if (cacheTagId == tagId) {
				return;
			}
		}
		mCacheTagsId.add(tagId);
		mUpdateTags = true;
	}
	
	public StoryObject setTags(List<Long> tagIds) {
		mCacheTagsId = tagIds;
		mUpdateTags = true;
		return this;
	}
	
	@Override
	public void save() {
		if (exists()) {
			try {
				doUpdate();
			} catch (DaoCheckException e) {
				logger.error("Error in StoryObject: {}", e.getMessage(), e);
			}
		} else {
			doCreate();
		}
		
		reloadHistory();
	}

	/**
	 * Update time will equal to parameter you passed.
	 * 
	 * @param specificTime
	 */
	public void save(long specificTime) {
		if (exists()) {
			try {
				mUpdateTime = specificTime;
				doUpdate(specificTime);
			} catch (DaoCheckException e) {
				logger.error("Error in StoryObject: {}", e.getMessage(), e);
			}
		} else {
			doCreate();
		}
		
		reloadHistory();
	}

	@Override
	public void reload() {
		try {
			StoryObject story = StoryDao.getInstance().get(storyObjectId);
			resetData(story);
		} catch (DaoCheckException e) {
			logger.error("Error in StoryObject: {}", e.getMessage(), e);
		}
			
	}
	
	private void reloadHistory() {
		histories = new ArrayList<>();
		try {
			histories.addAll(HistoryDao.getInstance().getByIssue(storyObjectId, IssueType.STORY));
		} catch (DaoCheckException ex) {
			logger.error("Error in StoryObject: {}", ex.getMessage(), ex);
		}
	}

	@Override
	public boolean delete() {
		HistoryDao.getInstance().deleteByIssue(storyObjectId, IssueType.STORY);
		boolean success = StoryDao.getInstance().delete(storyObjectId);
		if (success) {
			storyObjectId = DEFAULT_VALUE;
			storyId = DEFAULT_VALUE;
			projectId = DEFAULT_VALUE;
		}
		return success;
	}

	public String toString() {
		try {
			return toJSON().toString();			
		} catch(JSONException e) {
			return "JSON Exception";
		}
	}
	
	public boolean containsTask(TaskObject targetTask) {
		boolean isContainingTask = false;
		List<TaskObject> tasks = getTasksBySpecificStory();
		for (TaskObject task : tasks) {
			if (task.getId() == targetTask.getId()) {
				isContainingTask = true;
			}
		}
		return isContainingTask;
	}
	
	@Override
	public JSONObject toJSON() throws JSONException {
		JSONObject storyJson = new JSONObject();
		JSONArray taskJsonArray = new JSONArray();
		JSONArray historyJsonArray = new JSONArray();
		JSONArray tagJsonArray = new JSONArray();
		
		for (TaskObject task : getTasksBySpecificStory()) {
			taskJsonArray.put(task.toJSON());
		}
		
		for (HistoryObject history : getHistories()) {
			historyJsonArray.put(history.toJSON());
		}
		
		for (TagObject tag : getTags()) {
			tagJsonArray.put(tag.toJSON());
		}
		
		storyJson
			.put(StoryFieldConsts.ID, storyObjectId)
			.put(StoryFieldConsts.STORY_ID, storyId)
			.put(StoryFieldConsts.NAME, mName)
			.put(StoryFieldConsts.NOTES, mNotes)
			.put(StoryFieldConsts.HOW_TO_DEMO, mHowToDemo)
			.put(StoryFieldConsts.IMPORTANCE, mImportance)
			.put(StoryFieldConsts.VALUE, mValue)
			.put(StoryFieldConsts.ESTIMATION, mEstimate)
			.put(StoryFieldConsts.STATUS, mStatus)
			.put(StoryFieldConsts.SPRINT_ID, sprintId)
			.put("totalTaskPoint", getTotalTaskPoints())
			.put("tasks", taskJsonArray)
			.put("histories", historyJsonArray)
			.put("tags", tagJsonArray);
		
		return storyJson;
	}
	
	private boolean exists() {
		try {
			StoryObject story = StoryDao.getInstance().get(storyObjectId);
			return story != null;
		} catch (DaoCheckException e) {
			logger.error("Error in StoryObject: {}", e.getMessage(), e);
		}
		return false;
	}
	
	private static long normalizeSprintId(Long sprintId) {
		return (sprintId == null || sprintId <= 0) ? DEFAULT_VALUE : sprintId.longValue();
	}

	private void doCreate() {
		try {
			storyObjectId = StoryDao.getInstance().create(this);
		} catch (DaoCheckException e) {
			logger.error("Error in StoryObject: {}", e.getMessage(), e);
		}
		saveTags();
		reload();
		
		addHistory(HistoryType.CREATE_STORY, "", String.valueOf(storyObjectId), mCreateTime);
		long normalizedSprintId = normalizeSprintId(sprintId);
		if (normalizedSprintId != DEFAULT_VALUE) {
			// Append this story to sprint
			addHistory(HistoryType.APPEND_TO_SPRINT, "", String.valueOf(normalizedSprintId), mCreateTime);
		}
	}
	
	private void doUpdate() throws DaoCheckException {
		mUpdateTime = System.currentTimeMillis();
		StoryObject oldStory = StoryDao.getInstance().get(storyObjectId);
		StoryDao.getInstance().update(this);
		saveTags();
		
		if (!mName.equals(oldStory.getName())) {
			addHistory(HistoryType.NAME, oldStory.getName(), mName);
		}
		if (!mNotes.equals(oldStory.getNotes())) {
			addHistory(HistoryType.NOTE, oldStory.getNotes(), mNotes);
		}
		if (!mHowToDemo.equals(oldStory.getHowToDemo())) {
			addHistory(HistoryType.HOWTODEMO, oldStory.getHowToDemo(), mHowToDemo);
		}
		if (mImportance != oldStory.getImportance()) {
			addHistory(HistoryType.IMPORTANCE, oldStory.getImportance(), mImportance);
		}
		if (mValue != oldStory.getValue()) {
			addHistory(HistoryType.VALUE, oldStory.getValue(), mValue);
		}
		if (mEstimate != oldStory.getEstimate()) {
			addHistory(HistoryType.ESTIMATION, oldStory.getEstimate(), mEstimate);
		}
		if (mStatus != oldStory.getStatus()) {
			addHistory(HistoryType.STATUS, oldStory.getStatus(), mStatus);
		}
		long newSprintId = normalizeSprintId(sprintId);
		long oldSprintId = normalizeSprintId(oldStory.getSprintId());
		if (newSprintId != oldSprintId) {
			if (newSprintId == DEFAULT_VALUE) {
				// Remove this story from sprint
				addHistory(HistoryType.REMOVE_FROM_SPRINT, "", String.valueOf(oldSprintId));
			} else {
				// Append this story to sprint
				if (oldSprintId != DEFAULT_VALUE) {
					addHistory(HistoryType.REMOVE_FROM_SPRINT, "", String.valueOf(oldSprintId));
				}
				addHistory(HistoryType.APPEND_TO_SPRINT, "", String.valueOf(newSprintId));
			}
		}
	}
	
	private void doUpdate(long specificTime) throws DaoCheckException {
		StoryObject oldStory = StoryDao.getInstance().get(storyObjectId);
		StoryDao.getInstance().update(this);
		saveTags();
		
		if (!mName.equals(oldStory.getName())) {
			addHistory(HistoryType.NAME, oldStory.getName(), mName, specificTime);
		}
		if (!mNotes.equals(oldStory.getNotes())) {
			addHistory(HistoryType.NOTE, oldStory.getNotes(), mNotes, specificTime);
		}
		if (!mHowToDemo.equals(oldStory.getHowToDemo())) {
			addHistory(HistoryType.HOWTODEMO, oldStory.getHowToDemo(), mHowToDemo, specificTime);
		}
		if (mImportance != oldStory.getImportance()) {
			addHistory(HistoryType.IMPORTANCE, oldStory.getImportance(), mImportance, specificTime);
		}
		if (mValue != oldStory.getValue()) {
			addHistory(HistoryType.VALUE, oldStory.getValue(), mValue, specificTime);
		}
		if (mEstimate != oldStory.getEstimate()) {
			addHistory(HistoryType.ESTIMATION, oldStory.getEstimate(), mEstimate, specificTime);
		}
		if (mStatus != oldStory.getStatus()) {
			addHistory(HistoryType.STATUS, oldStory.getStatus(), mStatus, specificTime);
		}
		long newSprintId = normalizeSprintId(sprintId);
		long oldSprintId = normalizeSprintId(oldStory.getSprintId());
		if (newSprintId != oldSprintId) {
			if (newSprintId == DEFAULT_VALUE) {
				// Remove this story from sprint
				addHistory(HistoryType.REMOVE_FROM_SPRINT, "", String.valueOf(oldSprintId), specificTime);
			} else {
				// Append this story to sprint
				if (oldSprintId != DEFAULT_VALUE) {
					addHistory(HistoryType.REMOVE_FROM_SPRINT, "", String.valueOf(oldSprintId), specificTime);
				}
				addHistory(HistoryType.APPEND_TO_SPRINT, "", String.valueOf(newSprintId), specificTime);
			}
		}
	}
	
	private void addHistory(HistoryType type, int oldValue, int newValue) {
		addHistory(type, String.valueOf(oldValue), String.valueOf(newValue));
	}
	
	private void addHistory(HistoryType type, int oldValue, int newValue, long specificTime) {
		addHistory(type, String.valueOf(oldValue), String.valueOf(newValue), specificTime);
	}
	
	private void addHistory(HistoryType type, String oldValue, String newValue) {
		HistoryObject history = new HistoryObject();
		history.setIssueObjectId(storyObjectId).setIssueType(IssueType.STORY).setHistoryType(type)
			.setNewValue(newValue).setCreateTime(System.currentTimeMillis());
		HistoryDao.getInstance().create(history);
	}
	
	private void addHistory(HistoryType type, String oldValue, String newValue, long specificTime) {
		HistoryObject history = new HistoryObject();
		history.setIssueObjectId(storyObjectId).setIssueType(IssueType.STORY).setHistoryType(type)
			.setNewValue(newValue).setCreateTime(specificTime);
		HistoryDao.getInstance().create(history);
	}
	
	private void resetData(StoryObject story) {
		storyObjectId = story.getId();
		projectId = story.getProjectId();
		storyId = story.getStoryId();
		
		setName(story.getName());
		setNotes(story.getNotes());
		setHowToDemo(story.getHowToDemo());
		setImportance(story.getImportance());
		setValue(story.getValue());
		setEstimate(story.getEstimate());
		setStatus(story.getStatus());
		setSprintId(story.getSprintId());
		setCreateTime(story.getCreateTime());
		setUpdateTime(story.getUpdateTime());
		
		reloadHistory();
	}
	
	private boolean isTagExistingInStory(long tagId) {
		List<TagObject> tags = getTags();
		for (TagObject tag : tags) {
			if (tag.getObjectId() == tagId) {
				return true;
			}
		}
		return false;
	}
	
	private void removeTagFromDB(long tagId) throws DaoCheckException {
		TagObject tag = TagDao.getInstance().get(tagId);
		if (tag != null && isTagExistingInStory(tagId)) {
			TagDao.getInstance().removeTagFromStory(storyObjectId, tagId);
		}
	}
	
	private void addTagToDB(long tagId) throws DaoCheckException {
		TagObject tag = TagDao.getInstance().get(tagId);
		if (tag != null && !isTagExistingInStory(tagId)) {
			TagDao.getInstance().addTagToStory(storyObjectId, tagId, projectId);			
		}
	}
	
	@SuppressWarnings("unchecked")
	private void saveTags() {
		if (mUpdateTags) {
			List<Long> oldTags = new ArrayList<>();
			for (TagObject tag : getTags()) {
				oldTags.add(tag.getObjectId());
			}
			
			Collection<Long> deleteTags = CollectionUtils.subtract(oldTags, mCacheTagsId);
			Collection<Long> addTags = CollectionUtils.subtract(mCacheTagsId, oldTags);
			
			for (Long tagId : deleteTags) {
				try {
					removeTagFromDB(tagId);
				} catch (DaoCheckException ex) {
					logger.debug("Failed to remove tag. ex: {}", ex.getMessage(), ex);
				}
			}
			
			for (Long tagId : addTags) {
				try {
					addTagToDB(tagId);
				} catch (DaoCheckException ex) {
					logger.debug("Failed to add tag. ex: {}", ex.getMessage(), ex);
				}
			}
			
			mCacheTagsId = new ArrayList<>();
			mUpdateTags = false;
		}
	}
	
	private String handleSpecialChar(String str) {
		if (str.contains("\n")) {
			str = str.replace("\n", "<br/>");
		}
		return str;
	}
}
