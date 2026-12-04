package io.github.jimmyferiawan.javelin.inertia;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ViteManifestTest {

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
    void readsEntryRecord() {
        ViteManifest.Entry entry = manifest().entry("src/main.ts");

        assertThat(entry.file()).isEqualTo("assets/main-abc.js");
        assertThat(entry.css()).containsExactly("assets/main-abc.css");
        assertThat(entry.imports()).containsExactly("_vendor-xyz.js");
    }

    @Test
    void derivesStableVersionFromContent() {
        assertThat(manifest().version())
                .isEqualTo(manifest().version())
                .hasSize(16);
    }

    @Test
    void versionChangesWithContent() {
        ViteManifest changed = ViteManifest.parse(
                JSON.replace("main-abc.js", "main-def.js").getBytes(StandardCharsets.UTF_8));

        assertThat(changed.version()).isNotEqualTo(manifest().version());
    }

    @Test
    void resolvesImportsTransitively() {
        assertThat(manifest().closure("src/main.ts"))
                .containsExactly("src/main.ts", "_vendor-xyz.js");
    }

    @Test
    void failsWithAUsefulMessageWhenEntryIsMissing() {
        assertThatThrownBy(() -> manifest().entry("src/other.ts"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("no entry 'src/other.ts'")
                .hasMessageContaining("src/main.ts");
    }

    @Test
    void failsWhenManifestIsMissing() {
        assertThatThrownBy(() -> ViteManifest.load(
                "classpath:static/.vite/absent.json", getClass().getClassLoader()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("not found");
    }
}
