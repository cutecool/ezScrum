package com.ezscrum.shared.application.usecase.exception;

import com.ezscrum.shared.application.usecase.UsecaseException;

public class InvalidInputException extends UsecaseException {

    private static final long serialVersionUID = 1L;

    public InvalidInputException(String msg) {
        super(msg);
    }
}