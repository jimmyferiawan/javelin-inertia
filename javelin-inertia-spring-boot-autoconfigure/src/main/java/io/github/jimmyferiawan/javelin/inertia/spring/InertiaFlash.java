package io.github.jimmyferiawan.javelin.inertia.spring;

import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Writes one-shot data for the next request: flash messages and validation errors.
 *
 * <p>Data lives in the session and is consumed at the start of the next request, so it survives a
 * redirect. Call these from a controller after a mutation:</p>
 *
 * <pre>{@code
 * InertiaFlash.flash("success", "User saved");
 * InertiaFlash.errors(InertiaErrors.of(result));
 * }</pre>
 */
public final class InertiaFlash {

    static final String FLASH_KEY = "javelin.flash";
    static final String ERRORS_KEY = "javelin.errors";

    private InertiaFlash() {
    }

    /**
     * @param key   flash key, for example {@code success}
     * @param value flash value
     */
    public static void flash(String key, Object value) {
        pending(FLASH_KEY).put(key, value);
    }

    /**
     * @param errors field path to message; replaces any pending errors
     */
    public static void errors(Map<String, String> errors) {
        session().setAttribute(ERRORS_KEY, new LinkedHashMap<>(errors));
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> pending(String key) {
        Object existing = session().getAttribute(key);
        if (existing instanceof Map<?, ?> map) {
            return (Map<String, Object>) map;
        }
        Map<String, Object> created = new LinkedHashMap<>();
        session().setAttribute(key, created);
        return created;
    }

    private static jakarta.servlet.http.HttpSession session() {
        return ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes())
                .getRequest().getSession(true);
    }
}
