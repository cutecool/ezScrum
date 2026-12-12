package ntut.csie.ezScrum.dao.vo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Date;

import org.codehaus.jettison.json.JSONException;
import org.codehaus.jettison.json.JSONObject;

import ntut.csie.ezScrum.dao.AccountDao;
import ntut.csie.ezScrum.dao.HistoryDao;
import ntut.csie.ezScrum.dao.consts.HistoryFieldConsts;
import ntut.csie.ezScrum.dao.enums.HistoryType;
import ntut.csie.ezScrum.dao.enums.IssueType;
import ntut.csie.ezScrum.dao.exception.DaoCheckException;
import ntut.csie.ezScrum.util.DateUtil;

public class HistoryObject implements IBaseObject {
	private static final Logger logger = LoggerFactory.getLogger(HistoryObject.class);
	
	private long objectId;
	private long issueObjectId;
	private long accountObjectId;
	private long projectObjectId;
	private String fieldName;
	private String newValue;
	private IssueType issueType;
	private HistoryType historyType;
	private long createTime;
	
	private String oldValue = "";

	public HistoryObject setObjectId(long objectId) {
		this.objectId = objectId;
		return this;
	}

	public HistoryObject setIssueObjectId(long issueObjectId) {
		this.issueObjectId = issueObjectId;
		return this;
	}
	
	public HistoryObject setAccountObjectId(long accountObjectId) {
		this.accountObjectId = accountObjectId;
		return this;
	}
	
	public HistoryObject setFieldName(String fieldName) {
		this.fieldName = fieldName;
		return this;
	}

	public HistoryObject setIssueType(IssueType issueType) {
		this.issueType = issueType;
		return this;
	}

	public HistoryObject setHistoryType(HistoryType historyType) {
		this.historyType = historyType;
		return this;
	}

	public HistoryObject setOldValue(String oldValue) {
		this.oldValue = oldValue;
		return this;
	}
	
	public HistoryObject setNewValue(long newValue) {
		this.newValue = String.valueOf(newValue);
		return this;
	}

	public HistoryObject setNewValue(String newValue) {
		this.newValue = newValue;
		return this;
	}
	
	public HistoryObject setProjectObjectId(long projectObjectId) {
		this.projectObjectId = projectObjectId;
		return this;
	}

	public HistoryObject setCreateTime(long createTime) {
		this.createTime = createTime;
		return this;
	}

	public long getObjectId() {
		return objectId;
	}

	public long getIssueObjectId() {
		return issueObjectId;
	}
	
	public long getAccountObjectId() {
		return accountObjectId;
	}
	
	public String getFieldName() {
		return fieldName;
	}

	public IssueType getIssueType() {
		return issueType;
	}

	public HistoryType getHistoryType() {
		return historyType;
	}

	public String getOldValue() {
		return oldValue;
	}

	public String getNewValue() {
		return newValue;
	}
	
	public long getProjectObjectId() {
		return projectObjectId;
	}

	public String getDescription() {
		if (historyType == null) {
			return "";
		}
		switch (historyType) {
			case CREATE_TASK:
			case CREATE_STORY:
			case CREATE_UNPLANNED:
			case CREATE_RETROSPECTIVE:
				return getCreateDescription();
			case NAME:
			case NOTE:
			case HOWTODEMO:
				return getValueChangeDescriptionWithQuote();
			case PARTNERS:
				return getPartnersDescription();
			case ESTIMATION:
			case REMAINS:
			case ACTUAL:
			case IMPORTANCE:
			case VALUE:
			case SPECIFIC_TIME:
			case RELEASE:
			case RESOLUTION:
				return getValueChangeDescription();
			case STATUS:
				return getStatusDescription();
			case HANDLER:
				return getHandlerDescription();
			case ATTACH_FILE:
			case ADD_TASK:
			case DROP_TASK:
			case APPEND_TO_STORY:
			case APPEND_TO_SPRINT:
			case REMOVE_FROM_STORY:
			case REMOVE_FROM_SPRINT:
			case SPRINTID:
				return getNormalDescription();
			default:
				return "";
		}
	}

	private String getCreateDescription() {
		return historyType.getDescription() + issueObjectId;
	}
	
	private String getNormalDescription() {
		return historyType.getDescription() + newValue;
	}

	private String getValueChangeDescription() {
		return String.format("Change [%s] to %s", historyType.getDescription(), newValue);
	}
	
	private String getValueChangeDescriptionWithQuote() {
		String val = (newValue != null) ? newValue : "";
		return String.format("Change [%s] to \"%s\"", historyType.getDescription(), val);
	}

