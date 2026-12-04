package io.github.jimmyferiawan.javelin.inertia;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Objects;

/**
 * Default {@link InertiaResponseHandler} backed by Jackson.
 */
public final class JacksonInertiaResponseHandler implements InertiaResponseHandler {

    private final ObjectMapper mapper;

    public JacksonInertiaResponseHandler() {
        this(new ObjectMapper());
    }

    public JacksonInertiaResponseHandler(ObjectMapper mapper) {
        this.mapper = Objects.requireNonNull(mapper, "mapper");
    }

    @Override
    public String toJson(InertiaPage page) {
        Objects.requireNonNull(page, "page");
        try {
            return mapper.writeValueAsString(page);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException(
                    "Failed to serialize Inertia page for component " + page.getComponent(), ex);
        }
    }
}
