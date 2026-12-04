package io.github.jimmyferiawan.javelin.inertia;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * The page object sent to the client, both as JSON and embedded in the initial HTML document.
 */
@JsonPropertyOrder({"component", "props", "url", "version"})
public final class InertiaPage {

    private final String component;
    private final Map<String, Object> props;
    private final String url;
    private final String version;

    public InertiaPage(String component, Map<String, Object> props, String url, String version) {
        this.component = Objects.requireNonNull(component, "component");
        this.props = Collections.unmodifiableMap(new LinkedHashMap<>(props));
        this.url = Objects.requireNonNull(url, "url");
        this.version = version;
    }

    public String getComponent() {
        return component;
    }

    public Map<String, Object> getProps() {
        return props;
    }

    public String getUrl() {
        return url;
    }

    public String getVersion() {
        return version;
    }
}
