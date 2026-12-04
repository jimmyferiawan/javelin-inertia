package io.github.jimmyferiawan.javelin.inertia;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LazyPropsTest {

    private static final InertiaConfig CONFIG = InertiaConfig.defaults();

    private final AtomicInteger evaluations = new AtomicInteger();

    @AfterEach
    void clearContext() {
        InertiaContextHolder.clear();
    }

    private InertiaContext context(Map<String, String> headers) {
        InertiaRequest request = InertiaRequest.of("GET", "/users", headers::get);
        InertiaContext context = new InertiaContext(request, CONFIG);
        InertiaContextHolder.set(context);
        return context;
    }

    private Object counted() {
        evaluations.incrementAndGet();
        return "expensive";
    }

    @Test
    void lazyPropIsNotEvaluatedOnInitialRequest() {
        InertiaContext context = context(Map.of());

        InertiaPage page = Inertia.render("Users/Index")
                .with("stats", InertiaProps.lazy(this::counted))
                .toPage(context);

        assertThat(page.getProps()).doesNotContainKey("stats");
        assertThat(evaluations).hasValue(0);
    }

    @Test
    void lazyPropIsEvaluatedWhenRequested() {
        InertiaContext context = context(Map.of(
                InertiaHeaders.INERTIA, "true",
                InertiaHeaders.PARTIAL_COMPONENT, "Users/Index",
                InertiaHeaders.PARTIAL_DATA, "stats"));

        InertiaPage page = Inertia.render("Users/Index")
                .with("stats", InertiaProps.lazy(this::counted))
                .toPage(context);

        assertThat(page.getProps()).containsEntry("stats", "expensive");
        assertThat(evaluations).hasValue(1);
    }

    @Test
    void eagerPropsAreSkippedOnPartialReloadThatDoesNotAskForThem() {
        InertiaContext context = context(Map.of(
                InertiaHeaders.INERTIA, "true",
                InertiaHeaders.PARTIAL_COMPONENT, "Users/Index",
                InertiaHeaders.PARTIAL_DATA, "title"));

        InertiaPage page = Inertia.render("Users/Index")
                .with("title", "Users")
                .with("stats", InertiaProps.lazy(this::counted))
                .toPage(context);

        assertThat(page.getProps()).containsOnlyKeys("title");
        assertThat(evaluations).hasValue(0);
    }

    @Test
    void alwaysPropIsIncludedOnPartialReload() {
        InertiaContext context = context(Map.of(
                InertiaHeaders.INERTIA, "true",
                InertiaHeaders.PARTIAL_COMPONENT, "Users/Index",
                InertiaHeaders.PARTIAL_DATA, "title"));

        InertiaPage page = Inertia.render("Users/Index")
                .with("title", "Users")
                .with("flash", InertiaProps.always("saved"))
                .toPage(context);

        assertThat(page.getProps())
                .containsEntry("title", "Users")
                .containsEntry("flash", "saved");
    }

    @Test
    void optionalPropIsExcludedByPartialExcept() {
        InertiaContext context = context(Map.of(
                InertiaHeaders.INERTIA, "true",
                InertiaHeaders.PARTIAL_COMPONENT, "Users/Index",
                InertiaHeaders.PARTIAL_EXCEPT, "users"));

        InertiaPage page = Inertia.render("Users/Index")
                .with("title", "Users")
                .with("users", InertiaProps.optional(() -> "hidden"))
                .toPage(context);

        assertThat(page.getProps()).containsOnlyKeys("title");
    }

    @Test
    void partialReloadForAnotherComponentReturnsTheFullPage() {
        InertiaContext context = context(Map.of(
                InertiaHeaders.INERTIA, "true",
                InertiaHeaders.PARTIAL_COMPONENT, "Users/Show",
                InertiaHeaders.PARTIAL_DATA, "title"));

        InertiaPage page = Inertia.render("Users/Index")
                .with("title", "Users")
                .with("users", "all")
                .toPage(context);

        assertThat(page.getProps()).containsKeys("title", "users");
    }

    @Test
    void propExceptionPropagates() {
        InertiaContext context = context(Map.of(
                InertiaHeaders.INERTIA, "true",
                InertiaHeaders.PARTIAL_COMPONENT, "Users/Index",
                InertiaHeaders.PARTIAL_DATA, "boom"));

        InertiaResponse response = Inertia.render("Users/Index")
                .with("boom", InertiaProps.lazy(() -> {
                    throw new IllegalStateException("supplier failed");
                }));

        assertThatThrownBy(() -> response.toPage(context))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("supplier failed");
    }
}
