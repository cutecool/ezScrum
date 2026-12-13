package ntut.csie.ezScrum.dao.vo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import org.apache.commons.collections.CollectionUtils;
import org.codehaus.jettison.json.JSONArray;
import org.codehaus.jettison.json.JSONException;
import org.codehaus.jettison.json.JSONObject;

import ntut.csie.ezScrum.dao.AccountDao;
import ntut.csie.ezScrum.dao.AttachFileDao;
import ntut.csie.ezScrum.dao.HistoryDao;
import ntut.csie.ezScrum.dao.TaskDao;
import ntut.csie.ezScrum.dao.consts.TaskFieldConsts;
import ntut.csie.ezScrum.dao.enums.HistoryType;
import ntut.csie.ezScrum.dao.enums.IssueType;
import ntut.csie.ezScrum.dao.enums.TaskStatus;
import ntut.csie.ezScrum.dao.exception.DaoCheckException;

public class TaskObject implements IBaseObject {
	private static final Logger logger = LoggerFactory.getLogger(TaskObject.class);
	
	private long objectId;
	private long viewId;
	private long projectId;
	private Long storyId;
	private long handlerId;
	private String name = "";
	private String notes = "";
	private double estimation = 0;
	private double remains = 0;
	private double actual = 0;
	private TaskStatus status = TaskStatus.UNCHECK;
	private long createTime;
	private long updateTime;
	
	private List<HistoryObject> hostories;

	public static TaskObject get(long id) {
		try {
			return TaskDao.getInstance().get(id);
		} catch (DaoCheckException e) {
			logger.error("Error in TaskObject: {}", e.getMessage(), e);
		}
		
		return null;
	}
	
	public TaskObject() {}

	@Deprecated
	public TaskObject(long projectId) {
		this.projectId = projectId;
	}

	public TaskObject setId(long id) {
		this.objectId = id;
		return this;
	}

	public TaskObject setTaskId(long taskId) {
		this.viewId = taskId;
		return this;
	}

	public TaskObject setProjectId(long projectId) {
		this.projectId = projectId;
		return this;
	}
	
	public TaskObject setName(String name) {
		this.name = handleSpecialChar(name);
		return this;
	}

	public TaskObject setHandlerId(long handlerId) {
		this.handlerId = handlerId;
		return this;
	}

	public TaskObject setEstimate(double estimate) {
		this.estimation = estimate;
		return this;
	}

	public TaskObject setRemains(double remains) {
		this.remains = remains;
		return this;
	}

	public TaskObject setActual(double actual) {
		this.actual = actual;
		return this;
	}

	public TaskObject setNotes(String notes) {
		this.notes = handleSpecialChar(notes);
		return this;
	}

	public TaskObject setStatus(TaskStatus status) {
		this.status = status;
		return this;
	}

	public TaskObject setStoryId(Long storyId) {
		this.storyId = storyId;
		return this;
	}

	public TaskObject setCreateTime(long createtime) {
		this.createTime = createtime;
		return this;
	}

	public TaskObject setUpdateTime(long updatetime) {
		this.updateTime = updatetime;
		return this;
	}

	@SuppressWarnings("unchecked")
	public TaskObject setPartnersId(List<Long> newPartnersId) {
		List<Long> oldPartnersId = getPartnersId();
		List<Long> intersectionPartnersId = (List<Long>) CollectionUtils.intersection(oldPartnersId, newPartnersId);
		List<Long> shouldRemovePartnersId = (List<Long>) CollectionUtils.subtract(oldPartnersId,
				intersectionPartnersId);
		List<Long> shouldAddPartnersId = (List<Long>) CollectionUtils.subtract(newPartnersId, intersectionPartnersId);
		for (long partnerId : shouldRemovePartnersId) {
			removePartner(partnerId);
		}
		for (long partnerId : shouldAddPartnersId) {
			addPartner(partnerId);
		}
		return this;
	}

