package com.ezscrum.account.application.usecase;

import java.util.List;

import com.ezscrum.account.application.service.AccountService.AccountDto;
import com.ezscrum.shared.application.usecase.EmptyInput;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface ListAccountsUseCase extends Usecase<EmptyInput, ResultOutput<List<AccountDto>>, UsecaseException> {
}