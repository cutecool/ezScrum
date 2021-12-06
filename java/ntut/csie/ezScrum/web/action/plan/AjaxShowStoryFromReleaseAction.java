package ntut.csie.ezScrum.web.action.plan;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionMapping;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ntut.csie.ezScrum.web.action.PermissionAction;
import ntut.csie.ezScrum.web.dataObject.ProjectObject;
import ntut.csie.ezScrum.web.helper.ReleasePlanHelper;
import ntut.csie.ezScrum.web.support.SessionManager;

public class AjaxShowStoryFromReleaseAction extends PermissionAction {
	
	private static Logger logger = LoggerFactory.getLogger(AjaxShowStoryFromReleaseAction.class);
	
	@Override
	public boolean isValidAction() {
		return super.getScrumRole().getAccessReleasePlan();
	}

	@Override
	public boolean isXML() {
		// XML
		return true;
	}
	
	@Override
	public StringBuilder getResponse(ActionMapping mapping, ActionForm form,
			HttpServletRequest request, HttpServletResponse response) {
		// get session info
		ProjectObject project = SessionManager.getProjectObject(request);
		ReleasePlanHelper planHelper = new ReleasePlanHelper(project);
		
		// get parameter info
		String releaseIdString = request.getParameter("Rid");
		long releaseId = Long.parseLong(releaseIdString);
		logger.info("Show Story in Release id:{}", releaseId);
		// get ReleasePlan
		return planHelper.showStoryFromRelease(releaseId);
	}
}
