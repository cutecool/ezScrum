package com.ezscrum.handler.usecase;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import com.ezscrum.common.usecase.UsecaseException;

import ntut.csie.ezScrum.dao.AccountDao;
import ntut.csie.ezScrum.dao.vo.AccountObject;

public class GetHandlersInteractorImpl implements GetHandlersInteractor {
	
	private final AccountDao accountDao;
	
	public GetHandlersInteractorImpl(AccountDao accountDao) {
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
				.sorted(Comparator.comparing(
						(AccountObject a) -> a.getUsername() == null ? "" : a.getUsername(),
						String.CASE_INSENSITIVE_ORDER)
						.thenComparing(a -> a.getUsername() == null ? "" : a.getUsername()))
				.collect(Collectors.toList());
		
		output.setHandlers(workers);
	}

	private boolean isNotAdmin(AccountObject account) {
		String username = account.getUsername();
		return !username.equalsIgnoreCase("administrator") &&
			   !username.equalsIgnoreCase("admin");
	}
}
