package io.github.jimmyferiawan.javelin.inertia;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AssetVersionTest {

    @AfterEach
    void clearContext() {
        InertiaContextHolder.clear();
    }

    private static InertiaContext context(InertiaConfig config) {
        InertiaContext context = new InertiaContext(
                InertiaRequest.of("GET", "/users", header -> null), config);
        InertiaContextHolder.set(context);
        return context;
    }

    @Test
    void usesConfiguredVersion() {
        InertiaContext context = context(new InertiaConfig("inertia", "App", "1.0.0"));

        assertThat(Inertia.render("Users/Index").toPage(context).getVersion()).isEqualTo("1.0.0");
    }

    @Test
    void explicitVersionWins() {
        InertiaContext context = context(new InertiaConfig("inertia", "App", "1.0.0"));

        Inertia.version("2.0.0");

        assertThat(Inertia.render("Users/Index").toPage(context).getVersion()).isEqualTo("2.0.0");
    }

    @Test
    void defaultsToDevVersion() {
        InertiaContext context = context(InertiaConfig.defaults());

        assertThat(Inertia.render("Users/Index").toPage(context).getVersion()).isEqualTo("dev");
    }
}
