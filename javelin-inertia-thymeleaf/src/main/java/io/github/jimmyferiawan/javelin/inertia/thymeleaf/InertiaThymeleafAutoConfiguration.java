package io.github.jimmyferiawan.javelin.inertia.thymeleaf;

import io.github.jimmyferiawan.javelin.inertia.AssetTags;
import io.github.jimmyferiawan.javelin.inertia.InertiaResponseHandler;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.thymeleaf.ITemplateEngine;

/**
 * Registers the Thymeleaf renderer when a Thymeleaf template engine is available.
 *
 * <p>Lives in this module rather than in autoconfigure so the Thymeleaf dependency stays optional.</p>
 */
@AutoConfiguration(afterName = "io.github.jimmyferiawan.javelin.inertia.spring.InertiaAutoConfiguration")
@ConditionalOnClass(name = "org.thymeleaf.spring6.SpringTemplateEngine")
public class InertiaThymeleafAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public InertiaThymeleafRenderer inertiaThymeleafRenderer(
            ITemplateEngine templateEngine,
            InertiaResponseHandler jsonHandler,
            ObjectProvider<AssetTags> assets) {
        return new InertiaThymeleafRenderer(
                templateEngine, jsonHandler, assets.getIfAvailable(AssetTags::empty));
    }
}
