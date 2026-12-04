# Redirects

Two different things are called "redirect" in an Inertia application, and they behave
differently on the client.

| Server sends | Client does |
| --- | --- |
| `302`/`303` + `Location: /users` | Follows it as an Inertia visit. The page component renders inside the SPA. |
| `409` + `X-Inertia-Location: /login` | Leaves the SPA and performs a full document load. |

## After a mutation: 303

Return a normal `RedirectView` (or `"redirect:/users"`). The adapter converts a `302` on a non-GET
request into `303 See Other`:

```java
@PostMapping("/users")
public Object store(@Valid @RequestBody UserForm form, BindingResult result) {
    if (result.hasErrors()) {
        InertiaFlash.errors(InertiaErrors.of(result));
        return new RedirectView("/users/create");
    }
    users.create(form);
    return new RedirectView("/users");
}
```

Why 303: after a `POST`, the browser must re-issue the follow-up request as `GET`. Without it,
some clients repeat the `POST` to the redirect target.

The conversion happens inside `sendRedirect`, because the response is already committed by the
time the filter regains control.

## After a GET: 302

Unchanged. A `GET` that redirects keeps its `302`, and the client follows it as an Inertia visit.

## Leaving the application: `Inertia.location`

When the destination is not an Inertia page — an external identity provider, another
subdomain, a static download — the client cannot render it. Say so explicitly:

```java
@GetMapping("/docs")
public InertiaLocation docs() {
    return Inertia.location("https://docs.example.com");
}
```

| Request | Response |
| --- | --- |
| Inertia request | `409`, `X-Inertia-Location: <url>`, empty body |
| Normal browser request | `302`, `Location: <url>` |

`InertiaLocation` is a separate type, not an `InertiaResponse`, so `.with(...)` on it is a compile
error rather than a silent no-op.

## Login redirects

Leave Spring Security's `302` alone. The login page is an Inertia page, so the client follows the
redirect inside the SPA and renders it. A `409` here would throw away the whole application state
for no benefit.

Use `Inertia.location` only when the login happens somewhere else entirely. See
[authentication](authentication.md).

## Version mismatch

Not something you write by hand: when the client sends an `X-Inertia-Version` that differs from
the server's, the response is `409` with `X-Inertia-Location` set to the current URL, and the
client reloads. See [asset versioning](asset-versioning.md).

## Summary

```java
return new RedirectView("/users");        // 303 after POST, 302 after GET
return Inertia.location("https://...");   // 409 for Inertia, 302 otherwise
```
