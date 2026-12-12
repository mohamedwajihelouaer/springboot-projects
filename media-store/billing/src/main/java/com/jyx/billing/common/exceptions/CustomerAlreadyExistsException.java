package com.jyx.billing.common.exceptions;

public class CustomerAlreadyExistsException extends RuntimeException {

	public CustomerAlreadyExistsException(String message) {
        super(message);
    }
}
