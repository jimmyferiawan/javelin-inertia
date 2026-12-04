package example.react;

import io.github.jimmyferiawan.javelin.inertia.Inertia;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.Map;

/**
 * Props every page receives. A {@code @ModelAttribute} method is the idiomatic place for this.
 */
@ControllerAdvice
public class SharedProps {

    @ModelAttribute
    void share() {
        Inertia.share("app", Map.of("name", "Javelin Inertia React"));
    }
}

