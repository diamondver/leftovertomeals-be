package com.mkmk.leftovermeals.app.authentication.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * DTO representing the payload for a login request.
 *
 * <p>This simple bean carries the two pieces of information required to authenticate a user:
 * <ul>
 *   <li>{@code email} - the user's login identifier (typically an email address)</li>
 *   <li>{@code password} - the user's raw password</li>
 * </ul>
 * <p>
 * Validation:
 * <ul>
 *   <li>Both fields are annotated with {@link jakarta.validation.constraints.NotBlank}, so requests
 *       missing either field (null, empty, or only whitespace) will fail validation before reaching
 *       controller logic.</li>
 *   <li>Custom validation messages are provided on the annotations and are used by the global
 *       validation handler (`GlobalExceptionHandler`) to produce a response map of field->message
 *       when {@code MethodArgumentNotValidException} is thrown.</li>
 * </ul>
 * <p>
 * Lombok:
 * <ul>
 *   <li>The {@link lombok.Data} annotation generates getters, setters, {@code toString()}, {@code equals()}
 *       and {@code hashCode()} at compile time. This keeps the DTO compact while remaining a standard JavaBean
 *       for Spring MVC / Jackson binding.</li>
 * </ul>
 * <p>
 * Example JSON accepted by an endpoint using this DTO:
 * <pre>
 * {
 *   "email": "user@example.com",
 *   "password": "secretpassword"
 * }
 * </pre>
 * <p>
 * Notes and recommendations (documentation only):
 * <ul>
 *   <li>Validation messages:
 *       - {@code @NotBlank(message = "email is required")} will produce the string "email is required" for the
 *         "email" key in the error response map when missing/blank.
 *       - {@code @NotBlank(message = "Password is required")} will produce "Password is required" for "password".
 *       Consider making message capitalization consistent if you care about uniform client-visible messages.</li>
 *   <li>Passwords are expected to be transmitted over TLS (HTTPS). Do not log or persist raw passwords.</li>
 * </ul>
 */
@Data
public class LoginBody {
    /**
     * The user's email or login identifier.
     * Validation: must not be blank. Error message used when validation fails: "email is required".
     */
    @NotBlank(message = "email is required")
    private String email;

    /**
     * The user's password.
     * Validation: must not be blank. Error message used when validation fails: "Password is required".
     * <p>
     * Security note: This field contains the raw password sent by the client. Do not log or store it in plaintext.
     * The authentication flow should compare it against a hashed password stored in the database using a secure
     * {@link org.springframework.security.crypto.password.PasswordEncoder}.
     */
    @NotBlank(message = "Password is required")
    private String password;
}
