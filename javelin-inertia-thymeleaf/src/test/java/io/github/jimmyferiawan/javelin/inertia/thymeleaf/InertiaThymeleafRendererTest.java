package io.github.jimmyferiawan.javelin.inertia.thymeleaf;

import io.github.jimmyferiawan.javelin.inertia.AssetTags;
import io.github.jimmyferiawan.javelin.inertia.InertiaConfig;
import io.github.jimmyferiawan.javelin.inertia.InertiaPage;
import io.github.jimmyferiawan.javelin.inertia.JacksonInertiaResponseHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class InertiaThymeleafRendererTest {

    private static final InertiaConfig CONFIG = new InertiaConfig("inertia", "Fallback Title", "1.0");

    private InertiaThymeleafRenderer renderer;

    @BeforeEach
    void setUp() {
        ClassLoaderTemplateResolver resolver = new ClassLoaderTemplateResolver();
        resolver.setPrefix("templates/");
        resolver.setSuffix(".html");
        resolver.setCharacterEncoding("UTF-8");

        SpringTemplateEngine engine = new SpringTemplateEngine();
        engine.setTemplateResolver(resolver);

        renderer = new InertiaThymeleafRenderer(
                engine, new JacksonInertiaResponseHandler(), AssetTags.empty());
    }

    private static InertiaPage page(Map<String, Object> props) {
        return new InertiaPage("Users/Index", props, "/users", "1.0");
    }

    @Test
    void rendersDocumentShellAndPayload() {
        String html = renderer.render(page(Map.of("title", "Users")), CONFIG);

        assertThat(html).contains("<!DOCTYPE html>");
        assertThat(html).contains("<div id=\"app\"></div>");
        assertThat(html).contains("<script type=\"application/json\" data-page=\"app\">");
        assertThat(html).contains("\"component\":\"Users/Index\"");
    }

    @Test
    void usesTitlePropThenFallback() {
        assertThat(renderer.render(page(Map.of("title", "Users")), CONFIG))
                .contains("<title>Users</title>");

        assertThat(renderer.render(page(Map.of()), CONFIG))
                .contains("<title>Fallback Title</title>");
    }

    @Test
    void escapesScriptClosingSequenceInProps() {
        String payload = "</script><script>alert(1)</script>";

        String html = renderer.render(page(Map.of("title", "x", "bio", payload)), CONFIG);

        assertThat(html).doesNotContain("</script><script>alert(1)");
        assertThat(html).contains("\\u003C/script\\u003E");
    }

    @Test
    void escapesHtmlCommentAndTags() {
        String html = renderer.render(page(Map.of("bio", "<!-- <b>bold</b> -->")), CONFIG);

        assertThat(html).doesNotContain("<!--");
        assertThat(html).contains("\\u003C!--");
        assertThat(html).contains("\\u003Cb\\u003E");
    }

    @Test
    void escapesAmpersandAndQuotes() {
        String html = renderer.render(page(Map.of("bio", "a & b \"quoted\"")), CONFIG);

        assertThat(html).contains("\\u0026");
        assertThat(html).contains("\\\"quoted\\\"");
    }

    @Test
    void escapesUnicodeLineSeparators() {
        String html = renderer.render(page(Map.of("bio", "a\u2028b\u2029c")), CONFIG);

        assertThat(html).contains("\\u2028");
        assertThat(html).contains("\\u2029");
        assertThat(html).doesNotContain("\u2028");
    }

    @Test
    void keepsUnicodeTextReadable() {
        String html = renderer.render(page(Map.of("name", "Sürhaj — 日本語")), CONFIG);

        assertThat(html).contains("Sürhaj — 日本語");
    }

    @Test
    void rendersAssetTags() {
        InertiaThymeleafRenderer withAssets = new InertiaThymeleafRenderer(
                engineWithTemplates(),
                new JacksonInertiaResponseHandler(),
                new AssetTags(
                        List.of("/build/app.css"),
                        List.of("/build/app.js"),
                        List.of("/build/chunk.js")));

        String html = withAssets.render(page(Map.of()), CONFIG);

        assertThat(html).contains("<link rel=\"stylesheet\" href=\"/build/app.css\">");
        assertThat(html).contains("<script type=\"module\" src=\"/build/app.js\"></script>");
        assertThat(html).contains("<link rel=\"modulepreload\" href=\"/build/chunk.js\">");
    }

    @Test
    void serializesNestedAndNullProps() {
        Map<String, Object> props = new LinkedHashMap<>();
        props.put("user", null);
        props.put("roles", List.of("admin"));

        String html = renderer.render(page(props), CONFIG);

        assertThat(html).contains("\"user\":null");
        assertThat(html).contains("\"roles\":[\"admin\"]");
    }

    private static SpringTemplateEngine engineWithTemplates() {
        ClassLoaderTemplateResolver resolver = new ClassLoaderTemplateResolver();
        resolver.setPrefix("templates/");
        resolver.setSuffix(".html");
        resolver.setCharacterEncoding("UTF-8");
        SpringTemplateEngine engine = new SpringTemplateEngine();
        engine.setTemplateResolver(resolver);
        return engine;
    }
}
