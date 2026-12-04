package io.github.jimmyferiawan.javelin.inertia;

/**
 * Static entry point for controllers.
 *
 * <pre>{@code
 * return Inertia.render("Users/Index").with("users", users);
 * }</pre>
 */
public final class Inertia {

    private Inertia() {
    }

    /**
     * @param component page component name, for example {@code Users/Index}
     * @return a response builder
     */
    public static InertiaResponse render(String component) {
        return new InertiaResponse(component);
    }

    /**
     * Shares a prop with every page rendered for the current request.
     *
     * @param key   prop name
     * @param value prop value
     */
    public static void share(String key, Object value) {
        InertiaContextHolder.current().share(key, value);
    }

    /**
     * Sends the client to another URL instead of rendering a page.
     *
     * @param url absolute or root-relative URL
     * @return a location result
     */
    public static InertiaLocation location(String url) {
        return new InertiaLocation(url);
    }

    /**
     * Overrides the asset version for the current request.
     *
     * @param version asset version
     */
    public static void version(String version) {
        InertiaContextHolder.current().version(version);
    }
}
