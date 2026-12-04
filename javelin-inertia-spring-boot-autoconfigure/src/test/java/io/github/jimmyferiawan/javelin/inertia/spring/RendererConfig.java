package io.github.jimmyferiawan.javelin.inertia.spring;

import io.github.jimmyferiawan.javelin.inertia.InertiaConfig;
import io.github.jimmyferiawan.javelin.inertia.InertiaPage;
import io.github.jimmyferiawan.javelin.inertia.InertiaPageRenderer;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

/**
 * Stands in for the Thymeleaf renderer until that module exists.
 */
@TestConfiguration
public class RendererConfig {

    @Bean
    InertiaPageRenderer testRenderer() {
        return (InertiaPage page, InertiaConfig config) ->
                "<html><body><div id=\"app\" data-component=\"" + page.getComponent()
                        + "\"></div></body></html>";
    }
}
