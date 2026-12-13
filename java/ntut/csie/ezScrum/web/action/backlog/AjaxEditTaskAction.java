package ntut.csie.ezScrum.web.action.backlog;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionMapping;

import ntut.csie.ezScrum.dao.vo.ProjectObject;
import ntut.csie.ezScrum.dao.vo.TaskObject;
import ntut.csie.ezScrum.web.action.PermissionAction;
import ntut.csie.ezScrum.web.dataInfo.TaskInfo;
import ntut.csie.ezScrum.web.helper.SprintBacklogHelper;
import ntut.csie.ezScrum.web.support.SessionManager;
import ntut.csie.ezScrum.web.support.TranslateSpecialChar;
import ntut.csie.ezScrum.web.support.Translation;

public class AjaxEditTaskAction extends PermissionAction {
	
	@Override
	public boolean isValidAction() {
		return (super.getScrumRole().getAccessSprintBacklog() && 
				super.getScrumRole().getAccessTaskBoard());
	}

	@Override
	public boolean isXML() {
		// XML
		return true;
	}

	@Override
	public StringBuilder getResponse(ActionMapping mapping, ActionForm form,
			HttpServletRequest request, HttpServletResponse response) {
		
		// get project from session or DB
		ProjectObject project = SessionManager.getProjectObject(request);
		
		// get parameter info
		long sprintId;
		
		String sprintIdString = request.getParameter("sprintID");

		if (sprintIdString == null || sprintIdString.length() == 0) {
			sprintId = -1;
		} else {
			sprintId = Long.parseLong(sprintIdString);
		}
		long taskId = Long.parseLong(request.getParameter("issueID"));
		
		// 表格的資料
		String name = request.getParameter("Name");
		String handler = request.getParameter("HandlerComboBox_ForEditTask");
		String partners = request.getParameter("Partners");
		double estimate = Double.parseDouble(request.getParameter("Estimate"));
		double remains = Double.parseDouble(request.getParameter("Remains"));
		double actual = Double.parseDouble(request.getParameter("Actual"));
		String notes = request.getParameter("Notes");
		
		TaskInfo taskInfo = new TaskInfo();
		taskInfo.taskId = taskId;
		taskInfo.name = name;
		taskInfo.estimate = estimate;
		taskInfo.remains = remains;
		taskInfo.notes = notes;
		taskInfo.actual = actual;
		
		SprintBacklogHelper sprintBacklogHelper = new SprintBacklogHelper(project, sprintId);
		sprintBacklogHelper.updateTask(taskInfo, handler, partners);
		
		TaskObject task = TaskObject.get(taskId);
		String handlerName = task.getHandler() != null ? task.getHandler().getDisplayName() : "";
		
		StringBuilder result = new StringBuilder("");
		result.append("<EditTask><Result>true</Result><Task>");
		result.append("<Id>").append(task.getId()).append("</Id>");
		result.append("<Link>").append(Translation.buildIssueLinkXml(project.getName(), task.getId(), "Task")).append("</Link>");
		result.append("<Name>").append(TranslateSpecialChar.translateXMLChar(task.getName())).append("</Name>");
		result.append("<Estimate>").append(Translation.formatPoint(task.getEstimate())).append("</Estimate>");
		result.append("<Actual>").append(Translation.formatPoint(task.getActual())).append("</Actual>");
		result.append("<Handler>").append(TranslateSpecialChar.translateXMLChar(handlerName)).append("</Handler>");
		result.append("<Partners>").append(TranslateSpecialChar.translateXMLChar(task.getPartnersDisplayName())).append("</Partners>");
		result.append("<Remains>").append(Translation.formatPoint(task.getRemains())).append("</Remains>");
		result.append("<Notes>").append(TranslateSpecialChar.translateXMLChar(task.getNotes())).append("</Notes>");
		result.append("</Task></EditTask>");
		
		return result;
	}
}
