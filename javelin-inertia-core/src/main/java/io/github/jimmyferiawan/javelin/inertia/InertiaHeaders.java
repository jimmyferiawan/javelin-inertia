package io.github.jimmyferiawan.javelin.inertia;

/**
 * Inertia protocol header names.
 */
public final class InertiaHeaders {

    public static final String INERTIA = "X-Inertia";
    public static final String VERSION = "X-Inertia-Version";
    public static final String PARTIAL_COMPONENT = "X-Inertia-Partial-Component";
    public static final String PARTIAL_DATA = "X-Inertia-Partial-Data";
    public static final String PARTIAL_EXCEPT = "X-Inertia-Partial-Except";
    public static final String RESET = "X-Inertia-Reset";
    public static final String ERROR_BAG = "X-Inertia-Error-Bag";
    public static final String LOCATION = "X-Inertia-Location";
    public static final String VARY = "Vary";

    private InertiaHeaders() {
    }
}
