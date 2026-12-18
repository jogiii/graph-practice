package com.practice.springboot.exceptionhandling.exception;

public class DuplicateProductException extends BusinessException {

    public DuplicateProductException(String name) {
        super(ErrorCode.DUPLICATE_PRODUCT, "Product with name '" + name + "' already exists");
    }
}
