package ntut.csie.ezScrum.web.action;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import ntut.csie.ezScrum.dao.AttachFileDao;
import ntut.csie.ezScrum.dao.vo.AccountObject;
import ntut.csie.ezScrum.dao.vo.AttachFileObject;
import ntut.csie.ezScrum.dao.vo.ProjectObject;
import ntut.csie.ezScrum.pic.core.IUserSession;
import ntut.csie.ezScrum.web.helper.ProductBacklogHelper;
import ntut.csie.ezScrum.web.helper.ProjectHelper;
import ntut.csie.ezScrum.web.support.SessionManager;

import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;
import org.apache.struts.actions.DownloadAction;


public class FileDownloadAction extends DownloadAction {
	@Override
	public ActionForward execute(ActionMapping mapping, ActionForm form,
			HttpServletRequest request, HttpServletResponse response) throws Exception {
		StreamInfo info = getStreamInfo(mapping, form, request, response);
		if (info == null) {
			return null;
		}
		String contentType = info.getContentType();
		if (contentType != null) {
			response.setContentType(contentType);
		}
		try (InputStream stream = info.getInputStream()) {
			if (stream != null) {
				OutputStream out = response.getOutputStream();
				byte[] buffer = new byte[8192];
				int bytesRead;
				while ((bytesRead = stream.read(buffer)) != -1) {
					out.write(buffer, 0, bytesRead);
				}
				out.flush();
			}
		}
		return null;
	}

	protected StreamInfo getStreamInfo(ActionMapping mapping, ActionForm form,
	        HttpServletRequest request, HttpServletResponse response) throws Exception {
		IUserSession session = (IUserSession) request.getSession().getAttribute("UserSession");
		ProjectObject projectObject = (ProjectObject) SessionManager.getProjectObject(request);
		AccountObject userObject = (session != null) ? session.getAccount() : null;

		// attach file的資訊
		long fileId = Long.parseLong(request.getParameter("fileId"));
		String fileName = request.getParameter("fileName");
		String projectName = request.getParameter("projectName");

		if (projectObject == null && projectName != null && !projectName.isEmpty()) {
			projectObject = ProjectObject.get(projectName);
		}
		
		// 用 file id 取得檔案
		ProductBacklogHelper productBacklogHelper = new ProductBacklogHelper(projectObject);
		ProjectHelper projectHelper = new ProjectHelper();
		AttachFileObject attachFile = productBacklogHelper.getAttachFile(fileId);
		boolean validDownload = (projectObject != null && userObject != null)
				&& productBacklogHelper.checkAccountInProject(projectHelper.getProjectMemberList(projectObject), userObject);
		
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

			String contentType = (attachFile.getContentType() != null && !attachFile.getContentType().isEmpty())
					? attachFile.getContentType() : "application/octet-stream";

			// 優先讀取磁碟檔案，若不存在（例如 migration 後儲存於 DB LONGBLOB）則直接自 DB 串流輸出，不落地暫存檔
			if (attachFile.getDiskFile() != null && !attachFile.getDiskFile().isEmpty()) {
				File diskFile = new File(attachFile.getDiskFile());
				if (diskFile.exists() && diskFile.isFile()) {
					return new FileStreamInfo(contentType, diskFile);
				}
			}

			byte[] contentBytes = AttachFileDao.getInstance().getContentBytes(attachFile.getId());
			if (contentBytes == null) {
				response.setStatus(404);
				response.getWriter().write("File content not found!");
				return null;
			}
			response.setContentLength(contentBytes.length);
			return new ByteArrayStreamInfo(contentType, contentBytes);
		} else {
			response.setStatus(403);
			response.getWriter().write("Can not download this file!");
			return null;
		}
		
	}

	private static class ByteArrayStreamInfo implements StreamInfo {
		private final String contentType;
		private final byte[] bytes;

		private ByteArrayStreamInfo(String contentType, byte[] bytes) {
			this.contentType = contentType;
			this.bytes = bytes;
		}

		@Override
		public String getContentType() {
			return contentType;
		}

		@Override
		public InputStream getInputStream() {
			return new ByteArrayInputStream(bytes);
		}
	}
}