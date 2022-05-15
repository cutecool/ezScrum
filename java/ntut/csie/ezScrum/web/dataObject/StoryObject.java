package ntut.csie.ezScrum.web.dataObject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.Date;
import java.util.List;

import org.apache.commons.collections.CollectionUtils;
import org.codehaus.jettison.json.JSONArray;
import org.codehaus.jettison.json.JSONException;
import org.codehaus.jettison.json.JSONObject;

import ntut.csie.ezScrum.dao.AttachFileDao;
import ntut.csie.ezScrum.dao.HistoryDAO;
import ntut.csie.ezScrum.dao.StoryDAO;
import ntut.csie.ezScrum.dao.TagDAO;
import ntut.csie.ezScrum.dao.TaskDAO;
import ntut.csie.ezScrum.web.databaseEnum.IssueTypeEnum;
import ntut.csie.ezScrum.web.databaseEnum.StoryFieldConsts;

public class StoryObject implements IBaseObject {
	public static final int STATUS_UNCHECK = 0;
	public static final int STATUS_DONE = 1;
	public static final int NO_PARENT = -1;
	public static final int DEFAULT_VALUE = -1;
	
	private long mId = DEFAULT_VALUE;
	private long mSerialId = DEFAULT_VALUE;
	private long mProjectId = DEFAULT_VALUE;
	private long mSprintId = DEFAULT_VALUE;
	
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
		return StoryDAO.getInstance().get(id);
	}
	
	public StoryObject(long projectId) {
		mProjectId = projectId;
	}
	
	public StoryObject(long id, long serialId, long projectId) {
		mId = id;
		mSerialId = serialId;
		mProjectId = projectId;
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
	
	public StoryObject setSprintId(long sprintId) {
		mSprintId = sprintId;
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
		return mId;
	}
	
	public long getProjectId() {
		return mProjectId;
	}
	
	public long getSerialId() {
		return mSerialId;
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
			int historyType = history.getHistoryType();
			if (historyType == HistoryObject.TYPE_STATUS
					&& historyTime <= lastSecondOfTheDate) {
				String statusInHistory = history.getNewValue();
				if (statusInHistory.equals(String.valueOf(STATUS_UNCHECK))) {
					status = STATUS_UNCHECK;
				} else if (history.getNewValue().equals(
						String.valueOf(STATUS_DONE))) {
					status = STATUS_DONE;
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
	
	public long getSprintId() {
		return mSprintId;
	}
	
	public long getCreateTime() {
		return mCreateTime;
	}
	
	public long getUpdateTime() {
		return mUpdateTime;
	}
	
	public List<TaskObject> getTasks() {
		return TaskDAO.getInstance().getTasksByStoryId(mId);
	}
	
	public List<HistoryObject> getHistories() {
		if (histories == null) {
			histories = new ArrayList<>();
			histories.addAll(HistoryDAO.getInstance().getHistoriesByIssue(mId, IssueTypeEnum.TYPE_STORY));
		}
		return histories;
	}
	
	public List<AttachFileObject> getAttachFiles() {
		return AttachFileDao.getInstance().getAttachFilesByStoryId(mId);
	}
	
	public List<TagObject> getTags() {
		return TagDAO.getInstance().getTagsByStoryId(mId);
	}
	
	public List<Long> getTagsId() {
		ArrayList<Long> tagsId = new ArrayList<>();
		for (TagObject tag : getTags()) {
			tagsId.add(tag.getId());
		}
		return tagsId;
	}
	
	public double getTotalTaskPoints() {
		List<TaskObject> tasks = getTasks();
		double point = 0;
		for (TaskObject task : tasks) {
			point += task.getEstimate();
		}
		return point;
	}
	
	public double getTaskRemainsPoints() {
		List<TaskObject> tasks = getTasks();
		double point = 0;
		for (TaskObject task : tasks) {
			if (task.getStatus() == TaskObject.STATUS_DONE) {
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
			doUpdate();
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
			mUpdateTime = specificTime;
			doUpdate(specificTime);
		} else {
			doCreate();
		}
		
		reloadHistory();
	}

	@Override
	public void reload() {
		if (exists()) {
			StoryObject story = StoryDAO.getInstance().get(mId);
			resetData(story);
		}
	}
	
	private void reloadHistory() {
		histories = new ArrayList<>();
		histories.addAll(HistoryDAO.getInstance().getHistoriesByIssue(mId, IssueTypeEnum.TYPE_STORY));
	}

	@Override
	public boolean delete() {
		HistoryDAO.getInstance().deleteByIssue(mId, IssueTypeEnum.TYPE_STORY);
		boolean success = StoryDAO.getInstance().delete(mId);
		if (success) {
			mId = DEFAULT_VALUE;
			mSerialId = DEFAULT_VALUE;
			mProjectId = DEFAULT_VALUE;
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
		List<TaskObject> tasks = getTasks();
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
		
		for (TaskObject task : getTasks()) {
			taskJsonArray.put(task.toJSON());
		}
		
		for (HistoryObject history : getHistories()) {
			historyJsonArray.put(history.toJSON());
		}
		
		for (TagObject tag : getTags()) {
			tagJsonArray.put(tag.toJSON());
		}
		
		storyJson
			.put(StoryFieldConsts.ID, mId)
			.put(StoryFieldConsts.STORY_ID, mSerialId)
			.put(StoryFieldConsts.NAME, mName)
			.put(StoryFieldConsts.NOTES, mNotes)
			.put(StoryFieldConsts.HOW_TO_DEMO, mHowToDemo)
			.put(StoryFieldConsts.IMPORTANCE, mImportance)
			.put(StoryFieldConsts.VALUE, mValue)
			.put(StoryFieldConsts.ESTIMATION, mEstimate)
			.put(StoryFieldConsts.STATUS, mStatus)
			.put(StoryFieldConsts.SPRINT_ID, mSprintId)
			.put("totalTaskPoint", getTotalTaskPoints())
			.put("tasks", taskJsonArray)
			.put("histories", historyJsonArray)
			.put("tags", tagJsonArray);
		
		return storyJson;
	}
	
	private boolean exists() {
		StoryObject story = StoryDAO.getInstance().get(mId);
		return story != null;
	}
	
	private void doCreate() {
		mId = StoryDAO.getInstance().create(this);
		saveTags();
		reload();
		HistoryDAO.getInstance().create(
				new HistoryObject(mId, IssueTypeEnum.TYPE_STORY,
						HistoryObject.TYPE_CREATE, "", "", mCreateTime));
		if (mSprintId != DEFAULT_VALUE) {
			// Append this story to sprint
			addHistory(HistoryObject.TYPE_APPEND, "", String.valueOf(mSprintId), mCreateTime);
		}
	}
	
	private void doUpdate() {
		mUpdateTime = System.currentTimeMillis();
		StoryObject oldStory = StoryDAO.getInstance().get(mId);
		StoryDAO.getInstance().update(this);
		saveTags();
		
		if (!mName.equals(oldStory.getName())) {
			addHistory(HistoryObject.TYPE_NAME, oldStory.getName(), mName);
		}
		if (!mNotes.equals(oldStory.getNotes())) {
			addHistory(HistoryObject.TYPE_NOTE, oldStory.getNotes(), mNotes);
		}
		if (!mHowToDemo.equals(oldStory.getHowToDemo())) {
			addHistory(HistoryObject.TYPE_HOWTODEMO, oldStory.getHowToDemo(), mHowToDemo);
		}
		if (mImportance != oldStory.getImportance()) {
			addHistory(HistoryObject.TYPE_IMPORTANCE, oldStory.getImportance(), mImportance);
		}
		if (mValue != oldStory.getValue()) {
			addHistory(HistoryObject.TYPE_VALUE, oldStory.getValue(), mValue);
		}
		if (mEstimate != oldStory.getEstimate()) {
			addHistory(HistoryObject.TYPE_ESTIMATE, oldStory.getEstimate(), mEstimate);
		}
		if (mStatus != oldStory.getStatus()) {
			addHistory(HistoryObject.TYPE_STATUS, oldStory.getStatus(), mStatus);
		}
		if (mSprintId != oldStory.getSprintId()) {
			if (mSprintId == DEFAULT_VALUE) {
				// Remove this story from sprint
				addHistory(HistoryObject.TYPE_REMOVE, "", String.valueOf(oldStory.getSprintId()));				
			} else if (mSprintId != DEFAULT_VALUE) {
				// Append this story to sprint
				if (oldStory.getSprintId() != DEFAULT_VALUE) {
					addHistory(HistoryObject.TYPE_REMOVE, "", String.valueOf(oldStory.getSprintId()));
				}
				addHistory(HistoryObject.TYPE_APPEND, "", String.valueOf(mSprintId));
			}
		}
	}
	
	private void doUpdate(long specificTime) {
		StoryObject oldStory = StoryDAO.getInstance().get(mId);
		StoryDAO.getInstance().update(this);
		saveTags();
		
		if (!mName.equals(oldStory.getName())) {
			addHistory(HistoryObject.TYPE_NAME, oldStory.getName(), mName, specificTime);
		}
		if (!mNotes.equals(oldStory.getNotes())) {
			addHistory(HistoryObject.TYPE_NOTE, oldStory.getNotes(), mNotes, specificTime);
		}
		if (!mHowToDemo.equals(oldStory.getHowToDemo())) {
			addHistory(HistoryObject.TYPE_HOWTODEMO, oldStory.getHowToDemo(), mHowToDemo, specificTime);
		}
		if (mImportance != oldStory.getImportance()) {
			addHistory(HistoryObject.TYPE_IMPORTANCE, oldStory.getImportance(), mImportance, specificTime);
		}
		if (mValue != oldStory.getValue()) {
			addHistory(HistoryObject.TYPE_VALUE, oldStory.getValue(), mValue, specificTime);
		}
		if (mEstimate != oldStory.getEstimate()) {
			addHistory(HistoryObject.TYPE_ESTIMATE, oldStory.getEstimate(), mEstimate, specificTime);
		}
		if (mStatus != oldStory.getStatus()) {
			addHistory(HistoryObject.TYPE_STATUS, oldStory.getStatus(), mStatus, specificTime);
		}
		if (mSprintId != oldStory.getSprintId()) {
			if (mSprintId == DEFAULT_VALUE) {
				// Remove this story from sprint
				addHistory(HistoryObject.TYPE_REMOVE, "", String.valueOf(oldStory.getSprintId()), specificTime);				
			} else if (mSprintId != DEFAULT_VALUE) {
				// Append this story to sprint
				if (oldStory.getSprintId() != DEFAULT_VALUE) {
					addHistory(HistoryObject.TYPE_REMOVE, "", String.valueOf(oldStory.getSprintId()), specificTime);
				}
				addHistory(HistoryObject.TYPE_APPEND, "", String.valueOf(mSprintId), specificTime);
			}
		}
	}
	
	private void addHistory(int type, int oldValue, int newValue) {
		addHistory(type, String.valueOf(oldValue), String.valueOf(newValue));
	}
	
	private void addHistory(int type, int oldValue, int newValue, long specificTime) {
		addHistory(type, String.valueOf(oldValue), String.valueOf(newValue), specificTime);
	}
	
	private void addHistory(int type, String oldValue, String newValue) {
		HistoryObject history = new HistoryObject(mId, IssueTypeEnum.TYPE_STORY,
				type, oldValue, newValue, System.currentTimeMillis());
		HistoryDAO.getInstance().create(history);
	}
	
	private void addHistory(int type, String oldValue, String newValue, long specificTime) {
		HistoryObject history = new HistoryObject(mId, IssueTypeEnum.TYPE_STORY,
				type, oldValue, newValue, specificTime);
		HistoryDAO.getInstance().create(history);
	}
	
	private void resetData(StoryObject story) {
		mId = story.getId();
		mProjectId = story.getProjectId();
		mSerialId = story.getSerialId();
		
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
			if (tag.getId() == tagId) {
				return true;
			}
		}
		return false;
	}
	
	private void removeTagFromDB(long tagId) {
		TagObject tag = TagDAO.getInstance().get(tagId);
		if (tag != null && isTagExistingInStory(tagId)) {
			TagDAO.getInstance().removeTagFromStory(mId, tagId);
		}
	}
	
	private void addTagToDB(long tagId) {
		TagObject tag = TagDAO.getInstance().get(tagId);
		if (tag != null && !isTagExistingInStory(tagId)) {
			TagDAO.getInstance().addTagToStory(mId, tagId);			
		}
	}
	
	@SuppressWarnings("unchecked")
	private void saveTags() {
		if (mUpdateTags) {
			List<Long> oldTags = new ArrayList<>();
			for (TagObject tag : getTags()) {
				oldTags.add(tag.getId());
			}
			
			Collection<Long> deleteTags = CollectionUtils.subtract(oldTags, mCacheTagsId);
			Collection<Long> addTags = CollectionUtils.subtract(mCacheTagsId, oldTags);
			
			for (Long tagId : deleteTags) {
				removeTagFromDB(tagId);
			}
			
			for (Long tagId : addTags) {
				addTagToDB(tagId);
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
