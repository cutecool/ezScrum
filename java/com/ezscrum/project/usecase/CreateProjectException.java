package com.ezscrum.project.usecase;

import com.ezscrum.common.usecase.UsecaseException;

public class CreateProjectException extends UsecaseException {
	
	private static final long serialVersionUID = 1L;

	public CreateProjectException(Exception error) {
		super(error);
	}
}
