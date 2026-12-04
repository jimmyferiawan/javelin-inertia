package io.github.jimmyferiawan.javelin.inertia;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ContextIsolationTest {

    private static final InertiaConfig CONFIG = InertiaConfig.defaults();

    @AfterEach
    void clearContext() {
        InertiaContextHolder.clear();
    }

    private static InertiaContext newContext(String url) {
        return new InertiaContext(InertiaRequest.of("GET", url, header -> null), CONFIG);
    }

    @Test
    void sharedPropsDoNotLeakIntoTheNextRequestOnTheSameThread() {
        InertiaContext first = newContext("/users");
        InertiaContextHolder.set(first);
        Inertia.share("auth", "user-1");
        Inertia.render("Users/Index").toPage(first);
        InertiaContextHolder.clear();

        InertiaContext second = newContext("/posts");
        InertiaContextHolder.set(second);
        InertiaPage page = Inertia.render("Posts/Index").toPage(second);

        assertThat(page.getProps()).isEmpty();
        assertThat(second.shared()).isEmpty();
    }

    @Test
    void contextCarriesItsOwnRequestUrl() {
        InertiaContextHolder.set(newContext("/users"));
        InertiaPage first = Inertia.render("Users/Index")
                .toPage(InertiaContextHolder.current());
        InertiaContextHolder.clear();

        InertiaContextHolder.set(newContext("/posts"));
        InertiaPage second = Inertia.render("Posts/Index")
                .toPage(InertiaContextHolder.current());

        assertThat(first.getUrl()).isEqualTo("/users");
        assertThat(second.getUrl()).isEqualTo("/posts");
    }

    @Test
    void holderIsEmptyAfterClear() {
        InertiaContextHolder.set(newContext("/users"));
        InertiaContextHolder.clear();

        assertThat(InertiaContextHolder.currentOrNull()).isNull();
    }
}
