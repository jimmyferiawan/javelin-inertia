package example.react;

import io.github.jimmyferiawan.javelin.inertia.Inertia;
import io.github.jimmyferiawan.javelin.inertia.InertiaResponse;
import io.github.jimmyferiawan.javelin.inertia.spring.InertiaErrors;
import io.github.jimmyferiawan.javelin.inertia.spring.InertiaFlash;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.view.RedirectView;

@Controller
public class UserController {

    private final UserRepository users;

    UserController(UserRepository users) {
        this.users = users;
    }

    @GetMapping("/")
    public InertiaResponse dashboard() {
        return Inertia.render("Dashboard")
                .with("title", "Dashboard")
                .with("userCount", users.findAll().size());
    }

    @GetMapping("/users")
    public InertiaResponse index(@RequestParam(defaultValue = "1") int page) {
        return Inertia.render("Users/Index")
                .with("title", "Users")
                .with("users", users.page(Math.max(1, page), 3));
    }

    @GetMapping("/users/create")
    public InertiaResponse create() {
        return Inertia.render("Users/Form")
                .with("title", "New user")
                .with("user", null)
                .with("action", "/users");
    }

    @PostMapping("/users")
    public Object store(@Valid @RequestBody UserForm form, BindingResult result) {
        if (result.hasErrors()) {
            InertiaFlash.errors(InertiaErrors.of(result));
            return new RedirectView("/users/create");
        }
        User created = users.create(form.getName(), form.getEmail());
        InertiaFlash.flash("success", "User " + created.name() + " created");
        return new RedirectView("/users");
    }

    @GetMapping("/users/{id}")
    public InertiaResponse show(@PathVariable long id) {
        return users.find(id)
                .map(user -> Inertia.render("Users/Show")
                        .with("title", user.name())
                        .with("user", user))
                .orElseGet(() -> notFound(id));
    }

    @GetMapping("/users/{id}/edit")
    public InertiaResponse edit(@PathVariable long id) {
        return users.find(id)
                .map(user -> Inertia.render("Users/Form")
                        .with("title", "Edit " + user.name())
                        .with("user", user)
                        .with("action", "/users/" + id))
                .orElseGet(() -> notFound(id));
    }

    @PutMapping("/users/{id}")
    public Object update(@PathVariable long id,
                         @Valid @RequestBody UserForm form,
                         BindingResult result) {
        if (result.hasErrors()) {
            InertiaFlash.errors(InertiaErrors.of(result));
            return new RedirectView("/users/" + id + "/edit");
        }
        users.update(id, form.getName(), form.getEmail());
        InertiaFlash.flash("success", "User updated");
        return new RedirectView("/users");
    }

    @DeleteMapping("/users/{id}")
    public RedirectView destroy(@PathVariable long id) {
        users.delete(id);
        InertiaFlash.flash("success", "User deleted");
        return new RedirectView("/users");
    }

    private static InertiaResponse notFound(long id) {
        return Inertia.render("Errors/NotFound")
                .status(404)
                .with("title", "User not found")
                .with("id", id);
    }
}
