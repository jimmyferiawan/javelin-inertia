package io.github.jimmyferiawan.javelin.inertia;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Per-request state: the incoming request, the configuration, shared props and the asset version.
 *
 * <p>Instances are created by the web integration and bound to the current thread through
 * {@link InertiaContextHolder}. Shared props therefore never leak between requests.</p>
 */
public final class InertiaContext {

    private final InertiaRequest request;
    private final InertiaConfig config;
    private final Map<String, Object> shared = new LinkedHashMap<>();
    private String versionOverride;

    public InertiaContext(InertiaRequest request, InertiaConfig config) {
        this.request = Objects.requireNonNull(request, "request");
        this.config = Objects.requireNonNull(config, "config");
    }

    public InertiaRequest request() {
        return request;
    }

    public InertiaConfig config() {
        return config;
    }

    /**
     * Shared props for this request, in insertion order. Mutable so the integration can seed
     * global props before the controller runs.
     *
     * @return mutable shared props map
     */
    public Map<String, Object> shared() {
        return shared;
    }

    /**
     * @param key   prop name
     * @param value prop value, may be {@code null} or one of the {@link InertiaProps} factories
     */
    public void share(String key, Object value) {
        shared.put(Objects.requireNonNull(key, "key"), value);
    }

    /**
     * Overrides the configured asset version for this request.
     *
     * @param version asset version
     */
    public void version(String version) {
        this.versionOverride = Objects.requireNonNull(version, "version");
    }

    /**
     * @return the request override when set, otherwise the configured version
     */
    public String version() {
        return versionOverride != null ? versionOverride : config.version();
    }
}
