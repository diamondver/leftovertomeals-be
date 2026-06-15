package com.mkmk.leftovermeals.app.user.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * JPA entity representing an application user.
 *
 * <p>Mapping and constraints:
 * <ul>
 *   <li>Mapped to the table "users" via {@link Table#name()}.</li>
 *   <li>The primary key is {@code id} and is generated using {@link GenerationType#IDENTITY}.</li>
 *   <li>{@code name}, {@code email}, and {@code password} are stored as VARCHAR columns with a maximum
 *       length of 255 and are non-nullable in the database.</li>
 *   <li>{@code email} is declared {@code unique = true} to prevent duplicate registrations for the same email.</li>
 *   <li>{@code isAgree} is mapped to the column "is_agree" with a column definition that supplies a default
 *       value of {@code false}. This default is database-side; the Java field is initialized to {@code false}
 *       to keep behavior consistent when constructing entities in memory.</li>
 *   <li>{@code birthdate} is a {@link LocalDate} and will be mapped by JPA to an appropriate date column type
 *       (e.g., DATE).</li>
 * </ul>
 * <p>
 * Lombok-generated behavior:
 * <ul>
 *   <li>{@link Data} generates getters, setters, {@code toString()}, {@code equals()}, and {@code hashCode()}.</li>
 *   <li>{@link NoArgsConstructor} and {@link AllArgsConstructor} generate a default no-arg constructor and an
 *       all-args constructor respectively.</li>
 * </ul>
 * <p>
 * Security & usage notes (documentation only — do not modify behavior here):
 * <ul>
 *   <li>Passwords MUST be stored in encoded/hashed form (use a {@link org.springframework.security.crypto.password.PasswordEncoder})
 *       before persisting a {@code User}. Do not store raw/plaintext passwords.</li>
 *   <li>Take care when logging {@code User} instances — the generated {@code toString()} includes all fields by default
 *       (because of Lombok's {@code @Data}). Avoid logging sensitive fields such as {@code password} or disable them
 *       in toString/serialization.</li>
 *   <li>The {@code email} uniqueness constraint will raise a persistence exception on duplicate inserts; handle that
 *       exception at the service or controller layer and return an appropriate client response (e.g., 409 Conflict).</li>
 *   <li>The database column definition for {@code is_agree} (boolean default false) is vendor-specific SQL; verify
 *       the generated DDL matches your target database dialect.</li>
 * </ul>
 * <p>
 * Example persistence lifecycle:
 * - On signup, construct a {@code User}, set fields (name, email, encoded password, birthdate, isAgree),
 *   then persist via a {@code UserRepository} or service which saves the entity and returns it (with generated {@code id}).
 *
 * @see jakarta.persistence.Entity
 * @see jakarta.persistence.Table
 * @see lombok.Data
 */
@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
    /**
     * Primary key (auto-generated).
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * Full name of the user.
     * Database: non-nullable VARCHAR(255).
     */
    @Column(nullable = false, length = 255)
    private String name;

    /**
     * User's email, used as the unique login identifier.
     * Database: non-nullable, unique VARCHAR(255).
     * <p>
     * Note: uniqueness is enforced at the database level; application code should handle duplicate-key
     * exceptions and return a user-friendly error when attempting to create a user with an existing email.
     */
    @Column(nullable = false, unique = true, length = 255)
    private String email;

    /**
     * Encoded password of the user.
     * Database: non-nullable VARCHAR(255).
     * <p>
     * Security reminder: store only encoded (hashed) passwords. Use a secure password encoder such as Argon2
     * or BCrypt provided by Spring Security, and never store or log the raw password value.
     */
    @Column(nullable = false, length = 255)
    private String password;

    /**
     * Optional birthdate of the user.
     * Mapped to an appropriate DATE column by JPA providers.
     */
    private LocalDate birthdate;

    /**
     * Whether the user agreed to terms & conditions.
     * <p>
     * Database column: "is_agree" with a boolean type and default false (columnDefinition provided).
     * The Java field is also initialized to {@code false} for consistency when entities are created in memory.
     * <p>
     * Note: columnDefinition is vendor-specific; ensure the generated DDL matches your database dialect.
     */
    @Column(name = "is_agree", nullable = false, columnDefinition = "boolean default false")
    private boolean isAgree = false;
}
