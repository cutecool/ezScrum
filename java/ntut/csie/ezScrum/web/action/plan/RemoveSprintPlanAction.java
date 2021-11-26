package ntut.csie.ezScrum.web.action.plan;

import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionMapping;

import ntut.csie.ezScrum.web.action.PermissionAction;
import ntut.csie.ezScrum.web.dataObject.ProjectObject;
import ntut.csie.ezScrum.web.dataObject.StoryObject;
import ntut.csie.ezScrum.web.helper.SprintPlanHelper;
import ntut.csie.ezScrum.web.logic.ProductBacklogLogic;
import ntut.csie.ezScrum.web.logic.SprintBacklogLogic;
import ntut.csie.ezScrum.web.support.SessionManager;

public class RemoveSprintPlanAction extends PermissionAction {
	private static Log log = LogFactory.getLog(RemoveSprintPlanAction.class);
	
	@Override
	public boolean isValidAction() {
		return super.getScrumRole().getAccessSprintPlan();
	}

	@Override
	public boolean isXML() {
		// html
		return false;
	}
	
	@Override
	public StringBuilder getResponse(ActionMapping mapping, ActionForm form, HttpServletRequest request, HttpServletResponse response) {
		log.info(" Remove SprintPlan. ");
		
		// get project from session or DB
		ProjectObject project = SessionManager.getProjectObject(request);
		
		// get parameter info
		String sprintId = request.getParameter("sprintID");

		SprintBacklogLogic sprintBacklogLogic = new SprintBacklogLogic(project, Long.parseLong(sprintId));
		List<StoryObject> stories = sprintBacklogLogic.getStoriesSortedByIdInSprint();
		ProductBacklogLogic productBacklogLogic = new ProductBacklogLogic(project);
		for (StoryObject story : stories) {
			productBacklogLogic.dropStoryFromSprint(story.getId());
		}
		
		//刪除sprint資訊
		SprintPlanHelper sprintPlanHelper = new SprintPlanHelper(project);
		sprintPlanHelper.deleteSprint(Long.parseLong(sprintId));
		return new StringBuilder("{\"success\":true}");
	}
}
