package ntut.csie.ezScrum.web.dataObject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import org.apache.commons.collections.CollectionUtils;
import org.codehaus.jettison.json.JSONArray;
import org.codehaus.jettison.json.JSONException;
import org.codehaus.jettison.json.JSONObject;

import ntut.csie.ezScrum.dao.AccountDao;
import ntut.csie.ezScrum.dao.AttachFileDao;
import ntut.csie.ezScrum.dao.HistoryDAO;
import ntut.csie.ezScrum.dao.TaskDao;
import ntut.csie.ezScrum.dao.exception.DaoCheckException;
import ntut.csie.ezScrum.web.databaseEnum.IssueType;
import ntut.csie.ezScrum.web.databaseEnum.TaskFieldConsts;

public class TaskObject implements IBaseObject {
	public static final int STATUS_UNCHECK = 1;
	public static final int STATUS_CHECK = 2;
	public static final int STATUS_DONE = 3;
	public static final int NO_PARENT = -1;
	private static final int DEFAULT_VALUE = -1;
	private long id = DEFAULT_VALUE;
	private long taskId = DEFAULT_VALUE;
	private long projectId = DEFAULT_VALUE;
	private Long storyId;
	private long mHandlerId = DEFAULT_VALUE;
	private String mName = "";
	private String mNotes = "";
	private int estimation = 0;
	private int mRemains = 0;
	private int mActual = 0;
	private int mStatus = STATUS_UNCHECK;
	private long mCreateTime = DEFAULT_VALUE;
	private long mUpdateTime = DEFAULT_VALUE;
	
	private List<HistoryObject> hostories;

	public static TaskObject get(long id) {
		try {
			return TaskDao.getInstance().get(id);
		} catch (DaoCheckException e) {
			e.printStackTrace();
		}
		
		return null;
	}
	
	public TaskObject() {}

	@Deprecated
	public TaskObject(long projectId) {
		this.projectId = projectId;
	}

	public TaskObject setId(long id) {
		this.id = id;
		return this;
	}

	public TaskObject setTaskId(long taskId) {
		this.taskId = taskId;
		return this;
	}

	public TaskObject setProjectId(long projectId) {
		this.projectId = projectId;
		return this;
	}
	
	public TaskObject setName(String name) {
		mName = handleSpecialChar(name);
		return this;
	}

	public TaskObject setHandlerId(long handlerId) {
		mHandlerId = handlerId;
		return this;
	}

	public TaskObject setEstimate(int estimate) {
		estimation = estimate;
		return this;
	}

	public TaskObject setRemains(int remains) {
		mRemains = remains;
		return this;
	}

	public TaskObject setActual(int actual) {
		mActual = actual;
		return this;
	}

	public TaskObject setNotes(String notes) {
		mNotes = handleSpecialChar(notes);
		return this;
	}

	public TaskObject setStatus(int status) {
		mStatus = status;
		return this;
	}

	public TaskObject setStoryId(Long storyId) {
		this.storyId = storyId;
		return this;
	}

	public TaskObject setCreateTime(long createtime) {
		mCreateTime = createtime;
		return this;
	}

	public TaskObject setUpdateTime(long updatetime) {
		mUpdateTime = updatetime;
		return this;
	}

	@SuppressWarnings("unchecked")
	public TaskObject setPartnersId(List<Long> newPartnersId) {
		List<Long> oldPartnersId = getPartnersId();
		List<Long> intersectionPartnersId = (List<Long>) CollectionUtils
				.intersection(oldPartnersId, newPartnersId);
		List<Long> shouldRemovePartnersId = (List<Long>) CollectionUtils
				.subtract(oldPartnersId, intersectionPartnersId);
		List<Long> shouldAddPartnersId = (List<Long>) CollectionUtils.subtract(
				newPartnersId, intersectionPartnersId);
		for (long partnerId : shouldRemovePartnersId) {
			TaskDao.getInstance().removePartner(id, partnerId);
		}
		for (long partnerId : shouldAddPartnersId) {
			addPartner(partnerId);
		}
		return this;
	}

	public void addPartner(long partnerId) {
		try {
			TaskDao.getInstance().addPartner(id, partnerId, projectId);
		} catch (DaoCheckException e) {
			e.printStackTrace();
		}
	}

	public void removePartner(long partnerId) {
		TaskDao.getInstance().removePartner(id, partnerId);
	}

	public long getId() {
		return id;
	}

