package ntut.csie.ezScrum.usecase.handler;

import java.util.List;

import ntut.csie.ezScrum.usecase.Output;
import ntut.csie.ezScrum.web.dataObject.AccountObject;

public interface GetHandlersOutput extends Output {

	void setHandlers(List<AccountObject> handlers);

}
