# Controllers

A controller method returns one of two types:

| Return type | Meaning |
| --- | --- |
| `InertiaResponse` | Render a page |
| `InertiaLocation` | Send the client somewhere else |

Nothing else is intercepted. A method returning `String`, `ResponseEntity` or a `@ResponseBody`
object behaves exactly as it did before you added the adapter.

## Rendering a page

```java
@Controller
public class UserController {

    private final UserService users;

    UserController(UserService users) {
        this.users = users;
    }

    @GetMapping("/users")
    public InertiaResponse index() {
        return Inertia.render("Users/Index")
            .with("title", "Users")
            .with("users", users.findAll());
    }
}
```

`Inertia.render` takes the component name and returns a builder. Component names are used
verbatim: `Users/Index` maps to `src/pages/Users/Index.vue` because your `resolve` function says
so. The server never validates the name; it has no component registry.

## Props

```java
Inertia.render("Users/Show")
    .with("user", user)
    .with("roles", List.of("admin"))
    .with("deletedAt", null)
    .with("stats", InertiaProps.lazy(() -> statsService.forUser(user)));
```

- Keys are strings; values are anything Jackson can serialize.
- `null` values are kept, not dropped.
- Nested maps, records, collections and arrays all work.
- Only keys you pass explicitly are sent. There is no reflection-based serialization of
  entities, so a JPA association you forgot about cannot leak.

## Status and headers

```java
Inertia.render("Errors/NotFound")
    .status(404)
    .with("title", "Not found")
    .header("X-Trace", traceId);
```

The status applies to both the HTML document and the JSON response.

## Return type with `@RestController`

`@RestController` implies `@ResponseBody`, which the return value handler bypasses for
`InertiaResponse`. It works, but `@Controller` is clearer. Mixing the two in one class is fine.

## Dependency injection

Controllers are ordinary Spring beans. Constructor injection, request-scoped beans, `Principal`,
`@RequestParam`, `@PathVariable`, `@RequestBody` and `HttpSession` all work as usual.

`InertiaFlash` and `InertiaErrors` are static helpers, not beans:

```java
InertiaFlash.flash("success", "Saved");
InertiaFlash.errors(InertiaErrors.of(result));
```

They are static on purpose. A request-scoped bean taken as a controller method parameter is
treated by Spring MVC as a `@ModelAttribute`, which silently constructs an empty instance.

## Shared props for every page

A `@ControllerAdvice` with a `@ModelAttribute` method runs before each handler:

```java
@ControllerAdvice
public class SharedProps {

    @ModelAttribute
    void share(Principal principal) {
        Inertia.share("app", Map.of("name", "Acme"));
        Inertia.share("auth", Map.of("user", principal == null ? null : principal.getName()));
    }
}
```

See [shared props](shared-props.md) for precedence.

## Exception handling

`@ControllerAdvice` and `@ExceptionHandler` work normally. Two things to remember:

- A handler that returns `InertiaResponse` gets the full Inertia treatment.
- A handler that returns something else is left alone.

```java
@ExceptionHandler(UserNotFoundException.class)
public InertiaResponse notFound(UserNotFoundException ex) {
    return Inertia.render("Errors/NotFound")
        .status(404)
        .with("title", "Not found")
        .with("id", ex.id());
}
```

No advice is registered by the library. A library-wide advice would change how unrelated
`@RestController` endpoints report errors, which the adapter promises not to do.

## What the adapter adds to the MVC pipeline

| Bean | Purpose |
| --- | --- |
| `InertiaContextFilter` | Binds the request context, consumes flash and errors, converts mutation redirects to 303 |
| `InertiaReturnValueHandler` | Writes HTML or JSON for the two return types |
| `InertiaThymeleafRenderer` | Renders the root document |

The return value handler is prepended ahead of the built-in handlers through
`WebMvcRegistrations`. `WebMvcConfigurer.addReturnValueHandlers` appends *after* the built-ins,
which lets `RequestResponseBodyMethodProcessor` claim `InertiaResponse` first and answer 406.
