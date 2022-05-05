package ntut.csie.ezScrum.web.dataObject;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.codehaus.jettison.json.JSONException;
import org.codehaus.jettison.json.JSONObject;

import com.google.appengine.repackaged.com.google.common.base.Strings;

import ntut.csie.ezScrum.dao.AccountDao;
import ntut.csie.ezScrum.dao.ProjectDao;
import ntut.csie.ezScrum.pic.core.ScrumRole;
import ntut.csie.ezScrum.util.EncryptUtil;
import ntut.csie.ezScrum.web.databaseEnum.AccountFieldsConsts;
import ntut.csie.ezScrum.web.databaseEnum.RoleEnum;

public class AccountObject implements IBaseObject {
	private static final int DEFAULT_VALUE = -1;

	private long mId = DEFAULT_VALUE;
	private String mUsername = "";
	private String mPassword = "";
	private String mEmail = "";
	private String mNickName = "";
	private boolean mEnable = false;
	private long mCreateTime = DEFAULT_VALUE;
	private long mUpdateTime = DEFAULT_VALUE;

	public AccountObject() {}
	
	@Deprecated
	public AccountObject(long id, String username) {
		mUsername = username;
		mId = id;
	}

	@Deprecated
	public AccountObject(String username) {
		if (!Strings.isNullOrEmpty(username)) {
			mUsername = username;
		} else {
			throw new RuntimeException();
		}
	}
	
	public boolean isAdmin() {
		SystemRole systemRole = getSystemRole();
		return systemRole != null && systemRole.getRole().contains("admin");
	}

	public String toString() {
		try {
			return toJSON().toString();
		} catch (JSONException e) {
			return "JSON Exception";
		}
	}

	public long getId() {
		return mId;
	}
	
	public AccountObject setId(long id) {
		mId = id;
		return this;
	}

	public long getCreateTime() {
		return mCreateTime;
	}

	public AccountObject setCreateTime(long createTime) {
		mCreateTime = createTime;
		return this;
	}

	public long getUpdateTime() {
		return mUpdateTime;
	}

	public AccountObject setUpdateTime(long updateTime) {
		mUpdateTime = updateTime;
		return this;
	}

	public String getPassword() {
		return mPassword;
	}

	public AccountObject setPassword(String password) {
		mPassword = password;
		return this;
	}

	public String getUsername() {
		return mUsername;
	}
	
	public AccountObject setUsername(String username) {
		mUsername = username;
		return this;
	}

	public String getEmail() {
		return mEmail;
	}

	public AccountObject setEmail(String email) {
		mEmail = email;
		return this;
	}

	public String getNickName() {
		return mNickName;
	}

	public AccountObject setNickName(String nickName) {
		mNickName = nickName;
		return this;
	}

	public boolean getEnable() {
		return mEnable;
	}

	public AccountObject setEnable(boolean enable) {
		mEnable = enable;
		return this;
	}

	public Map<String, ProjectRole> getProjectRolesMap() {
		List<ProjectRole> projectRoles = AccountDao.getInstance().getProjectRoles(mId);
		Map<String, ProjectRole> roles = new HashMap<>();
		for (ProjectRole role: projectRoles) {
			ProjectObject project = ProjectDao.getInstance().get(role.getProjectId());
			ScrumRole scrumRole = project.getScrumRole(role.getRole());
			role.setProject(project);
			role.setScrumRole(scrumRole);
			roles.put(project.getName(), role);
		}
		return roles;
	}

	public static AccountObject get(long id) {
		return AccountDao.getInstance().get(id);
	}

	public static AccountObject get(String username) {
		return AccountDao.getInstance().get(username);
	}

	public static List<AccountObject> getAllAccounts() {
		return AccountDao.getInstance().getAllAccounts();
	}

	public boolean createProjectRole(long projectId, RoleEnum role) {
		Long roleId = AccountDao.getInstance().createProjectRole(projectId, mId, role);
		return roleId != null;
	}

	public boolean deleteProjectRole(long projectId, RoleEnum role) {
		return AccountDao.getInstance().deleteProjectRole(projectId, mId, role);
	}

	public boolean createSystemRole() {
		Long id = AccountDao.getInstance().createSystemRole(mId, true);
		return id != null;
	}

	public SystemRole getSystemRole() {
		return AccountDao.getInstance().getSystemRole(mId);
	}

	public boolean deleteSystemRole() {
		return AccountDao.getInstance().deleteSystemRole(mId);
	}

	public static AccountObject confirmAccount(String username, String password) {
		// 從資料庫拿出來的密碼會是加密過的，所以這邊用長度判斷是否已經經過 MD5 加密，如果長度不符合 32 就用 MD5 hash 過一次
		if (password.length() != 32) {
			password = EncryptUtil.getMd5(password);
		}
		return AccountDao.getInstance().confirmAccount(username, password);
	}

	@Override
	public boolean delete() {
		boolean success = AccountDao.getInstance().delete(mId);
		if (success) {
			mId = DEFAULT_VALUE;
		}
		return success;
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
			AccountObject account = AccountDao.getInstance().get(mId);
			resetData(account);
		}
	}

	private boolean exists() {
		AccountObject account = AccountDao.getInstance().get(mId);
		return account != null;
	}

	private void resetData(AccountObject account) {
		mId = account.getId();
		mUsername = account.getUsername();
		mPassword = account.getPassword();
		mEmail = account.getEmail();
		mNickName = account.getNickName();
		mEnable = account.getEnable();
		mCreateTime = account.getCreateTime();
		mUpdateTime = account.getUpdateTime();
	}

	private void doCreate() {
		mId = AccountDao.getInstance().create(this);
		reload();
	}

	private void doUpdate() {
		mUpdateTime = System.currentTimeMillis();
		AccountDao.getInstance().update(this);
	}

	@Override
	public JSONObject toJSON() throws JSONException {
		JSONObject account = new JSONObject();

		account.put(AccountFieldsConsts.ID, mId)
		        .put(AccountFieldsConsts.ACCOUNT, mUsername)
		        .put(AccountFieldsConsts.NICK_NAME, mNickName)
		        .put(AccountFieldsConsts.EMAIL, mEmail)
		        .put(AccountFieldsConsts.ENABLE, mEnable)
		        .put(AccountFieldsConsts.CREATE_TIME, mCreateTime)
		        .put(AccountFieldsConsts.UPDATE_TIME, mUpdateTime);
		return account;
	}
}
