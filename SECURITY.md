# Security policy

## Reporting a vulnerability

Do not open a public issue. Email the maintainer listed in the POM, or use GitHub's private
vulnerability reporting for this repository.

Include a description, affected versions, and a reproduction. Expect an acknowledgement within a
few days. Please give time for a fix before disclosing.

## Supported versions

| Version | Supported |
| --- | --- |
| 1.0.x | Yes |
| < 1.0 | No |

## Scope

The library handles untrusted data in a few specific places. These are the parts that matter:

### Page props embedded in HTML

Props are serialized to JSON and placed in a `<script type="application/json">` node. The
renderer escapes `<`, `>`, `&`, U+2028 and U+2029 so a prop cannot close the script element or
open an HTML comment. Quotes and backslashes are escaped by Jackson.

Covered by tests with real payloads: `</script><script>alert(1)</script>`, `<!--`, `<script>`,
quotes and Unicode line separators.

The template uses `th:utext` for that one node and nothing else. If you write your own root
template, keep it that way.

### Shared props

Shared props are serialized into the page and visible in the browser. Never share a password
hash, a token, a `UserDetails` object or an internal identifier you would not put in a response
body. The adapter cannot detect this for you; it sends exactly what you pass to `Inertia.share`.

There is no reflection-based serialization of entities, so an association you did not ask for
cannot leak.

### Request headers

`X-Inertia-Partial-Component`, `X-Inertia-Partial-Data`, `X-Inertia-Partial-Except`,
`X-Inertia-Reset` and `X-Inertia-Error-Bag` are read and split on commas. They select props by
name; they cannot address anything you did not put in the props map. A malformed value is treated
as absent.

`X-Inertia-Version` is compared, never evaluated.

### Redirects

`Inertia.location(url)` sends the URL back to the client. If the URL comes from a request
parameter, validate it: an attacker could use it to send users to another site. The adapter does
not validate the destination, because only your application knows which destinations are
legitimate.

Same-origin redirects via `RedirectView` keep normal Spring MVC behaviour.

### Sessions

Two session attribute names are used: `javelin.flash` and `javelin.errors`. Both are read and
removed on the request that consumes them. Nothing else in the session is touched, so Spring
Security's session handling is unaffected.

Session ids in URLs are disabled in the examples. In your application:

```yaml
server:
  servlet:
    session:
      tracking-modes: cookie
```

### CSRF

The adapter does not change your CSRF configuration. If your client posts through Inertia, it
needs a readable token cookie:

```java
http.csrf(csrf -> csrf.csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse()));
```

## Not a vulnerability

- A component name that does not exist on the client. The server has no component registry.
- `Inertia.location` sending users off-site when you pass a user-controlled URL. Validate it.
- Data you shared that you did not want public.
