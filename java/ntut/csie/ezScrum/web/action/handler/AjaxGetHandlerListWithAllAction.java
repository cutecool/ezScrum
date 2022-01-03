package ntut.csie.ezScrum.web.action.handler;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionMapping;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ntut.csie.ezScrum.dao.AccountDAO;
import ntut.csie.ezScrum.web.action.PermissionAction;
import ntut.csie.ezScrum.web.dataObject.ProjectObject;
import ntut.csie.ezScrum.web.support.SessionManager;
import ntut.csie.ezScrum.web.usecase.UsecaseException;
import ntut.csie.ezScrum.web.usecase.handler.GetHandlersInput;
import ntut.csie.ezScrum.web.usecase.handler.GetHandlersInteractor;
import ntut.csie.ezScrum.web.usecase.handler.impl.GetHandlersInteractorImpl;

public class AjaxGetHandlerListWithAllAction extends PermissionAction {
	private static Logger logger = LoggerFactory.getLogger(AjaxGetHandlerListWithAllAction.class);
	
	@Override
	public boolean isValidAction() {
		return true;
	}

	@Override
	public boolean isXML() {
		return true;
	}

	@Override
	public StringBuilder getResponse(ActionMapping mapping, ActionForm form, HttpServletRequest request,
			HttpServletResponse response) {

		logger.info("Get Handler List With All in AjaxGetHandlerListWithAllAction");

		ProjectObject project = SessionManager.getProjectObject(request);
		GetHandlersInput input = new GetHandlersInput();
		input.setPrijectId(project.getId());
		GetHandlersPresenter output = new GetHandlersPresenter();
		GetHandlersInteractor interactor = new GetHandlersInteractorImpl(AccountDAO.getInstance());
		
		try {
			interactor.execute(input, output);
			return output.getHandlersResponse();
		} catch (UsecaseException ex) {
			logger.error("Failed to get Handlers, ex: {}", ex.getMessage(), ex);
			return new StringBuilder();
		}
	}
}