	public void addPartner(long partnerId) {
		try {
			TaskDao.getInstance().addPartner(objectId, partnerId, projectId);
		} catch (DaoCheckException e) {
			logger.error("Error in TaskObject: {}", e.getMessage(), e);
		}
	}

	public void removePartner(long partnerId) {
		TaskDao.getInstance().removePartner(objectId, partnerId);
	}

	public long getId() {
		return objectId;
	}

	public long getTaskId() {
		return viewId;
	}

	public String getName() {
		return name;
	}

	public long getHandlerId() {
		return handlerId;
	}

	public AccountObject getHandler() {
		return AccountDao.getInstance().get(handlerId);
	}

	public double getEstimate() {
		return estimation;
	}

	public double getRemains() {
		return remains;
	}

	public double getActual() {
		return actual;
	}

	public String getNotes() {
		return notes;
	}

	public TaskStatus getStatus() {
		return status;
	}

	public TaskStatus getStatus(Date date) {
		long lastSecondOfTheDate = getLastMillisecondOfDate(date);
		List<HistoryObject> statusHistories = new ArrayList<>();
		for (HistoryObject history : getHistories()) {
			if (history.getHistoryType() == HistoryType.STATUS) {
				statusHistories.add(history);
			}
		}
		if (statusHistories.isEmpty()) {
			return this.status;
		}
		TaskStatus status = TaskStatus.UNCHECK;
		for (HistoryObject history : statusHistories) {
			if (history.getCreateTime() <= lastSecondOfTheDate) {
				String statusInHistory = history.getNewValue();
				if (statusInHistory != null && !statusInHistory.trim().isEmpty()) {
					status = TaskStatus.parse(statusInHistory);
				}
			}
		}
		return status;
	}

	/*
	 * 之後要拔掉,為了符合目前的IIssue
	 */
	@Deprecated
	public String getStatusString() {
		switch(status) {
		case UNCHECK:
			return TaskStatus.UNCHECK.getName();
		case CHECKOUT:
			return TaskStatus.CHECKOUT.getName();
		default:
			return TaskStatus.DONE.getName();
		}
	}

