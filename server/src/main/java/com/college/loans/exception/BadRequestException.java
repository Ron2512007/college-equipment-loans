package com.college.loans.exception;

/** The input itself is wrong. Becomes 400. */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
