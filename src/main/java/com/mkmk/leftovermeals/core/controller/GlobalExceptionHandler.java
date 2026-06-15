package com.mkmk.leftovermeals.core.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

/**
 * Global exception handler that centralizes handling of validation errors produced by Spring MVC.
 *
 * <p>Responsibilities:
 * <ul>
 *   <li>Catch {@link MethodArgumentNotValidException} thrown when a {@code @Valid} request body fails validation.</li>
 *   <li>Convert validation errors into a simple {@link Map} where keys are field names and values are
 *       the associated error messages.</li>
 *   <li>Return an HTTP 400 (Bad Request) response with the map as the response body.</li>
 * </ul>
 *
 * <p>Usage:
 * - This class is annotated with {@code @RestControllerAdvice}, so it applies to exceptions thrown
 *   from controller methods across the application (unless scoped or otherwise configured).</p>
 *
 * <p>Notes and implementation details:
 * <ul>
 *   <li>The handler method iterates {@link MethodArgumentNotValidException#getBindingResult() getAllErrors()}
 *       and casts each error to {@link FieldError} to extract the field name via {@link FieldError#getField()}.
 *       In typical bean-validation scenarios for request DTOs, errors will be {@link FieldError}s for field-level
 *       constraints. However, {@code getAllErrors()} can also contain global {@code ObjectError}s; the code
 *       assumes field-level errors only. If a global error appears, a {@code ClassCastException} could occur —
 *       consider handling {@code ObjectError} separately if you expect global errors (documentation only; no code changes).</li>
 *   <li>The response body contains only the first (or last) message per field because the map uses the field
 *       name as the key. If multiple constraints fail on the same field, the current implementation will
 *       overwrite earlier messages with later ones. If you need to preserve all messages per field, change the
 *       value type to a collection (e.g., {@code Map<String, List<String>}).</li>
 *   <li>The method uses {@code ResponseEntity.status(400).body(errors)} to explicitly produce a 400 response.
 *       Alternatively, one could use {@link org.springframework.http.HttpStatus#BAD_REQUEST} for clarity,
 *       but the numeric literal is equivalent.</li>
 * </ul>
 * <p>
 * Example response body produced by this handler:
 * <pre>
 * {
 *   "email": "must be a well-formed email address",
 *   "password": "must not be blank"
 * }
 * </pre>
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handle validation failures for controller method arguments annotated with {@code @Valid}.
     *
     * <p>When Spring's validation framework detects constraint violations during request binding,
     * it throws {@link MethodArgumentNotValidException}. This handler extracts per-field error
     * messages and returns them to the client in a 400 response.</p>
     * <p>
     * Important behavior details:
     * - For each error returned by {@code ex.getBindingResult().getAllErrors()}, the code casts
     * the error to {@link FieldError} and calls {@link FieldError#getField()} to determine the key.
     * - The {@link org.springframework.validation.ObjectError#getDefaultMessage()} is used as the
     * value stored for that field.
     * - If multiple messages exist for the same field, this implementation will keep whichever
     * message was processed last (map key overwrite behavior).
     *
     * @param ex the exception containing validation results and messages
     * @return a ResponseEntity with HTTP status 400 and a Map of field -> error message
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        // Map where key = field name, value = error message for that field
        Map<String, String> errors = new HashMap<>();

        // Iterate all validation errors and extract field name + message.
        // Note: this code casts to FieldError and therefore targets field-level errors.
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        // Return 400 Bad Request with the map of errors in the response body.
        return ResponseEntity.status(400).body(errors);
    }

    @ExceptionHandler(org.springframework.web.server.ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> handleResponseStatusException(org.springframework.web.server.ResponseStatusException ex) {
        Map<String, Object> body = new HashMap<>();
        body.put("status", ex.getStatusCode().value());
        body.put("message", ex.getReason());
        body.put("data", null);
        return ResponseEntity.status(ex.getStatusCode()).body(body);
    }
}
