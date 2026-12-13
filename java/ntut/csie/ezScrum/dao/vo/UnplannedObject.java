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
import ntut.csie.ezScrum.dao.HistoryDao;
import ntut.csie.ezScrum.dao.UnplannedDao;
import ntut.csie.ezScrum.dao.consts.UnplannedFieldConsts;
import ntut.csie.ezScrum.dao.enums.HistoryType;
import ntut.csie.ezScrum.dao.enums.IssueType;
import ntut.csie.ezScrum.dao.enums.UnplannedStatus;
import ntut.csie.ezScrum.dao.exception.DaoCheckException;

public class UnplannedObject implements IBaseObject {
	private static final Logger logger = LoggerFactory.getLogger(UnplannedObject.class);

	private long objectId;
	private long viewId;
	private long projectObjectId;
	private long sprintObjectId;
	private long handlerId;
	private String name;
	private String notes;
	private int estimation;
	private int actual;
	private UnplannedStatus status = UnplannedStatus.NEW;
	private long createTime;
	private long updateTime;
	
	public static UnplannedObject get(long id) {
		try {
			return UnplannedDao.getInstance().get(id);
		} catch (DaoCheckException e) {
			logger.error("Error in UnplannedObject: {}", e.getMessage(), e);
		}
		return null;
	}
	
	public UnplannedObject setObjectId(long objectId) {
		this.objectId = objectId;
		return this;
	}
	
	public UnplannedObject setViewId(long viewId) {
		this.viewId = viewId;
		return this;
	}
	
	public UnplannedObject setProjectObjectId(long projectObjectId) {
		this.projectObjectId = projectObjectId;
		return this;
	}
	
	public UnplannedObject setName(String name) {
		this.name = name;
		return this;
	}
	
	public UnplannedObject setHandlerId(long handlerId) {
		this.handlerId = handlerId;
		return this;
	}
	
	public UnplannedObject setEstimation(int estimation) {
		this.estimation = estimation;
		return this;
	}
	
	public UnplannedObject setActual(int actual) {
		this.actual = actual;
		return this;
	}
	
	public UnplannedObject setNotes(String notes) {
		this.notes = handleSpecialChar(notes);
		return this;
	}

	public UnplannedObject setStatus(UnplannedStatus status) {
		this.status = status;
		return this;
	}

	public UnplannedObject setSprintObjectId(long sprintObjectId) {
		this.sprintObjectId = sprintObjectId;
		return this;
	}

	public UnplannedObject setCreateTime(long createtime) {
		this.createTime = createtime;
		return this;
	}

	public UnplannedObject setUpdateTime(long updatetime) {
		this.updateTime = updatetime;
		return this;
	}
	
