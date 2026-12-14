package io.github.jimmyferiawan.javelin.inertia.spring;

import io.github.jimmyferiawan.javelin.inertia.Inertia;
import io.github.jimmyferiawan.javelin.inertia.InertiaLocation;
import io.github.jimmyferiawan.javelin.inertia.InertiaProps;
import io.github.jimmyferiawan.javelin.inertia.InertiaResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.view.RedirectView;

import java.util.Map;

@RestController
public class TestController {

    @GetMapping("/users")
    public InertiaResponse users() {
        Inertia.share("app", "shared");
        return Inertia.render("Users/Index")
                .with("users", "all")
                .with("title", "Users")
                .with("stats", InertiaProps.lazy(() -> "computed"));
    }

    @GetMapping("/users/created")
    public InertiaResponse created() {
        return Inertia.render("Users/Show").status(HttpStatus.CREATED.value());
    }

    @GetMapping("/away")
    public InertiaLocation away() {
        return Inertia.location("https://example.com/login");
    }

    @GetMapping("/boom")
    public InertiaResponse boom() {
        throw new IllegalStateException("boom");
    }

    @GetMapping("/plain")
    public String plain() {
        return "plain";
    }

    @GetMapping("/xss")
    public InertiaResponse xss() {
        return Inertia.render("Users/Show")
                .with("title", "<script>alert('title')</script>")
                .with("bio", "</script><script>alert(1)</script><!-- & \"x\"");
    }

    @PostMapping("/users")
    public RedirectView create() {
        return new RedirectView("/users");
    }

    @PostMapping("/flash")
    public RedirectView flash() {
        InertiaFlash.flash("success", "User saved");
        return new RedirectView("/users");
    }

    @PostMapping("/invalid")
    public RedirectView invalid() {
        InertiaFlash.errors(Map.of("email", "Email is required"));
        return new RedirectView("/users");
    }
}
