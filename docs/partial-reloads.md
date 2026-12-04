# Partial reloads

A partial reload asks the server for one page with only some of its props. The component stays
mounted; only the data changes. This is how a "refresh" button or a poll avoids re-sending an
expensive list it already has.

The client sends:

```
X-Inertia: true
X-Inertia-Partial-Component: Users/Index
X-Inertia-Partial-Data: stats
```

## Prop kinds

| Factory | Initial load | Partial reload asking for it | Partial-except | Always sent |
| --- | --- | --- | --- | --- |
| `.with("k", value)` | yes | only if listed | unless listed | — |
| `InertiaProps.lazy(...)` | no | yes | yes | no |
| `InertiaProps.optional(...)` | no | yes | no | no |
| `InertiaProps.always(value)` | yes | yes | yes | yes |

```java
Inertia.render("Users/Index")
    .with("users", users.findAll())                       // eager
    .with("stats", InertiaProps.lazy(() -> stats()))      // only when asked
    .with("filters", InertiaProps.optional(() -> filters())) // skipped on partial-except
    .with("flash", InertiaProps.always(flashData));       // never dropped
```

## Suppliers are not called when filtered

This is the point of lazy props, and it is tested: a supplier for a prop that is filtered out is
never invoked. You can safely put a database query in there.

```java
Inertia.render("Users/Index")
    .with("report", InertiaProps.lazy(() -> reportingService.buildReport()));
// report() is not called on the initial load, nor on a partial reload that does not ask for it
```

## Component must match

`X-Inertia-Partial-Component` must name the component being rendered. If it names a different
one, the server returns the full page and ignores the partial headers:

```
X-Inertia-Partial-Component: Other/Page
→ 200 with every prop, as if no partial headers were sent
```

The client does this when it navigates to a different component, so the behaviour keeps the two
sides consistent without a special case.

## From the client

Vue:

```js
import { router } from '@inertiajs/vue3'

router.reload({ only: ['stats'] })
router.reload({ except: ['users'] })
```

React:

```js
import { router } from '@inertiajs/react'

router.reload({ only: ['stats'] })
```

## Merging and resetting

`X-Inertia-Reset` is parsed and available on `InertiaRequest.reset()`. Merge behaviour for
paginated data (`mergeProps`, `matchPropsOn`, infinite scroll) is not implemented in this version
— see [known limitations](troubleshooting.md#known-limitations).
