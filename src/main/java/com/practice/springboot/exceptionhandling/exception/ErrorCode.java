package com.practice.springboot.exceptionhandling.exception;

import org.springframework.http.HttpStatus;

/** One place that maps every business error to a stable code + HTTP status. Clients switch on the code, not the message. */
public enum ErrorCode {
    PRODUCT_NOT_FOUND(HttpStatus.NOT_FOUND, "Product not found"),
    DUPLICATE_PRODUCT(HttpStatus.CONFLICT, "Product already exists"),
    INSUFFICIENT_STOCK(HttpStatus.CONFLICT, "Insufficient stock");

    private final HttpStatus status;
    private final String title;

    ErrorCode(HttpStatus status, String title) {
        this.status = status;
        this.title = title;
    }

    public HttpStatus status() {
        return status;
    }

    public String title() {
        return title;
    }
}
