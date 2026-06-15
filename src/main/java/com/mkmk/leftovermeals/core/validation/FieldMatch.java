package com.mkmk.leftovermeals.core.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Annotation to validate that two fields of a bean match (e.g. password and confirmPassword).
 *
 * <p>Apply this annotation at the class level (TYPE). The validator used is {@link FieldMatchValidator}.</p>
 *
 * <h3>Example</h3>
 * <pre>
 * // On a DTO class:
 * {@literal @FieldMatch(first = "password", second = "confirmPassword", message = "Passwords must match")}
 * public class SignupBody {
 *     private String password;
 *     private String confirmPassword;
 *     // getters / setters
 * }
 * </pre>
 *
 * <p>Notes:</p>
 * <ul>
 *   <li>This constraint is intended to be applied to a bean type (class). It will compare the two
 *       fields named by {@link #first()} and {@link #second()} using reflection (see {@link FieldMatchValidator}).</li>
 *   <li>{@link #message()} provides the default validation message when the fields do not match.</li>
 *   <li>{@link #groups()} and {@link #payload()} are standard Bean Validation extension points.</li>
 *   <li>A container annotation {@link List} is provided to allow multiple {@code @FieldMatch} annotations on the
 *       same class (repeatable support for pre-Java 8 style or grouped usage).</li>
 * </ul>
 *
 * <p>Implementation details and gotchas (documentation only):</p>
 * <ul>
 *   <li>The validator will typically call {@code getProperty(first)} and {@code getProperty(second)} on the target bean.
 *       If either property does not exist or is inaccessible, the validator implementation may throw an exception
 *       or consider the constraint violated depending on its design — check {@link FieldMatchValidator} behavior.</li>
 *   <li>Make sure to use the exact property names (the JavaBean property name, not necessarily the underlying field name).</li>
 *   <li>{@code payload()} is provided for clients to attach metadata to a constraint declaration; it rarely needs to be
 *       changed in normal usage.</li>
 * </ul>
 *
 * @see FieldMatchValidator
 */
@Target({ElementType.TYPE, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = FieldMatchValidator.class)
@Documented
public @interface FieldMatch {
    /**
     * The default validation message used when the two fields do not match.
     *
     * @return message template
     */
    String message() default "The fields must match";

    /**
     * Validation groups (standard Bean Validation extension).
     *
     * @return an array of group classes
     */
    Class<?>[] groups() default {};

    /**
     * Payload for clients to associate metadata with a constraint declaration.
     *
     * <p>Note: this is the standard Bean Validation element name {@code payload}. A previously
     * incorrect name (such as {@code extendsPayload}) would prevent some validation frameworks from
     * recognizing the element. Ensure this method signature remains {@code payload()} to conform to
     * the Jakarta Bean Validation API.</p>
     *
     * @return an array of payload classes
     */
    Class<? extends Payload>[] payload() default {};

    /**
     * Name of the first property to compare.
     *
     * @return property name (JavaBean property)
     */
    String first();

    /**
     * Name of the second property to compare.
     *
     * @return property name (JavaBean property)
     */
    String second();

    /**
     * Container annotation to allow multiple {@code @FieldMatch} annotations on the same element.
     *
     * <p>Usage example for multiple comparisons:</p>
     * <pre>
     * {@literal @FieldMatch.List({
     *     @FieldMatch(first = "password", second = "confirmPassword", message = "Passwords must match"),
     *     @FieldMatch(first = "email", second = "confirmEmail", message = "Emails must match")
     * })}
     * public class RegistrationDto { ... }
     * </pre>
     */
    @Target({ElementType.TYPE, ElementType.ANNOTATION_TYPE})
    @Retention(RetentionPolicy.RUNTIME)
    @Documented
    @interface List {
        FieldMatch[] value();
    }
}
