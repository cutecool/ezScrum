package ntut.csie.ezScrum.dao.po;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.apache.commons.collections.CollectionUtils;
import org.codehaus.jettison.json.JSONArray;
import org.codehaus.jettison.json.JSONException;
import org.codehaus.jettison.json.JSONObject;

import ntut.csie.ezScrum.dao.AccountDao;
import ntut.csie.ezScrum.dao.HistoryDAO;
import ntut.csie.ezScrum.dao.UnplannedDAO;
import ntut.csie.ezScrum.dao.consts.IssueType;
import ntut.csie.ezScrum.dao.consts.UnplannedFieldConsts;
import ntut.csie.ezScrum.dao.exception.DaoCheckException;
import ntut.csie.ezScrum.dao.status.UnplannedStatus;

public class UnplannedObject implements IBaseObject {

	private long id;
	private long serialId;
	private long projectId;
	private long sprintId;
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
			return UnplannedDAO.getInstance().get(id);
		} catch (DaoCheckException e) {
			e.printStackTrace();
		}
		return null;
	}
	
	public UnplannedObject() {}
	
	@Deprecated
	public UnplannedObject(long sprintId, long projectId) {
		this.sprintId = sprintId;
		this.projectId = projectId;
	}
	
	public UnplannedObject setId(long id) {
		this.id = id;
		return this;
	}
	
	public UnplannedObject setUnplannedId(long unplannedId) {
		this.serialId = unplannedId;
		return this;
	}
	
	public UnplannedObject setProject(long projectId) {
		this.projectId = projectId;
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

	public UnplannedObject setSprintId(long sprintId) {
		this.sprintId = sprintId;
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
			UnplannedDAO.getInstance().addPartner(id, partnerId, projectId);
		} catch (DaoCheckException e) {
			e.printStackTrace();
		}
	}

	public void removePartner(long partnerId) {
		UnplannedDAO.getInstance().removePartner(id, partnerId);
	}

	public long getId() {
		return id;
	}

	public long getUnplannedId() {
		return serialId;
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

	public long getProjectId() {
		return projectId;
	}

	public long getSprintId() {
		return sprintId;
	}

	public long getCreateTime() {
		return createTime;
	}

	public long getUpdateTime() {
		return updateTime;
	}

	public List<Long> getPartnersId() {
		try {
			return UnplannedDAO.getInstance().getPartnersIdOfUnplanned(id);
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
		return HistoryDAO.getInstance().getHistoriesByIssue(id, IssueType.UNPLANNED);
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
				.put(UnplannedFieldConsts.SPRINT_ID, sprintId)
				.put(UnplannedFieldConsts.PROJECT_ID, projectId)
				.put(UnplannedFieldConsts.NOTES, notes)
				.put(UnplannedFieldConsts.STATUS, status)
				.put(UnplannedFieldConsts.UNPLANNED_ID, serialId)
				.put(UnplannedFieldConsts.ID, id)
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
			updateTime = specificTime;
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
			UnplannedObject unplanned = UnplannedDAO.getInstance().get(id);
			resetData(unplanned);
		} catch (DaoCheckException ex) {
			ex.printStackTrace();
		}
	}

	@Override
	public boolean delete() {
		HistoryDAO.getInstance().deleteByIssue(id,	IssueType.UNPLANNED);
		return UnplannedDAO.getInstance().delete(id);
	}

	private boolean exists() {
		try {
			UnplannedObject unplanned = UnplannedDAO.getInstance().get(id);
			return unplanned != null;
		} catch (DaoCheckException ex) {
			ex.printStackTrace();
		}
		return false;
	}

	private void resetData(UnplannedObject unplanned) {
		id = unplanned.getId();
		serialId = unplanned.getUnplannedId();
		projectId = unplanned.getProjectId();
		setName(unplanned.getName());
		setNotes(unplanned.getNotes());
		setSprintId(unplanned.getSprintId());
		setEstimation(unplanned.getEstimation());
		setActual(unplanned.getActual());
		setHandlerId(unplanned.getHandlerId());
		setStatus(unplanned.getStatus());
		setCreateTime(unplanned.getCreateTime());
		setUpdateTime(unplanned.getUpdateTime());
	}

	private void doCreate() throws DaoCheckException {
		id = UnplannedDAO.getInstance().create(this);
		// 為了拿到 update time 來新增 history, 所以需要 reload 一次從 DB 拿回時間
		reload();
		HistoryDAO.getInstance().create(
				new HistoryObject(id, IssueType.UNPLANNED,
						HistoryObject.TYPE_CREATE, "", "", createTime));
	}

	private void doUpdate() {
		UnplannedObject oldUnplanned = UnplannedObject.get(id);

		UnplannedDAO.getInstance().update(this);
		if (!name.equals(oldUnplanned.getName())) {
			addHistory(HistoryObject.TYPE_NAME, oldUnplanned.getName(), name);
		}
		if (!notes.equals(oldUnplanned.getNotes())) {
			addHistory(HistoryObject.TYPE_NOTE, oldUnplanned.getNotes(), notes);
		}
		if (status != oldUnplanned.getStatus()) {
			addHistory(HistoryObject.TYPE_STATUS, oldUnplanned.getStatus().getName(), status.getName());
		}
		if (estimation != oldUnplanned.getEstimation()) {
			addHistory(HistoryObject.TYPE_ESTIMATE, oldUnplanned.getEstimation(),
					estimation);
		}
		if (actual != oldUnplanned.getActual()) {
			addHistory(HistoryObject.TYPE_ACTUAL, oldUnplanned.getActual(), actual);
		}
		if (sprintId != oldUnplanned.getSprintId()) {
			addHistory(HistoryObject.TYPE_SPRINTID, oldUnplanned.getSprintId(), sprintId);
		}
		if (handlerId != oldUnplanned.getHandlerId()) {
			addHistory(HistoryObject.TYPE_HANDLER, oldUnplanned.getHandlerId(),
					handlerId);
		}
	}

	// for specific time update
	private void doUpdate(long specificTime) {
		UnplannedObject oldUnplanned = UnplannedObject.get(id);
		
		UnplannedDAO.getInstance().update(this);
		if (!name.equals(oldUnplanned.getName())) {
			addHistory(HistoryObject.TYPE_NAME, oldUnplanned.getName(), name,
					specificTime);
		}
		if (!notes.equals(oldUnplanned.getNotes())) {
			addHistory(HistoryObject.TYPE_NOTE, oldUnplanned.getNotes(), notes,
					specificTime);
		}
		if (estimation != oldUnplanned.getEstimation()) {
			addHistory(HistoryObject.TYPE_ESTIMATE, oldUnplanned.getEstimation(),
					estimation, specificTime);
		}
		if (actual != oldUnplanned.getActual()) {
			addHistory(HistoryObject.TYPE_ACTUAL, oldUnplanned.getActual(), actual,
					specificTime);
		}
		if (status != oldUnplanned.getStatus()) {
			addHistory(HistoryObject.TYPE_STATUS, oldUnplanned.getStatus().getName(), status.getName(),
					specificTime);
		}
		if (sprintId != oldUnplanned.getSprintId()) {
			addHistory(HistoryObject.TYPE_SPRINTID, oldUnplanned.getSprintId(), sprintId,
					specificTime);
		}
		if (handlerId != oldUnplanned.getHandlerId()) {
			addHistory(HistoryObject.TYPE_HANDLER, oldUnplanned.getHandlerId(),
					handlerId, specificTime);
		}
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
		HistoryObject history = new HistoryObject(id, IssueType.UNPLANNED,
				type, oldValue, newValue, System.currentTimeMillis());
		HistoryDAO.getInstance().create(history);
	}

	// add history for specific time
	private void addHistory(int type, String oldValue, String newValue,
			long specificTime) {
		HistoryObject history = new HistoryObject(id, IssueType.UNPLANNED,
				type, oldValue, newValue, specificTime);
		HistoryDAO.getInstance().create(history);
	}
	
	private String handleSpecialChar(String str) {
		if (str.contains("\n")) {
			str = str.replace("\n", "<br/>");
		}
		return str;
	}
}
