package com.mkmk.leftovermeals.core.controller;

import lombok.NonNull;
import org.springframework.http.ResponseEntity;

import java.util.HashMap;
import java.util.Map;

/**
 * Abstract base class for REST controllers that standardizes JSON response structure.
 *
 * <p>This class provides thread-safe response fields:
 * - {@code status}: HTTP status code to return (default 200).
 * - {@code message}: a human-readable message about the response (default "Successfully retrieved data").
 * - {@code data}: the payload to return (any object).</p>
 *
 * <p>It also provides:
 * - A convenience method {@link #setAction(ActionMessage)} to apply an {@link ActionMessage} (update message
 * and set status to 201 for CREATE actions).
 * - A {@link #sendResponse()} helper that builds and returns a {@code ResponseEntity<Map<String,Object>>}
 * with a consistent JSON shape: { "status": ..., "message": ..., "data": ... }.</p>
 */
public abstract class BaseController {

    private static final ThreadLocal<ResponseState> state = ThreadLocal.withInitial(ResponseState::new);

    private static class ResponseState {
        Object data = null;
        int status = 200;
        String message = "Successfully retrieved data";
    }

    /**
     * Set the response payload.
     */
    public BaseController data(Object data) {
        state.get().data = data;
        return this;
    }

    /**
     * Set the HTTP status code.
     */
    public BaseController status(int status) {
        state.get().status = status;
        return this;
    }

    /**
     * Set the response message.
     */
    public BaseController message(String message) {
        state.get().message = message;
        return this;
    }

    /**
     * Apply an {@link ActionMessage} to this controller's response.
     */
    public BaseController setAction(@NonNull ActionMessage action) {
        state.get().message = action.getMessage();
        if (action.equals(ActionMessage.CREATED)) {
            state.get().status = 201;
        }
        return this;
    }

    /**
     * Build and return a {@link ResponseEntity} containing a map with three keys:
     * - {@code "status"}: the HTTP status code (int)
     * - {@code "message"}: the response message (String)
     * - {@code "data"}: the response payload (Object)
     *
     * @return a ResponseEntity whose body is a Map&lt;String,Object&gt; with the standardized response shape
     */
    public ResponseEntity<Map<String, Object>> sendResponse() {
        ResponseState s = state.get();
        Map<String, Object> response = new HashMap<>();
        response.put("status", s.status);
        response.put("message", s.message);
        response.put("data", s.data);
        
        ResponseEntity<Map<String, Object>> entity = ResponseEntity.status(s.status).body(response);
        
        // Clean up thread-local resource to prevent memory leaks
        state.remove();
        
        return entity;
    }
}
