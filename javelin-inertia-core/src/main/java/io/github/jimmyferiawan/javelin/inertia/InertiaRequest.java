package io.github.jimmyferiawan.javelin.inertia;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Inertia-relevant view of an incoming HTTP request.
 *
 * <p>Built from plain values so that core stays independent of any web framework.</p>
 */
public final class InertiaRequest {

    private final String method;
    private final String url;
    private final boolean inertia;
    private final String version;
    private final String partialComponent;
    private final Set<String> partialData;
    private final Set<String> partialExcept;
    private final Set<String> reset;
    private final String errorBag;

    InertiaRequest(String method,
                   String url,
                   boolean inertia,
                   String version,
                   String partialComponent,
                   Set<String> partialData,
                   Set<String> partialExcept,
                   Set<String> reset,
                   String errorBag) {
        this.method = Objects.requireNonNull(method, "method");
        this.url = Objects.requireNonNull(url, "url");
        this.inertia = inertia;
        this.version = version;
        this.partialComponent = partialComponent;
        this.partialData = Set.copyOf(partialData);
        this.partialExcept = Set.copyOf(partialExcept);
        this.reset = Set.copyOf(reset);
        this.errorBag = errorBag;
    }

    /**
     * Reads an Inertia request from raw HTTP values.
     *
     * @param method       HTTP method
     * @param url          request URL including the query string
     * @param headerLookup case-insensitive header lookup, returning {@code null} when absent
     * @return the parsed request
     */
    public static InertiaRequest of(String method, String url, Function<String, String> headerLookup) {
        Objects.requireNonNull(headerLookup, "headerLookup");
        String inertiaHeader = headerLookup.apply(InertiaHeaders.INERTIA);
        return new InertiaRequest(
                method,
                url,
                isTruthy(inertiaHeader),
                headerLookup.apply(InertiaHeaders.VERSION),
                headerLookup.apply(InertiaHeaders.PARTIAL_COMPONENT),
                split(headerLookup.apply(InertiaHeaders.PARTIAL_DATA)),
                split(headerLookup.apply(InertiaHeaders.PARTIAL_EXCEPT)),
                split(headerLookup.apply(InertiaHeaders.RESET)),
                headerLookup.apply(InertiaHeaders.ERROR_BAG));
    }

    private static boolean isTruthy(String value) {
        return value != null && !value.isBlank() && !"false".equalsIgnoreCase(value.trim());
    }

    private static Set<String> split(String value) {
        if (value == null || value.isBlank()) {
            return Set.of();
        }
        return Arrays.stream(value.split(","))
                .map(String::trim)
                .filter(part -> !part.isEmpty())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    public String method() {
        return method;
    }

    public String url() {
        return url;
    }

    public boolean isInertia() {
        return inertia;
    }

    public String version() {
        return version;
    }

    public String partialComponent() {
        return partialComponent;
    }

    public Set<String> partialData() {
        return partialData;
    }

    public Set<String> partialExcept() {
        return partialExcept;
    }

    public Set<String> reset() {
        return reset;
    }

    public String errorBag() {
        return errorBag;
    }

    /**
     * A partial reload only applies when the client names the component being rendered.
     * Naming a different component means the server answers with the full page.
     *
     * @param component component name being rendered
     * @return {@code true} when this request is a partial reload for that component
     */
    public boolean isPartialFor(String component) {
        return inertia && partialComponent != null && partialComponent.equals(component);
    }
}
