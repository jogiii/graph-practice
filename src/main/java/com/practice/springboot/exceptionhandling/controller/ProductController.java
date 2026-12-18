package com.practice.springboot.exceptionhandling.controller;

import com.practice.springboot.exceptionhandling.exception.LegacyTeapotException;
import com.practice.springboot.exceptionhandling.model.CreateProductRequest;
import com.practice.springboot.exceptionhandling.model.Product;
import com.practice.springboot.exceptionhandling.service.ProductService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URI;
import java.util.Map;

/** Controller has NO try/catch. Exceptions bubble up to DispatcherServlet, which asks the HandlerExceptionResolvers. */
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/{id}")
    public Product get(@PathVariable Long id) {
        return productService.findById(id);
    }

    @PostMapping
    public ResponseEntity<Product> create(@Valid @RequestBody CreateProductRequest request) {
        Product created = productService.create(request);
        return ResponseEntity.created(URI.create("/api/products/" + created.id())).body(created);
    }

    @PostMapping("/{id}/purchase")
    public Product purchase(@PathVariable Long id, @RequestParam int quantity) {
        return productService.purchase(id, quantity);
    }

    // Constraint annotations on parameters -> Spring 6.1+ built-in method validation -> HandlerMethodValidationException
    @GetMapping("/{id}/discount")
    public Map<String, Object> discountedPrice(@PathVariable Long id,
                                               @RequestParam @Min(0) @Max(90) int percent) {
        BigDecimal price = productService.findById(id).price();
        BigDecimal discounted = price.multiply(BigDecimal.valueOf(100 - percent))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        return Map.of("id", id, "percent", percent, "discountedPrice", discounted);
    }

    // Approach 2: ResponseStatusException, thrown inline. Good for one-off cases, no custom class needed.
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        productService.findById(id);
        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Deleting products is not allowed");
    }

    // Approach 1 demo: exception class carries @ResponseStatus
    @GetMapping("/legacy")
    public String legacy() {
        throw new LegacyTeapotException();
    }

    // Unexpected bug -> catch-all handler -> 500 without leaking internals
    @GetMapping("/boom")
    public String boom() {
        throw new IllegalStateException("DB password is hunter2 (must never reach the client)");
    }

    /**
     * Approach 3: local @ExceptionHandler. Applies ONLY to this controller and
     * wins over @RestControllerAdvice for the same exception type.
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handleIllegalArgument(IllegalArgumentException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        problem.setTitle("Invalid argument");
        problem.setProperty("handledBy", "ProductController (local)");
        return problem;
    }
}