	@SuppressWarnings("unchecked")
	public UnplannedObject setPartnersId(List<Long> newPartnersId) {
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
			UnplannedDao.getInstance().addPartner(objectId, partnerId, projectObjectId);
		} catch (DaoCheckException e) {
			logger.error("Error in UnplannedObject: {}", e.getMessage(), e);
		}
	}

	public void removePartner(long partnerId) {
		UnplannedDao.getInstance().removePartner(objectId, partnerId);
	}

	public long getObjectId() {
		return objectId;
	}

	public long getViewId() {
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
	
	public String getHandlerName() {
		if (getHandler() == null) {
			return "";
		}
		return getHandler().getUsername();
	}

	public int getEstimation() {
		return estimation;
	}

	public int getActual() {
		return actual;
	}

	public String getNotes() {
		return notes;
	}

	public UnplannedStatus getStatus() {
		return status;
	}

	public UnplannedStatus getStatus(Date date) {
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
		UnplannedStatus currentStatus = UnplannedStatus.NEW;
		for (HistoryObject history : statusHistories) {
			if (history.getCreateTime() <= lastSecondOfTheDate) {
				String statusInHistory = history.getNewValue();
				if (statusInHistory != null && !statusInHistory.trim().isEmpty()) {
					currentStatus = UnplannedStatus.parse(statusInHistory);
				}
			}
		}
		return currentStatus;
	}

	private long getLastMillisecondOfDate(Date date) {
		if (date == null) {
			date = new Date();
		}
		Calendar calendar = Calendar.getInstance();
		calendar.setTime(date);
		calendar.set(Calendar.HOUR_OF_DAY, calendar.getMaximum(Calendar.HOUR_OF_DAY));
		calendar.set(Calendar.MINUTE, calendar.getMaximum(Calendar.MINUTE));
		calendar.set(Calendar.SECOND, calendar.getMaximum(Calendar.SECOND));
		calendar.set(Calendar.MILLISECOND, calendar.getMaximum(Calendar.MILLISECOND));
		return calendar.getTimeInMillis();
	}

	public long getProjectObjectId() {
		return projectObjectId;
	}

	public long getSprintObjectId() {
		return sprintObjectId;
	}

	public long getCreateTime() {
		return createTime;
	}

	public long getUpdateTime() {
		return updateTime;
	}

	public List<Long> getPartnersId() {
		try {
			return UnplannedDao.getInstance().getPartnersIdOfUnplanned(objectId);
		} catch (DaoCheckException e) {
			logger.error("Error in UnplannedObject: {}", e.getMessage(), e);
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
		try {
			return HistoryDao.getInstance().getByIssue(objectId, IssueType.UNPLANNED);
		} catch (DaoCheckException ex) {
			logger.error("Error in UnplannedObject: {}", ex.getMessage(), ex);
			return Collections.emptyList();
		}
	}

	@Override
	public JSONObject toJSON() throws JSONException {
		JSONObject unplanned = new JSONObject();
		JSONArray partners = new JSONArray();
		JSONArray histories = new JSONArray();

		for (AccountObject partner : getPartners()) {
			partners.put(partner.toJSON());
		}

		for (HistoryObject history : getHistories()) {
			histories.put(history.toJSON());
		}
		
		unplanned.put(UnplannedFieldConsts.NAME, name)
				.put(UnplannedFieldConsts.ESTIMATION, estimation)
				.put(UnplannedFieldConsts.ACTUAL, actual)
				.put(UnplannedFieldConsts.SPRINT_ID, sprintObjectId)
				.put(UnplannedFieldConsts.PROJECT_ID, projectObjectId)
				.put(UnplannedFieldConsts.NOTES, notes)
				.put(UnplannedFieldConsts.STATUS, status)
				.put(UnplannedFieldConsts.UNPLANNED_ID, viewId)
				.put(UnplannedFieldConsts.ID, objectId)
				.put(UnplannedFieldConsts.CREATE_TIME, createTime)
				.put(UnplannedFieldConsts.UPDATE_TIME, updateTime)
				.put("partners", partners)
				.put("histories", histories);

		if (getHandler() != null) {
			unplanned.put(UnplannedFieldConsts.HANDLER, getHandler().toJSON());
		} else {
			unplanned.put(UnplannedFieldConsts.HANDLER, new JSONObject());
		}
		
		return unplanned;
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
			updateTime = System.currentTimeMillis();
			doUpdate();
		} else {
			try {
				doCreate();
			} catch (DaoCheckException e) {
				logger.error("Error in UnplannedObject: {}", e.getMessage(), e);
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
				logger.error("Error in UnplannedObject: {}", e.getMessage(), e);
			}
		}
	}

	@Override
	public void reload() {
		try {
			UnplannedObject unplanned = UnplannedDao.getInstance().get(objectId);
			resetData(unplanned);
		} catch (DaoCheckException ex) {
			logger.error("Error in UnplannedObject: {}", ex.getMessage(), ex);
		}
	}

	@Override
	public boolean delete() {
		HistoryDao.getInstance().deleteByIssue(objectId,	IssueType.UNPLANNED);
		return UnplannedDao.getInstance().delete(objectId);
	}

	private boolean exists() {
		try {
			UnplannedObject unplanned = UnplannedDao.getInstance().get(objectId);
			return unplanned != null;
		} catch (DaoCheckException ex) {
			logger.error("Error in UnplannedObject: {}", ex.getMessage(), ex);
		}
		return false;
	}

	private void resetData(UnplannedObject unplanned) {
		objectId = unplanned.getObjectId();
		viewId = unplanned.getViewId();
		projectObjectId = unplanned.getProjectObjectId();
		setName(unplanned.getName());
		setNotes(unplanned.getNotes());
		setSprintObjectId(unplanned.getSprintObjectId());
		setEstimation(unplanned.getEstimation());
		setActual(unplanned.getActual());
		setHandlerId(unplanned.getHandlerId());
		setStatus(unplanned.getStatus());
		setCreateTime(unplanned.getCreateTime());
		setUpdateTime(unplanned.getUpdateTime());
	}

	private void doCreate() throws DaoCheckException {
		objectId = UnplannedDao.getInstance().create(this);
		// 為了拿到 update time 來新增 history, 所以需要 reload 一次從 DB 拿回時間
		reload();
		addHistory(HistoryType.CREATE_UNPLANNED, "Unplanned #" + objectId, createTime);
	}

	private void doUpdate() {
		UnplannedObject oldUnplanned = UnplannedObject.get(objectId);
		Objects.requireNonNull(oldUnplanned);

		UnplannedDao.getInstance().update(this);
		if (!name.equals(oldUnplanned.getName())) {
			addHistory(HistoryType.NAME, name);
		}
		if (!notes.equals(oldUnplanned.getNotes())) {
			addHistory(HistoryType.NOTE, notes);
		}
		if (status != oldUnplanned.getStatus()) {
			addHistory(HistoryType.STATUS, status.getName());
		}
		if (estimation != oldUnplanned.getEstimation()) {
			addHistory(HistoryType.ESTIMATION, estimation);
		}
		if (actual != oldUnplanned.getActual()) {
			addHistory(HistoryType.ACTUAL, actual);
		}
		if (sprintObjectId != oldUnplanned.getSprintObjectId()) {
			addHistory(HistoryType.SPRINTID, sprintObjectId);
		}
		if (handlerId != oldUnplanned.getHandlerId()) {
			addHistory(HistoryType.HANDLER, handlerId);
		}
	}

	// for specific time update
	private void doUpdate(long specificTime) {
		UnplannedObject oldUnplanned = UnplannedObject.get(objectId);
		Objects.requireNonNull(oldUnplanned);
		
		UnplannedDao.getInstance().update(this);
		if (!name.equals(oldUnplanned.getName())) {
			addHistory(HistoryType.NAME, name, specificTime);
		}
		if (!notes.equals(oldUnplanned.getNotes())) {
			addHistory(HistoryType.NOTE, notes, specificTime);
		}
		if (estimation != oldUnplanned.getEstimation()) {
			addHistory(HistoryType.ESTIMATION, estimation, specificTime);
		}
		if (actual != oldUnplanned.getActual()) {
			addHistory(HistoryType.ACTUAL, actual, specificTime);
		}
		if (status != oldUnplanned.getStatus()) {
			addHistory(HistoryType.STATUS, status.getName(), specificTime);
		}
		if (sprintObjectId != oldUnplanned.getSprintObjectId()) {
			addHistory(HistoryType.SPRINTID, sprintObjectId, specificTime);
		}
		if (handlerId != oldUnplanned.getHandlerId()) {
			addHistory(HistoryType.HANDLER, handlerId, specificTime);
		}
	}

	private void addHistory(HistoryType type, long newValue) {
		addHistory(type, String.valueOf(newValue));
	}

	// add history for specific time
	private void addHistory(HistoryType type, long newValue, long specificTime) {
		addHistory(type, String.valueOf(newValue), specificTime);
	}

	private void addHistory(HistoryType type, String newValue) {
		HistoryObject history = new HistoryObject();
		history.setIssueObjectId(objectId).setIssueType(IssueType.UNPLANNED).setHistoryType(type)
			.setNewValue(newValue).setCreateTime(System.currentTimeMillis());
		HistoryDao.getInstance().create(history);
	}

	// add history for specific time
	private void addHistory(HistoryType type, String newValue, long specificTime) {
		HistoryObject history = new HistoryObject();
		history.setIssueObjectId(objectId).setIssueType(IssueType.UNPLANNED).setHistoryType(type)
			.setNewValue(newValue).setCreateTime(specificTime);
		HistoryDao.getInstance().create(history);
	}
	
	private String handleSpecialChar(String str) {
		if (str.contains("\n")) {
			str = str.replace("\n", "<br/>");
		}
		return str;
	}
}
