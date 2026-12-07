package com.fade.api;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Turns errors from every controller into Problem Details (RFC 9457) responses:
 * {@code Content-Type: application/problem+json} with {@code type, title, status, detail,
 * instance}.
 *
 * <p>{@code @RestControllerAdvice} = "apply these exception handlers to all controllers".
 * Extending {@link ResponseEntityExceptionHandler} gives Problem Details for all of Spring MVC's
 * own errors (malformed JSON, wrong method, unsupported media type…). We only customize the
 * validation error, to say which field is wrong.
 */
@RestControllerAdvice
class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        ProblemDetail problem = ex.getBody();
        problem.setTitle("Invalid request");
        problem.setDetail("One or more fields are invalid.");

        // Extra member allowed by RFC 9457: [{"field": "email", "message": "must be a well-formed email address"}]
        List<Map<String, String>> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> Map.of(
                        "field", error.getField(),
                        "message", String.valueOf(error.getDefaultMessage())))
                .toList();
        problem.setProperty("errors", errors);

        return handleExceptionInternal(ex, problem, headers, status, request);
    }
}
