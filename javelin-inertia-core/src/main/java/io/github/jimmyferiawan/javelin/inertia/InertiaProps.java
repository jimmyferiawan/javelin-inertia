package io.github.jimmyferiawan.javelin.inertia;

import java.util.Objects;
import java.util.function.Supplier;

/**
 * Factories for prop values that are resolved later, or only on request.
 *
 * <p>A prop that is filtered out is never evaluated: its supplier is not called.</p>
 */
public final class InertiaProps {

    /**
     * When a prop is resolved.
     */
    public enum Kind {
        /** Resolved on every response. */
        EAGER,
        /** Resolved only when a partial reload asks for it by name. */
        LAZY,
        /** Like {@link #LAZY}, but never included by a partial-except request. */
        OPTIONAL,
        /** Always resolved and always included. */
        ALWAYS
    }

    /**
     * A prop value that knows when it may be evaluated.
     */
    public interface Prop {

        /**
         * Resolves the value. Only called when the prop is included.
         *
         * @return resolved value, may be {@code null}
         */
        Object value();

        /**
         * @return when this prop is resolved
         */
        Kind kind();
    }

    private record Deferred(Supplier<?> supplier, Kind kind) implements Prop {

        @Override
        public Object value() {
            return supplier.get();
        }
    }

    private InertiaProps() {
    }

    /**
     * @param supplier evaluated only when a partial reload requests this prop
     * @return lazy prop
     */
    public static Prop lazy(Supplier<?> supplier) {
        return new Deferred(Objects.requireNonNull(supplier, "supplier"), Kind.LAZY);
    }

    /**
     * @param supplier evaluated only when a partial reload requests this prop
     * @return optional prop
     */
    public static Prop optional(Supplier<?> supplier) {
        return new Deferred(Objects.requireNonNull(supplier, "supplier"), Kind.OPTIONAL);
    }

    /**
     * @param value included on every response, including partial reloads
     * @return always-included prop
     */
    public static Prop always(Object value) {
        return new Deferred(() -> value, Kind.ALWAYS);
    }

    static Kind kindOf(Object value) {
        return value instanceof Prop prop ? prop.kind() : Kind.EAGER;
    }

    static Object resolve(Object value) {
        return value instanceof Prop prop ? prop.value() : value;
    }
}
