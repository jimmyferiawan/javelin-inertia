package example.react;

import io.github.jimmyferiawan.javelin.inertia.InertiaHeaders;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.annotation.DirtiesContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Proves the example works against the library: HTML, JSON, validation, flash and CRUD.
 *
 * <p>The user store is in-memory and shared, so each test gets a fresh context.</p>
 */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class ExampleFlowTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void initialRequestRendersHtmlWithTheBuiltAssets() throws Exception {
        MvcResult result = mvc.perform(get("/users")).andExpect(status().isOk()).andReturn();

        String html = result.getResponse().getContentAsString();
        assertThat(html).contains("<div id=\"app\"></div>");
        assertThat(html).contains("\"component\":\"Users/Index\"");
        assertThat(html).contains("<title>Users</title>");
    }

    @Test
    void jsonNavigationReturnsThePage() throws Exception {
        mvc.perform(get("/users").header(InertiaHeaders.INERTIA, "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.component").value("Users/Index"))
                .andExpect(jsonPath("$.props.app.name").value("Javelin Inertia React"))
                .andExpect(jsonPath("$.props.users.data.length()").value(3))
                .andExpect(jsonPath("$.props.users.lastPage").value(2));
    }

    @Test
    void paginationWorks() throws Exception {
        mvc.perform(get("/users?page=2").header(InertiaHeaders.INERTIA, "true"))
                .andExpect(jsonPath("$.props.users.data.length()").value(2))
                .andExpect(jsonPath("$.props.users.page").value(2));
    }

    @Test
    void unknownUserReturns404() throws Exception {
        mvc.perform(get("/users/999").header(InertiaHeaders.INERTIA, "true"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.component").value("Errors/NotFound"));
    }

    @Test
    void invalidSubmissionRedirectsAndKeepsErrors() throws Exception {
        MockHttpSession session = new MockHttpSession();

        mvc.perform(post("/users").session(session)
                        .contentType("application/json").content("{\"name\":\"\",\"email\":\"nope\"}"))
                .andExpect(status().isSeeOther());

        mvc.perform(get("/users/create").session(session)
                        .header(InertiaHeaders.INERTIA, "true"))
                .andExpect(jsonPath("$.props.errors.name").value("Name is required"))
                .andExpect(jsonPath("$.props.errors.email").value("Email must be a valid address"));
    }

    @Test
    void validSubmissionCreatesAndFlashes() throws Exception {
        MockHttpSession session = new MockHttpSession();

        mvc.perform(post("/users").session(session)
                        .contentType("application/json").content("{\"name\":\"Katherine Johnson\",\"email\":\"katherine@example.com\"}"))
                .andExpect(status().isSeeOther());

        mvc.perform(get("/users").session(session).header(InertiaHeaders.INERTIA, "true"))
                .andExpect(jsonPath("$.props.flash.success").value("User Katherine Johnson created"))
                .andExpect(jsonPath("$.props.users.total").value(6));
    }

    @Test
    void deleteRedirectsAndFlashes() throws Exception {
        MockHttpSession session = new MockHttpSession();

        mvc.perform(delete("/users/1").session(session)).andExpect(status().isSeeOther());

        mvc.perform(get("/users").session(session).header(InertiaHeaders.INERTIA, "true"))
                .andExpect(jsonPath("$.props.flash.success").value("User deleted"));
    }

    @Test
    void sessionIdsNeverAppearInUrls() throws Exception {
        MockHttpSession session = new MockHttpSession();

        mvc.perform(post("/users").session(session)
                        .contentType("application/json").content("{\"name\":\"X\",\"email\":\"x@example.com\"}"))
                .andExpect(status().isSeeOther());

        MvcResult result = mvc.perform(get("/users/create").session(session)
                        .header(InertiaHeaders.INERTIA, "true"))
                .andExpect(status().isOk())
                .andReturn();

        assertThat(result.getResponse().getContentAsString()).doesNotContain("jsessionid");
    }
}



