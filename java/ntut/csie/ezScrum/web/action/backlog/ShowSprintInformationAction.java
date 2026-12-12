package ntut.csie.ezScrum.web.action.backlog;

import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.struts.action.Action;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;

import ntut.csie.ezScrum.dao.vo.AccountObject;
import ntut.csie.ezScrum.dao.vo.ProjectObject;
import ntut.csie.ezScrum.dao.vo.SprintObject;
import ntut.csie.ezScrum.dao.vo.StoryObject;
import ntut.csie.ezScrum.pic.core.IUserSession;
import ntut.csie.ezScrum.pic.core.ScrumRole;
import ntut.csie.ezScrum.web.helper.SprintBacklogHelper;
import ntut.csie.ezScrum.web.iternal.IProjectSummaryEnum;
import ntut.csie.ezScrum.web.logic.ScrumRoleLogic;
import ntut.csie.ezScrum.web.logic.SprintBacklogLogic;
import ntut.csie.ezScrum.web.mapper.ProjectMapper;
import ntut.csie.ezScrum.web.mapper.SprintBacklogMapper;
import ntut.csie.ezScrum.web.support.SessionManager;
import ntut.csie.ezScrum.web.support.Translation;
import ntut.csie.jcis.core.util.DateUtil;

public class ShowSprintInformationAction extends Action {
	public ActionForward execute(ActionMapping mapping, ActionForm form,
	        HttpServletRequest request, HttpServletResponse response) {

		// get session info
		ProjectObject project = SessionManager.getProjectObject(request);
		IUserSession userSession = (IUserSession) request.getSession().getAttribute("UserSession");
		if (project == null || userSession == null) {
			return mapping.findForward("error");
		}

		/*
		 * 原因:由於在ShowSprintInformation.jsp 中的 ${Project.displayName },
		 * 目的:解決開不同分頁瀏覽不同專案時，在Sprint backlog點選Sprint Information顯示正確的sprint information.
		 */
		request.setAttribute(IProjectSummaryEnum.PROJECT, project);
 
		// get parameter info
		long sprintId = -1;
		String sprintIdParam = request.getParameter("sprintID");
		if (sprintIdParam != null && !sprintIdParam.trim().isEmpty()) {
			try {
				sprintId = Long.parseLong(sprintIdParam.trim());
			} catch (NumberFormatException e) {
				sprintId = -1;
			}
		}
		SprintBacklogLogic sprintBacklogLogic = new SprintBacklogLogic(project, sprintId);
		SprintBacklogMapper sprintBacklogMapper = sprintBacklogLogic.getSprintBacklogMapper();
		if (sprintBacklogMapper == null) {
			return mapping.findForward("error");
		}
		sprintId = sprintBacklogMapper.getSprintId();
		SprintBacklogHelper sprintBacklogHelper = new SprintBacklogHelper(project, sprintId);
		List<StoryObject> stories = sprintBacklogHelper.getStoriesSortedByImpInSprint();
		SprintObject sprint = sprintBacklogMapper.getSprint();
		
		request.setAttribute("SprintID", sprintBacklogMapper.getSprintId());
		request.setAttribute("Stories", stories);

		request.setAttribute("StoryPoint", Translation.formatPoint(sprint.getTotalStoryPoints()));

		
		request.setAttribute("SprintPlan", sprint);
		request.setAttribute("Actors", (new ProjectMapper()).getProjectWorkersUsername(project.getId()));
		String sprintPeriod = DateUtil.format(sprintBacklogLogic.getSprintStartWorkDate(),
		        DateUtil._8DIGIT_DATE_1)
		        + " to "
		        + DateUtil.format(sprintBacklogLogic.getSprintEndWorkDate(), DateUtil._8DIGIT_DATE_1);

		request.setAttribute("SprintPeriod", sprintPeriod);

		AccountObject account = userSession.getAccount();
		ScrumRole scrumRole = new ScrumRoleLogic().getScrumRole(project, account);
		if (scrumRole != null && scrumRole.getAccessSprintBacklog()) {
			return mapping.findForward("success");
		} else {
			return mapping.findForward("GuestOnly");
		}
	}
}
