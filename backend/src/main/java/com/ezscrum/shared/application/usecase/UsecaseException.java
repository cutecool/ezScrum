package com.ezscrum.shared.application.usecase;

public class UsecaseException extends Exception {

    private static final long serialVersionUID = 1L;

    public UsecaseException() {
    }

    public UsecaseException(String msg) {
        super(msg);
    }

    public UsecaseException(Throwable error) {
        super(error);
    }

    public UsecaseException(String msg, Throwable error) {
        super(msg, error);
    }
}