package ntut.csie.ezScrum.web.logic;

import java.util.Map;

import ntut.csie.ezScrum.dao.vo.AccountObject;
import ntut.csie.ezScrum.dao.vo.ProjectObject;
import ntut.csie.ezScrum.dao.vo.ProjectRole;
import ntut.csie.ezScrum.pic.core.ScrumRole;
import ntut.csie.jcis.resource.core.IProject;

public class ScrumRoleLogic {

	public ScrumRole getScrumRole(IProject project, AccountObject account) {
		synchronized (this) {
			if (account == null) return null;
			if (account.isAdmin()) {
				ScrumRole adminRole = new ScrumRole("system", "admin");
				adminRole.setisAdmin(true);
				return adminRole;
			}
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
			if (account == null) return null;
			if (account.isAdmin()) {
				ScrumRole adminRole = new ScrumRole("system", "admin");
				adminRole.setisAdmin(true);
				return adminRole;
			}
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
}
