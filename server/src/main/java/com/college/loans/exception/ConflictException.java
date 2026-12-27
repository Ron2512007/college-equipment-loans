package com.college.loans.exception;

/** The input is fine, but the current state does not allow the action. Becomes 409. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
