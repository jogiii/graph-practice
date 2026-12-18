package com.practice.springboot.exceptionhandling.model;

import java.math.BigDecimal;

public record Product(Long id, String name, BigDecimal price, int stock) {

    public Product withStock(int newStock) {
        return new Product(id, name, price, newStock);
    }
}
