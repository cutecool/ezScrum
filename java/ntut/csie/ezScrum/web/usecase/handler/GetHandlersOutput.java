package ntut.csie.ezScrum.web.usecase.handler;

import java.util.List;

import ntut.csie.ezScrum.web.dataObject.AccountObject;
import ntut.csie.ezScrum.web.usecase.Output;

public interface GetHandlersOutput extends Output {

	void setHandlers(List<AccountObject> handlers);

}
