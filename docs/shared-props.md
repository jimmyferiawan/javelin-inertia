# Shared props

Shared props appear on every page of a request. Use them for data every layout needs: the
application name, the authenticated user, the current locale.

```java
Inertia.share("app", Map.of("name", "Acme"));
Inertia.share("auth", Map.of("user", "ada@example.com"));
```

`Inertia.share` needs the current request, so it must run while handling one. Calling it outside
a request throws `IllegalStateException` with a message saying so.

## Where to call it

A `@ControllerAdvice` with `@ModelAttribute` is the idiomatic place, because it runs before every
handler:

```java
@ControllerAdvice
public class SharedProps {

    @ModelAttribute
    void share(Principal principal) {
        Inertia.share("app", Map.of("name", "Acme"));
        if (principal != null) {
            Inertia.share("auth", Map.of("user", principal.getName()));
        }
    }
}
```

A filter or interceptor works too, as long as it runs before the controller and after
`InertiaContextFilter`.

## Precedence

When the same key exists in more than one place, the most specific wins:

1. Page props passed to `.with(...)` on the response
2. Shared props registered during this request
3. Nothing else — there is no global store that outlives a request

```java
Inertia.share("title", "shared");

return Inertia.render("Users/Index").with("title", "Users");
// props.title is "Users"
```

The rationale: a controller rendering a specific page is the most specific intent available, so
it must be able to override anything set by shared plumbing.

## Request isolation

Shared props are stored per request, in a `ThreadLocal` that the request filter clears in a
`finally` block. A prop registered while handling one request never appears on another, even on
a pooled thread that handles both.

This is covered by a test: two sequential requests on one thread see independent shared props.

## Lazy shared props

Shared props accept the same prop factories as page props:

```java
Inertia.share("notifications", InertiaProps.lazy(() -> notificationService.unread(principal)));
```

The supplier is not called unless a partial reload asks for `notifications`. This is how you keep
an expensive layout widget out of the initial page load.

## Built-in shared props

The adapter always shares two keys:

| Key | When |
| --- | --- |
| `errors` | Always, as an object. Empty `{}` when there are no validation errors. |
| `flash` | Only when there is flash data for this request. |

```json
{
  "props": {
    "errors": { "email": "Email is required" },
    "flash": { "success": "User saved" }
  }
}
```

Your own shared props cannot collide with them by accident: if you share a key named `errors` or
`flash`, your value wins, because a later `share` call replaces the earlier one. That is rarely
what you want — pick another name.

See [validation](validation.md) for the shape of `errors`.
