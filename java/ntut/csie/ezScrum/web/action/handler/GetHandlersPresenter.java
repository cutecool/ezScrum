package ntut.csie.ezScrum.web.action.handler;

import java.util.List;

import ntut.csie.ezScrum.web.dataObject.AccountObject;
import ntut.csie.ezScrum.web.usecase.handler.GetHandlersOutput;

public class GetHandlersPresenter implements GetHandlersOutput {

	private List<AccountObject> handlers;

	public void setHandlers(List<AccountObject> handlers) {
		this.handlers = handlers;
	}
	
	public StringBuilder getHandlersResponse() {
		StringBuilder result = new StringBuilder();
		result.append("<Handlers><Result>success</Result>");
		
		result.append("<Handler>");
		result.append("<Name>ALL</Name>");
		result.append("</Handler>");
		
		for (AccountObject handler : handlers) {
			result.append("<Handler>");
			result.append("<Name>").append(handler).append("</Name>");
			result.append("</Handler>");
		}
		
		result.append("</Handlers>");
		
		return result;
	}

}