	public long getDoneTime() {
		long doneTime = 0;
		for (HistoryObject history : getHistories()) {
			long historyTime = history.getCreateTime();
			if (history.getHistoryType() == HistoryType.STATUS &&
				TaskStatus.parse(history.getNewValue()) == TaskStatus.DONE) {
				if (doneTime < historyTime) {
					doneTime = historyTime;
				}
			}
		}
		return doneTime;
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

	public double getRemains(Date date) {
		long lastSecondOfTheDate = getLastMillisecondOfDate(date);
		double remains = this.remains;
		List<HistoryObject> histories = getHistories();
		List<HistoryObject> remainsHistories = new ArrayList<>();
		List<HistoryObject> estimationHistories = new ArrayList<>();
		for (HistoryObject history : histories) {
			if (history.getHistoryType() == HistoryType.REMAINS) {
				remainsHistories.add(history);
			} else if (history.getHistoryType() == HistoryType.ESTIMATION) {
				estimationHistories.add(history);
			}
		}
		if (!remainsHistories.isEmpty()) {
			long firstRemainsTime = remainsHistories.get(0).getCreateTime();
			Double initialRemains = parseDoubleOrNull(remainsHistories.get(0).getOldValue());
			if (initialRemains == null) {
				initialRemains = resolveInitialRemainsFromEstimation(
						estimationHistories, lastSecondOfTheDate, firstRemainsTime);
			}
			remains = initialRemains;
		}
		for (HistoryObject remainsHistory : remainsHistories) {
			if (remainsHistory.getCreateTime() <= lastSecondOfTheDate) {
				Double remainsInHistory = parseDoubleOrNull(remainsHistory.getNewValue());
				if (remainsInHistory != null) {
					remains = remainsInHistory;
				}
			}
		}
		return remains;
	}

	private double resolveInitialRemainsFromEstimation(
			List<HistoryObject> estimationHistories, long lastSecondOfTheDate, long firstRemainsTime) {
		Double latestBeforeDate = null;
		Double earliestBeforeFirstRemains = null;
		long cutoff = Math.min(lastSecondOfTheDate, firstRemainsTime);
		for (HistoryObject history : estimationHistories) {
			Double parsed = parseDoubleOrNull(history.getNewValue());
			if (parsed == null) {
				continue;
			}
			long historyTime = history.getCreateTime();
			if (historyTime <= firstRemainsTime && earliestBeforeFirstRemains == null) {
				earliestBeforeFirstRemains = parsed;
			}
			if (historyTime <= cutoff) {
				latestBeforeDate = parsed;
			}
		}
		if (latestBeforeDate != null) {
			return latestBeforeDate;
		}
		if (earliestBeforeFirstRemains != null) {
			return earliestBeforeFirstRemains;
		}
		return this.estimation;
	}

	private static Double parseDoubleOrNull(String value) {
		if (value == null) {
			return null;
		}
		String trimmed = value.trim();
		if (trimmed.isEmpty()) {
			return null;
		}
		try {
			return Double.parseDouble(trimmed);
		} catch (NumberFormatException e) {
			return null;
		}
	}

	public long getProjectId() {
		return projectId;
	}

	public Long getStoryId() {
		return storyId;
	}

	public long getCreateTime() {
		return createTime;
	}

	public long getUpdateTime() {
		return updateTime;
	}

	public List<Long> getPartnersId() {
		try {
			return TaskDao.getInstance().getPartnersIdOfTask(objectId);
		} catch (DaoCheckException e) {
			logger.error("Error in TaskObject: {}", e.getMessage(), e);
		}
		return Collections.emptyList();
	}

	public List<AccountObject> getPartners() {
		List<AccountObject> partners = new ArrayList<>();
		List<Long> partnersId = getPartnersId();
		for (long partnerId : partnersId) {
			AccountObject partner = AccountDao.getInstance().get(partnerId);
			if (partner != null) {
				partners.add(partner);
			}
		}
		return partners;
	}

	public String getPartnersUsername() {
		StringBuilder partnersName = new StringBuilder();
		List<AccountObject> partners = getPartners();
		int partnersAmount = partners.size();
		int lastIndex = partnersAmount - 1;
		for (int i = 0; i < partnersAmount; i++) {
			partnersName.append(partners.get(i).getUsername());
			if (i != lastIndex) {
				partnersName.append(";");
			}
		}
		return partnersName.toString();
	}

	public String getPartnersDisplayName() {
		StringBuilder partnersName = new StringBuilder();
		List<AccountObject> partners = getPartners();
		int partnersAmount = partners.size();
		int lastIndex = partnersAmount - 1;
		for (int i = 0; i < partnersAmount; i++) {
			partnersName.append(partners.get(i).getDisplayName());
			if (i != lastIndex) {
				partnersName.append(";");
			}
		}
		return partnersName.toString();
	}

	public List<HistoryObject> getHistories() {
		if (hostories == null) {
			hostories = new ArrayList<>();
			try {
				hostories.addAll(HistoryDao.getInstance().getByIssue(objectId, IssueType.TASK));
			} catch (DaoCheckException ex) {
				logger.error("Error in TaskObject: {}", ex.getMessage(), ex);
			}
		}
		return hostories;
	}

	public List<AttachFileObject> getAttachFiles() {
		try {
			return AttachFileDao.getInstance().getAttachFilesByTaskId(objectId);
		} catch (DaoCheckException e) {
			logger.error("Error in TaskObject: {}", e.getMessage(), e);
			return Collections.emptyList();
		}
	}

	@Override
	public JSONObject toJSON() throws JSONException {
		JSONObject taskJson = new JSONObject();
		JSONArray partnerJsonArray = new JSONArray();
		JSONArray attachFileJsonArray = new JSONArray();
		JSONArray historyJsonArray = new JSONArray();

		for (AccountObject partner : getPartners()) {
			partnerJsonArray.put(partner.toJSON());
		}

		for (AttachFileObject file : getAttachFiles()) {
			attachFileJsonArray.put(file.toJSON());
		}

		for (HistoryObject history : getHistories()) {
			historyJsonArray.put(history.toJSON());
		}
		
		taskJson.put(TaskFieldConsts.NAME, name).put(TaskFieldConsts.ESTIMATION, estimation)
				.put(TaskFieldConsts.ACTUAL, actual).put(TaskFieldConsts.STORY_ID, storyId)
				.put(TaskFieldConsts.PROJECT_ID, projectId)
				.put(TaskFieldConsts.NOTES, notes).put(TaskFieldConsts.REMAIN, remains)
				.put(TaskFieldConsts.STATUS, status)
				.put(TaskFieldConsts.TASK_ID, viewId).put(TaskFieldConsts.ID, objectId)
				.put(TaskFieldConsts.CREATE_TIME, createTime)
				.put(TaskFieldConsts.UPDATE_TIME, updateTime)
				.put("partners", partnerJsonArray).put("attach_files", attachFileJsonArray)
				.put("histories", historyJsonArray);

		if (getHandler() != null) {
			taskJson.put(TaskFieldConsts.HANDLER, getHandler().toJSON());
		} else {
			taskJson.put(TaskFieldConsts.HANDLER, new JSONObject());
		}
		
		return taskJson;
	}

	public String toString() {
		try {
			return toJSON().toString();
		} catch (JSONException e) {
			return "JSON Exception";
		}
	}

	@Override
	public void save() {
		if (exists()) {
			doUpdate();
		} else {
			try {
				doCreate();
			} catch (DaoCheckException e) {
				logger.error("Error in TaskObject: {}", e.getMessage(), e);
			}
		}
	}

	/**
	 * Update time will equal to parameter you passed.
	 * 
	 * @param specificTime
	 */
	public void save(long specificTime) {
		if (exists()) {
			updateTime = specificTime;
			doUpdate(specificTime);
		} else {
			try {
				doCreate();
			} catch (DaoCheckException e) {
				logger.error("Error in TaskObject: {}", e.getMessage(), e);
			}
		}
	}

	@Override
	public void reload() {
		try {
			TaskObject task = TaskDao.getInstance().get(objectId);
			resetData(task);
		} catch (DaoCheckException e) {
			logger.error("Error in TaskObject: {}", e.getMessage(), e);
		}
	}

	@Override
	public boolean delete() {
		HistoryDao.getInstance().deleteByIssue(objectId, IssueType.TASK);
		return TaskDao.getInstance().delete(objectId);
	}

	private boolean exists() {
		try {
			TaskObject task = TaskDao.getInstance().get(objectId);
			return task != null;
		} catch (DaoCheckException e) {
			logger.error("Error in TaskObject: {}", e.getMessage(), e);
		}
		return false;
	}

	private void resetData(TaskObject task) {
		objectId = task.getId();
		viewId = task.getTaskId();
		projectId = task.getProjectId();
		setName(task.getName());
		setNotes(task.getNotes());
		setStoryId(task.getStoryId());
		setEstimate(task.getEstimate());
		setRemains(task.getRemains());
		setActual(task.getActual());
		setHandlerId(task.getHandlerId());
		setStatus(task.getStatus());
		setCreateTime(task.getCreateTime());
		setUpdateTime(task.getUpdateTime());
		hostories = null;
	}

	private void doCreate() throws DaoCheckException {
		// default remains hour should equal to estimate
		remains = estimation;

		objectId = TaskDao.getInstance().create(this);
		// 為了拿到 update time 來新增 history, 所以需要 reload 一次從 DB 拿回時間
		reload();
		
		HistoryObject history = new HistoryObject();
		history.setIssueObjectId(objectId).setIssueType(IssueType.TASK)
			.setHistoryType(HistoryType.CREATE_TASK).setCreateTime(createTime);
		HistoryDao.getInstance().create(history);
		// add task relation history
		long normalizedStoryId = normalizeStoryId(storyId);
		if (normalizedStoryId > 0) {
			addHistoryOfTaskAppendToStory(normalizedStoryId); // for task
			addHitoryOfStoryAddTask(normalizedStoryId); // for story
		}
	}

	private void doUpdate() {
		updateTime = System.currentTimeMillis();
		TaskObject oldTask = TaskObject.get(objectId);
		Objects.requireNonNull(oldTask);

		TaskDao.getInstance().update(this);
		if (!name.equals(oldTask.getName())) {
			addHistoryForTask(HistoryType.NAME, name);
		}
		if (!notes.equals(oldTask.getNotes())) {
			addHistoryForTask(HistoryType.NOTE, notes);
		}
		if (status != oldTask.getStatus()) {
			addHistoryForTask(HistoryType.STATUS, status.getName());
		}
		if (estimation != oldTask.getEstimate()) {
			addHistoryForTask(HistoryType.ESTIMATION, estimation);
		}
		if (actual != oldTask.getActual()) {
			addHistoryForTask(HistoryType.ACTUAL, actual);
		}
		if (remains != oldTask.getRemains()) {
			addHistoryForTask(HistoryType.REMAINS,	remains);
		}
		long newStoryId = normalizeStoryId(storyId);
		long oldStoryId = normalizeStoryId(oldTask.getStoryId());
		if (newStoryId != oldStoryId) {
			if (oldStoryId > 0) {
				addHistoryOfTaskRemoveFromStory(oldStoryId); // for task
				addHistoryOfStoryDropTask(oldStoryId); // for story
			}
			// task append to story
			if (newStoryId > 0) {
				addHistoryOfTaskAppendToStory(newStoryId); // for task
				addHitoryOfStoryAddTask(newStoryId); // for story
			}
		}
		if (handlerId != oldTask.getHandlerId()) {
			addHistoryForTask(HistoryType.HANDLER, handlerId);
		}
	}

	// for specific time update
	private void doUpdate(long specificTime) {
		TaskObject oldTask = TaskObject.get(objectId);
		Objects.requireNonNull(oldTask);
		
		TaskDao.getInstance().update(this);
		if (!name.equals(oldTask.getName())) {
			addHistoryForTaskWithTime(HistoryType.NAME, name, specificTime);
		}
		if (!notes.equals(oldTask.getNotes())) {
			addHistoryForTaskWithTime(HistoryType.NOTE, notes, specificTime);
		}
		if (estimation != oldTask.getEstimate()) {
			addHistoryForTaskWithTime(HistoryType.ESTIMATION, estimation, specificTime);
		}
		if (actual != oldTask.getActual()) {
			addHistoryForTaskWithTime(HistoryType.ACTUAL, actual, specificTime);
		}
		if (remains != oldTask.getRemains()) {
			addHistoryForTaskWithTime(HistoryType.REMAINS, remains, specificTime);
		}
		if (status != oldTask.getStatus()) {
			addHistoryForTaskWithTime(HistoryType.STATUS, status.getName(), specificTime);
		}
		long newStoryId = normalizeStoryId(storyId);
		long oldStoryId = normalizeStoryId(oldTask.getStoryId());
		if (newStoryId != oldStoryId) {
			// task drop from story
			if (oldStoryId > 0) {
				addHistoryOfTaskRemoveFromStory(oldStoryId, specificTime); // for task
				addHistoryOfStoryDropTask(oldStoryId, specificTime); // for story
			}
			// task append to story
			if (newStoryId > 0) {
				addHistoryOfTaskAppendToStory(newStoryId, specificTime);
				addHitoryOfStoryAddTask(newStoryId, specificTime);
			}
		}
		if (handlerId != oldTask.getHandlerId()) {
			addHistoryForTaskWithTime(HistoryType.HANDLER, handlerId, specificTime);
		}
	}

	private static long normalizeStoryId(Long storyId) {
		return (storyId != null && storyId > 0) ? storyId : 0L;
	}

	private void addHistoryOfTaskAppendToStory(long storyId) {
		addHistoryForTask(HistoryType.APPEND_TO_STORY, storyId);
	}
	
	private void addHitoryOfStoryAddTask(long storyId) {
		addHistoryForStory(HistoryType.ADD_TASK, storyId, String.valueOf(objectId));
	}

	private void addHistoryOfTaskRemoveFromStory(long storyId) {
		addHistoryForTask(HistoryType.REMOVE_FROM_STORY, storyId);
	}

	private void addHistoryOfStoryDropTask(long storyId) {
		addHistoryForStory(HistoryType.DROP_TASK, storyId, String.valueOf(objectId));
	}

	private void addHistoryForTask(HistoryType type, long newValue) {
		addHistoryForTask(type, String.valueOf(newValue));
	}

	private void addHistoryForTask(HistoryType type, double newValue) {
		addHistoryForTask(type, String.valueOf(newValue));
	}

	private void addHistoryForTask(HistoryType type, String newValue) {
		addHistoryToDB(objectId, IssueType.TASK, newValue, type, System.currentTimeMillis());
	}
	
	private void addHistoryForStory(HistoryType type, long storyId, String newValue) {
		addHistoryToDB(storyId, IssueType.STORY, newValue, type, System.currentTimeMillis());
	}

	// add history for specific time
	private void addHistoryOfTaskAppendToStory(long storyId, long specificTime) {
		addHistoryForTaskWithTime(HistoryType.APPEND_TO_STORY, String.valueOf(storyId), specificTime);
	}
	
	private void addHitoryOfStoryAddTask(long storyId, long specificTime) {
		addHistoryForStoryWithTime(HistoryType.ADD_TASK, storyId, String.valueOf(objectId), specificTime);
	}
	
	private void addHistoryOfTaskRemoveFromStory(long storyId, long specificTime) {
		addHistoryForTaskWithTime(HistoryType.REMOVE_FROM_STORY, String.valueOf(storyId), specificTime);
	}
	
	private void addHistoryOfStoryDropTask(long storyId, long specificTime) {
		addHistoryForStoryWithTime(HistoryType.DROP_TASK, storyId, String.valueOf(objectId), specificTime);
	}
	
	private void addHistoryForTaskWithTime(HistoryType type, long newValue, long specificTime) {
		addHistoryForTaskWithTime(type, String.valueOf(newValue), specificTime);
	}

	private void addHistoryForTaskWithTime(HistoryType type, double newValue, long specificTime) {
		addHistoryForTaskWithTime(type, String.valueOf(newValue), specificTime);
	}
	
	private void addHistoryForTaskWithTime(HistoryType type, String newValue, long specificTime) {
		addHistoryToDB(objectId, IssueType.TASK, newValue, type, specificTime);
	}
	
	private void addHistoryForStoryWithTime(HistoryType type, long storyId, String newValue, long specificTime) {
		addHistoryToDB(storyId, IssueType.STORY, newValue, type, specificTime);
	}
	
	private void addHistoryToDB(long issueId, IssueType issueType, String newValue, HistoryType type, long time) {
		HistoryObject history = new HistoryObject();
		history.setIssueObjectId(issueId).setIssueType(issueType).setNewValue(newValue)
			.setHistoryType(type).setCreateTime(time);
		HistoryDao.getInstance().create(history);
		if (issueType == IssueType.TASK) {
			hostories = null;
		}
	}
	
	private String handleSpecialChar(String str) {
		if (str.contains(System.lineSeparator())) {
			str = str.replace(System.lineSeparator(), "<br/>");
		}
		return str;
	}
}
