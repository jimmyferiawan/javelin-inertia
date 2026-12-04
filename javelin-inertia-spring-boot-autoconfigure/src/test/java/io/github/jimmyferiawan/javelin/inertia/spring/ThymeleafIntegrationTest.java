package io.github.jimmyferiawan.javelin.inertia.spring;

import io.github.jimmyferiawan.javelin.inertia.InertiaHeaders;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * End-to-end: initial request through the real Thymeleaf renderer and the real template.
 */
@SpringBootTest(classes = TestApplication.class)
@AutoConfigureMockMvc
class ThymeleafIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void initialRequestRendersTheRealDocument() throws Exception {
        MvcResult result = mvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andReturn();

        String html = result.getResponse().getContentAsString();
        assertThat(html).contains("<div id=\"app\"></div>");
        assertThat(html).contains("<script type=\"application/json\" data-page=\"app\">");
        assertThat(html).contains("\"component\":\"Users/Index\"");
    }

    @Test
    void propsCannotEscapeTheScriptElement() throws Exception {
        MvcResult result = mvc.perform(get("/xss"))
                .andExpect(status().isOk())
                .andReturn();

        String html = result.getResponse().getContentAsString();
        assertThat(html).doesNotContain("<script>alert(1)</script>");
        assertThat(html).doesNotContain("<!--");
        assertThat(html).contains("\\u003C/script\\u003E");
        assertThat(html).contains("\\u003Cscript\\u003Ealert");
    }

    @Test
    void jsonRequestsStillWorkWithoutHtmlRendering() throws Exception {
        MvcResult result = mvc.perform(get("/users").header(InertiaHeaders.INERTIA, "true"))
                .andExpect(status().isOk())
                .andReturn();

        assertThat(result.getResponse().getContentAsString())
                .startsWith("{\"component\":\"Users/Index\"");
    }
}
