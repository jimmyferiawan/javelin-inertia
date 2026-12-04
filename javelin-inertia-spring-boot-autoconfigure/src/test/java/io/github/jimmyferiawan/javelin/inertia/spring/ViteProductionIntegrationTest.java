package io.github.jimmyferiawan.javelin.inertia.spring;

import io.github.jimmyferiawan.javelin.inertia.InertiaHeaders;
import io.github.jimmyferiawan.javelin.inertia.ViteManifest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Production asset resolution against the manifest in the test resources.
 */
@SpringBootTest(classes = TestApplication.class, properties = "javelin.inertia.vite.enabled=true")
@AutoConfigureMockMvc
class ViteProductionIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void versionComesFromTheManifest() throws Exception {
        String expected = ViteManifest.load(
                "classpath:static/.vite/manifest.json", getClass().getClassLoader()).version();

        mvc.perform(get("/users").header(InertiaHeaders.INERTIA, "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.version").value(expected));
    }

    @Test
    void htmlLoadsTheResolvedAssets() throws Exception {
        MvcResult result = mvc.perform(get("/users")).andExpect(status().isOk()).andReturn();

        String html = result.getResponse().getContentAsString();
        assertThat(html).contains("<script type=\"module\" src=\"/assets/main-abc.js\">");
        assertThat(html).contains("<link rel=\"stylesheet\" href=\"/assets/main-abc.css\">");
        assertThat(html).contains("<link rel=\"stylesheet\" href=\"/assets/vendor-xyz.css\">");
        assertThat(html).contains("<link rel=\"modulepreload\" href=\"/assets/vendor-xyz.js\">");
    }

    @Test
    void staleClientVersionIsRejected() throws Exception {
        mvc.perform(get("/users")
                        .header(InertiaHeaders.INERTIA, "true")
                        .header(InertiaHeaders.VERSION, "dev"))
                .andExpect(status().isConflict())
                .andExpect(result -> assertThat(
                        result.getResponse().getHeader(InertiaHeaders.LOCATION)).isEqualTo("/users"));
    }
}
