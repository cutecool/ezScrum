package ntut.csie.ezScrum.web.action;

import java.io.IOException;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.struts.action.Action;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ezscrum.project.usecase.CreateProjectException;
import com.ezscrum.project.usecase.CreateProjectInput;
import com.ezscrum.project.usecase.CreateProjectInteractor;
import com.ezscrum.project.usecase.CreateProjectInteractorImpl;
import com.ezscrum.project.usecase.CreateProjectOutput;

import ntut.csie.ezScrum.dao.ProjectDao;
import ntut.csie.ezScrum.dao.vo.AccountObject;
import ntut.csie.ezScrum.pic.core.IUserSession;
import ntut.csie.ezScrum.web.dataInfo.ProjectInfo;
import ntut.csie.ezScrum.web.helper.ProjectHelper;
import ntut.csie.ezScrum.web.support.SessionManager;

public class SaveProjectAction extends Action {
	
	private static Logger logger = LoggerFactory.getLogger(SaveProjectAction.class);

	private final ProjectDao projectDao = ProjectDao.getInstance();
	
	@Override
	public ActionForward execute(ActionMapping mapping, ActionForm form, HttpServletRequest request, HttpServletResponse response) {
		logger.info("Action: Save Project");
		//	取得使用者登入資料
		IUserSession userSession = (IUserSession) request.getSession().getAttribute("UserSession");
		String fromPage = request.getParameter("from");
		String name = request.getParameter("Name");
		String displayName = request.getParameter("DisplayName");
		String comment = request.getParameter("Comment");
		String manager = request.getParameter("ProjectManager");
		String attachFileSizeString = request.getParameter("AttachFileSize");
		
		
		CreateProjectInput input = new CreateProjectInput();
		CreateProjectOutput output = new CreateProjectOutput();
		CreateProjectInteractor interactor = new CreateProjectInteractorImpl(projectDao);
		
		try {
			input.setProjectName(name);
			input.setComment(comment);
			input.setManager(manager);
			input.setAttachFileSize(attachFileSizeString);
			interactor.execute(input, output);
		} catch (CreateProjectException ex) {
			logger.error("Failed to create project.", ex);
		}
		
		
//		long attachFileSize;
//		try {
//			attachFileSize = Long.parseLong(attachFileSizeString);
//		} catch (Exception e) {
//			attachFileSize = 0;
//		}
//		if (attachFileSize == 0)
//			attachFileSize = 2;
//		if (comment == null)
//			comment = "";
//		if (manager == null)
//			manager = "";

		ProjectInfo projectInfo = new ProjectInfo();
//		projectInfo.name = name;
//		projectInfo.displayName = displayName;
//		projectInfo.common = comment;
//		projectInfo.manager = manager;
//		projectInfo.attachFileSize = attachFileSize;
		
		ProjectHelper projectHelper = new ProjectHelper();
		String saveProjectXML = projectHelper.getCreateProjectXML(request, userSession, fromPage, projectInfo);

		try {
			response.setContentType("text/xml; charset=utf-8");
			response.getWriter().write(saveProjectXML);
			response.getWriter().close();
		} catch (IOException e) {
			logger.debug("SaveProjectAction.java : response occur IOException. ");
			e.printStackTrace();
		}

		AccountObject account = userSession.getAccount();
		SessionManager.removeScrumRolesMap(request, account);

		return null;
	}
}