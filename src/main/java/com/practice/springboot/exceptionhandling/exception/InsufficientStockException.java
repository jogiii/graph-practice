package com.practice.springboot.exceptionhandling.exception;

public class InsufficientStockException extends BusinessException {

    private final int available;
    private final int requested;

    public InsufficientStockException(Long productId, int available, int requested) {
        super(ErrorCode.INSUFFICIENT_STOCK,
                "Product " + productId + " has only " + available + " in stock, requested " + requested);
        this.available = available;
        this.requested = requested;
    }

    public int getAvailable() {
        return available;
    }

    public int getRequested() {
        return requested;
    }
}
