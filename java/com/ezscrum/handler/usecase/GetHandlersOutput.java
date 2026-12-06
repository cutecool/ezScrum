package com.ezscrum.handler.usecase;

import java.util.List;

import com.ezscrum.common.usecase.Output;

import ntut.csie.ezScrum.dao.vo.AccountObject;

public interface GetHandlersOutput extends Output {

	void setHandlers(List<AccountObject> handlers);

}
