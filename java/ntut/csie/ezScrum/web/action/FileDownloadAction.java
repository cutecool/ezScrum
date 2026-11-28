package ntut.csie.ezScrum.web.action;

import java.io.File;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import ntut.csie.ezScrum.dao.AttachFileDao;
import ntut.csie.ezScrum.dao.vo.AccountObject;
import ntut.csie.ezScrum.dao.vo.AttachFileObject;
import ntut.csie.ezScrum.dao.vo.ProjectObject;
import ntut.csie.ezScrum.pic.core.IUserSession;
import ntut.csie.ezScrum.pic.internal.UserSession;
import ntut.csie.ezScrum.web.helper.ProductBacklogHelper;
import ntut.csie.ezScrum.web.helper.ProjectHelper;
import ntut.csie.ezScrum.web.support.SessionManager;
import ntut.csie.jcis.resource.core.IProject;
import ntut.csie.jcis.resource.core.ResourceFacade;

import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionMapping;
import org.apache.struts.actions.DownloadAction;


public class FileDownloadAction extends DownloadAction {
	protected StreamInfo getStreamInfo(ActionMapping mapping, ActionForm form,
	        HttpServletRequest request, HttpServletResponse response) throws Exception {
		IProject project = (IProject) request.getSession().getAttribute("Project");
		IUserSession session = (IUserSession) request.getSession().getAttribute("UserSession");
		ProjectObject projectObject = (ProjectObject) SessionManager.getProjectObject(request);
		AccountObject userObject = session.getAccount();

		// attach file的資訊
		long fileId = Long.parseLong(request.getParameter("fileId"));
		String fileName = request.getParameter("fileName");
		String projectName = request.getParameter("projectName");

		// 如果project以及session的資訊是空的 則透過專案名稱抓取資料
		if (project == null & session == null) {
			// 根據專案名稱取得 IProject 物件
			project = ResourceFacade.getProject(projectName);
			session = new UserSession(null);
		}
		
		// 用 file id 取得檔案
		ProductBacklogHelper productBacklogHelper = new ProductBacklogHelper(projectObject);
		ProjectHelper projectHelper = new ProjectHelper();
		AttachFileObject attachFile = productBacklogHelper.getAttachFile(fileId);
		boolean validDownload = productBacklogHelper.checkAccountInProject(projectHelper.getProjectMemberList(projectObject), userObject);
		
		if(validDownload) {
			if (attachFile == null) {
				response.setStatus(404);
				response.getWriter().write("File not found!");
				return null;
			}
			if (fileName == null || fileName.isEmpty()) {
				fileName = attachFile.getFileName() != null ? attachFile.getFileName() : "download";
			}
			/*
			 * 將字串的 UTF-8 編碼轉成 response 預設編碼 ISO-8859-1 jetty預設處理getParameter的編碼是UTF-8 tomcat預設處理getParameter的邊碼是ISO-8859-1 也就是 jetty server可以跑 new String( fileName.getBytes("UTF-8"),"ISO-8859-1"); tomcat
			 * server可以跑 new String( fileName.getBytes("ISO-8859-1"),"ISO-8859-1");
			 */
			fileName = new String(fileName.getBytes("UTF-8"), "ISO-8859-1");
			response.setHeader("Content-disposition", "inline; filename=\"" + fileName + "\"");

			// 優先讀取磁碟檔案，若不存在（例如 migration 後儲存於 DB LONGBLOB）則從 DB 讀取
			File file = null;
			if (attachFile.getDiskFile() != null && !attachFile.getDiskFile().isEmpty()) {
				File diskFile = new File(attachFile.getDiskFile());
				if (diskFile.exists() && diskFile.isFile()) {
					file = diskFile;
				}
			}
			if (file == null) {
				file = AttachFileDao.getInstance().getFileFromAttachFile(attachFile);
			}
			if (file == null || !file.exists()) {
				response.setStatus(404);
				response.getWriter().write("File content not found!");
				return null;
			}
			String contentType = (attachFile.getContentType() != null && !attachFile.getContentType().isEmpty())
					? attachFile.getContentType() : "application/octet-stream";
			StreamInfo fileStream = new FileStreamInfo(contentType, file);
			return fileStream;
		} else {
			response.setStatus(403);
			response.getWriter().write("Can not download this file!");
			return null;
		}
		
	}
}