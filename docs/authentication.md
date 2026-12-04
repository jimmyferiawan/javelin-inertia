# Authentication

The adapter does not add a security filter and does not replace Spring Security's entry points.
You keep your configuration; the adapter makes sure a redirect is something the Inertia client can
follow.

## Sharing the authenticated user

```java
@ControllerAdvice
public class SharedProps {

    @ModelAttribute
    void share(Principal principal) {
        if (principal != null) {
            Inertia.share("auth", Map.of(
                "user", principal.getName(),
                "roles", authorities(principal)));
        }
    }
}
```

Keep the shared value small and public. Never share the `UserDetails` object, the password hash,
or a token: shared props are serialized into the page and visible in the browser.

## Redirects to the login page

Spring Security's default entry point sends `302 Location: /login`. The Inertia client follows
that as a normal Inertia visit, so a login page built with Inertia renders without a full reload.
Leave the default in place:

```java
http.exceptionHandling(e -> e.authenticationEntryPoint(
        new LoginUrlAuthenticationEntryPoint("/login")));
```

Use `Inertia.location(...)` only when the destination is not an Inertia page — an external SSO
provider, another subdomain, a static file. That returns `409` with `X-Inertia-Location`, which
tells the client to do a full document visit:

```java
@GetMapping("/login/sso")
public InertiaLocation sso() {
    return Inertia.location("https://sso.example.com/authorize?client_id=...");
}
```

## CSRF

Inertia posts through `axios`, which sends the token from the `XSRF-TOKEN` cookie as
`X-XSRF-TOKEN`. That requires the cookie to be readable by JavaScript:

```java
http.csrf(csrf -> csrf.csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse()));
```

The adapter does not change your CSRF configuration. If you keep the default
`HttpSessionCsrfTokenRepository`, posts fail with `403` and there is no cookie for the client to
read. That is a configuration choice, not a bug in the adapter.

For tests, `@AutoConfigureMockMvc` with `spring-security-test` and `csrf()` post-processors is
enough.

## Forbidden responses

A `403` is a normal response. Return a page with that status:

```java
return Inertia.render("Errors/Forbidden").status(403).with("title", "Forbidden");
```

An authorization failure thrown from a method and mapped by `@ExceptionHandler` works the same
way. Do not redirect: the user is authenticated, they simply may not see that page.

## Session-based authentication

Tested with servlet sessions. Nothing in the adapter touches the session except the two one-shot
attribute names used for flash and errors, so Spring Security's session fixation protection and
`SessionRegistry` are unaffected.

## Checklist

- [ ] `@ControllerAdvice` shares a minimal `auth` prop
- [ ] Login page is itself an Inertia page
- [ ] `Inertia.location` used only for destinations outside the app
- [ ] `CookieCsrfTokenRepository.withHttpOnlyFalse()` when posting from the client
- [ ] No tokens, hashes or `UserDetails` in shared props
