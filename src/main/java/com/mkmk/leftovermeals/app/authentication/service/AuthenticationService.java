package com.mkmk.leftovermeals.app.authentication.service;

import com.mkmk.leftovermeals.app.authentication.dto.AuthenticationRequestPayload;
import com.mkmk.leftovermeals.app.authentication.dto.SignupBody;
import com.mkmk.leftovermeals.app.user.entity.User;
import com.mkmk.leftovermeals.app.user.service.UserService;
import com.mkmk.leftovermeals.core.security.JwtProvider;
import com.mkmk.leftovermeals.core.service.BaseService;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.RequestScope;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.Map;

/**
 * Service responsible for authentication operations (login and signup).
 *
 * <p>This class is {@code @RequestScope}, so a fresh instance is created per HTTP request.
 * It extends {@link BaseService} parameterized with {@link AuthenticationRequestPayload},
 * providing access to a request payload via {@code request()} (set by the controller).</p>
 * <p>
 * Main responsibilities:
 * - Validate incoming authentication payloads.
 * - For login: load the user by email, verify the provided password, and return a token payload.
 * - For signup: hash the provided password, create a new {@link User} and return the created user.
 * <p>
 * Important behavior notes and assumptions (preserved from the implementation):
 * - {@link #validateBody()} checks that at least one of {@code loginBody} or {@code signupBody}
 * is present in the request payload. Most subsequent private methods assume the presence of
 * a specific body (e.g., {@code loginBody} for login flows), so controllers must set the
 * correct optional before calling public methods.
 * - Authentication failures and validation problems are reported by throwing {@link ResponseStatusException}
 * with appropriate HTTP statuses (400 for bad request, 401 for unauthorized).
 * - Password verification uses {@link PasswordEncoder#matches(CharSequence, String)}.
 * Passwords are expected to be stored encoded; raw passwords are compared securely via the encoder.
 * - Token generation delegates to {@link JwtProvider} and returns a {@link Map} with keys
 * "token" (String) and "user" (the authenticated {@link User} object).
 * <p>
 * Security and correctness reminders (documentation only — no code changes performed here):
 * - Ensure that controllers populate the correct Optional in {@link AuthenticationRequestPayload}
 * (login endpoints should set {@code loginBody}, signup endpoints should set {@code signupBody})
 * to avoid Optional#get() NoSuchElementException.
 * - The current implementation mutates the incoming signup payload when hashing the password:
 * {@code request().signupBody().get().setPassword(...)}. That side-effect is intentional in
 * this codebase but should be considered when reasoning about immutability and thread-safety.
 */