	private String getPartnersDescription() {
		String val = (newValue != null) ? newValue.trim() : "";
		if (val.isEmpty()) {
			return "Remove Partners";
		}
		return String.format("Change [%s] to \"%s\"", historyType.getDescription(), val);
	}

	private String getStatusDescription() {
		return String.format("Change [%s] to %s", historyType.getDescription(), formatStatusValue(newValue));
	}

	private String formatStatusValue(String rawStatus) {
		if (rawStatus == null) {
			return "";
		}
		String trimmed = rawStatus.trim();
		if (trimmed.isEmpty()) {
			return "";
		}
		String lower = trimmed.toLowerCase();
		if (issueType == IssueType.STORY) {
			switch (lower) {
				case "0":
				case "10":
				case "new":
					return "new";
				case "1":
				case "80":
				case "90":
				case "closed":
				case "done":
					return "closed";
				default:
					return trimmed;
			}
		}
		if (issueType == IssueType.RETROSPECTIVE) {
			switch (lower) {
				case "10":
				case "new":
					return "new";
				case "80":
				case "resolved":
					return "resolved";
				case "90":
				case "closed":
					return "closed";
				default:
					return trimmed;
			}
		}
		switch (lower) {
			case "1":
			case "10":
			case "new":
				return "new";
			case "2":
			case "50":
			case "assigned":
				return "assigned";
			case "3":
			case "80":
			case "90":
			case "closed":
				return "closed";
			default:
				return trimmed;
		}
	}

	private String getHandlerDescription() {
		String oldVal = (oldValue != null) ? oldValue.trim() : "";
		String newVal = (newValue != null) ? newValue.trim() : "";

		if ("-1".equals(oldVal) && !"-1".equals(newVal) && !"0".equals(newVal) && !newVal.isEmpty()) {
			return resolveAccountUsername(newVal);
		}

		if (("-1".equals(newVal) || "0".equals(newVal) || newVal.isEmpty()) && !"-1".equals(oldVal)) {
			String removed = resolveAccountUsername(oldVal);
			return removed.isEmpty() ? "Remove handler" : "Remove handler " + removed;
		}

		if (!"-1".equals(oldVal) && !"-1".equals(newVal)) {
			String username = resolveAccountUsername(newVal);
			if (username.isEmpty()) {
				return "Remove handler";
			}
			return historyType.getDescription() + username;
		}
		return "";
	}

	private String resolveAccountUsername(String rawAccountId) {
		if (rawAccountId == null || rawAccountId.isEmpty()) {
			return "";
		}
		try {
			long accountId = Long.parseLong(rawAccountId);
			if (accountId <= 0) {
				return "";
			}
			AccountObject user = AccountDao.getInstance().get(accountId);
			return (user != null && user.getDisplayName() != null) ? user.getDisplayName() : "";
		} catch (NumberFormatException ex) {
			logger.warn("Invalid account id '{}' in HistoryObject", rawAccountId);
			return "";
		}
	}

	public long getCreateTime() {
		return createTime;
	}

	public String getFormattedModifiedTime() {
		return DateUtil.format16ByDate(new Date(createTime));
	}

	private boolean exists() {
		try {
			HistoryObject history = HistoryDao.getInstance().get(objectId);
			return history != null;
		} catch (DaoCheckException ex) {
			logger.error("Error in HistoryObject: {}", ex.getMessage(), ex);
		}
		return false;
	}

	private void doCreate() {
		objectId = HistoryDao.getInstance().create(this);
	}

	@Override
	public void save() {
		if (!exists()) {
			doCreate();
		}
	}

	@Override
	public void reload() {}

	@Override
	public boolean delete() {
		return false;
	}

	@Override
	public JSONObject toJSON() throws JSONException {
		JSONObject historyJson = new JSONObject();
		historyJson.put(HistoryFieldConsts.OBJECT_ID, getObjectId())
		        .put(HistoryFieldConsts.ISSUE_OBJECT_ID, getIssueObjectId())
		        .put(HistoryFieldConsts.ISSUE_TYPE, getIssueType())
		        .put(HistoryFieldConsts.HISTORY_TYPE, getHistoryType())
		        .put(HistoryFieldConsts.NEW_VALUE, getNewValue())
		        .put(HistoryFieldConsts.PROJECT_OBJECT_ID, getProjectObjectId())
		        .put(HistoryFieldConsts.ACCOUNT_OBJECT_ID, getAccountObjectId())
		        .put(HistoryFieldConsts.CREATE_TIME, getCreateTime());
		return historyJson;
	}
}