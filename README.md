# Javelin Inertia

Inertia.js server adapter for Spring Boot. Build a single-page application with Vue 3 or React
without writing a REST API for page rendering: your controllers return pages, the adapter turns
them into JSON for navigation and into a Thymeleaf-rendered HTML document for the first load.

```java
@GetMapping("/users")
public InertiaResponse index() {
    return Inertia.render("Users/Index")
        .with("users", userService.findAll())
        .with("title", "User Management");
}
```

```vue
<script setup>
defineProps({ users: Array, title: String })
</script>

<template>
  <h1>{{ title }}</h1>
  <div v-for="user in users" :key="user.id">{{ user.name }}</div>
</template>
```

The same backend works with Vue and React, because it speaks the
[official Inertia protocol](https://inertiajs.com/the-protocol) and nothing else.

## Features

- Fluent Java API: `Inertia.render(...).with(...).status(...)`
- Initial HTML document rendered by Thymeleaf; JSON for every navigation after that
- Vue 3 and React through the official `@inertiajs/*` packages, no custom router
- Shared props, lazy props, optional props, always-included props
- Partial reloads, version mismatch handling, external location redirects
- Flash messages and validation errors that survive one redirect
- Vite development server and production manifest, with asset versioning
- Spring MVC, Spring Security, servlet sessions, `@ControllerAdvice`
- No npm package to install and no protocol of its own

## Architecture

```
┌──────────────────────────────────────────────────────────────┐
│ javelin-inertia-spring-boot-starter                          │
│   └── spring-boot-starter-web, spring-boot-starter-thymeleaf │
├──────────────────────────────────────────────────────────────┤
│ javelin-inertia-spring-boot-autoconfigure                    │
│   Spring MVC integration, Vite assets, flash, validation     │
├──────────────────────────────────────────────────────────────┤
│ javelin-inertia-thymeleaf                                    │
│   Root HTML document, payload escaping                       │
├──────────────────────────────────────────────────────────────┤
│ javelin-inertia-core                                         │
│   Page, props, request context, protocol. No Spring.         │
└──────────────────────────────────────────────────────────────┘
```

Core has no Spring dependency, so the page model and the protocol rules are testable in
isolation. Thymeleaf is optional: without it you still get JSON responses.

## Supported versions

| Javelin Inertia | Spring Boot | Java | `@inertiajs/vue3` | `@inertiajs/react` |
| --- | --- | --- | --- | --- |
| 1.0.x | 3.5.x | 17, 21 | ^3.11 | ^3.11 |

## Installation

```xml
<dependency>
    <groupId>io.github.jimmyferiawan</groupId>
    <artifactId>javelin-inertia-spring-boot-starter</artifactId>
    <version>1.0.0</version>
</dependency>
```

Frontend, with Vite:

```bash
npm install @inertiajs/vue3 vue        # Vue
npm install @inertiajs/react react react-dom   # React
```

## Quick start

1. Add the dependency above.
2. Build the frontend so `.vite/manifest.json` lands on the classpath
   (`src/main/resources/static/.vite/manifest.json`), or set
   `javelin.inertia.vite.dev-server-url` during development.
3. Bootstrap Inertia in `src/main.ts`:

```ts
import { createApp, h } from 'vue'
import { createInertiaApp } from '@inertiajs/vue3'

createInertiaApp({
  resolve: (name) => {
    const pages = import.meta.glob('./pages/**/*.vue', { eager: true })
    return pages[`./pages/${name}.vue`].default
  },
  setup({ el, App, props, plugin }) {
    createApp({ render: () => h(App, props) }).use(plugin).mount(el)
  }
})
```

4. Return a page from a controller, as in the example at the top.

Complete, runnable applications live in [`examples/vue-example`](examples/vue-example) and
[`examples/react-example`](examples/react-example).

## Documentation

| Guide | Contents |
| --- | --- |
| [Getting started](docs/getting-started.md) | From an empty project to a working page |
| [Installation](docs/installation.md) | Dependencies, Thymeleaf, Vite |
| [Configuration](docs/configuration.md) | Every `javelin.inertia.*` key |
| [Controllers](docs/controllers.md) | Return types, injection, advice |
| [Rendering](docs/rendering.md) | Page payload, status, headers, title |
| [Shared props](docs/shared-props.md) | Global props and precedence |
| [Validation](docs/validation.md) | `BindingResult`, error bags, dotted paths |
| [Authentication](docs/authentication.md) | Spring Security and CSRF |
| [Redirects](docs/redirects.md) | 302, 303, 409 and `Inertia.location` |
| [Partial reloads](docs/partial-reloads.md) | Lazy and optional props |
| [Asset versioning](docs/asset-versioning.md) | Manifest hash and stale clients |
| [Vue](docs/vue.md) | Vue 3 setup and page resolution |
| [React](docs/react.md) | React 18/19 setup |
| [Deployment](docs/deployment.md) | Build, package, proxy, environment |
| [Troubleshooting](docs/troubleshooting.md) | Symptoms and causes |

## Known limitations

See the [limitations](docs/troubleshooting.md#known-limitations) section: no SSR, no deferred
props, no streaming, no server-side component validation. These are deliberate, not unfinished.

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md). Security reports: [SECURITY.md](SECURITY.md).

## License

[Apache License 2.0](LICENSE). Free to use and redistribute.
