package io.github.jimmyferiawan.javelin.inertia;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SharedPropsTest {

    private static final InertiaConfig CONFIG = InertiaConfig.defaults();

    @AfterEach
    void clearContext() {
        InertiaContextHolder.clear();
    }

    private static InertiaContext context() {
        InertiaContext context = new InertiaContext(
                InertiaRequest.of("GET", "/users", header -> null), CONFIG);
        InertiaContextHolder.set(context);
        return context;
    }

    @Test
    void sharesPropsAcrossPagesOfTheSameRequest() {
        InertiaContext context = context();

        Inertia.share("app", Map.of("name", "Javelin"));
        InertiaPage first = Inertia.render("Users/Index").toPage(context);
        InertiaPage second = Inertia.render("Users/Show").toPage(context);

        assertThat(first.getProps()).containsEntry("app", Map.of("name", "Javelin"));
        assertThat(second.getProps()).containsEntry("app", Map.of("name", "Javelin"));
    }

    @Test
    void shareOutsideARequestFails() {
        assertThatThrownBy(() -> Inertia.share("app", "value"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("No Inertia context");
    }

    @Test
    void renderOutsideARequestFailsWhenThePageIsBuilt() {
        InertiaResponse response = Inertia.render("Users/Index");

        assertThatThrownBy(() -> response.toPage(InertiaContextHolder.current()))
                .isInstanceOf(IllegalStateException.class);
    }
}