	public long getTaskId() {
		return taskId;
	}

	public String getName() {
		return mName;
	}

	public long getHandlerId() {
		return mHandlerId;
	}

	public AccountObject getHandler() {
		return AccountDao.getInstance().get(mHandlerId);
	}

	public int getEstimate() {
		return estimation;
	}

	public int getRemains() {
		return mRemains;
	}

	public int getActual() {
		return mActual;
	}

	public String getNotes() {
		return mNotes;
	}

	public int getStatus() {
		return mStatus;
	}

	public int getStatus(Date date) {
		long lastSecondOfTheDate = getLastMillisecondOfDate(date);
		int status = STATUS_UNCHECK;
		for (HistoryObject history : getHistories()) {
			long historyTime = history.getCreateTime();
			int historyType = history.getHistoryType();
			if (historyType == HistoryObject.TYPE_STATUS
					&& historyTime <= lastSecondOfTheDate) {
				String statusInHistory = history.getNewValue();
				if (statusInHistory.equals(String.valueOf(STATUS_CHECK))) {
					status = STATUS_CHECK;
				} else if (history.getNewValue().equals(
						String.valueOf(STATUS_DONE))) {
					status = STATUS_DONE;
				} else if (history.getNewValue().equals(
						String.valueOf(STATUS_UNCHECK))) {
					status = STATUS_UNCHECK;
				}
			}
		}
		return status;
	}

	/*
	 * 之後要拔掉,為了符合目前的IIssue
	 */
	public String getStatusString() {
		if (mStatus == STATUS_UNCHECK) {
			return "new";
		} else if (mStatus == STATUS_CHECK) {
			return "assigned";
		} else {
			return "closed";
		}
	}

