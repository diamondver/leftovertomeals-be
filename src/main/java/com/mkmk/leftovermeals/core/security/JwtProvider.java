package com.mkmk.leftovermeals.core.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.auth0.jwt.interfaces.JWTVerifier;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * Utility component for generating and validating JSON Web Tokens (JWT) used by the application.
 *
 * <p>This implementation uses the Auth0 Java JWT library to:
 * <ul>
 *   <li>create signed JWTs with a subject and custom claims, and</li>
 *   <li>verify and decode JWTs provided by clients.</li>
 * </ul>
 * <p>
 * Important notes (read carefully):
 * <ul>
 *   <li>The {@code SECRET_KEY} is hard-coded here for simplicity. In production this must be
 *       provided via a secure configuration source (environment variable, secrets manager, or
 *       encrypted properties) and never checked into version control.</li>
 *   <li>The signing algorithm is HMAC256 (symmetric). If you need asymmetric signing, switch to
 *       RSA/ECDSA and manage the private/public keys appropriately.</li>
 *   <li>The token expiry is currently set to 24 hours. Adjust according to your security and UX
 *       requirements and consider adding refresh tokens if longer sessions are required.</li>
 *   <li>{@link #validateToken(String)} will throw exceptions from the Auth0 library (e.g.
 *       {@code com.auth0.jwt.exceptions.JWTVerificationException}) when the token is invalid or expired —
 *       callers should handle those exceptions and return appropriate HTTP responses (401 Unauthorized).</li>
 * </ul>
 * <p>
 * Thread-safety:
 * - The Auth0 {@link Algorithm} instance used here is thread-safe and can be reused across requests.
 * - This component is a Spring {@code @Component} and can be injected where needed.
 */
@Component
public class JwtProvider {

    // In production, load this securely from application.properties / environment / vault
    private final String SECRET_KEY = "your-super-secret-morphic-key-change-this-in-production";

    // Algorithm instance created once and reused; HMAC256 symmetric signing using SECRET_KEY.
    private final Algorithm algorithm = Algorithm.HMAC256(SECRET_KEY);

    /**
     * Generate a signed JWT for a user identity.
     * <p>
     * The token payload contains:
     * - subject: the user's email (accessible via {@link DecodedJWT#getSubject()})
     * - claim "userId": an integer identifier for the user
     * - issuedAt: token issuance time
     * - expiresAt: token expiration time (currently 24 hours from issuance)
     *
     * @param email  the user's email address to use as the token subject
     * @param userId the user's id to include as a custom claim ("userId")
     * @return a signed JWT string
     * <p>
     * Usage considerations:
     * - The "userId" claim is stored as a numeric claim; callers reading it from a decoded token
     * should take care to extract it with the appropriate numeric type.
     * - Do not store sensitive information in the token payload unless encrypted; JWTs are only
     * integrity protected (and optionally encrypted) depending on algorithm/configuration.
     */
    public String generateToken(String email, Integer userId) {
        return JWT.create()
                .withSubject(email) // The primary identifier
                .withClaim("userId", userId) // Custom metadata payload claim
                .withIssuedAt(new Date())
                .withExpiresAt(new Date(System.currentTimeMillis() + 86400000)) // 24 hours expiry
                .sign(algorithm);
    }

    /**
     * Validate a JWT and return its decoded representation.
     * <p>
     * This method builds a verifier for the same algorithm used to sign tokens and verifies the token.
     * If verification fails (token is expired, tampered with, or otherwise invalid), the Auth0 verifier
     * will throw an exception (for example, a {@code com.auth0.jwt.exceptions.JWTVerificationException}).
     *
     * @param token the raw JWT string (without "Bearer " prefix)
     * @return the decoded token ({@link DecodedJWT}) containing claims and metadata
     * @throws com.auth0.jwt.exceptions.JWTVerificationException if verification fails (propagate to caller)
     *                                                           <p>
     *                                                           Caller responsibilities:
     *                                                           - Catch verification exceptions and translate them into appropriate HTTP responses (typically 401 Unauthorized).
     *                                                           - Extract claims (subject, userId, etc.) from the returned DecodedJWT for authentication/authorization decisions.
     */
    public DecodedJWT validateToken(String token) {
        JWTVerifier verifier = JWT.require(algorithm).build();
        return verifier.verify(token); // Throws exception if expired or tampered with
    }
}
