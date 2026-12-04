package io.github.jimmyferiawan.javelin.inertia.spring;

import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Converts Spring validation results into the {@code errors} prop shape.
 *
 * <p>Spring reports nested paths as {@code addresses[0].city}; the protocol expects
 * {@code addresses.0.city}.</p>
 */
public final class InertiaErrors {

    private InertiaErrors() {
    }

    /**
     * @param result binding result of the submitted form
     * @return field path to the first message for that field
     */
    public static Map<String, String> of(BindingResult result) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError error : result.getFieldErrors()) {
            errors.putIfAbsent(path(error.getField()), message(error));
        }
        return errors;
    }

    /**
     * @param field Spring field path
     * @return protocol field path
     */
    static String path(String field) {
        return field.replace("[", ".").replace("]", "");
    }

    private static String message(FieldError error) {
        return error.getDefaultMessage() != null ? error.getDefaultMessage() : "Invalid value";
    }
}
