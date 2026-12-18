package com.practice.springboot.exceptionhandling;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Run and try:
 *   curl -i localhost:8080/api/products/1
 *   curl -i localhost:8080/api/products/99                         -> 404 (custom exception + global handler)
 *   curl -i localhost:8080/api/products/abc                        -> 400 (type mismatch, built-in handler)
 *   curl -i -X POST localhost:8080/api/products -H 'Content-Type: application/json' -d '{"name":"","price":-1,"stock":0}'
 *                                                                  -> 400 (@Valid body, field errors)
 *   curl -i -X POST 'localhost:8080/api/products/1/purchase?quantity=1000' -> 409 (business rule)
 *   curl -i -X POST 'localhost:8080/api/products/1/purchase?quantity=0'    -> 400 (local @ExceptionHandler)
 *   curl -i 'localhost:8080/api/products/1/discount?percent=150'           -> 400 (method validation)
 *   curl -i -X DELETE localhost:8080/api/products/1                -> 403 (ResponseStatusException)
 *   curl -i localhost:8080/api/products/legacy                     -> 418 (@ResponseStatus on exception)
 *   curl -i localhost:8080/api/products/boom                       -> 500 (catch-all, no stack trace leak)
 */
@SpringBootApplication
public class ExceptionHandlingApplication {

    public static void main(String[] args) {
        SpringApplication.run(ExceptionHandlingApplication.class, args);
    }
}
