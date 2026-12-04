package io.github.jimmyferiawan.javelin.inertia;

import java.util.Objects;

/**
 * A URL the client must visit instead of rendering a page.
 *
 * <p>On an Inertia request this becomes {@code 409 Conflict} with {@code X-Inertia-Location};
 * on a normal request it becomes a {@code 302} redirect.</p>
 *
 * @param url absolute or root-relative URL
 */
public record InertiaLocation(String url) {

    public InertiaLocation {
        Objects.requireNonNull(url, "url");
        if (url.isBlank()) {
            throw new IllegalArgumentException("url must not be blank");
        }
    }
}
