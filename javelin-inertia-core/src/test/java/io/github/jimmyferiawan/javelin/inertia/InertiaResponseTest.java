package io.github.jimmyferiawan.javelin.inertia;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InertiaResponseTest {

    private static final InertiaConfig CONFIG = InertiaConfig.defaults();

    @AfterEach
    void clearContext() {
        InertiaContextHolder.clear();
    }

    private static InertiaContext context(InertiaRequest request) {
        InertiaContext context = new InertiaContext(request, CONFIG);
        InertiaContextHolder.set(context);
        return context;
    }

    private static InertiaRequest request() {
        return InertiaRequest.of("GET", "/users", header -> null);
    }

    @Test
    void rendersComponentNameAndProps() {
        InertiaContext context = context(request());

        InertiaPage page = Inertia.render("Users/Index")
                .with("title", "Users")
                .toPage(context);

        assertThat(page.getComponent()).isEqualTo("Users/Index");
        assertThat(page.getProps()).containsEntry("title", "Users");
        assertThat(page.getUrl()).isEqualTo("/users");
    }

    @Test
    void supportsManyPropsInInsertionOrder() {
        InertiaContext context = context(request());

        InertiaPage page = Inertia.render("Users/Index")
                .with("a", 1)
                .with("b", 2)
                .with("c", 3)
                .toPage(context);

        assertThat(page.getProps()).containsExactly(
                Map.entry("a", 1), Map.entry("b", 2), Map.entry("c", 3));
    }

    @Test
    void keepsNullValues() {
        InertiaContext context = context(request());

        InertiaPage page = Inertia.render("Users/Index")
                .with("user", null)
                .toPage(context);

        assertThat(page.getProps()).containsKey("user");
        assertThat(page.getProps().get("user")).isNull();
    }

    @Test
    void carriesStatusAndHeaders() {
        InertiaResponse response = Inertia.render("Users/Index")
                .status(201)
                .header("X-Custom", "value");

        assertThat(response.status()).isEqualTo(201);
        assertThat(response.headers()).containsEntry("X-Custom", "value");
    }

    @Test
    void defaultsToStatus200() {
        assertThat(Inertia.render("Users/Index").status()).isEqualTo(200);
    }

    @Test
    void rejectsBlankComponent() {
        assertThatThrownBy(() -> Inertia.render("  "))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsNullPropKey() {
        assertThatThrownBy(() -> Inertia.render("Users/Index").with(null, "x"))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void doesNotShareStateBetweenResponses() {
        InertiaContext context = context(request());

        Inertia.render("Users/Index").with("title", "first").toPage(context);
        InertiaPage second = Inertia.render("Users/Index").toPage(context);

        assertThat(second.getProps()).doesNotContainKey("title");
    }
}
