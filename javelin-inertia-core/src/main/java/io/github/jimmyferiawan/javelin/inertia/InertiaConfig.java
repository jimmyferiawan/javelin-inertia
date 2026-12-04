package io.github.jimmyferiawan.javelin.inertia;

import java.util.Objects;

/**
 * Immutable configuration shared by every page of an application.
 *
 * @param rootTemplate Thymeleaf template name used for the initial HTML document
 * @param defaultTitle title used when the page does not provide a {@code title} prop
 * @param version      asset version sent to the client
 */
public record InertiaConfig(String rootTemplate, String defaultTitle, String version) {

    public InertiaConfig {
        Objects.requireNonNull(rootTemplate, "rootTemplate");
        Objects.requireNonNull(defaultTitle, "defaultTitle");
        Objects.requireNonNull(version, "version");
    }

    /**
     * Configuration matching the defaults documented in the configuration reference.
     *
     * @return default configuration
     */
    public static InertiaConfig defaults() {
        return new InertiaConfig("inertia", "Javelin Inertia", "dev");
    }
}
