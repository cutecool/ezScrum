package ntut.csie.ezScrum.web.action.report;

import java.io.IOException;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.struts.action.Action;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ntut.csie.ezScrum.dao.vo.ProjectObject;
import ntut.csie.ezScrum.web.helper.TaskBoardHelper;
import ntut.csie.ezScrum.web.support.SessionManager;

public class GetSprintBurndownChartDataAction extends Action {
	private static Logger logger = LoggerFactory.getLogger(GetSprintBurndownChartDataAction.class);

	public ActionForward execute(ActionMapping mapping, ActionForm form, HttpServletRequest request, HttpServletResponse response) {
		logger.info(" Get Sprint Burndown Chart Data. In Project Summary Page.");

		ProjectObject project = SessionManager.getProjectObject(request);
		String sprintIdString = request.getParameter("SprintID");
		long sprintId = -1;
		if (sprintIdString != null && !sprintIdString.trim().isEmpty()) {
			try {
				sprintId = Long.parseLong(sprintIdString.trim());
			} catch (NumberFormatException e) {
				sprintId = -1;
			}
		}
		String type = request.getParameter("Type");
		String responseText = "{\"Points\":[],\"success\":true}";
		try {
			if (project != null) {
				// 拿出 SprintBurndownChart 的資料
				responseText = new TaskBoardHelper(project, sprintId).getSprintBurndownChartDataResponseText(type);
			} else {
				logger.warn("ProjectObject is null in GetSprintBurndownChartDataAction (Referer={}, PID={})",
						request.getHeader("Referer"), request.getParameter("PID"));
			}
		} catch (Exception e) {
			logger.error("Failed to load Sprint Burndown Chart data (sprintId={}, type={}): {}",
					sprintId, type, e.getMessage(), e);
		}

		try {
			logger.debug("@@@@@@@@@@ response: {}", responseText);
			response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
			response.setContentType("text/html; charset=utf-8");
			response.getWriter().write(responseText);
			response.getWriter().close();
		} catch (IOException e) {
			e.printStackTrace();
		}
		return null;
	}

}
