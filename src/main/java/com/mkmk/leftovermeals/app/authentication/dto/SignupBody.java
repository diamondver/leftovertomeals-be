package com.mkmk.leftovermeals.app.authentication.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.mkmk.leftovermeals.core.validation.FieldMatch;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

/**
 * Data Transfer Object for user signup requests.
 *
 * <p>This class represents the JSON payload expected by the signup endpoint. It includes
 * validation annotations (Jakarta Bean Validation) that are evaluated before controller logic runs.
 * The class is annotated with a custom {@link FieldMatch} constraint to ensure the {@code password}
 * and {@code confirmPassword} fields are equal.</p>
 * <p>
 * Main validation rules:
 * - {@code name} must be present and not blank.
 * - {@code email} must be present, not blank and a valid email format.
 * - {@code password} must be present, not blank and at least 8 characters long.
 * - {@code confirmPassword} must be present and match {@code password} (enforced by {@link FieldMatch}).
 * - {@code isAgree} must be true (user must accept terms).
 * <p>
 * Notes:
 * - Lombok's {@link Data} generates getters, setters, equals/hashCode and toString at compile time,
 * making this a typical JavaBean suitable for Spring MVC/Jackson binding.
 * - The {@link FieldMatch} annotation is applied at the class level; the corresponding validator
 * reads both fields by their property names. Make sure the property names match the field names here.
 * - The {@code birthdate} field is a {@link LocalDate}. When deserializing from JSON, the default
 * Jackson format is ISO-8601 (e.g., "1990-01-31"). Adjust your ObjectMapper configuration if you
 * require a different date format.
 * - The {@link JsonProperty} on {@code isAgree} maps the JSON property "isAgree" to the Java boolean
 * field {@code isAgree}. This preserves the casing expected by clients.
 * <p>
 * Security & UX recommendations (documentation only; not enforced here):
 * - Do not log or return raw passwords. Passwords should be transmitted over TLS and stored hashed on the server.
 * - The confirmPassword field is only for validation; it should not be persisted.
 * - Consider providing consistent capitalization/casing in validation messages for a uniform API experience.
 * <p>
 * Example JSON matching this DTO:
 * <pre>
 * {
 *   "name": "Jane Doe",
 *   "email": "jane@example.com",
 *   "password": "s3cureP@ssw0rd",
 *   "confirmPassword": "s3cureP@ssw0rd",
 *   "birthdate": "1990-01-31",
 *   "isAgree": true
 * }
 * </pre>
 * <p>
 * See also:
 * - {@link jakarta.validation.constraints.NotBlank}
 * - {@link jakarta.validation.constraints.Email}
 * - {@link jakarta.validation.constraints.Size}
 * - {@link jakarta.validation.constraints.AssertTrue}
 * - {@link com.mkmk.leftovermeals.core.validation.FieldMatch}
 */
@Data
@FieldMatch(
        first = "password",
        second = "confirmPassword",
        message = "Passwords do not match"
)
public class SignupBody {
    /**
     * User's full name.
     * Validation: must not be blank.
     */
    @NotBlank(message = "Name is required")
    private String name;

    /**
     * User's email address (used as login/identifier).
     * Validation: must not be blank and must use a valid email format.
     */
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    /**
     * Desired password.
     * Validation: must not be blank and must have at least 8 characters.
     * <p>
     * Security note: this contains the raw password sent by the client. It should be handled
     * carefully (sent over TLS, not logged) and hashed before storage.
     */
    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters long")
    private String password;

    /**
     * Password confirmation field.
     * Validation: must not be blank. Additionally validated to match {@link #password} by {@link FieldMatch}.
     * <p>
     * Implementation note: confirmPassword is used purely for validation and should not be persisted.
     */
    @NotBlank(message = "Please confirm your password")
    private String confirmPassword;

    /**
     * Optional user birthdate.
     * JSON format: ISO-8601 date (e.g., "YYYY-MM-DD") unless configured otherwise in Jackson.
     */
    private LocalDate birthdate;

    /**
     * User must agree to terms & conditions.
     * Mapped from JSON property "isAgree".
     * Validation: must be true (AssertTrue).
     */
    @JsonProperty("isAgree")
    @AssertTrue(message = "You must agree to the terms and conditions")
    private boolean isAgree;
}
