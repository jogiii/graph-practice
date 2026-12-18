package com.practice.springboot.exceptionhandling.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Approach 1: @ResponseStatus on the exception class.
 * Simple, but the status is hard-wired and the body is Spring's default error body.
 * Handled by ResponseStatusExceptionResolver, which runs AFTER @ExceptionHandler resolution.
 */
@ResponseStatus(value = HttpStatus.I_AM_A_TEAPOT, reason = "Legacy endpoint only brews tea")
public class LegacyTeapotException extends RuntimeException {
}
