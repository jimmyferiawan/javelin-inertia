package io.github.jimmyferiawan.javelin.inertia.spring;

import io.github.jimmyferiawan.javelin.inertia.InertiaHeaders;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Flash data and validation errors survive one redirect and are then gone.
 */
@SpringBootTest(classes = TestApplication.class)
@AutoConfigureMockMvc
class FlashAndErrorsTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void flashSurvivesTheRedirectAndIsConsumedOnce() throws Exception {
        MockHttpSession session = new MockHttpSession();

        mvc.perform(post("/flash").session(session)).andExpect(status().isSeeOther());

        mvc.perform(get("/users").session(session).header(InertiaHeaders.INERTIA, "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.props.flash.success").value("User saved"));

        mvc.perform(get("/users").session(session).header(InertiaHeaders.INERTIA, "true"))
                .andExpect(jsonPath("$.props.flash").doesNotExist());
    }

    @Test
    void errorsSurviveTheRedirectAndAreConsumedOnce() throws Exception {
        MockHttpSession session = new MockHttpSession();

        mvc.perform(post("/invalid").session(session)).andExpect(status().isSeeOther());

        mvc.perform(get("/users").session(session).header(InertiaHeaders.INERTIA, "true"))
                .andExpect(jsonPath("$.props.errors.email").value("Email is required"));

        mvc.perform(get("/users").session(session).header(InertiaHeaders.INERTIA, "true"))
                .andExpect(jsonPath("$.props.errors.email").doesNotExist());
    }

    @Test
    void errorsIsAlwaysPresentAsAnObject() throws Exception {
        mvc.perform(get("/users").header(InertiaHeaders.INERTIA, "true"))
                .andExpect(jsonPath("$.props.errors").isMap());
    }

    @Test
    void errorBagNestsTheErrors() throws Exception {
        MockHttpSession session = new MockHttpSession();
        mvc.perform(post("/invalid").session(session)).andExpect(status().isSeeOther());

        mvc.perform(get("/users")
                        .session(session)
                        .header(InertiaHeaders.INERTIA, "true")
                        .header(InertiaHeaders.ERROR_BAG, "login"))
                .andExpect(jsonPath("$.props.errors.login.email").value("Email is required"));
    }
}
