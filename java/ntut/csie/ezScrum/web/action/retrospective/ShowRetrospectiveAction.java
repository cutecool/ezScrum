package ntut.csie.ezScrum.web.action.retrospective;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionMapping;

import ntut.csie.ezScrum.dao.vo.ProjectObject;
import ntut.csie.ezScrum.dao.vo.SprintObject;
import ntut.csie.ezScrum.web.action.PermissionAction;
import ntut.csie.ezScrum.web.helper.RetrospectiveHelper;
import ntut.csie.ezScrum.web.helper.SprintPlanHelper;
import ntut.csie.ezScrum.web.support.SessionManager;

public class ShowRetrospectiveAction extends PermissionAction {

	@Override
	public boolean isValidAction() {
		return super.getScrumRole().getAccessRetrospective();
	}

	@Override
	public boolean isXML() {
		// XML
		return true;
	}

	@Override
	public StringBuilder getResponse(ActionMapping mapping, ActionForm form, HttpServletRequest request, HttpServletResponse response) {

		// get project from session or DB
		ProjectObject project = SessionManager.getProjectObject(request);

		// ger parameter info
		String sprintId = request.getParameter("sprintID");

		// check sprintID
		SprintPlanHelper sprintPlanHelper = new SprintPlanHelper(project);
		SprintObject currentSprint = sprintPlanHelper.getCurrentSprint();

		// 如果沒有指定 sprint 的 ID，則以目前的 sprint ID 為準，如果也沒有的話則以最後一個 sprint id 為準
		if (sprintId == null || sprintId.trim().isEmpty() || "null".equalsIgnoreCase(sprintId.trim())) {
			if (currentSprint != null) {
				sprintId = Long.toString(currentSprint.getId());
			} else {
				SprintObject latestSprint = sprintPlanHelper.getLatestSprint();
				if (latestSprint != null) {
					sprintId = Long.toString(latestSprint.getId());
				} else {
					sprintId = "";
				}
			}
		}

		return (new RetrospectiveHelper(project)).getListXML(sprintId);
	}
}