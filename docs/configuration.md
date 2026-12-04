# Configuration

All keys live under `javelin.inertia` and are bound by `InertiaProperties`. Defaults are what you
get with no configuration at all.

| Key | Type | Default | Meaning |
| --- | --- | --- | --- |
| `enabled` | boolean | `true` | Registers the return value handler, the context filter and the renderer. |
| `root-template` | String | `inertia` | Thymeleaf template name, resolved under `templates/`. |
| `default-title` | String | `Javelin Inertia` | `<title>` used when the page has no `title` prop. |
| `version` | String | unset | Explicit asset version. Wins over the manifest hash. |
| `vite.enabled` | boolean | `false` | Enables Vite asset resolution. |
| `vite.dev-server-url` | String | unset | When set, development mode is active and the manifest is ignored. |
| `vite.manifest-path` | String | `classpath:static/.vite/manifest.json` | Manifest location in production. |
| `vite.entry` | String | `src/main.ts` | Manifest key of the entry point. |
| `vite.base` | String | `/` | Public base path prepended to emitted asset files. |

## Examples

Production with hashed assets:

```yaml
javelin:
  inertia:
    default-title: Acme
    vite:
      enabled: true
      entry: src/main.tsx
      base: /app
```

Development against the Vite server:

```yaml
javelin:
  inertia:
    vite:
      dev-server-url: http://localhost:5173
```

`vite.enabled` does not need to be `true` in development: setting `dev-server-url` is enough to
enter development mode.

Pinned asset version, for example when you deploy frontend and backend separately:

```yaml
javelin:
  inertia:
    version: 2026-12-01
```

Disable the whole adapter, for example in a profile that serves only the REST API:

```yaml
javelin:
  inertia:
    enabled: false
```

## Why `vite.enabled` is off by default

Turning it on requires a manifest. An application that serves Inertia JSON but has no frontend
build cannot start otherwise. Opting in keeps both deployments honest: either you have a
manifest and want it, or you have none and do not care.

## Session keys

Flash messages and validation errors are stored under two fixed session attribute names:

| Attribute | Written by | Read by |
| --- | --- | --- |
| `javelin.flash` | `InertiaFlash.flash(...)` | the request filter, as the `flash` prop |
| `javelin.errors` | `InertiaFlash.errors(...)` | the request filter, as the `errors` prop |

They are constants in `InertiaFlash`, not configuration keys, because two applications sharing
one servlet context would corrupt each other's data if they disagreed.
