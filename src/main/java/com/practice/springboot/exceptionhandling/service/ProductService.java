package com.practice.springboot.exceptionhandling.service;

import com.practice.springboot.exceptionhandling.exception.DuplicateProductException;
import com.practice.springboot.exceptionhandling.exception.InsufficientStockException;
import com.practice.springboot.exceptionhandling.exception.ProductNotFoundException;
import com.practice.springboot.exceptionhandling.model.CreateProductRequest;
import com.practice.springboot.exceptionhandling.model.Product;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/** Service only THROWS domain exceptions. It knows nothing about HTTP status codes or response bodies. */
@Service
public class ProductService {

    private final Map<Long, Product> products = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong();

    public ProductService() {
        save("Laptop", new BigDecimal("999.99"), 5);
        save("Mouse", new BigDecimal("19.99"), 100);
    }

    public Product findById(Long id) {
        Product product = products.get(id);
        if (product == null) {
            throw new ProductNotFoundException(id);
        }
        return product;
    }

    public Product create(CreateProductRequest request) {
        boolean exists = products.values().stream()
                .anyMatch(p -> p.name().equalsIgnoreCase(request.name()));
        if (exists) {
            throw new DuplicateProductException(request.name());
        }
        return save(request.name(), request.price(), request.stock());
    }

    public synchronized Product purchase(Long id, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be positive, got " + quantity);
        }
        Product product = findById(id);
        if (product.stock() < quantity) {
            throw new InsufficientStockException(id, product.stock(), quantity);
        }
        Product updated = product.withStock(product.stock() - quantity);
        products.put(id, updated);
        return updated;
    }

    private Product save(String name, BigDecimal price, int stock) {
        long id = idSequence.incrementAndGet();
        Product product = new Product(id, name, price, stock);
        products.put(id, product);
        return product;
    }
}
