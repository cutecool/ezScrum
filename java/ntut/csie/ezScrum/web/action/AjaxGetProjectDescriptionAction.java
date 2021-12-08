package ntut.csie.ezScrum.web.action;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionMapping;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;

import ntut.csie.ezScrum.util.DateUtil;
import ntut.csie.ezScrum.web.dataObject.ProjectObject;
import ntut.csie.ezScrum.web.support.SessionManager;

public class AjaxGetProjectDescriptionAction extends PermissionAction {
	
	private static Logger logger = LoggerFactory.getLogger(AjaxGetProjectDescriptionAction.class);

	@Override
	public boolean isValidAction() {
		return true;
	}

	@Override
	public boolean isXML() {
		// HTML
		return false;
	}

	@Override
	public StringBuilder getResponse(ActionMapping mapping, ActionForm form,
	        HttpServletRequest request, HttpServletResponse response) {
		logger.info(" Get Project Description. In Project Summary Page.");
		ProjectObject project = SessionManager.getProjectObject(request);
		ProjectUI pui = new ProjectUI(project);
		return new StringBuilder((new Gson()).toJson(pui));
	}

	private class ProjectUI {
		private String ID = "0";
		private String ProjectName = "";
		private String ProjectDisplayName = "";
		private String Commnet = "";
		private String ProjectManager = "";
		private String AttachFileSize = "";
		private String ProjectCreateDate = "";

		public ProjectUI(ProjectObject project) {
			if (project != null) {
				ID = String.valueOf(project.getId());
				ProjectName = project.getName();
				ProjectDisplayName = project.getDisplayName();
				Commnet = project.getComment();
				ProjectManager = project.getManager();
				AttachFileSize = String.valueOf(project.getAttachFileSize());
				ProjectCreateDate = DateUtil.format(project.getCreateTime(), DateUtil._16DIGIT_DATE_TIME);
			}
		}
	}
}
