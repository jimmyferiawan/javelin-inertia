package io.github.jimmyferiawan.javelin.inertia.spring;

import io.github.jimmyferiawan.javelin.inertia.AssetTags;
import io.github.jimmyferiawan.javelin.inertia.InertiaConfig;
import io.github.jimmyferiawan.javelin.inertia.InertiaPageRenderer;
import io.github.jimmyferiawan.javelin.inertia.InertiaResponseHandler;
import io.github.jimmyferiawan.javelin.inertia.JacksonInertiaResponseHandler;
import io.github.jimmyferiawan.javelin.inertia.ViteManifest;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.autoconfigure.web.servlet.WebMvcRegistrations;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.web.method.support.HandlerMethodReturnValueHandler;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerAdapter;

import java.util.ArrayList;
import java.util.List;

/**
 * Auto-configures Inertia support for Spring MVC applications.
 */
@AutoConfiguration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@ConditionalOnClass(name = "org.springframework.web.servlet.DispatcherServlet")
@ConditionalOnProperty(prefix = "javelin.inertia", name = "enabled", havingValue = "true", matchIfMissing = true)
@EnableConfigurationProperties(InertiaProperties.class)
public class InertiaAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public InertiaConfig inertiaConfig(InertiaProperties properties,
                                       ObjectProvider<ViteAssets> viteAssets) {
        ViteAssets assets = viteAssets.getIfAvailable();
        String version = properties.getVersion() != null ? properties.getVersion()
                : assets != null ? assets.version()
                : "dev";
        return new InertiaConfig(properties.getRootTemplate(), properties.getDefaultTitle(), version);
    }

    @Bean
    @ConditionalOnProperty(prefix = "javelin.inertia.vite", name = "enabled", havingValue = "true")
    public ViteAssets inertiaViteAssets(InertiaProperties properties) {
        InertiaProperties.Vite vite = properties.getVite();
        if (vite.getDevServerUrl() != null && !vite.getDevServerUrl().isBlank()) {
            return ViteAssets.development(vite.getDevServerUrl(), vite.getEntry());
        }
        ViteManifest manifest = ViteManifest.load(
                vite.getManifestPath(), getClass().getClassLoader());
        return ViteAssets.production(manifest, vite.getEntry(), vite.getBase());
    }

    @Bean
    @ConditionalOnMissingBean
    public AssetTags inertiaAssetTags(ObjectProvider<ViteAssets> viteAssets) {
        ViteAssets assets = viteAssets.getIfAvailable();
        return assets != null ? assets.tags() : AssetTags.empty();
    }

    @Bean
    @ConditionalOnMissingBean
    public InertiaResponseHandler inertiaResponseHandler() {
        return new JacksonInertiaResponseHandler();
    }

    @Bean
    @ConditionalOnMissingBean
    public InertiaContextFilter inertiaContextFilter(InertiaConfig inertiaConfig) {
        return new InertiaContextFilter(inertiaConfig);
    }

    @Bean
    @ConditionalOnMissingBean(name = "inertiaReturnValueHandler")
    public InertiaReturnValueHandler inertiaReturnValueHandler(
            InertiaResponseHandler handler, ObjectProvider<InertiaPageRenderer> renderer) {
        return new InertiaReturnValueHandler(handler, renderer);
    }

    /**
     * Puts the Inertia handler ahead of the built-in ones. {@code WebMvcConfigurer} appends custom
     * handlers after the built-ins, so {@code RequestResponseBodyMethodProcessor} would claim
     * {@code InertiaResponse} first and answer with a content negotiation error.
     */
    @Bean
    public WebMvcRegistrations inertiaWebMvcRegistrations(InertiaReturnValueHandler handler) {
        return new WebMvcRegistrations() {
            @Override
            public RequestMappingHandlerAdapter getRequestMappingHandlerAdapter() {
                return new RequestMappingHandlerAdapter() {
                    @Override
                    public void afterPropertiesSet() {
                        super.afterPropertiesSet();
                        List<HandlerMethodReturnValueHandler> handlers = new ArrayList<>();
                        handlers.add(handler);
                        handlers.addAll(getReturnValueHandlers());
                        setReturnValueHandlers(handlers);
                    }
                };
            }
        };
    }
}
