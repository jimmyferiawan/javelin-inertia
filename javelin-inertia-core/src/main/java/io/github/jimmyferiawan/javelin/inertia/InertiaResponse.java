package io.github.jimmyferiawan.javelin.inertia;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Fluent builder for an Inertia page response.
 *
 * <pre>{@code
 * return Inertia.render("Users/Index")
 *     .with("users", users)
 *     .with("title", "Users");
 * }</pre>
 */
public final class InertiaResponse {

    private final String component;
    private final Map<String, Object> props = new LinkedHashMap<>();
    private final Map<String, String> headers = new LinkedHashMap<>();
    private int status = 200;

    InertiaResponse(String component) {
        this.component = Objects.requireNonNull(component, "component");
        if (component.isBlank()) {
            throw new IllegalArgumentException("component must not be blank");
        }
    }

    /**
     * @param key   prop name
     * @param value prop value; may be {@code null} or one of the {@link InertiaProps} factories
     * @return this response
     */
    public InertiaResponse with(String key, Object value) {
        Objects.requireNonNull(key, "key");
        props.put(key, value);
        return this;
    }

    /**
     * @param status HTTP status to send with the page
     * @return this response
     */
    public InertiaResponse status(int status) {
        this.status = status;
        return this;
    }

    /**
     * @param name  header name
     * @param value header value
     * @return this response
     */
    public InertiaResponse header(String name, String value) {
        headers.put(Objects.requireNonNull(name, "name"), value);
        return this;
    }

    public String component() {
        return component;
    }

    public int status() {
        return status;
    }

    public Map<String, String> headers() {
        return Collections.unmodifiableMap(headers);
    }

    public Map<String, Object> props() {
        return Collections.unmodifiableMap(props);
    }

    /**
     * Merges shared props with page props and resolves the ones this request asked for.
     *
     * <p>Page props win over shared props. A filtered prop is never evaluated.</p>
     *
     * @param context current request context
     * @return the page to serialize
     */
    public InertiaPage toPage(InertiaContext context) {
        Objects.requireNonNull(context, "context");
        InertiaRequest request = context.request();
        boolean partial = request.isPartialFor(component);

        Map<String, Object> merged = new LinkedHashMap<>(context.shared());
        merged.putAll(props);

        Map<String, Object> resolved = new LinkedHashMap<>();
        merged.forEach((key, value) -> {
            if (include(key, value, partial, request)) {
                resolved.put(key, InertiaProps.resolve(value));
            }
        });

        return new InertiaPage(component, resolved, request.url(), context.version());
    }

    private static boolean include(String key, Object value, boolean partial, InertiaRequest request) {
        InertiaProps.Kind kind = InertiaProps.kindOf(value);
        if (kind == InertiaProps.Kind.ALWAYS) {
            return true;
        }
        if (!partial) {
            return kind == InertiaProps.Kind.EAGER;
        }
        if (!request.partialData().isEmpty()) {
            return request.partialData().contains(key);
        }
        if (!request.partialExcept().isEmpty()) {
            return kind != InertiaProps.Kind.OPTIONAL && !request.partialExcept().contains(key);
        }
        return kind == InertiaProps.Kind.EAGER;
    }
}
