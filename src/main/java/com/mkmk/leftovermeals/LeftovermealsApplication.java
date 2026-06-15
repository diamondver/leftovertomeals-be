package com.mkmk.leftovermeals;

import io.github.cdimascio.dotenv.Dotenv;
import org.flywaydb.core.Flyway;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.Objects;

/**
 * Application entry point for the LeftoverMeals service.
 *
 * <p>
 * This class bootstraps the Spring Boot application and performs an explicit Flyway database
 * migration before the Spring context is started. It also reads database configuration values
 * from a `.env` file (via {@link Dotenv}) and copies selected values into JVM system properties
 * so they can be consumed by Spring configuration or other libraries that read system properties.
 * </p>
 *
 * <h3>Behavior summary</h3>
 * <ul>
 *   <li>Loads environment variables from a `.env` file using {@link Dotenv#load()}.</li>
 *   <li>Reads the following keys (case-sensitive) from the loaded environment:
 *       <ul>
 *         <li>{@code DB_HOST}</li>
 *         <li>{@code DB_PORT}</li>
 *         <li>{@code DB_NAME}</li>
 *         <li>{@code DB_USER}</li>
 *         <li>{@code DB_PASS}</li>
 *       </ul>
 *   </li>
 *   <li>Sets the same values as JVM system properties:
 *       {@code DB_HOST}, {@code DB_PORT}, {@code DB_NAME}, {@code DB_USER}, {@code DB_PASS}.</li>
 *   <li>Constructs a JDBC URL from the loaded values and runs Flyway migrations against it.
 *       If Flyway fails, the process exits with a non-zero status to avoid starting an app with
 *       an incompatible schema.</li>
 *   <li>Starts the Spring Boot application via {@link SpringApplication#run(Class, String[])}.</li>
 * </ul>
 *
 * <h3>Design notes & considerations</h3>
 * <ul>
 *   <li>Using {@link Dotenv} provides a convenient local development mechanism. In production,
 *       it's recommended to supply configuration via true environment variables, a secrets manager,
 *       or Spring Cloud Config (avoid committing secrets to files).</li>
 *   <li>Copying secrets into JVM system properties may expose them to other libraries or tooling.
 *       Consider using Spring's {@code Environment} abstraction or externalized configuration for
 *       better control and secret management.</li>
 *   <li>The explicit Flyway run ensures migrations execute before Spring beans are created. If you
 *       prefer Spring Boot's automatic Flyway integration, remove the manual migration block and
 *       enable Flyway in application configuration (Spring Boot will then run migrations during
 *       startup).</li>
 *   <li>{@link Flyway#baselineOnMigrate(boolean)} is set to {@code true} to allow non-empty schemas
 *       to be baseline-migrated. Use with caution in production: ensure the baseline version is
 *       appropriate for your schema state.</li>
 *   <li>On migration error the application exits with {@code System.exit(1)}. This is intentional:
 *       starting without a successfully migrated schema may lead to runtime failures and data loss.
 *       You may instead rethrow or reconfigure this behavior depending on your deployment lifecycle.</li>
 * </ul>
 *
 * <h3>Example .env (local development)</h3>
 * <pre>
 * DB_HOST=localhost
 * DB_PORT=5432
 * DB_NAME=leftovermeals
 * DB_USER=leftover_user
 * DB_PASS=supersecretpassword
 * </pre>
 *
 * <h3>Quick troubleshooting</h3>
 * <ul>
 *   <li>If Flyway reports missing migrations or checksum mismatches, inspect the sql files under
 *       {@code src/main/resources/db/migration} and the Flyway schema history table (by default
 *       {@code flyway_schema_history}).</li>
 *   <li>To run the SQL migration script locally using psql:
 *     <pre>
 *     psql "postgresql://DB_USER:DB_PASS@DB_HOST:DB_PORT/DB_NAME" -f src/main/resources/db/migration/V1__init_schema.sql
 *     </pre>
 *   </li>
 * </ul>
 *
 * @see io.github.cdimascio.dotenv.Dotenv
 * @see org.flywaydb.core.Flyway
 * @since 1.0
 */
