package ntut.csie.ezScrum.web.action.backlog;

import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionMapping;

import ntut.csie.ezScrum.dao.vo.ProjectObject;
import ntut.csie.ezScrum.dao.vo.TaskObject;
import ntut.csie.ezScrum.web.action.PermissionAction;
import ntut.csie.ezScrum.web.support.SessionManager;
import ntut.csie.ezScrum.web.support.TranslateSpecialChar;
import ntut.csie.ezScrum.web.support.Translation;

public class ShowAddExistedTaskAction extends PermissionAction {
	private static Log log = LogFactory.getLog(ShowAddExistedTaskAction.class);
	
	@Override
	public boolean isValidAction() {
		return super.getScrumRole().getAccessSprintBacklog();
	}

	@Override
	public boolean isXML() {
		// XML
		return true;
	}

	@Override
	public StringBuilder getResponse(ActionMapping mapping, ActionForm form,
			HttpServletRequest request, HttpServletResponse response) {
		log.info("Show wild Tasks in ShowAddExistedTaskAction");
		
		// get session info
		ProjectObject project = SessionManager.getProjectObject(request);
		request.getSession().getAttribute("UserSession");
		
		// get parameter info
		List<TaskObject> existingTasks = project.getTasksWithNoParent();
		
		// 封裝 Task 成 XML
    	StringBuilder sb = new StringBuilder();
		sb.append("<Tasks>");
		/**
		 * 發現此兩個參數在前端並無用到，因此暫時註解，如果之後發現沒問題，即可刪除
		 * @author Zam, Alex
		 * @time 2013/2/6
		 */
		if (existingTasks != null) {
    		for(int i = 0; i < existingTasks.size(); i++) {
    			TaskObject task = existingTasks.get(i);
    			String handlerName = task.getHandler() != null ? task.getHandler().getDisplayName() : "";
    			
				sb.append("<Task>")
				  .append("<Id>").append(task.getId()).append("</Id>")
				  .append("<Link>").append(Translation.buildIssueLinkXml(project.getName(), task.getId(), "Task")).append("</Link>")
				  .append("<Name>").append(TranslateSpecialChar.translateXMLChar(task.getName())).append("</Name>")
				  .append("<Status>").append(task.getStatusString()).append("</Status>")
				  .append("<Estimate>").append(Translation.formatPoint(task.getEstimate())).append("</Estimate>")
				  .append("<Actual>").append(Translation.formatPoint(task.getActual())).append("</Actual>")
				  .append("<Handler>").append(TranslateSpecialChar.translateXMLChar(handlerName)).append("</Handler>")
				  .append("<Partners>").append(TranslateSpecialChar.translateXMLChar(task.getPartnersDisplayName())).append("</Partners>")
				  .append("<Notes>").append(TranslateSpecialChar.translateXMLChar(task.getNotes())).append("</Notes>")
				.append("</Task>");
			}
		}
		sb.append("</Tasks>");

		return sb;
	}
}