package com.mkmk.leftovermeals.app.user.service;

import com.mkmk.leftovermeals.app.user.entity.User;
import com.mkmk.leftovermeals.app.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Service layer for user-related operations.
 *
 * <p>This class acts as a thin façade over the {@link UserRepository}, providing simple
 * user lookup and creation methods used by higher-level components (controllers, authentication services).
 * It is a Spring {@code @Service} and is therefore a candidate for injection into other beans.</p>
 * <p>
 * Responsibilities:
 * <ul>
 *   <li>Find a user by email (used during authentication flows).</li>
 *   <li>Create and persist a new user entity.</li>
 * </ul>
 * <p>
 * Important notes:
 * <ul>
 *   <li>The current implementation delegates directly to {@link UserRepository} without additional
 *       validation, normalization, or transactional semantics. Callers should ensure inputs are validated
 *       and handle null/exceptional returns appropriately.</li>
 *   <li>Because {@link UserRepository#findFirstByEmail(String)} returns {@code null} when no user is found,
 *       callers must check for {@code null} to avoid {@link NullPointerException}.</li>
 *   <li>Persistence exceptions (e.g., unique constraint violations when creating a user with an existing email)
 *       are propagated from the repository; callers should catch and translate these into appropriate API responses
 *       (for example, 409 Conflict for duplicate email) when used in a web layer.</li>
 *   <li>If you need stronger transactional guarantees, consider adding {@code @Transactional} annotations
 *       to the appropriate methods or the class.</li>
 * </ul>
 */
@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;

    /**
     * Find the first user with the provided email address.
     *
     * <p>This method delegates to {@link UserRepository#findFirstByEmail(String)} which derives a query
     * from the method name. Because {@link com.mkmk.leftovermeals.app.user.entity.User#email} is declared
     * unique at the entity level, the repository should return at most one user.</p>
     * <p>
     * Behavior:
     * <ul>
     *   <li>Returns the matching {@link User} when found.</li>
     *   <li>Returns {@code null} when no user with the provided email exists.</li>
     * </ul>
     * <p>
     * Caller responsibilities:
     * <ul>
     *   <li>Check the return value for {@code null} before accessing the returned user's properties.</li>
     *   <li>Normalize or trim the email argument if you require case-insensitive or whitespace-tolerant lookups.</li>
     * </ul>
     *
     * @param email the email to search for (expected non-null, non-blank in typical usage)
     * @return the found {@link User}, or {@code null} if no user exists with the given email
     */
    public User findUserByEmail(String email) {
        return userRepository.findFirstByEmail(email);
    }

    /**
     * Persist a new {@link User} or update an existing one.
     *
     * <p>This method delegates to {@link UserRepository#save(Object)} which will insert or update the entity
     * depending on its identifier state. The repository may throw persistence-related exceptions (for example,
     * when a unique constraint is violated); those exceptions propagate to the caller.</p>
     * <p>
     * Notes:
     * <ul>
     *   <li>Ensure the {@link User#getPassword()} value is encoded (hashed) before calling this method.</li>
     *   <li>Callers should handle potential exceptions and convert them into appropriate responses or retries.</li>
     * </ul>
     *
     * @param user the user entity to persist (should be a valid {@link User} instance)
     * @return the persisted {@link User} instance (usually with the generated id populated)
     */
    public User createNewUser(User user) {
        return userRepository.save(user);
    }
}
