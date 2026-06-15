package com.mkmk.leftovermeals.app.user.repository;

import com.mkmk.leftovermeals.app.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for {@link User} persistence operations.
 *
 * <p>This is a Spring Data JPA repository that provides standard CRUD operations for the {@code users}
 * table (via the {@link User} entity) and also declares a domain-specific finder method.</p>
 * <p>
 * Behavior and usage notes:
 * <ul>
 *   <li>Because {@link User@email} is declared {@code unique = true} at the entity level, there should be
 *       at most one user per email in the database. This method returns the first match if any exists.</li>
 *   <li>Spring Data JPA implements the {@code findFirstByEmail} method automatically by deriving a query
 *       from the method name. No implementation is required.</li>
 *   <li>Return value: when a matching user is found, the {@link User} instance is returned; if no match
 *       exists, the method returns {@code null} (not an Optional). Callers should check for {@code null}
 *       to avoid {@link NullPointerException}.</li>
 *   <li>Case sensitivity: query behavior (case-sensitive vs. insensitive) depends on the underlying
 *       database collation and configuration. If case-insensitive lookup is required regardless of DB settings,
 *       consider using a dedicated query (JPQL/@Query) or normalizing stored/lookup email values.</li>
 * </ul>
 * <p>
 * Example usage in a service:
 * <pre>
 * User user = userRepository.findFirstByEmail(email);
 * if (user == null) {
 *     // handle not found (e.g., return 401 or 404 depending on semantics)
 * }
 * </pre>
 *
 * @see org.springframework.data.jpa.repository.JpaRepository
 */
@Repository
public interface UserRepository extends JpaRepository<User, Integer> {
    /**
     * Find the first {@link User} with the given email.
     * <p>
     * Method name follows Spring Data JPA query creation rules:
     * - "findFirstBy" instructs Spring Data to return the first matching row (useful when multiple matches are possible,
     * though {@link User@email} is unique in this schema).
     * - "Email" refers to the {@code email} property on the {@link User} entity.
     *
     * @param email the email address to search for
     * @return the found {@link User}, or {@code null} if no user exists with the provided email
     */
    User findFirstByEmail(String email);
}
