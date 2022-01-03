package ntut.csie.ezScrum.web.usecase.handler.impl;

import java.util.List;
import java.util.stream.Collectors;

import ntut.csie.ezScrum.dao.AccountDAO;
import ntut.csie.ezScrum.web.dataObject.AccountObject;
import ntut.csie.ezScrum.web.usecase.UsecaseException;
import ntut.csie.ezScrum.web.usecase.handler.GetHandlersInput;
import ntut.csie.ezScrum.web.usecase.handler.GetHandlersInteractor;
import ntut.csie.ezScrum.web.usecase.handler.GetHandlersOutput;

public class GetHandlersInteractorImpl implements GetHandlersInteractor {
	
	private final AccountDAO accountDao;
	
	public GetHandlersInteractorImpl(AccountDAO accountDao) {
		this.accountDao = accountDao;
	}

	@Override
	public void execute(GetHandlersInput input, GetHandlersOutput output) throws UsecaseException {
		
		long projectId = input.getPrijectId();
		List<AccountObject> accounts = accountDao.getProjectWorkers(projectId);
		
		List<AccountObject> workers =
		accounts.stream()
				.filter(this::isNotAdmin)
				.filter(AccountObject::getEnable)
				.collect(Collectors.toList());
		
		output.setHandlers(workers);
	}

	private boolean isNotAdmin(AccountObject account) {
		String username = account.getUsername();
		return !username.equalsIgnoreCase("administrator") &&
			   !username.equalsIgnoreCase("admin");
	}
}
