package io.github.jimmyferiawan.javelin.inertia;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class PropsMergingTest {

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
    void includesSharedProps() {
        InertiaContext context = context();
        Inertia.share("app", Map.of("name", "Javelin"));

        InertiaPage page = Inertia.render("Users/Index").with("title", "Users").toPage(context);

        assertThat(page.getProps())
                .containsEntry("app", Map.of("name", "Javelin"))
                .containsEntry("title", "Users");
    }

    @Test
    void pagePropsWinOverSharedProps() {
        InertiaContext context = context();
        Inertia.share("title", "shared");

        InertiaPage page = Inertia.render("Users/Index").with("title", "page").toPage(context);

        assertThat(page.getProps()).containsEntry("title", "page");
    }

    @Test
    void sharedPropsKeepInsertionOrder() {
        InertiaContext context = context();
        Inertia.share("first", 1);
        Inertia.share("second", 2);

        InertiaPage page = Inertia.render("Users/Index").toPage(context);

        assertThat(page.getProps()).containsExactly(
                Map.entry("first", 1), Map.entry("second", 2));
    }

    @Test
    void exposesSharedPropsOnTheContext() {
        InertiaContext context = context();

        context.share("auth", Map.of("id", 7));

        assertThat(context.shared()).containsEntry("auth", Map.of("id", 7));
    }
}
