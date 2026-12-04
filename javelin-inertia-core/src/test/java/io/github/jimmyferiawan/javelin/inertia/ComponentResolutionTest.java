package io.github.jimmyferiawan.javelin.inertia;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ComponentResolutionTest {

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
    void preservesComponentNameVerbatim() {
        InertiaContext context = context();

        assertThat(Inertia.render("Users/Index").toPage(context).getComponent())
                .isEqualTo("Users/Index");
    }

    @Test
    void preservesCaseDotsAndDashes() {
        InertiaContext context = context();

        assertThat(Inertia.render("admin.user-profile/Edit").toPage(context).getComponent())
                .isEqualTo("admin.user-profile/Edit");
    }

    @Test
    void doesNotTreatAComponentNameAsAPath() {
        InertiaContext context = context();

        assertThat(Inertia.render("../../etc/passwd").toPage(context).getComponent())
                .isEqualTo("../../etc/passwd");
    }
}