@Service
@RequestScope
public class AuthenticationService extends BaseService<AuthenticationRequestPayload> {
    @Autowired
    private UserService userService;
    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * The currently loaded or newly created user instance for this request.
     * - For login: populated by {@link #getUserData()}.
     * - For signup: populated by {@link #saveUser()} after persistence via {@link UserService}.
     */
    @Getter
    @Setter
    private User user;

    @Autowired
    private JwtProvider jwtProvider;

    /**
     * Handle a login request.
     * <p>
     * Flow:
     * 1. Validate that the request payload contains some body (login or signup). Note: controllers
     * should supply the login body for login calls.
     * 2. Load user data from persistence using the email in the login body.
     * 3. Verify the provided raw password against the stored encoded password.
     * 4. Generate a token payload (Map with "token" and "user") and return it.
     *
     * @return a {@link Map} containing:
     * - "token": JWT token {@code String} produced by {@link JwtProvider}
     * - "user": the authenticated {@link User}
     * @throws ResponseStatusException with status 400 when neither login nor signup body is present
     * @throws ResponseStatusException with status 401 when the user is not found or the password does not match
     */
    public Object login() {
        return this.validateBody()
                .getUserData()
                .verifyUser()
                .generateToken();
    }

    /**
     * Validate that the request payload contains at least one of the supported bodies.
     * <p>
     * Note: This method checks both {@code loginBody} and {@code signupBody} and throws if both are empty.
     * Subsequent steps assume the presence of the specific body required for the flow (e.g., {@code loginBody}
     * for login); controllers must set the correct Optional.
     *
     * @return this service instance for method chaining
     * @throws ResponseStatusException with status 400 if both loginBody and signupBody are empty
     */
    private AuthenticationService validateBody() {
        if (this.request().loginBody().isEmpty() && this.request().signupBody().isEmpty())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Login body is required");

        return this;
    }

    /**
     * Load the {@link User} associated with the email provided in the login body.
     * <p>
     * Behavior:
     * - Calls {@link UserService#findUserByEmail(String)} with the email taken from {@code request().loginBody().get()}.
     * - If no user is found, throws 401 UNAUTHORIZED with message "Invalid email or password".
     * <p>
     * Assumption:
     * - The login body is present when this method is invoked.
     *
     * @return this service instance for method chaining
     * @throws ResponseStatusException with status 401 if the user is not found
     * @see UserService#findUserByEmail(String)
     */
    private AuthenticationService getUserData() {
        this.setUser(this.userService.findUserByEmail(this.request().loginBody().get().getEmail()));
        if (this.getUser() == null)
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");

        return this;
    }

    /**
     * Verify the provided raw password against the stored (encoded) password using {@link PasswordEncoder}.
     * <p>
     * Steps:
     * - Extract the raw password from {@code request().loginBody().get()}.
     * - Compare with the encoded password from {@link #getUser()} using {@link PasswordEncoder#matches(CharSequence, String)}.
     * <p>
     * On mismatch, a 401 UNAUTHORIZED is thrown with message "Invalid email or password".
     *
     * @return this service instance for method chaining
     * @throws ResponseStatusException with status 401 when the password does not match
     */
    private AuthenticationService verifyUser() {
        String rawPassword = this.request().loginBody().get().getPassword();
        String encodedPassword = this.getUser().getPassword();

        if (!this.passwordEncoder.matches(rawPassword, encodedPassword))
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");

        return this;
    }

    /**
     * Generate a token payload for the authenticated user.
     * <p>
     * The returned Map contains:
     * - "token" : a JWT generated by {@link JwtProvider generateToken(String, Long)} using user's email and id
     * - "user"  : the authenticated {@link User} object
     *
     * @return a Map<String,Object> containing the token and the user
     */
    private Map<String, Object> generateToken() {
        Map<String, Object> claims = new HashMap<>();
        claims.put("token", jwtProvider.generateToken(this.getUser().getEmail(), this.getUser().getId()));
        claims.put("user", this.getUser());

        return claims;
    }

    /**
     * Handle a signup request.
     * <p>
     * Flow:
     * 1. Validate that request contains a body (login or signup). Controllers should provide the signup body.
     * 2. Hash the password inside the signup body (mutates the request payload).
     * 3. Create and persist the new {@link User} entity via {@link UserService}.
     * 4. Return the created {@link User}.
     *
     * @return the created {@link User}
     * @throws ResponseStatusException with status 400 if no body is present
     * @throws RuntimeException        if persistence fails (propagated from {@link UserService})
     */
    public User signup() {
        return this.validateBody()
                .hashPassword()
                .saveUser()
                .getUser();
    }

    /**
     * Hash the password provided in {@code request().signupBody()} and replace the raw password in the payload
     * with the encoded password.
     * <p>
     * Note: This mutates the incoming DTO's password field; the project currently relies on that side-effect
     * before creating the {@link User} entity.
     *
     * @return this service instance for method chaining
     */
    private AuthenticationService hashPassword() {
        String password = this.request().signupBody().get().getPassword();
        this.request().signupBody().get().setPassword(this.passwordEncoder.encode(password));

        return this;
    }

    /**
     * Create a new {@link User} entity from the signup payload and persist it using {@link UserService#createNewUser(User)}.
     * <p>
     * Steps:
     * - Build a {@link User} object from {@code SignupBody} fields.
     * - Call {@link UserService#createNewUser(User)} to persist and retrieve the created user (may enrich with id, etc.).
     * - Store the created user in {@code this.user} for later retrieval.
     *
     * @return this service instance for method chaining
     * @see UserService#createNewUser(User)
     */
    private AuthenticationService saveUser() {
        User user = new User();
        SignupBody signupBody = this.request().signupBody().get();

        user.setName(signupBody.getName());
        user.setEmail(signupBody.getEmail());
        user.setPassword(signupBody.getPassword());
        user.setBirthdate(signupBody.getBirthdate());
        user.setAgree(signupBody.isAgree());
        this.setUser(this.userService.createNewUser(user));

        return this;
    }
}
