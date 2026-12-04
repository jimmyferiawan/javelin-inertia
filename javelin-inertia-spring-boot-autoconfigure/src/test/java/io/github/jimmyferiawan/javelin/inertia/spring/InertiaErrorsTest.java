package io.github.jimmyferiawan.javelin.inertia.spring;

import org.junit.jupiter.api.Test;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class InertiaErrorsTest {

    record Address(String city) {
    }

    record Form(String email, List<Address> addresses) {
    }

    @Test
    void mapsFieldsToMessages() {
        Form form = new Form("", List.of());
        BeanPropertyBindingResult result = new BeanPropertyBindingResult(form, "form");
        result.addError(new FieldError("form", "email", "Email is required"));

        assertThat(InertiaErrors.of(result)).containsExactly(Map.entry("email", "Email is required"));
    }

    @Test
    void convertsIndexedPathsToDottedPaths() {
        assertThat(InertiaErrors.path("addresses[0].city")).isEqualTo("addresses.0.city");
        assertThat(InertiaErrors.path("items[10][name]")).isEqualTo("items.10.name");
        assertThat(InertiaErrors.path("email")).isEqualTo("email");
    }

    @Test
    void keepsTheFirstMessagePerField() {
        Form form = new Form("", List.of());
        BeanPropertyBindingResult result = new BeanPropertyBindingResult(form, "form");
        result.addError(new FieldError("form", "email", "first"));
        result.addError(new FieldError("form", "email", "second"));

        assertThat(InertiaErrors.of(result)).containsEntry("email", "first");
    }
}
