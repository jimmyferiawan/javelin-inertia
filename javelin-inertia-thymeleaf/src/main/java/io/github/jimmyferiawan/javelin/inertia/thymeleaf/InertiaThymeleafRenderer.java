package io.github.jimmyferiawan.javelin.inertia.thymeleaf;

import io.github.jimmyferiawan.javelin.inertia.AssetTags;
import io.github.jimmyferiawan.javelin.inertia.InertiaConfig;
import io.github.jimmyferiawan.javelin.inertia.InertiaPage;
import io.github.jimmyferiawan.javelin.inertia.InertiaPageRenderer;
import io.github.jimmyferiawan.javelin.inertia.InertiaResponseHandler;
import org.thymeleaf.ITemplateEngine;
import org.thymeleaf.context.Context;

import java.util.Objects;

/**
 * Renders the initial HTML document with Thymeleaf.
 *
 * <p>The template only owns the document shell. Page props never reach Thymeleaf as markup: they
 * travel as one escaped JSON string.</p>
 */
public class InertiaThymeleafRenderer implements InertiaPageRenderer {

    private final ITemplateEngine templateEngine;
    private final InertiaResponseHandler jsonHandler;
    private final AssetTags assets;

    public InertiaThymeleafRenderer(ITemplateEngine templateEngine,
                                    InertiaResponseHandler jsonHandler,
                                    AssetTags assets) {
        this.templateEngine = Objects.requireNonNull(templateEngine, "templateEngine");
        this.jsonHandler = Objects.requireNonNull(jsonHandler, "jsonHandler");
        this.assets = Objects.requireNonNull(assets, "assets");
    }

    @Override
    public String render(InertiaPage page, InertiaConfig config) {
        Objects.requireNonNull(page, "page");
        Objects.requireNonNull(config, "config");

        Context context = new Context();
        context.setVariable("pageJson", InertiaPayload.escape(jsonHandler.toJson(page)));
        context.setVariable("title", title(page, config));
        context.setVariable("assets", assets);
        return templateEngine.process(config.rootTemplate(), context);
    }

    private static String title(InertiaPage page, InertiaConfig config) {
        Object title = page.getProps().get("title");
        return title instanceof String text && !text.isBlank() ? text : config.defaultTitle();
    }
}
