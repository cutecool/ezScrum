package com.ezscrum.common.usecase.exception;

import com.ezscrum.common.usecase.UsecaseException;

public class InvalidInputException extends UsecaseException {

	private static final long serialVersionUID = 1L;

	public InvalidInputException(String msg) {
		super(msg);
	}
}
