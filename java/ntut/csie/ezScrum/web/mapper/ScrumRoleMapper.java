package ntut.csie.ezScrum.web.mapper;

import ntut.csie.ezScrum.dao.consts.RoleEnum;
import ntut.csie.ezScrum.dao.po.ProjectObject;
import ntut.csie.ezScrum.pic.core.ScrumRole;

public class ScrumRoleMapper {
	
	public ScrumRoleMapper() {}
	
	// ezScrum v1.8
	public void updateScrumRole(long projectId, ScrumRole scrumRole) {
		ProjectObject project = ProjectObject.get(projectId);
		project.updateScrumRole(scrumRole);
	}
	
	// ezScrum v1.8
	public ScrumRole getScrumRole(long projectId, String projectName, String roleName) {
		ProjectObject project = ProjectObject.get(projectId);
		ScrumRole scrumRole = project.getScrumRole(RoleEnum.valueOf(roleName));
		return scrumRole;
	}
}