@SpringBootApplication
public class LeftovermealsApplication {

    /**
     * Main application entry point.
     *
     * <p>
     * Steps performed by this method:
     * <ol>
     *   <li>Load environment variables from a .env file with {@link Dotenv#load()}.</li>
     *   <li>Require the presence of DB-related values and copy them into system properties.</li>
     *   <li>Run Flyway migrations against the assembled JDBC URL (pre-startup migration).</li>
     *   <li>If migration succeeds, start the Spring Boot application context.</li>
     * </ol>
     * </p>
     *
     * <p>Important: this method will throw {@link NullPointerException} via
     * {@link Objects#requireNonNull(Object)} if any required DB environment variable is absent,
     * and will call {@code System.exit(1)} if Flyway migration fails.</p>
     *
     * @param args command-line arguments forwarded to Spring Boot
     * @throws NullPointerException if a required DB environment variable is missing
     * @implNote Consider replacing direct use of system properties with Spring Boot externalized
     * configuration (for example, set {@code spring.datasource.url}, {@code spring.datasource.username},
     * and {@code spring.datasource.password} via the environment or application YAML/profile).
     */
    public static void main(String[] args) {
        // Load variables from .env (local development convenience).
        // Dotenv will read a `.env` file in the working directory by default.
        Dotenv dotenv = Dotenv.load();

        // Require DB configuration values to be present. Using requireNonNull ensures the application
        // fails fast and provides a clear stack trace when environment is misconfigured.
        String host = Objects.requireNonNull(dotenv.get("DB_HOST"), "DB_HOST is required");
        String port = Objects.requireNonNull(dotenv.get("DB_PORT"), "DB_PORT is required");
        String name = Objects.requireNonNull(dotenv.get("DB_NAME"), "DB_NAME is required");
        String user = Objects.requireNonNull(dotenv.get("DB_USER"), "DB_USER is required");
        String pass = Objects.requireNonNull(dotenv.get("DB_PASS"), "DB_PASS is required");

        // Copy values into JVM system properties so other code can read them if necessary.
        // Note: storing secrets in system properties may be undesirable in some environments.
        System.setProperty("DB_HOST", host);
        System.setProperty("DB_PORT", port);
        System.setProperty("DB_NAME", name);
        System.setProperty("DB_USER", user);
        System.setProperty("DB_PASS", pass);

        // Manually trigger Flyway migration before starting Spring.
        // This guarantees the schema is up-to-date prior to bean creation.
        System.out.println("🚀 Manually triggering Flyway migration...");
        try {
            // Assemble JDBC URL for PostgreSQL. If you change DB type, update this format.
            String jdbcUrl = String.format("jdbc:postgresql://%s:%s/%s", host, port, name);

            // Configure Flyway:
            // - .locations points to classpath:db/migration where migration files (V*.sql) live.
            // - baselineOnMigrate(true) allows Flyway to baseline an existing non-empty schema.
            Flyway flyway = Flyway.configure()
                    .dataSource(jdbcUrl, user, pass)
                    .locations("classpath:db/migration")
                    .baselineOnMigrate(true)
                    .load();

            // Execute migrations. If anything goes wrong, an exception is thrown.
            flyway.migrate();
            System.out.println("✅ Flyway migration completed successfully!");
        } catch (Exception e) {
            // On migration failure, print a helpful message and stop the process so we do not start
            // the application with a broken or mismatched schema.
            System.err.println("❌ Flyway manual migration failed!");
            e.printStackTrace();

            // Exit with non-zero status to indicate failure to orchestrators/CI.
            // If you prefer to let the application start (for example, for integration tests),
            // consider rethrowing the exception instead of System.exit.
            System.exit(1);
        }

        // Start the Spring Boot application context after successful migration.
        SpringApplication.run(LeftovermealsApplication.class, args);
    }
}
