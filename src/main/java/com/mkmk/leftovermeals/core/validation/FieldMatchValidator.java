package com.mkmk.leftovermeals.core.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.BeanWrapperImpl;

/**
 * Validator implementation for {@link FieldMatch} constraint.
 *
 * <p>This validator compares two bean properties (by name) on the validated object and
 * returns {@code true} when both are null or when both are non-null and equal according
 * to {@link Object#equals(Object)}.</p>
 *
 * <p>Behavior notes / implementation details:
 * <ul>
 *   <li>Property access is performed using Spring's {@link BeanWrapperImpl}, so property
 *       names should follow JavaBean conventions (e.g. "password", "confirmPassword").</li>
 *   <li>Any exceptions thrown while attempting to read properties are caught and ignored;
 *       in that case the validator will return {@code true} if no explicit mismatch is detected.
 *       (This swallow-on-exception behavior mirrors the original implementation but may hide
 *       configuration issues — consider logging or failing fast if desired.)</li>
 *   <li>When the fields do not match, this validator registers a constraint violation targeted
 *       at the "second" property node (see {@link FieldMatch#second()}) and disables the default
 *       constraint violation message. The violation message template is taken from the
 *       {@link FieldMatch#message()} value.</li>
 * </ul>
 *
 * <p>Example:
 * {@code @FieldMatch(first = "password", second = "confirmPassword", message = "Passwords must match")}
 * applied at class level will cause this validator to check those two properties.</p>
 */
public class FieldMatchValidator implements ConstraintValidator<FieldMatch, Object> {
    /**
     * Name of the first property to compare (populated in {@link #initialize(FieldMatch)}).
     */
    private String firstFieldName;

    /**
     * Name of the second property to compare (populated in {@link #initialize(FieldMatch)}).
     */
    private String secondFieldName;

    /**
     * The message template to use when the constraint fails (populated in {@link #initialize(FieldMatch)}).
     */
    private String message;

    /**
     * Initialize the validator with values from the {@link FieldMatch} annotation.
     *
     * @param constraintAnnotation the annotation instance containing the configured property names and message
     */
    @Override
    public void initialize(final FieldMatch constraintAnnotation) {
        firstFieldName = constraintAnnotation.first();
        secondFieldName = constraintAnnotation.second();
        message = constraintAnnotation.message();
    }

    /**
     * Perform the validation against the given object.
     *
     * <p>The method attempts to read the two properties specified by {@link #firstFieldName} and
     * {@link #secondFieldName} using {@link BeanWrapperImpl} and compares them:</p>
     * <ul>
     *   <li>If both are {@code null} -> considered matching (valid).</li>
     *   <li>If the first is non-null -> compare via {@code first.equals(second)}.</li>
     *   <li>Any reflection or property-access exception is caught and ignored (no explicit failure thrown).</li>
     * </ul>
     *
     * <p>If the values are not equal, a constraint violation is built with the configured message
     * and attached to the second property node. The default constraint violation is disabled to avoid
     * duplicate messages.</p>
     *
     * @param value   the object to validate (bean containing the properties)
     * @param context contextual information provided by the validation framework
     * @return {@code true} if the two fields match according to the rules above; {@code false} otherwise
     */
    @Override
    public boolean isValid(final Object value, final ConstraintValidatorContext context) {
        boolean valid = true;
        try {
            final Object firstObj = new BeanWrapperImpl(value).getPropertyValue(firstFieldName);
            final Object secondObj = new BeanWrapperImpl(value).getPropertyValue(secondFieldName);

            valid = firstObj == null && secondObj == null || firstObj != null && firstObj.equals(secondObj);
        } catch (final Exception ignore) {
            // Intentionally ignore exceptions coming from property access.
        }

        if (!valid) {
            context.buildConstraintViolationWithTemplate(message)
                    .addPropertyNode(secondFieldName)
                    .addConstraintViolation()
                    .disableDefaultConstraintViolation();
        }

        return valid;
    }
}