	public long getDoneTime() {
		long doneTime = 0;
		for (HistoryObject history : getHistories()) {
			long historyTime = history.getCreateTime();
			if (history.getHistoryType() == HistoryObject.TYPE_STATUS
					&& history.getNewValue()
							.equals(String.valueOf(STATUS_DONE))) {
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
		double remains = mRemains;
		List<HistoryObject> histories = getHistories();
		List<HistoryObject> remainsHistories = new ArrayList<>();
		for (HistoryObject history : histories) {
			if (history.getHistoryType() == HistoryObject.TYPE_REMAIMS) {
				remainsHistories.add(history);
			}
		}
		if (!remainsHistories.isEmpty()) {
			String firstRemainsOldValue = remainsHistories.get(0).getOldValue();
			remains = Double.parseDouble(firstRemainsOldValue); // Because
																// create task
																// no remains
																// history, get
																// first remains
																// history old
																// value
		}
		for (HistoryObject remainsHistory : remainsHistories) {
			if (remainsHistory.getCreateTime() <= lastSecondOfTheDate) {
				String remainsInHistory = remainsHistory.getNewValue();
				remains = Double.parseDouble(remainsInHistory);
			}
		}
		return remains;
	}

	public long getProjectId() {
		return projectId;
	}

	public Long getStoryId() {
		return storyId;
	}

	public long getCreateTime() {
		return mCreateTime;
	}

	public long getUpdateTime() {
		return mUpdateTime;
	}

	public List<Long> getPartnersId() {
		try {
			return TaskDao.getInstance().getPartnersIdOfTask(id);
		} catch (DaoCheckException e) {
			e.printStackTrace();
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

	public List<HistoryObject> getHistories() {
		if (hostories == null) {
			hostories = new ArrayList<>();
			hostories.addAll(HistoryDAO.getInstance().getHistoriesByIssue(id, IssueType.TASK));
		}
		return hostories;
	}

	public List<AttachFileObject> getAttachFiles() {
		try {
			return AttachFileDao.getInstance().getAttachFilesByTaskId(id);
		} catch (DaoCheckException e) {
			e.printStackTrace();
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
		
		taskJson.put(TaskFieldConsts.NAME, mName).put(TaskFieldConsts.ESTIMATION, estimation)
				.put(TaskFieldConsts.ACTUAL, mActual).put(TaskFieldConsts.STORY_ID, storyId)
				.put(TaskFieldConsts.PROJECT_ID, projectId)
				.put(TaskFieldConsts.NOTES, mNotes).put(TaskFieldConsts.REMAIN, mRemains)
				.put(TaskFieldConsts.STATUS, mStatus)
				.put(TaskFieldConsts.TASK_ID, taskId).put(TaskFieldConsts.ID, id)
				.put(TaskFieldConsts.CREATE_TIME, mCreateTime)
				.put(TaskFieldConsts.UPDATE_TIME, mUpdateTime)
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
				e.printStackTrace();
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
			mUpdateTime = specificTime;
			doUpdate(specificTime);
		} else {
			try {
				doCreate();
			} catch (DaoCheckException e) {
				e.printStackTrace();
			}
		}
	}

	@Override
	public void reload() {
		try {
			TaskObject task = TaskDao.getInstance().get(id);
			resetData(task);
		} catch (DaoCheckException e) {
			e.printStackTrace();
		}
	}

	@Override
	public boolean delete() {
		HistoryDAO.getInstance().deleteByIssue(id, IssueType.TASK);
		boolean success = TaskDao.getInstance().delete(id);
		if (success) {
			id = DEFAULT_VALUE;
			taskId = DEFAULT_VALUE;
			projectId = DEFAULT_VALUE;
		}
		return success;
	}

	private boolean exists() {
		try {
			TaskObject task = TaskDao.getInstance().get(id);
			return task != null;
		} catch (DaoCheckException e) {
			e.printStackTrace();
		}
		return false;
	}

	private void resetData(TaskObject task) {
		id = task.getId();
		taskId = task.getTaskId();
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
	}

	private void doCreate() throws DaoCheckException {
		// default remains hour should equal to estimate
		mRemains = estimation;

		id = TaskDao.getInstance().create(this);
		// 為了拿到 update time 來新增 history, 所以需要 reload 一次從 DB 拿回時間
		reload();
		HistoryDAO.getInstance().create(
				new HistoryObject(id, IssueType.TASK,
						HistoryObject.TYPE_CREATE, "", "", mCreateTime));
		// add task relation history
		if (storyId > 0) {
			addHistoryOfAddRelation(storyId, id);
		}
	}

	private void doUpdate() {
		mUpdateTime = System.currentTimeMillis();
		TaskObject oldTask = TaskObject.get(id);

		TaskDao.getInstance().update(this);
		if (!mName.equals(oldTask.getName())) {
			addHistory(HistoryObject.TYPE_NAME, oldTask.getName(), mName);
		}
		if (!mNotes.equals(oldTask.getNotes())) {
			addHistory(HistoryObject.TYPE_NOTE, oldTask.getNotes(), mNotes);
		}
		if (mStatus != oldTask.getStatus()) {
			addHistory(HistoryObject.TYPE_STATUS, oldTask.getStatus(), mStatus);
		}
		if (estimation != oldTask.getEstimate()) {
			addHistory(HistoryObject.TYPE_ESTIMATE, oldTask.getEstimate(),
					estimation);
		}
		if (mActual != oldTask.getActual()) {
			addHistory(HistoryObject.TYPE_ACTUAL, oldTask.getActual(), mActual);
		}
		if (mRemains != oldTask.getRemains()) {
			addHistory(HistoryObject.TYPE_REMAIMS, oldTask.getRemains(),
					mRemains);
		}
		if (storyId != oldTask.getStoryId()) {
			// task drop from story
			if (storyId <= 0 && oldTask.getStoryId() > 0) {
				addHistoryOfTaskRemoveFromStory(oldTask.getStoryId(), id); // for task
				addHistoryOfStoryDropTask(oldTask.getStoryId(), id); // for
																		// story
			}
			// task append to story
			else if (storyId > 0 && oldTask.getStoryId() <= 0) {
				addHistoryOfAddRelation(storyId, id);
			}
		}
		if (mHandlerId != oldTask.getHandlerId()) {
			addHistory(HistoryObject.TYPE_HANDLER, oldTask.getHandlerId(),
					mHandlerId);
		}
	}

	// for specific time update
	private void doUpdate(long specificTime) {
		TaskObject oldTask = TaskObject.get(id);
		TaskDao.getInstance().update(this);
		if (!mName.equals(oldTask.getName())) {
			addHistory(HistoryObject.TYPE_NAME, oldTask.getName(), mName,
					specificTime);
		}
		if (!mNotes.equals(oldTask.getNotes())) {
			addHistory(HistoryObject.TYPE_NOTE, oldTask.getNotes(), mNotes,
					specificTime);
		}
		if (estimation != oldTask.getEstimate()) {
			addHistory(HistoryObject.TYPE_ESTIMATE, oldTask.getEstimate(),
					estimation, specificTime);
		}
		if (mActual != oldTask.getActual()) {
			addHistory(HistoryObject.TYPE_ACTUAL, oldTask.getActual(), mActual,
					specificTime);
		}
		if (mRemains != oldTask.getRemains()) {
			addHistory(HistoryObject.TYPE_REMAIMS, oldTask.getRemains(),
					mRemains, specificTime);
		}
		if (mStatus != oldTask.getStatus()) {
			addHistory(HistoryObject.TYPE_STATUS, oldTask.getStatus(), mStatus,
					specificTime);
		}
		if (storyId != oldTask.getStoryId()) {
			// task drop from story
			if (storyId <= 0 && oldTask.getStoryId() > 0) {
				addHistoryOfTaskRemoveFromStory(oldTask.getStoryId(), id, specificTime); // for
																				// task
				addHistoryOfStoryRemoveTask(oldTask.getStoryId(), id,
						specificTime); // for story
			}
			// task append to story
			else if (storyId > 0 && oldTask.getStoryId() <= 0) {
				addHistoryOfAddRelation(storyId, id, specificTime);
			}
		}
		if (mHandlerId != oldTask.getHandlerId()) {
			addHistory(HistoryObject.TYPE_HANDLER, oldTask.getHandlerId(),
					mHandlerId, specificTime);
		}
	}

	private void addHistoryOfAddRelation(long storyId, long taskId) {
		addHistory(HistoryObject.TYPE_APPEND, "", String.valueOf(storyId));
		HistoryObject history = new HistoryObject(storyId,
				IssueType.STORY, HistoryObject.TYPE_ADD, "",
				String.valueOf(id), System.currentTimeMillis());
		HistoryDAO.getInstance().create(history);
	}

	// addHistoryOfAddRelation for specific time
	private void addHistoryOfAddRelation(long storyId, long taskId,
			long specificTime) {
		addHistory(HistoryObject.TYPE_APPEND, "", String.valueOf(storyId));
		HistoryObject history = new HistoryObject(storyId,
				IssueType.STORY, HistoryObject.TYPE_ADD, "",
				String.valueOf(id), specificTime);
		HistoryDAO.getInstance().create(history);
	}

	private void addHistoryOfTaskRemoveFromStory(long storyId, long taskId) {
		addHistory(HistoryObject.TYPE_REMOVE, "", String.valueOf(storyId));
	}

	// addHistoryOfTaskDropFromStory for specific time
	private void addHistoryOfTaskRemoveFromStory(long storyId, long taskId,
			long specificTime) {
		addHistory(HistoryObject.TYPE_REMOVE, "", String.valueOf(storyId),
				specificTime);
	}

	private void addHistoryOfStoryDropTask(long storyId, long taskId) {
		HistoryObject history = new HistoryObject(storyId,
				IssueType.STORY, HistoryObject.TYPE_DROP, "",
				String.valueOf(id), System.currentTimeMillis());
		HistoryDAO.getInstance().create(history);
	}

	// addHistoryOfStoryRemoveTask for specific time
	private void addHistoryOfStoryRemoveTask(long storyId, long taskId,
			long specificTime) {
		HistoryObject history = new HistoryObject(storyId,
				IssueType.STORY, HistoryObject.TYPE_REMOVE, "",
				String.valueOf(id), specificTime);
		HistoryDAO.getInstance().create(history);
	}

	private void addHistory(int type, long oldValue, long newValue) {
		addHistory(type, String.valueOf(oldValue), String.valueOf(newValue));
	}

	// add history for specific time
	private void addHistory(int type, long oldValue, long newValue,
			long specificTime) {
		addHistory(type, String.valueOf(oldValue), String.valueOf(newValue),
				specificTime);
	}

	private void addHistory(int type, String oldValue, String newValue) {
		HistoryObject history = new HistoryObject(id, IssueType.TASK,
				type, oldValue, newValue, System.currentTimeMillis());
		HistoryDAO.getInstance().create(history);
	}

	// add history for specific time
	private void addHistory(int type, String oldValue, String newValue,
			long specificTime) {
		HistoryObject history = new HistoryObject(id, IssueType.TASK,
				type, oldValue, newValue, specificTime);
		HistoryDAO.getInstance().create(history);
	}
	
	private String handleSpecialChar(String str) {
		if (str.contains("\n")) {
			str = str.replaceAll("\n", "<br/>");
		}
		return str;
	}
}
