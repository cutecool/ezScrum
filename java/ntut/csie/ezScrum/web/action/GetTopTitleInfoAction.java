package ntut.csie.ezScrum.web.action;

import java.io.IOException;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import ntut.csie.ezScrum.dao.vo.AccountObject;
import ntut.csie.ezScrum.dao.vo.ProjectObject;
import ntut.csie.ezScrum.pic.core.IUserSession;
import ntut.csie.ezScrum.web.support.SessionManager;

import org.apache.struts.action.Action;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;

import com.google.gson.Gson;

// this action is for top title user info
public class GetTopTitleInfoAction extends Action {
	
	public ActionForward execute(ActionMapping mapping, ActionForm form,
			HttpServletRequest request, HttpServletResponse response) {
		
		ProjectObject project = SessionManager.getProjectObject(request);
		IUserSession session = (IUserSession) request.getSession().getAttribute("UserSession");
		String userInfo = "";
		if (session != null && session.getAccount() != null) {
			AccountObject account = session.getAccount();
			String userName = account.getUsername();
			String nickName = account.getNickName();
			userInfo = userName + "(" + nickName + ")";
		}
		String projectName = "";
		
		if (project != null) {
			projectName = project.getName();
		}
		
		String systemVersion = System.getProperty("System_Version");
		if (systemVersion == null || systemVersion.trim().isEmpty()) {
			systemVersion = "ezScrum";
		}
		String systemCopyrightYear = System.getProperty("System_Copyright_Year");
		if (systemCopyrightYear == null || systemCopyrightYear.trim().isEmpty()) {
			systemCopyrightYear = "2009-2026";
		}
		
		TopTitleInfoUI ttiui = new TopTitleInfoUI(userInfo, projectName, systemVersion, systemCopyrightYear);
		Gson gson = new Gson();
		
		response.setContentType("text/html; charset=utf-8");
		try {
			response.getWriter().write(gson.toJson(ttiui));
			response.getWriter().close();
		} catch (IOException e) {
			e.printStackTrace();
		}
		
		return null;
	}
	
	private class TopTitleInfoUI {
		private String UserName = "";
		private String ProjectName = "";
		private String SystemVersion = "";
		private String SystemCopyrightYear = "";
		
		public TopTitleInfoUI(String username, String projectname, String systemVersion, String systemCopyrightYear) {
			this.UserName = username;
			this.ProjectName = projectname;
			this.SystemVersion = systemVersion;
			this.SystemCopyrightYear = systemCopyrightYear;
		}
	}
}
