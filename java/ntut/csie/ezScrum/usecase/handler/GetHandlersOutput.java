package ntut.csie.ezScrum.usecase.handler;

import java.util.List;

import ntut.csie.ezScrum.dao.vo.AccountObject;
import ntut.csie.ezScrum.usecase.Output;

public interface GetHandlersOutput extends Output {

	void setHandlers(List<AccountObject> handlers);

}
