# Asset versioning

The page object carries a `version`. When the client's version differs from the server's, the
client reloads the document instead of doing a partial visit, so users do not run yesterday's
JavaScript against today's API.

## Where the version comes from

| Situation | Version |
| --- | --- |
| `javelin.inertia.version` set | that value, always wins |
| Vite enabled, production | first 16 hex characters of the SHA-256 of the manifest bytes |
| Vite enabled, dev server | `dev` |
| Vite disabled | `dev` |

The manifest hash is computed once at startup and cached with the manifest itself.

## Why the manifest and not the page

Hashing the page JSON would change on every request, because `url` changes, and the client would
reload constantly. The manifest changes exactly when your frontend bundle changes, which is the
condition that actually matters.

## What the client does on a mismatch

```
X-Inertia-Version: 5e789566cb2eb23d   (client, stale)
→ 409 Conflict
→ X-Inertia-Location: /users
→ client performs a full document visit
```

The reload is the official client's behaviour. The server only reports the mismatch.

## Pinning a version by hand

Useful when frontend and backend deploy separately, or when you want to force a reload after a
backend-only change:

```yaml
javelin:
  inertia:
    version: 2026-12-01
```

Or per request, from a controller:

```java
Inertia.version(buildTimestamp);
```

`Inertia.version` affects the current request only.

## Development

With `vite.dev-server-url` set, the version is `dev` and never mismatches, so hot reload works
without spurious reloads.

## Testing a mismatch

Send a stale version by hand:

```bash
curl -i -H 'X-Inertia: true' -H 'X-Inertia-Version: stale' http://localhost:8080/users
```

Expect `409` and `X-Inertia-Location`. The library's own protocol test suite asserts this.

## Assets and cache busting

Hashed filenames (`main-Dc0D1ZRF.js`) already make the browser fetch new files. The version is
about the *client in memory*, not the HTTP cache: an already-loaded SPA needs to be told to throw
itself away.
