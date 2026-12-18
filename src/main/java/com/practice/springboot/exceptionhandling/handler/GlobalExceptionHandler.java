package com.practice.springboot.exceptionhandling.handler;

import com.practice.springboot.exceptionhandling.exception.BusinessException;
import com.practice.springboot.exceptionhandling.exception.InsufficientStockException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * Approach 4 + 5: one global place for error responses.
 *
 * - @RestControllerAdvice = @ControllerAdvice + @ResponseBody, applies to ALL controllers.
 * - Extending ResponseEntityExceptionHandler gives ready-made handlers for Spring MVC's own
 *   exceptions (type mismatch, missing param, bad JSON, 405, 415, ...) as RFC 9457 ProblemDetail.
 *   We override only the ones we want to customise.
 * - Most specific @ExceptionHandler type wins (ProductNotFound -> BusinessException -> Exception).
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // All custom domain exceptions, thanks to the common base class
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ProblemDetail> handleBusiness(BusinessException ex) {
        HttpStatus status = ex.getErrorCode().status();
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, ex.getMessage());
        problem.setTitle(ex.getErrorCode().title());
        problem.setType(URI.create("https://api.example.com/errors/" + ex.getErrorCode().name().toLowerCase()));
        problem.setProperty("errorCode", ex.getErrorCode().name());
        problem.setProperty("timestamp", Instant.now());

        if (ex instanceof InsufficientStockException stock) {
            problem.setProperty("available", stock.getAvailable());
            problem.setProperty("requested", stock.getRequested());
        }

        // 4xx = client's fault -> warn, no stack trace
        log.warn("Business error {}: {}", ex.getErrorCode(), ex.getMessage());
        return ResponseEntity.status(status).body(problem);
    }

    // @Valid @RequestBody failed -> list every field error instead of one generic message
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(@NonNull MethodArgumentNotValidException ex,
                                                                  @NonNull HttpHeaders headers,
                                                                  @NonNull HttpStatusCode status,
                                                                  @NonNull WebRequest request) {
        List<Map<String, Object>> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(GlobalExceptionHandler::toFieldError)
                .toList();

        ProblemDetail problem = ex.getBody();
        problem.setTitle("Validation failed");
        problem.setDetail("Request body has " + errors.size() + " invalid field(s)");
        problem.setProperty("errorCode", "VALIDATION_FAILED");
        problem.setProperty("errors", errors);
        return handleExceptionInternal(ex, problem, headers, status, request);
    }

    // @Min/@Max etc. on @RequestParam / @PathVariable (Spring 6.1+ built-in method validation)
    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(@NonNull HandlerMethodValidationException ex,
                                                                            @NonNull HttpHeaders headers,
                                                                            @NonNull HttpStatusCode status,
                                                                            @NonNull WebRequest request) {
        List<Map<String, Object>> errors = ex.getParameterValidationResults().stream()
                .flatMap(result -> result.getResolvableErrors().stream()
                        .map(error -> Map.<String, Object>of(
                                "field", result.getMethodParameter().getParameterName(),
                                "rejectedValue", String.valueOf(result.getArgument()),
                                "message", String.valueOf(error.getDefaultMessage()))))
                .toList();

        ProblemDetail problem = ex.getBody();
        problem.setTitle("Validation failed");
        problem.setProperty("errorCode", "VALIDATION_FAILED");
        problem.setProperty("errors", errors);
        return handleExceptionInternal(ex, problem, headers, status, request);
    }

    /**
     * Safety net for anything unexpected. Log the full stack trace on the server,
     * but send only a generic message to the client (never ex.getMessage()).
     */
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception ex) throws Exception {
        // A catch-all would also swallow @ResponseStatus exceptions; rethrowing the SAME exception
        // lets the next resolver (ResponseStatusExceptionResolver) handle it as intended.
        if (AnnotatedElementUtils.hasAnnotation(ex.getClass(), ResponseStatus.class)) {
            throw ex;
        }
        log.error("Unexpected error", ex);
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong. Please try again later.");
        problem.setTitle("Internal Server Error");
        problem.setProperty("errorCode", "INTERNAL_ERROR");
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }

    private static Map<String, Object> toFieldError(FieldError error) {
        return Map.of(
                "field", error.getField(),
                "rejectedValue", String.valueOf(error.getRejectedValue()),
                "message", String.valueOf(error.getDefaultMessage()));
    }
}
