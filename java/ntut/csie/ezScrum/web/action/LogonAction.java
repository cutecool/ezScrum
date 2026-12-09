package ntut.csie.ezScrum.web.action;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.apache.struts.action.Action;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ntut.csie.ezScrum.dao.AccountDao;
import ntut.csie.ezScrum.pic.core.IUserSession;

public class LogonAction extends Action {

	private static Logger logger = LoggerFactory.getLogger(LogonAction.class);
	
	private final AccountDao accountDao = AccountDao.getInstance();
	
	@Override
	public ActionForward execute(ActionMapping mapping, ActionForm form, HttpServletRequest request, HttpServletResponse response) throws Exception {
    	logger.info("Action: login");
		
    	if( request.getSession().getAttribute("UserSession") != null ){
    		IUserSession userSessionForIsExisted = (IUserSession) request.getSession().getAttribute("UserSession");
    		 if( userSessionForIsExisted.getAccount() != null ){
    			 return mapping.findForward("existedUserSession");
    	     }
    	}
    	
    	String systemVersion = System.getProperty("System_Version");
    	String systemCopyrightYear = System.getProperty("System_Copyright_Year", "2009-2026");
//    	String systemTeam = System.getProperty("System_Team");
//    	String contactInformation = System.getProperty("contact_information");
    	HttpSession session = request.getSession();
    	session.setAttribute("SystemVersion", systemVersion);
    	session.setAttribute("SystemCopyrightYear", systemCopyrightYear);
//    	session.setAttribute("SystemTeam", systemTeam);
//    	session.setAttribute("ContactInformation", contactInformation);
        return mapping.findForward("success");
    }
}
