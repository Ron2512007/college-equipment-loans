package com.college.loans.exception;

/** The thing that was asked for does not exist. Becomes 404. */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
