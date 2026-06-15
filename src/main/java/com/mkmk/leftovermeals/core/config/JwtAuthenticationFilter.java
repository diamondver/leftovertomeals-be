package com.mkmk.leftovermeals.core.config;

import com.auth0.jwt.interfaces.DecodedJWT;
import com.mkmk.leftovermeals.core.security.JwtProvider;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

/**
 * Servlet filter that extracts a JWT from the Authorization header, validates it using {@link JwtProvider},
 * and establishes a Spring Security authentication (stored in {@link SecurityContextHolder}) for the request.
 *
 * <p>Behaviour summary:
 * <ul>
 *   <li>Runs once per request (extends {@link OncePerRequestFilter}).</li>
 *   <li>Skips processing if the Authorization header is missing or does not start with "Bearer ".</li>
 *   <li>Validates the token via {@link JwtProvider#validateToken(String)} which returns a {@link DecodedJWT}.</li>
 *   <li>On successful validation, creates a {@link UsernamePasswordAuthenticationToken} containing the user's
 *       principal (email) and places it into {@link SecurityContextHolder} so downstream Spring Security code
 *       can treat the request as authenticated.</li>
 *   <li>On validation failure (invalid, expired or otherwise unusable token), sets HTTP 401 and writes an
 *       error message to the response body and returns immediately (filter chain is not continued).</li>
 * </ul>
 * <p>
 * Notes and recommendations (documentation only — no behavior changes):
 * - This implementation sets an authentication with an empty authority list (Collections.emptyList()).
 *   If your application requires roles/authorities to be available in the SecurityContext, extract them
 *   from the token or load them from a user service and set them on the authentication token.
 * - The filter writes a plain text message on error. Consider returning a structured JSON error response
 *   or delegating exception handling to a centralized component if consistent API error shapes are required.
 * - Ensure that {@link JwtProvider#validateToken(String)} throws a clear exception for invalid/expired tokens
 *   so this filter's catch block will handle the failure path.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    /**
     * Component responsible for generating and validating JWTs for this application.
     * It is injected through the constructor.
     */
    private final JwtProvider jwtProvider;

    /**
     * Construct the filter with the required {@link JwtProvider}.
     *
     * @param jwtProvider provider used to validate and generate JWTs
     */
    public JwtAuthenticationFilter(JwtProvider jwtProvider) {
        this.jwtProvider = jwtProvider;
    }

    /**
     * Main filter method invoked once per HTTP request.
     * <p>
     * Steps performed:
     * 1. Read Authorization header.
     * 2. If header not present or does not start with "Bearer ", skip this filter and continue the chain.
     * 3. Extract token (text after "Bearer "), validate it using {@link JwtProvider#validateToken(String)}.
     * 4. On success: extract principal (email) from token subject, create a {@link UsernamePasswordAuthenticationToken}
     * and store it in {@link SecurityContextHolder}.
     * 5. On failure: set response status to 401 and write an "Unauthorized" message; do not proceed with the filter chain.
     * <p>
     * Important implementation details:
     * - The authentication token created here uses the token subject (email) as the principal and does not provide
     * credentials (null) or authorities (empty list). This is sufficient for many applications that only need to
     * know the authenticated user's identity. If your security logic requires roles or authorities, add them here.
     * - The call to {@link SecurityContextHolder#getContext()} stores authentication in the current thread's context,
     * making it available to downstream components processing the same request.
     *
     * @param request     current HTTP request
     * @param response    current HTTP response
     * @param filterChain filter chain to delegate to when processing should continue
     * @throws ServletException if an error occurs during filtering
     * @throws IOException      if an I/O error occurs during filtering
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        // Skip filtering if header is missing or malformed; continue the filter chain untouched.
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            // Remove "Bearer " prefix to obtain the raw token string.
            String token = authHeader.substring(7);
            // Validate token and parse claims; JwtProvider is expected to throw on invalid/expired tokens.
            DecodedJWT decodedJWT = jwtProvider.validateToken(token);

            // Use the token subject as the principal (here: user's email).
            String email = decodedJWT.getSubject();

            // Build a Spring Security authentication token. No credentials; no authorities provided.
            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                    email, // Principal: identity of the authenticated user
                    null,  // Credentials: not needed because JWT proves authentication
                    Collections.emptyList() // Authorities: empty (no roles attached here)
            );

            // Attach request details (remote address, session id, etc.) to the authentication object.
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

            // Store the authenticated identity in the SecurityContext for the rest of the request lifecycle.
            SecurityContextHolder.getContext().setAuthentication(authentication);

        } catch (Exception e) {
            // Token validation failed: respond with 401 Unauthorized and a short message.
            // Note: returning plain text here is simple but may be replaced with structured JSON in a real API.
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("Unauthorized: Invalid token session");
            return;
        }

        // Continue processing the filter chain after successful authentication.
        filterChain.doFilter(request, response);
    }
}
