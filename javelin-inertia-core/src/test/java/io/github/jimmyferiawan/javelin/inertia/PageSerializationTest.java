package io.github.jimmyferiawan.javelin.inertia;

import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class PageSerializationTest {

    private final InertiaResponseHandler handler = new JacksonInertiaResponseHandler();

    @Test
    void serializesPageInProtocolOrder() {
        Map<String, Object> props = new LinkedHashMap<>();
        props.put("users", List.of());
        props.put("title", "Users");

        InertiaPage page = new InertiaPage("Users/Index", props, "/users", "1.0.0");

        assertThat(handler.toJson(page)).isEqualTo(
                "{\"component\":\"Users/Index\",\"props\":{\"users\":[],\"title\":\"Users\"},"
                        + "\"url\":\"/users\",\"version\":\"1.0.0\"}");
    }

    @Test
    void serializesNullProps() {
        Map<String, Object> props = new LinkedHashMap<>();
        props.put("user", null);

        InertiaPage page = new InertiaPage("Users/Index", props, "/users", "1");

        assertThat(handler.toJson(page)).isEqualTo(
                "{\"component\":\"Users/Index\",\"props\":{\"user\":null},\"url\":\"/users\",\"version\":\"1\"}");
    }

    @Test
    void serializesNestedObjectsAndCollections() {
        Map<String, Object> user = new LinkedHashMap<>();
        user.put("id", 1);
        user.put("roles", List.of("admin", "user"));

        Map<String, Object> props = new LinkedHashMap<>();
        props.put("user", user);

        InertiaPage page = new InertiaPage("Users/Show", props, "/users/1", "1");

        assertThat(handler.toJson(page)).isEqualTo(
                "{\"component\":\"Users/Show\",\"props\":{\"user\":{\"id\":1,\"roles\":[\"admin\",\"user\"]}},"
                        + "\"url\":\"/users/1\",\"version\":\"1\"}");
    }

    @Test
    void serializesUnicodeAndQuotes() {
        Map<String, Object> props = new LinkedHashMap<>();
        props.put("name", "Ünïcödé \"quoted\"");

        InertiaPage page = new InertiaPage("Users/Index", props, "/users", "1");

        assertThat(handler.toJson(page)).contains("Ünïcödé \\\"quoted\\\"");
    }
}
