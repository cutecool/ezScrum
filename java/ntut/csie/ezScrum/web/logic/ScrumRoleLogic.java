package ntut.csie.ezScrum.web.logic;

import java.util.Map;

import ntut.csie.ezScrum.dao.po.AccountObject;
import ntut.csie.ezScrum.dao.po.ProjectObject;
import ntut.csie.ezScrum.dao.po.ProjectRole;
import ntut.csie.ezScrum.pic.core.ScrumRole;
import ntut.csie.jcis.resource.core.IProject;

public class ScrumRoleLogic {

	public ScrumRole getScrumRole(IProject project, AccountObject account) {
		synchronized (this) {
			Map<String, ProjectRole> roles = account.getProjectRolesMap();
			ScrumRole scrumRole = null;
			ProjectRole role = roles.get("system");
			if (role != null) {
				scrumRole = role.getScrumRole();
			} else {
				if (roles == null || project == null) return null;
				role = roles.get(project.getName());
				if (role == null) return null;
				scrumRole = role.getScrumRole();
			} 
			return scrumRole;
		}
	}
	
	public ScrumRole getScrumRole(ProjectObject project, AccountObject account) {
		synchronized (this) {
			Map<String, ProjectRole> roles = account.getProjectRolesMap();
			ScrumRole scrumRole = null;
			ProjectRole role = roles.get("system");
			if (role != null) {
				scrumRole = role.getScrumRole();
			} else {
				role = roles.get(project.getName());
				if (role == null) return null;
				scrumRole = role.getScrumRole();
			} 
			return scrumRole;
		}
	}
}
