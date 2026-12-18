package com.practice.springboot.exceptionhandling.exception;

/**
 * Base of our custom hierarchy. Unchecked (RuntimeException) so service methods
 * don't need "throws" everywhere and @Transactional rolls back by default.
 * One @ExceptionHandler(BusinessException.class) handles every subclass.
 */
public abstract class BusinessException extends RuntimeException {

    private final ErrorCode errorCode;

    protected BusinessException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }
}
