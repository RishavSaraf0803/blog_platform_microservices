package com.blogplatform.subscriptionservice.exception;

public class SubscriptionsNotFoundException extends Exception{
	
	private static final long serialVersionUID = 1L;

	public SubscriptionsNotFoundException(String message) {
        super(message);
    }

}
