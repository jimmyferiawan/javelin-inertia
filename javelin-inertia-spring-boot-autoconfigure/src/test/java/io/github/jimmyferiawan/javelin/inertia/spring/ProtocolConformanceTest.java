package io.github.jimmyferiawan.javelin.inertia.spring;

import io.github.jimmyferiawan.javelin.inertia.InertiaHeaders;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Asserts the response matrix from the specification. This is the highest-value suite: it is what
 * proves the server follows the official protocol.
 */
@SpringBootTest(classes = TestApplication.class)
@AutoConfigureMockMvc
@Import(RendererConfig.class)
class ProtocolConformanceTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void initialRequestReturnsHtml() throws Exception {
        mvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(header().string("Vary", InertiaHeaders.INERTIA))
                .andExpect(content().contentType("text/html;charset=UTF-8"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Users/Index")));
    }

    @Test
    void inertiaRequestReturnsJson() throws Exception {
        mvc.perform(get("/users").header(InertiaHeaders.INERTIA, "true"))
                .andExpect(status().isOk())
                .andExpect(header().string(InertiaHeaders.INERTIA, "true"))
                .andExpect(header().string("Vary", InertiaHeaders.INERTIA))
                .andExpect(content().contentType("application/json;charset=UTF-8"))
                .andExpect(jsonPath("$.component").value("Users/Index"))
                .andExpect(jsonPath("$.url").value("/users"))
                .andExpect(jsonPath("$.props.title").value("Users"))
                .andExpect(jsonPath("$.props.app").value("shared"));
    }

    @Test
    void jsonResponseOmitsLazyPropsOnInitialLoad() throws Exception {
        mvc.perform(get("/users").header(InertiaHeaders.INERTIA, "true"))
                .andExpect(jsonPath("$.props.stats").doesNotExist());
    }

    @Test
    void partialReloadReturnsOnlyRequestedProps() throws Exception {
        mvc.perform(get("/users")
                        .header(InertiaHeaders.INERTIA, "true")
                        .header(InertiaHeaders.PARTIAL_COMPONENT, "Users/Index")
                        .header(InertiaHeaders.PARTIAL_DATA, "stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.props.stats").value("computed"))
                .andExpect(jsonPath("$.props.title").doesNotExist());
    }

    @Test
    void partialReloadForAnotherComponentReturnsFullPage() throws Exception {
        mvc.perform(get("/users")
                        .header(InertiaHeaders.INERTIA, "true")
                        .header(InertiaHeaders.PARTIAL_COMPONENT, "Other/Page")
                        .header(InertiaHeaders.PARTIAL_DATA, "stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.props.title").value("Users"));
    }

    @Test
    void versionMismatchReturns409WithLocation() throws Exception {
        mvc.perform(get("/users")
                        .header(InertiaHeaders.INERTIA, "true")
                        .header(InertiaHeaders.VERSION, "stale"))
                .andExpect(status().isConflict())
                .andExpect(header().string(InertiaHeaders.LOCATION, "/users"))
                .andExpect(header().string("Vary", InertiaHeaders.INERTIA));
    }

    @Test
    void matchingVersionIsAccepted() throws Exception {
        mvc.perform(get("/users")
                        .header(InertiaHeaders.INERTIA, "true")
                        .header(InertiaHeaders.VERSION, "dev"))
                .andExpect(status().isOk());
    }

    @Test
    void locationOnInertiaRequestReturns409() throws Exception {
        mvc.perform(get("/away").header(InertiaHeaders.INERTIA, "true"))
                .andExpect(status().isConflict())
                .andExpect(header().string(InertiaHeaders.LOCATION, "https://example.com/login"));
    }

    @Test
    void locationOnNormalRequestRedirects() throws Exception {
        mvc.perform(get("/away"))
                .andExpect(status().isFound())
                .andExpect(header().string("Location", "https://example.com/login"));
    }

    @Test
    void customStatusIsPreserved() throws Exception {
        mvc.perform(get("/users/created").header(InertiaHeaders.INERTIA, "true"))
                .andExpect(status().isCreated());
    }

    @Test
    void redirectAfterPostBecomes303() throws Exception {
        mvc.perform(post("/users"))
                .andExpect(status().isSeeOther())
                .andExpect(header().string("Location", "/users"));
    }

    @Test
    void unrelatedControllersAreUntouched() throws Exception {
        MvcResult result = mvc.perform(get("/plain"))
                .andExpect(status().isOk())
                .andReturn();

        assertThat(result.getResponse().getContentAsString()).isEqualTo("plain");
        assertThat(result.getResponse().getHeader(InertiaHeaders.INERTIA)).isNull();
    }

    @Test
    void contextIsClearedAfterTheRequest() throws Exception {
        mvc.perform(get("/users").header(InertiaHeaders.INERTIA, "true"))
                .andExpect(status().isOk());

        assertThat(io.github.jimmyferiawan.javelin.inertia.InertiaContextHolder.currentOrNull())
                .isNull();
    }
}
