package io.github.jimmyferiawan.javelin.inertia.spring;

import io.github.jimmyferiawan.javelin.inertia.AssetTags;
import io.github.jimmyferiawan.javelin.inertia.ViteManifest;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

class ViteAssetsTest {

    private static final String JSON = """
            {
              "src/main.ts": {
                "file": "assets/main-abc.js",
                "css": ["assets/main-abc.css"],
                "imports": ["_vendor-xyz.js"]
              },
              "_vendor-xyz.js": {
                "file": "assets/vendor-xyz.js",
                "css": ["assets/vendor-xyz.css"]
              }
            }
            """;

    private static ViteManifest manifest() {
        return ViteManifest.parse(JSON.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void developmentLoadsClientAndEntryFromTheDevServer() {
        ViteAssets assets = ViteAssets.development("http://localhost:5173", "src/main.ts");

        assertThat(assets.version()).isEqualTo("dev");
        assertThat(assets.tags().modules()).containsExactly(
                "http://localhost:5173/@vite/client",
                "http://localhost:5173/src/main.ts");
        assertThat(assets.tags().styles()).isEmpty();
    }

    @Test
    void developmentToleratesATrailingSlash() {
        assertThat(ViteAssets.development("http://localhost:5173/", "src/main.ts").tags().modules())
                .containsExactly(
                        "http://localhost:5173/@vite/client",
                        "http://localhost:5173/src/main.ts");
    }

    @Test
    void productionResolvesEntryCssAndImportedChunks() {
        ViteAssets assets = ViteAssets.production(manifest(), "src/main.ts", "/");

        assertThat(assets.tags().modules()).containsExactly("/assets/main-abc.js");
        assertThat(assets.tags().styles()).containsExactly(
                "/assets/main-abc.css", "/assets/vendor-xyz.css");
        assertThat(assets.tags().preloads()).containsExactly("/assets/vendor-xyz.js");
    }

    @Test
    void productionHonoursABasePath() {
        AssetTags tags = ViteAssets.production(manifest(), "src/main.ts", "/app").tags();

        assertThat(tags.modules()).containsExactly("/app/assets/main-abc.js");
        assertThat(tags.styles()).containsExactly(
                "/app/assets/main-abc.css", "/app/assets/vendor-xyz.css");
    }

    @Test
    void productionUsesManifestHashAsVersion() {
        assertThat(ViteAssets.production(manifest(), "src/main.ts", "/").version())
                .isEqualTo(manifest().version());
    }
}
