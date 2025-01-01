package com.ezscrum.common.usecase;

public class UsecaseException extends Exception {

	private static final long serialVersionUID = 1L;

	public UsecaseException() {}
	
	public UsecaseException(String msg) {
		super(msg);
	}
	
	public UsecaseException(Exception error) {
		super(error);
	}
	
	public UsecaseException(String msg, Exception error) {
		super(msg, error);
	}
}
