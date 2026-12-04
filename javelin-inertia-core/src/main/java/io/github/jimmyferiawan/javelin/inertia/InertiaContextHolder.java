package io.github.jimmyferiawan.javelin.inertia;

import java.util.Objects;

/**
 * Binds the {@link InertiaContext} of the request being handled to the current thread.
 *
 * <p>The web integration must always {@link #clear()} in a {@code finally} block, otherwise a
 * reused thread could carry shared props into the next request.</p>
 */
public final class InertiaContextHolder {

    private static final ThreadLocal<InertiaContext> CURRENT = new ThreadLocal<>();

    private InertiaContextHolder() {
    }

    /**
     * @param context context for the current request
     */
    public static void set(InertiaContext context) {
        CURRENT.set(Objects.requireNonNull(context, "context"));
    }

    /**
     * Removes the current context. Safe to call when none is set.
     */
    public static void clear() {
        CURRENT.remove();
    }

    /**
     * @return the current context, or {@code null} when called outside a request
     */
    public static InertiaContext currentOrNull() {
        return CURRENT.get();
    }

    /**
     * @return the current context
     * @throws IllegalStateException when called outside an Inertia request
     */
    public static InertiaContext current() {
        InertiaContext context = CURRENT.get();
        if (context == null) {
            throw new IllegalStateException(
                    "No Inertia context is bound to this thread. Inertia.render() must be called "
                            + "while handling an HTTP request.");
        }
        return context;
    }
}
