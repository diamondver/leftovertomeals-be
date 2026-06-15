package com.mkmk.leftovermeals.core.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Configuration that provides a {@link PasswordEncoder} bean for the application.
 *
 * <p>This class configures an Argon2id-based password encoder and exposes it as a Spring-managed
 * bean so it can be injected anywhere a {@link PasswordEncoder} is required (for example,
 * in authentication and user-registration flows).</p>
 * <p>
 * Security notes and rationale:
 * <ul>
 *   <li>Argon2 (specifically Argon2id) is a state-of-the-art memory-hard hashing algorithm
 *       recommended for password hashing. It defends well against GPU/ASIC attacks by requiring
 *       significant memory and CPU work to compute each hash.</li>
 *   <li>The chosen parameters below represent a balanced baseline that is reasonably secure
 *       for many applications, but the ideal parameters depend on your deployment hardware
 *       and threat model. You should benchmark on production-like hardware and adjust memory/
 *       iterations accordingly.</li>
 *   <li>The secret salt is generated internally by the encoder for each password; do not pass
 *       a constant salt here. Argon2PasswordEncoder handles salt generation and storage
 *       (salt is embedded in the encoded output).</li>
 *   <li>In production, consider making these parameters configurable (e.g., via
 *       {@code application.properties} or environment variables) so they can be tuned without
 *       changing code.</li>
 * </ul>
 * <p>
 * Thread-safety:
 * <p>The {@link Argon2PasswordEncoder} returned by {@link #passwordEncoder()} is safe to reuse
 * as a singleton bean and can be injected into multiple components.</p>
 */
@Configuration
public class PasswordConfig {
    /**
     * Create and expose a {@link PasswordEncoder} using Argon2id with explicit parameters.
     * <p>
     * Parameters used (these are the values passed to {@link Argon2PasswordEncoder}):
     * <ul>
     *   <li>saltLength: 16 bytes — length of the random salt generated for each password</li>
     *   <li>hashLength: 32 bytes — size of the resulting hash in bytes</li>
     *   <li>parallelism: 1 — number of parallel threads (lanes) used by Argon2</li>
     *   <li>memory: 16384 KB (16 MB) — memory usage in kibibytes used by the algorithm</li>
     *   <li>iterations: 2 — number of iterations / passes over the memory</li>
     * </ul>
     * <p>
     * Why these values:
     * <ul>
     *   <li>They provide a reasonable security baseline: moderate memory usage with low iteration
     *       count to limit authentication latency on typical server hardware.</li>
     *   <li>If you increase memory or iterations, authentication becomes more CPU/memory intensive
     *       (harder for attackers but also costlier for your servers). Benchmark and tune accordingly.</li>
     * </ul>
     * <p>
     * Operational recommendations:
     * <ul>
     *   <li>Benchmark encode/verifies on your production hardware to choose safe, performant parameters.</li>
     *   <li>Keep the encoder parameters consistent across your application; when migrating to stronger
     *       parameters, handle existing stored hashes by re-hashing on next successful login (rehash-on-login pattern).</li>
     *   <li>Never log raw passwords; only store the encoder output.</li>
     * </ul>
     *
     * @return a configured {@link PasswordEncoder} instance (Argon2-based)
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        // Standard Argon2id baseline parameters:
        // saltLength: 16 bytes
        // hashLength: 32 bytes
        // parallelism: 1 thread
        // memory: 16384 KB (16 MB)
        // iterations: 2 rounds
        return new Argon2PasswordEncoder(16, 32, 1, 16384, 2);
    }
}
