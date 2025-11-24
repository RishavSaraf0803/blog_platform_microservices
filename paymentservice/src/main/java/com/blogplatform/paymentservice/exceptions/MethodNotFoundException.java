package com.blogplatform.paymentservice.exceptions;



public class MethodNotFoundException extends RuntimeException {
	private static final long serialVersionUID = 1L;

	public MethodNotFoundException(String message) {
		super(message);
	}

}
