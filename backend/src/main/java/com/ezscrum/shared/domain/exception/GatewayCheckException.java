package com.ezscrum.shared.domain.exception;

public class GatewayCheckException extends Exception {

	private static final long serialVersionUID = 1L;

	public GatewayCheckException() {
		super();
	}
	
	public GatewayCheckException(String message) {
		super(message);
	}
	
	public GatewayCheckException(String message, Throwable cause) {
		super(message, cause);
	}
	
	public GatewayCheckException(Throwable cause) {
		super(cause);
	}
}
