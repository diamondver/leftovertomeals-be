package com.mkmk.leftovermeals.app.authentication.controller;

import com.mkmk.leftovermeals.app.authentication.dto.AuthenticationRequestPayload;
import com.mkmk.leftovermeals.app.authentication.dto.LoginBody;
import com.mkmk.leftovermeals.app.authentication.dto.SignupBody;
import com.mkmk.leftovermeals.app.authentication.service.AuthenticationService;
import com.mkmk.leftovermeals.core.controller.ActionMessage;
import com.mkmk.leftovermeals.core.controller.BaseController;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.Optional;

/**
 * REST controller that exposes authentication endpoints.
 *
 * <p>Responsibilities:
 * - Accept and validate incoming authentication requests (login and signup).
 * - Package request bodies into an {@link AuthenticationRequestPayload} and pass them to
 * {@link AuthenticationService} via the inherited {@code request(...)} helper (from {@link BaseController}).</p>
 * <p>
 * Important details and behavior notes:
 * - The controller methods are annotated with {@code @Valid} so Jakarta Bean Validation
 * constraints on {@link LoginBody} and {@link SignupBody} are applied before the controller logic runs.
 * - The controller constructs {@link AuthenticationRequestPayload} using {@link Optional}:
 * - For login: {@code Optional.ofNullable(body)} for loginBody and {@code Optional.empty()} for signupBody.
 * - For signup: {@code Optional.empty()} for loginBody and {@code Optional.ofNullable(body)} for signupBody.
 * - Responses are built using helpers inherited from {@link BaseController}:
 * - {@code status(201).data(...).sendResponse()} for login (note: 201 Created is unusual for login,
 * but preserved here as implemented).
 * - {@code setAction(ActionMessage.CREATED).data(...).sendResponse()} for signup.
 * <p>
 * See also:
 * - {@link AuthenticationService} for the request handling and business logic.
 */
@RestController
public class AuthenticationController extends BaseController {
    @Autowired
    private AuthenticationService authenticationService;

    /**
     * POST /api/auth/login
     * <p>
     * Receives login credentials in the request body and attempts to authenticate the user.
     * The incoming {@link LoginBody} is validated (because of {@code @Valid}).
     * <p>
     * Flow:
     * 1. Wrap the incoming {@code body} into an {@link AuthenticationRequestPayload} with {@code loginBody}
     * populated and {@code signupBody} empty.
     * 2. Call {@code authenticationService.request(...)} to set the payload on the request-scoped service.
     * 3. Call {@code authenticationService.login()} which performs validation and authentication logic and
     * returns data that will be included in the response payload.
     * 4. Build and return a response using {@code status(201).data(...).sendResponse()}.
     * <p>
     * Notes:
     * - The controller does not perform credential verification itself; it delegates to the service.
     * - 201 (Created) is returned here for login queries in the current implementation — this is a
     * design choice in the codebase and may be revised later to use 200 (OK) or 204 (No Content).
     *
     * @param body the login request body (may be null if no body was provided; wrapped in Optional.ofNullable)
     * @return a {@link ResponseEntity} containing a Map with the response payload (constructed by BaseController)
     * @see AuthenticationService#login()
     */
    @PostMapping("api/auth/login")
    public ResponseEntity<Map<String, Object>> login(@Valid @RequestBody LoginBody body) {
        this.authenticationService.request(new AuthenticationRequestPayload(Optional.ofNullable(body), Optional.empty()));
        return this.status(201).data(this.authenticationService.login()).sendResponse();
    }

    /**
     * POST /api/auth/signup
     * <p>
     * Receives signup data in the request body and attempts to register a new user.
     * The incoming {@link SignupBody} is validated (because of {@code @Valid}).
     * <p>
     * Flow:
     * 1. Wrap the incoming {@code body} into an {@link AuthenticationRequestPayload} with {@code signupBody}
     * populated and {@code loginBody} empty.
     * 2. Call {@code authenticationService.request(...)} to set the payload on the request-scoped service.
     * 3. Call {@code authenticationService.signup()} which handles signup logic (validation, hashing, persistence, etc.).
     * 4. Build and return a response using {@code setAction(ActionMessage.CREATED).data(...).sendResponse()}.
     * <p>
     * Notes:
     * - The controller delegates all signup behavior to {@link AuthenticationService}.
     * - The response includes an action message of type {@link ActionMessage#CREATED}, indicating resource creation.
     *
     * @param body the signup request body (may be null if no body was provided; wrapped in Optional.ofNullable)
     * @return a {@link ResponseEntity} containing a Map with the response payload (constructed by BaseController)
     * @see AuthenticationService#signup()
     */
    @PostMapping("api/auth/signup")
    public ResponseEntity<Map<String, Object>> signup(@Valid @RequestBody SignupBody body) {
        this.authenticationService.request(new AuthenticationRequestPayload(Optional.empty(), Optional.ofNullable(body)));
        return this.setAction(ActionMessage.CREATED).data(this.authenticationService.signup()).sendResponse();
    }
}
