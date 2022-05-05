package ntut.csie.ezScrum.web.dataObject;

import ntut.csie.ezScrum.pic.core.ScrumRole;
import ntut.csie.ezScrum.web.databaseEnum.RoleEnum;

public class ProjectRole {

	private long id;
	private long projectId;
	private long accountId;
	private RoleEnum role;
	private long createTime;
	private long updateTime;
	
	private ProjectObject mProject;
	private ScrumRole mScrumRole;

	public ProjectRole() {}
	
	@Deprecated
	public ProjectRole(ProjectObject project, ScrumRole scrumRole) {
		setProject(project);
		setScrumRole(scrumRole);
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public long getProjectId() {
		return projectId;
	}

	public void setProjectId(long projectId) {
		this.projectId = projectId;
	}

	public long getAccountId() {
		return accountId;
	}

	public void setAccountId(long accountId) {
		this.accountId = accountId;
	}

	public RoleEnum getRole() {
		return role;
	}

	public void setRole(RoleEnum role) {
		this.role = role;
	}
	
	public long getCreateTime() {
		return createTime;
	}

	public void setCreateTime(long createTime) {
		this.createTime = createTime;
	}

	public long getUpdateTime() {
		return updateTime;
	}

	public void setUpdateTime(long updateTime) {
		this.updateTime = updateTime;
	}

	public ProjectObject getProject() {
		return mProject;
	}

	public void setProject(ProjectObject mProject) {
		this.mProject = mProject;
	}

	public ScrumRole getScrumRole() {
		return mScrumRole;
	}

	public void setScrumRole(ScrumRole mScrumRole) {
		this.mScrumRole = mScrumRole;
	}
}
