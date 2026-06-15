package com.mkmk.leftovermeals.app.authentication.dto;

import java.util.Optional;

/**
 * Container for authentication request payloads used by the authentication endpoints.
 *
 * <p>This record carries either (or both) of:
 * <ul>
 *   <li>a {@link LoginBody} when a login request is made, and/or</li>
 *   <li>a {@link SignupBody} when a signup request is made.</li>
 * </ul>
 * Each component is wrapped in {@link Optional} to explicitly represent presence or absence
 * of that particular body. Controllers in this project construct an instance of this record
 * with only the relevant optional populated (e.g. login endpoint: loginBody present, signupBody empty).</p>
 * <p>
 * Characteristics and usage notes:
 * <ul>
 *   <li>Immutable data carrier — records are final and their components are final.</li>
 *   <li>Null-safety: callers should use {@code Optional.empty()} instead of {@code null} for absent components.
 *       Some controllers in this codebase use {@code Optional.ofNullable(body)} to allow the framework to pass null
 *       when no body was supplied, but the record fields themselves are Optionals and should not be null.</li>
 *   <li>Intended to be lightweight and POJO-compatible for JSON (de)serialization by Spring / Jackson.</li>
 *   <li>Do not embed business logic in this DTO; it is solely a transport object for request data.</li>
 * </ul>
 * <p>
 * Example (controller usage):
 * <pre>
 * // For login:
 * new AuthenticationRequestPayload(Optional.ofNullable(loginBody), Optional.empty());
 *
 * // For signup:
 * new AuthenticationRequestPayload(Optional.empty(), Optional.ofNullable(signupBody));
 * </pre>
 *
 * @param loginBody  optional login payload (contains credentials like email and password)
 * @param signupBody optional signup payload (contains registration fields like name, email, password, birthdate)
 */
public record AuthenticationRequestPayload(
        Optional<LoginBody> loginBody,
        Optional<SignupBody> signupBody
) {
}
