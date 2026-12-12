package ntut.csie.ezScrum.web.action.handler;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import ntut.csie.ezScrum.dao.vo.AccountObject;
import ntut.csie.ezScrum.web.support.TranslateSpecialChar;
import com.ezscrum.handler.usecase.GetHandlersOutput;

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
		
		if (handlers != null) {
			List<AccountObject> sortedHandlers = new ArrayList<>(handlers);
			sortedHandlers.sort(Comparator.comparing(
					(AccountObject a) -> a.getDisplayName() == null ? "" : a.getDisplayName(),
					String.CASE_INSENSITIVE_ORDER)
					.thenComparing(a -> a.getDisplayName() == null ? "" : a.getDisplayName()));
			for (AccountObject handler : sortedHandlers) {
				if (handler != null && handler.getDisplayName() != null) {
					result.append("<Handler>");
					result.append("<Name>").append(TranslateSpecialChar.translateXMLChar(handler.getDisplayName())).append("</Name>");
					result.append("</Handler>");
				}
			}
		}
		
		result.append("</Handlers>");
		
		return result;
	}

}
