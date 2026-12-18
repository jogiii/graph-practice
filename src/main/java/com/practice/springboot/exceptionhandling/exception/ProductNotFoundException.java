package com.practice.springboot.exceptionhandling.exception;

public class ProductNotFoundException extends BusinessException {

    public ProductNotFoundException(Long id) {
        super(ErrorCode.PRODUCT_NOT_FOUND, "Product with id " + id + " does not exist");
    }
}
