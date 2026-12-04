# Javelin Inertia — Engineering Implementation Roadmap

## 1. Project Overview

**Project name:** Javelin Inertia
**Platform:** Java / Spring Boot
**Build system:** Maven
**Backend:** Spring MVC
**HTML renderer:** Thymeleaf
**Frontend:** Vue 3 / React (via official Inertia packages)
**Frontend bundler:** Vite
**Protocol:** Official Inertia.js Protocol

### 1.1 Main objectives

- Implement an Inertia-compatible server adapter for Spring Boot.
- Use Thymeleaf as the initial HTML document renderer.
- Support Vue 3 and React using the official Inertia frontend packages.
- Provide a fluent Java API for page rendering.
- Support SPA navigation without requiring REST APIs for page rendering.
- Integrate with Spring MVC, Spring Security, session, validation, and flash messages.
- Distribute the library through Maven Central.
- Provide comprehensive documentation and runnable example projects.

### 1.2 Target developer experience

Controller:

```java
@GetMapping("/users")
public InertiaResponse index() {
    return Inertia.render("Users/Index")
        .with("users", userService.findAll())
        .with("title", "User Management");
}
```

Frontend page:

```vue
<script setup>
defineProps({
    users: Array,
    title: String
})
</script>

<template>
    <div>
        <h1>{{ title }}</h1>

        <div v-for="user in users" :key="user.id">
            {{ user.name }}
        </div>
    </div>
</template>
```

The same backend API must work with Vue and React.

### 1.3 Locked decisions

These are settled. Do not re-litigate them mid-implementation; change them only by editing this section first.

| Decision | Value | Consequence |
| --- | --- | --- |
| Maven `groupId` | `io.github.jimmyferiawan` | Namespace already verified on Maven Central Portal. `com.javelin` is not usable: Sonatype requires domain ownership proof for `com.*`. |
| Maven artifact ids | `javelin-inertia-core`, `-spring-boot-autoconfigure`, `-spring-boot-starter`, `-thymeleaf` | Artifact ids do not repeat the groupId. |
| Java package | `io.github.jimmyferiawan.javelin.inertia` | |
| License | Apache-2.0 | Permissive, allows use and redistribution, includes a patent grant. |
| Java baseline | Compile and target 17; CI also runs tests on 21 | Java 17 is the floor for Spring Boot 3.5.x. |
| Spring Boot baseline | 3.5.x (latest patch at release time) | 3.3.x receives no further OSS patches. |
| Maven | 3.9+ plus committed Maven Wrapper (`mvnw`, `mvnw.cmd`, `.mvn/wrapper`) | A fresh checkout must not require a system Maven. |
| npm packages | **None** | No `@javelin/*` packages. Examples and docs depend on `@inertiajs/vue3` / `@inertiajs/react` directly. |
| Inertia frontend version | `^3.11` (currently 3.11.0) | Pinned as a peer dependency in examples; recorded in the compatibility matrix. |
| Root page payload | `<script type="application/json" data-page="app">` | Current official format. Not the legacy `data-page` attribute on the mount element. |
| Request context | Core exposes an `InertiaContext` interface; autoconfigure provides a request-scoped implementation | Core must not depend on Spring. See §4.5. |

### 1.4 Non-goals for v1

- No npm packages, no custom frontend router, no custom history/form/progress implementation.
- No SSR, no streaming responses, no deferred props (§22).
- No server-side component name validation: the server cannot know which components exist. An unknown component is a client-side error.
- No auto-serialization of JPA entities or any object not explicitly passed to `.with()`.

---

## 2. Project Architecture

### 2.1 Repository structure

Create a multi-module Maven repository.

```text
javelin-inertia/
│
├── pom.xml
├── mvnw
├── mvnw.cmd
├── .mvn/
│   └── wrapper/
│
├── README.md
├── LICENSE
├── CONTRIBUTING.md
├── CHANGELOG.md
├── SECURITY.md
├── .gitignore
├── .editorconfig
│
├── javelin-inertia-core/
│   └── src/
│       ├── main/java/
│       └── test/java/
│
├── javelin-inertia-spring-boot-autoconfigure/
│   └── src/
│       ├── main/java/
│       └── test/java/
│
├── javelin-inertia-spring-boot-starter/
│   └── src/
│       ├── main/java/
│       └── test/java/
│
├── javelin-inertia-thymeleaf/
│   └── src/
│       ├── main/java/
│       └── test/java/
│
├── docs/
│   ├── getting-started.md
│   ├── installation.md
│   ├── configuration.md
│   ├── controllers.md
│   ├── rendering.md
│   ├── shared-props.md
│   ├── validation.md
│   ├── authentication.md
│   ├── redirects.md
│   ├── partial-reloads.md
│   ├── asset-versioning.md
│   ├── vue.md
│   ├── react.md
│   ├── deployment.md
│   └── troubleshooting.md
│
├── examples/
│   ├── vue-example/
│   ├── react-example/
│   ├── authentication-example/
│   └── thymeleaf-root-example/
│
├── .github/
│   └── workflows/
│       ├── ci.yml
│       ├── release.yml
│       └── documentation.yml
│
└── scripts/
    ├── build.sh
    ├── build.bat
    ├── release.sh
    └── verify-release.sh
```

### 2.2 Module responsibilities

| Module | Responsibility |
| --- | --- |
| core | Inertia response, page, props, protocol abstractions |
| spring-boot-autoconfigure | Spring MVC integration and automatic configuration |
| spring-boot-starter | Convenience dependency |
| thymeleaf | Root HTML rendering |

There is no Java module for Vue or React. Frontend integration is the official `@inertiajs/*` package plus the page payload produced by the Thymeleaf renderer.

Architecture requirements:

- Core must not depend on Spring Boot.
- Thymeleaf must be an optional integration.
- Vue and React must not appear as Java modules or Java dependencies.
- Spring Boot integration must use Spring MVC.
- Use Jackson for JSON serialization.
- Use Spring Boot conditional auto-configuration.
- Keep frontend and backend versions compatible; record the pairing in the compatibility matrix (§23).
- Avoid introducing unnecessary dependencies.

---

## 3. P0 — Maven Project Foundation

### 3.1 Root Maven configuration

- [ ] Create root `pom.xml`.
- [ ] Configure `groupId` as `io.github.jimmyferiawan`.
- [ ] Configure `artifactId` and version.
- [ ] Configure packaging as `pom`.
- [ ] Define all Maven modules.
- [ ] Define Java version.
- [ ] Define Spring Boot compatibility baseline.
- [ ] Commit the Maven Wrapper (`.mvn/wrapper`, `mvnw`, `mvnw.cmd`).
- [ ] Configure Maven Compiler Plugin.
- [ ] Configure Maven Surefire Plugin.
- [ ] Configure Maven Failsafe Plugin.
- [ ] Configure Maven Enforcer Plugin.
- [ ] Configure Maven Checkstyle or equivalent.
- [ ] Configure dependency management.
- [ ] Configure centralized plugin management.
- [ ] Configure UTF-8 encoding.
- [ ] Configure reproducible build properties.

Baseline:

- Java 17 release target, compiled and tested on 17.
- Java 21 as an additional test target via Maven Toolchains.
- Spring Boot 3.5.x as the initial compatibility baseline.
- Maven 3.9+ (enforced), but always invoked through `./mvnw`.

Do not hardcode the Spring Boot version into every module. Import `spring-boot-dependencies` as a BOM in `dependencyManagement` and keep a single `spring-boot.version` property in the root POM.

### 3.2 Dependency management

- [ ] Manage Spring Boot dependencies using BOM.
- [ ] Manage Jackson dependencies.
- [ ] Manage Thymeleaf dependencies.
- [ ] Manage test dependencies.
- [ ] Avoid duplicate transitive dependencies.
- [ ] Verify dependency convergence.
- [ ] Ensure the starter does not unnecessarily bundle frontend dependencies.

### 3.3 Build validation

- [ ] Verify `./mvnw clean compile`.
- [ ] Verify `./mvnw test`.
- [ ] Verify `./mvnw verify`.
- [ ] Verify `./mvnw package`.
- [ ] Verify installation into local Maven repository.
- [ ] Verify module dependency isolation.
- [ ] Verify building individual modules.
- [ ] Verify building the complete reactor.

Acceptance criteria:

A fresh checkout must build successfully with `./mvnw verify` on a machine with only a JDK installed.

---

## 4. P0 — Inertia Core Implementation

### 4.1 Main API

Implement:

- [ ] `Inertia`
- [ ] `InertiaResponse`
- [ ] `InertiaPage`
- [ ] `InertiaProps`
- [ ] `InertiaConfig`
- [ ] `InertiaRequest`
- [ ] `InertiaHeaders`
- [ ] `InertiaResponseHandler`

Required API:

```java
Inertia.render("Users/Index")
    .with("users", users)
    .with("title", "Users");
```

Additional APIs:

```java
Inertia.share("auth", authProps);

Inertia.version("asset-version");

Inertia.location("/login");
```

Requirements:

- [ ] Support fluent API.
- [ ] Support multiple props.
- [ ] Support nested objects.
- [ ] Support collections and arrays.
- [ ] Support null values.
- [ ] Support custom JSON serialization.
- [ ] Support HTTP status codes.
- [ ] Support custom response headers.
- [ ] Support page component names.
- [ ] Support URL and asset version metadata.
- [ ] Prevent accidental mutation of shared response state.

`Inertia.location(String)` is not a page. It returns an `InertiaLocation` result, not an `InertiaResponse`:

- Inertia request: `409 Conflict` with header `X-Inertia-Location: <url>`, empty body.
- Non-Inertia request: `302 Found` with header `Location: <url>`.

Calling `.with()` on a location is a compile error by type, not a runtime surprise.

### 4.2 Page serialization

Expected page structure:

```json
{
  "component": "Users/Index",
  "props": {
    "users": [],
    "title": "Users"
  },
  "url": "/users",
  "version": "1.0.0"
}
```

- [ ] Implement page serialization.
- [ ] Ensure valid JSON output.
- [ ] Ensure deterministic serialization where appropriate.
- [ ] Handle serialization failures.
- [ ] Prevent sensitive internal properties from being exposed unintentionally.

Rules:

- Props contain only keys explicitly added via `.with()` or `.share()`. There is no reflection-based entity serialization and no automatic inclusion of bean properties.
- Deterministic output means stable key order for shared props (insertion order); it does not mean sorting page props. Asset version hashing is defined in §9.3 and never hashes page JSON.
- A serialization failure surfaces as a `500` with a server-side log entry naming the offending prop key; it must not silently drop the prop.

### 4.3 Shared props

- [ ] Global shared props.
- [ ] Request-specific shared props.
- [ ] Authentication shared props.
- [ ] Flash message shared props.
- [ ] Merge shared props with page props.
- [ ] Define collision precedence.
- [ ] Support lazy evaluation.
- [ ] Ensure request isolation.

Example:

```java
Inertia.share("auth", Map.of(
    "user", currentUser
));

Inertia.share("app", Map.of(
    "name", "Javelin Application"
));
```

Collision precedence, highest first:

1. Page props passed to `.with()` on the response.
2. Request-specific shared props.
3. Global shared props.

Rationale: a controller rendering a page is the most specific intent and must always win.

Request isolation is mandatory: shared props are stored per request. A prop registered during request A must never leak into request B, including on thread pools that reuse threads.

### 4.4 Props evaluation

- [ ] Implement eager props.
- [ ] Implement lazy props.
- [ ] Implement optional props.
- [ ] Implement always-included props.
- [ ] Implement partial reload filtering.
- [ ] Avoid evaluating unnecessary lazy props.
- [ ] Handle exceptions during evaluation.

The prop contract is a single abstraction, not four parallel ones:

```java
InertiaProps.lazy(Supplier<?> supplier)      // skipped unless explicitly requested
InertiaProps.optional(Supplier<?> supplier)  // skipped unless explicitly requested, never on partial-except
InertiaProps.always(Object value)            // always present, even on partial reload
```

Rules:

- An evaluation that is filtered out must not invoke the supplier at all. This is testable and must be tested.
- Exceptions thrown by a supplier propagate; they are not swallowed and do not silently drop the key.

### 4.5 Request context

`Inertia.share()`, `Inertia.version()` and `Inertia.location()` need per-request state, but core must not depend on Spring.

- [ ] Define `InertiaContext` in core: current request metadata (URL, method, headers) plus the shared-prop store. It is a concrete class, not an interface; a single-implementation interface adds nothing.
- [ ] Provide `InertiaContextHolder` in core: a `ThreadLocal` set and cleared by the Spring integration only.
- [ ] Implement the request-scoped `InertiaContext` in `spring-boot-autoconfigure` from the current `HttpServletRequest`.
- [ ] Clear the holder in a `finally` block so a reused thread cannot carry state.
- [ ] Test that two sequential requests on the same thread see isolated shared props.

`Inertia.render(...)` reads the current context. Calling it outside a request is a programming error and must throw a clear `IllegalStateException`, not return a page with a null URL.

---

## 5. P0 — Spring Boot Integration

### 5.1 Auto-configuration

- [ ] Implement `InertiaAutoConfiguration`.
- [ ] Implement `InertiaProperties`.
- [ ] Register configuration through Spring Boot AutoConfiguration imports.
- [ ] Support `@ConditionalOnClass`.
- [ ] Support `@ConditionalOnMissingBean`.
- [ ] Support `@ConditionalOnProperty`.
- [ ] Support user-defined configuration overrides.
- [ ] Verify compatibility with Spring Boot auto-configuration.

### 5.2 Request detection

Implement detection for:

- [ ] Initial browser request.
- [ ] Inertia request.
- [ ] Partial reload request.
- [ ] External location redirect.
- [ ] Asset version mismatch.
- [ ] Normal non-Inertia request.

Headers to support:

- `X-Inertia`
- `X-Inertia-Version`
- `X-Inertia-Partial-Component`
- `X-Inertia-Partial-Data`
- `X-Inertia-Partial-Except`
- `X-Inertia-Reset`
- `X-Inertia-Error-Bag`
- `X-Requested-With`

A request is an Inertia request when `X-Inertia` is present and truthy. `X-Requested-With` is never used as the primary signal; it is recorded only for diagnostics.

A partial reload is valid only when `X-Inertia-Partial-Component` equals the component being rendered. If it names a different component, return the full page and ignore the partial headers.

### 5.3 Response handling

- [ ] Return JSON for Inertia navigation.
- [ ] Return HTML for initial requests.
- [ ] Set `X-Inertia: true` on appropriate responses.
- [ ] Set correct Content-Type.
- [ ] Set `Vary: X-Inertia` where appropriate.
- [ ] Handle HTTP status codes.
- [ ] Handle redirect responses.
- [ ] Handle external location redirects.
- [ ] Handle version mismatch responses.
- [ ] Handle malformed requests.

Invalid component names are not a server concern: the server has no component registry. The client throws when `resolve()` returns nothing. Document this in `troubleshooting.md`.

### 5.4 Protocol response matrix

Implement exactly this. Every row is a test in §12.

| Case | Status | Headers | Body |
| --- | --- | --- | --- |
| Initial HTML request | 200 | `Content-Type: text/html;charset=UTF-8`, `Vary: X-Inertia` | Root template with page payload |
| Inertia request, version matches | 200 (or the response's status) | `Content-Type: application/json`, `X-Inertia: true`, `Vary: X-Inertia` | Page JSON |
| Inertia request, version mismatch | 409 | `X-Inertia-Location: <current url>`, `Vary: X-Inertia` | empty |
| `Inertia.location()` on Inertia request | 409 | `X-Inertia-Location: <url>` | empty |
| `Inertia.location()` on normal request | 302 | `Location: <url>` | empty |
| Redirect after non-GET (Inertia request) | 303 | `Location: <url>` | empty |
| Redirect after GET | 302 | `Location: <url>` | empty |
| Validation failure on Inertia request | 422 | `X-Inertia: true`, optional `X-Inertia-Error-Bag` | Page JSON with `errors` prop |
| Unauthenticated, same-origin login page | 302 (303 after a mutation) | `Location: <login url>` | empty |
| Unauthenticated, target is not an Inertia page | 409 | `X-Inertia-Location: <url>` | empty |
| Partial reload, different component | 200 | as normal page | Full page JSON |

`Vary: X-Inertia` must be present on every response produced for an Inertia-handled endpoint, including error responses, so shared caches cannot serve HTML to an Inertia request.

### 5.5 Spring MVC integration

- [ ] Support annotated controllers.
- [ ] Support `@RestController` coexistence.
- [ ] Support `@ControllerAdvice`.
- [ ] Support Spring MVC exception handling.
- [ ] Support Spring Security.
- [ ] Support servlet sessions.
- [ ] Support request-scoped data.
- [ ] Support dependency injection.
- [ ] Ensure response handling does not interfere with unrelated endpoints.

Important: Do not intercept every application response and convert it into an Inertia response. Only handle explicit Inertia response objects.

Implementation choice: a `HandlerMethodReturnValueHandler` that claims only `InertiaResponse` and `InertiaLocation`. This is preferred over `ResponseBodyAdvice` because it never sees unrelated endpoints and cannot accidentally rewrite a `@RestController` payload.

Registration detail: `WebMvcConfigurer.addReturnValueHandlers` appends custom handlers *after* the built-ins, so `RequestResponseBodyMethodProcessor` would claim `InertiaResponse` first and answer with a content negotiation error. The handler must be prepended through `WebMvcRegistrations` instead.

A same-origin redirect is left as `302`/`303` for the client to follow, because the login page is itself an Inertia page. `Inertia.location()` is the explicit way to force a full document visit.

---

## 6. P0 — Thymeleaf Root Renderer

### 6.1 Thymeleaf integration

- [ ] Implement `InertiaThymeleafRenderer`.
- [ ] Configure root template resolution.
- [ ] Integrate with `SpringTemplateEngine`.
- [ ] Pass serialized page data to Thymeleaf.
- [ ] Support custom root template name.
- [ ] Support custom template directory.
- [ ] Support HTML metadata.
- [ ] Support Vite assets.
- [ ] Support development server assets.

### 6.2 Default root template

Create:

`templates/inertia.html`

Expected responsibilities:

- [ ] HTML document structure.
- [ ] Charset configuration.
- [ ] Viewport configuration.
- [ ] Dynamic title.
- [ ] Page JSON payload.
- [ ] CSS asset loading.
- [ ] JavaScript entry point.
- [ ] Optional CSRF metadata.
- [ ] Optional custom head content.

The root template must not render individual Vue/React pages using Thymeleaf.

Page payload format is fixed:

```html
<script type="application/json" data-page="app">{...}</script>
<div id="app"></div>
```

The JSON is written with an unescaped text node inside `<script type="application/json">`. Thymeleaf attribute escaping does not apply there, so the payload must be sanitized by the renderer before it reaches the template (see §6.3). Never use `th:utext` for any user-controlled value outside that single JSON node.

Title comes from the `title` prop when present; otherwise the configured default title. `<Head>` from the frontend owns any title set after hydration. Do not attempt to reconcile the two on the server.

### 6.3 HTML security

- [ ] Escape serialized JSON correctly.
- [ ] Prevent HTML attribute injection.
- [ ] Prevent script injection through page props.
- [ ] Avoid unsafe `th:utext` for user-controlled content.
- [ ] Add tests for special characters.
- [ ] Test payloads containing HTML tags and quotes.
- [ ] Verify Unicode serialization.

Required escaping, applied to the serialized JSON before it is placed in the `<script>` node:

- `<` becomes `\u003C` (covers `</script>`, `<!--`, `<script`).
- `>` becomes `\u003E`.
- `&` becomes `\u0026`.
- U+2028 and U+2029 are emitted as `\u2028` and `\u2029`.
- `"` and `'` inside strings are already escaped by Jackson.

Jackson's default `writeValueAsString` is not sufficient on its own. Apply the replacements above to the resulting string, or configure a custom escaping writer. This must be verified with real payloads, not asserted by inspection.

Acceptance criteria:

Initial requests must return valid HTML with a correctly encoded page payload, and a prop containing `</script><script>alert(1)</script>` must render as inert text inside the JSON string.

---

## 7. P1 — Vue 3 Frontend Integration

No npm package is created. The frontend uses `@inertiajs/vue3` directly.

### 7.1 Setup

- [ ] Configure `package.json` in the example projects with `@inertiajs/vue3@^3.11` and `vue@^3`.
- [ ] Configure TypeScript support.
- [ ] Configure Vite compatibility.
- [ ] Implement app bootstrap.
- [ ] Implement dynamic page resolution.
- [ ] Configure the mount element to match the root template (`#app`).
- [ ] Verify the page payload is read from `<script data-page="app">`.
- [ ] Document the progress, form and history behavior as provided by the official package.
- [ ] Verify against the official package version recorded in §23.

### 7.2 Vue API

Target usage:

```javascript
import { createInertiaApp } from '@inertiajs/vue3'

createInertiaApp({
    resolve: name => {
        const pages = import.meta.glob('./pages/**/*.vue', {
            eager: true
        })

        return pages[`./pages/${name}.vue`].default
    },

    setup({ el, App, props, plugin }) {
        createApp({
            render: () => h(App, props)
        })
        .use(plugin)
        .mount(el)
    }
})
```

Important:

- Reuse the official Inertia Vue frontend implementation and its protocol behavior. Do not reimplement browser history, navigation, forms or progress handling.
- The compatibility boundary is the page payload and the response headers only. If the server deviates from the official protocol, that is a bug, not a documented difference.

---

## 8. P1 — React Frontend Integration

No npm package is created. The frontend uses `@inertiajs/react` directly.

- [ ] Configure `package.json` in the example projects with `@inertiajs/react@^3.11` and `react@^18`/`^19`.
- [ ] Configure TypeScript support.
- [ ] Configure Vite compatibility.
- [ ] Implement app bootstrap.
- [ ] Implement component resolution.
- [ ] Configure the mount element to match the root template (`#app`).
- [ ] Verify the page payload is read from `<script data-page="app">`.
- [ ] Support React 18+.
- [ ] Verify React 19 compatibility: the example builds and renders with React 19 with no console warnings.
- [ ] Document TypeScript usage.
- [ ] Support Vite.
- [ ] Ensure Vue and React examples have equivalent backend behavior, verified by running the same backend protocol tests against both.

Target usage:

```jsx
import { createInertiaApp } from '@inertiajs/react'

createInertiaApp({
    resolve: name => {
        const pages = import.meta.glob('./pages/**/*.jsx', {
            eager: true
        })

        return pages[`./pages/${name}.jsx`]
    },

    setup({ el, App, props }) {
        createRoot(el).render(
            <App {...props} />
        )
    }
})
```

---

## 9. P1 — Vite Integration and Asset Management

### 9.1 Development mode

- [ ] Support Vite development server.
- [ ] Support configurable Vite URL.
- [ ] Load HMR client.
- [ ] Load frontend entry points.
- [ ] Support development CSS.
- [ ] Support environment-specific configuration.

Development mode is active when `javelin.inertia.vite.dev-server-url` is set. There is no other switch. In development the renderer emits `<script type="module" src="<dev-server-url>/@vite/client">` and the entry point from that URL; the manifest is not read.

Vite resolution is opt-in through `javelin.inertia.vite.enabled=true`, so an application that only serves Inertia JSON needs no frontend build and no manifest.

### 9.2 Production mode

- [ ] Read Vite manifest.
- [ ] Resolve entry point.
- [ ] Resolve CSS dependencies.
- [ ] Resolve imported JavaScript chunks.
- [ ] Resolve static assets.
- [ ] Support hashed filenames.
- [ ] Generate correct HTML tags.
- [ ] Handle missing manifest.
- [ ] Cache manifest safely.

Manifest is Vite's standard `.vite/manifest.json`. For the resolved entry, read:

- `file` — the emitted JS file to load with `<script type="module">`.
- `css` — array of CSS files to load with `<link rel="stylesheet">`.
- `imports` — recursively resolved chunk entries, loaded as module preloads.
- `dynamicImports` — not emitted as tags; the client loads them on demand.

A missing manifest while Vite resolution is enabled is a startup failure with a clear message naming the expected path. It is not a silently blank page.

### 9.3 Asset versioning

- [ ] Generate asset version from manifest.
- [ ] Support explicit version override.
- [ ] Include version in page payload.
- [ ] Detect stale client versions.
- [ ] Implement version mismatch handling.
- [ ] Implement appropriate browser reload behavior.

Version definition: the SHA-256 (first 16 hex characters) of the manifest file's raw bytes, computed once at startup and cached. If `javelin.inertia.version` is set explicitly, it wins. If no manifest exists (development mode), the version is the configured explicit value, defaulting to the string `dev`.

Browser reload behavior is owned by the official Inertia client: on `409` with `X-Inertia-Location`, it performs a full document visit. The server must not attempt to redirect with JavaScript.

---

## 10. P1 — Essential Inertia Features

### 10.1 Navigation and redirects

- [ ] Support GET navigation.
- [ ] Support POST navigation.
- [ ] Support PUT navigation.
- [ ] Support PATCH navigation.
- [ ] Support DELETE navigation.
- [ ] Support redirect after mutation.
- [ ] Support HTTP 303 conversion where required.
- [ ] Support external location redirects.
- [ ] Support history navigation.

### 10.2 Partial reloads

- [ ] Implement partial component validation.
- [ ] Implement partial data selection.
- [ ] Implement partial except selection.
- [ ] Implement reset props.
- [ ] Preserve existing props where appropriate.
- [ ] Verify lazy evaluation.

### 10.3 Validation

- [ ] Integrate Spring Validator.
- [ ] Integrate Bean Validation.
- [ ] Handle `BindingResult`.
- [ ] Serialize field errors.
- [ ] Support error bags.
- [ ] Support validation redirects.
- [ ] Preserve validation errors through session flash.
- [ ] Support nested field paths.

The `errors` prop shape is fixed by the protocol:

```json
{
  "errors": {
    "email": "The email field is required.",
    "addresses.0.city": "The city field is required."
  }
}
```

Rules:

- Field paths are dotted, with numeric indices for collections.
- When `X-Inertia-Error-Bag` is present, errors are nested under that bag name: `errors: { "<bag>": { ... } }`, and the header is echoed on the response.
- Validation is explicit, not magic. `InertiaErrors.of(BindingResult)` builds the map and `InertiaFlash.errors(...)` stores it; the controller redirects back and the next request renders the page with `errors` populated.
- No global `@ControllerAdvice` is registered. A library-wide advice would change how unrelated `@RestController` endpoints report validation failures, which §5.4 forbids. An application that wants the advice can add three lines itself.

### 10.4 Session and flash

- [ ] Implement flash messages.
- [ ] Support one-time flash consumption.
- [ ] Integrate with `HttpSession`.
- [ ] Support custom flash data.
- [ ] Support validation error persistence.
- [ ] Ensure session isolation.

Flash messages and validation errors share one one-shot store keyed in the session. Read and remove on the same request that consumes them; do not read in one request and remove in another.

They are exposed as shared props: `errors` is always present (an empty object when there are none), `flash` only when there is data. Both are written with `InertiaFlash` and consumed by the request filter.

### 10.5 Authentication and authorization

- [ ] Integrate Spring Security.
- [ ] Support authenticated user shared props.
- [ ] Support role and permission shared props.
- [ ] Respect existing authentication mechanisms.
- [ ] Handle unauthenticated redirects.
- [ ] Handle forbidden responses.
- [ ] Document CSRF configuration.
- [ ] Test session-based authentication.

CSRF: the starter must not change the application's CSRF setup silently. Document, and test, that the frontend needs a readable token:

```java
http.csrf(csrf -> csrf.csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse()));
```

The client sends `X-XSRF-TOKEN`; this requires the cookie to be readable by JavaScript.

### 10.6 File uploads

- [ ] Support multipart requests.
- [ ] Support nested file data.
- [ ] Preserve upload validation errors.
- [ ] Verify multipart compatibility.
- [ ] Support frontend upload progress.
- [ ] Document maximum upload configuration.

Uploads use `FormData` with the official client's `forceFormData` option. Document `spring.servlet.multipart.max-file-size` and `max-request-size` as the knobs.

---

## 11. P2 — Advanced Features

- [ ] Once props.
- [ ] Merge props.
- [ ] Infinite scroll integration.
- [ ] Prefetching.
- [ ] Polling.
- [ ] History encryption compatibility where applicable.
- [ ] Custom middleware integration.
- [ ] Custom serialization strategies.
- [ ] Configurable error handling.
- [ ] Observability and logging.

Advanced features must follow the official Inertia protocol and the selected frontend package version.

Do not mark a feature supported until its behavior has been tested against the frontend adapter.

Deferred props and streaming are excluded from v1; see §22.

---

## 12. P0 — Automated Testing

### 12.1 Core unit tests

- [ ] `InertiaResponse` tests.
- [ ] Page serialization tests.
- [ ] Props merging tests.
- [ ] Lazy props tests, including "filtered supplier is never invoked".
- [ ] Shared props tests.
- [ ] Component resolution tests.
- [ ] Asset version tests.
- [ ] Shared-prop isolation across two sequential requests on one thread.

### 12.2 Spring integration tests

- [ ] Initial HTML request.
- [ ] Inertia JSON request.
- [ ] Normal MVC request.
- [ ] Redirect behavior.
- [ ] Version mismatch.
- [ ] Partial reload.
- [ ] Validation errors.
- [ ] Flash messages.
- [ ] Authentication.
- [ ] CSRF.
- [ ] File uploads.
- [ ] Exception handling.

Use Spring Boot Test, MockMvc, and appropriate integration test utilities.

### 12.3 Thymeleaf tests

- [ ] Root template rendering.
- [ ] Page JSON injection.
- [ ] HTML escaping.
- [ ] Unicode handling.
- [ ] Missing template behavior.
- [ ] Vite development assets.
- [ ] Production manifest assets.

### 12.4 Protocol conformance tests

One test class asserting every row of the §5.4 matrix. This is the highest-value test suite in the project and must not be skipped.

- [ ] All rows of §5.4.
- [ ] `Vary: X-Inertia` present on success and error responses.
- [ ] Partial reload with a mismatched component returns a full page.

### 12.5 Compatibility tests

- [ ] Test Vue frontend.
- [ ] Test React frontend.
- [ ] Test official Inertia protocol expectations.
- [ ] Test supported Spring Boot versions.
- [ ] Test supported Java versions.
- [ ] Test development and production builds.

Frontend verification requires a browser. Add one Playwright test per example covering: initial load, SPA navigation without a full reload, form submit, and validation error display. MockMvc cannot prove these.

### 12.6 Security tests

- [ ] XSS through page props.
- [ ] JSON injection.
- [ ] CSRF behavior.
- [ ] Session fixation considerations.
- [ ] Sensitive shared props.
- [ ] Unauthorized page access.
- [ ] Redirect validation.
- [ ] Malformed header handling.

XSS payloads that must be in the suite:

```text
</script><script>alert(1)</script>
<!--
<script>
" ' & < >
\u2028 \u2029
<script>alert("x")</script>
```

Acceptance criteria:

No release is allowed while critical protocol, security, or integration tests are failing.

---

## 13. P0 — Example Applications

Create complete runnable projects.

### 13.1 Vue example

`examples/vue-example`

Features:

- [ ] Spring Boot application.
- [ ] Maven dependency installation.
- [ ] Vue 3.
- [ ] Vite.
- [ ] Thymeleaf root template.
- [ ] Dashboard.
- [ ] User listing.
- [ ] User detail.
- [ ] CRUD operations.
- [ ] Form validation.
- [ ] Pagination.
- [ ] Flash notifications.
- [ ] SPA navigation.

### 13.2 React example

`examples/react-example`

Features:

- [ ] Spring Boot application.
- [ ] React.
- [ ] Vite.
- [ ] Thymeleaf root template.
- [ ] Dashboard.
- [ ] User listing.
- [ ] User detail.
- [ ] CRUD operations.
- [ ] Form validation.
- [ ] Pagination.
- [ ] Flash notifications.
- [ ] SPA navigation.

### 13.3 Authentication example

`examples/authentication-example`

- [ ] Login page.
- [ ] Logout.
- [ ] Session authentication.
- [ ] Spring Security integration.
- [ ] Protected routes.
- [ ] Authenticated user shared props.
- [ ] Unauthorized redirects.
- [ ] CSRF protection.

### 13.4 Example quality requirements

- [ ] Each example must have its own README.
- [ ] Include Java version requirements.
- [ ] Include Node.js requirements.
- [ ] Include installation commands.
- [ ] Include development commands.
- [ ] Include production build commands.
- [ ] Include environment configuration.
- [ ] Ensure examples work using the published Maven dependencies.
- [ ] Do not rely on local `./mvnw install` for the final integration test.

Examples are not part of the Maven reactor, so `./mvnw verify` at the root stays fast and needs no Node.js. Build them explicitly with `./mvnw -f examples/<name>/pom.xml verify`.

Forms post JSON through the official `useForm`, so controllers read bodies with `@RequestBody`. This is a documented requirement, not an implementation detail: form-encoded binding silently produces an empty object.

Examples consume `@inertiajs/vue3` and `@inertiajs/react` directly. There is no Javelin npm package to install.

---

## 14. P0 — Documentation

Create documentation suitable for external developers.

### 14.1 Main README

- [ ] Project introduction.
- [ ] Main features.
- [ ] Architecture diagram.
- [ ] Supported versions.
- [ ] Installation.
- [ ] Quick start.
- [ ] Basic controller example.
- [ ] Vue example.
- [ ] React example.
- [ ] Links to complete documentation.
- [ ] License.
- [ ] Contribution guide.

### 14.2 Installation documentation

- [ ] Maven dependency.
- [ ] Required Spring Boot dependencies.
- [ ] Vue npm installation.
- [ ] React npm installation.
- [ ] Thymeleaf configuration.
- [ ] Vite configuration.
- [ ] Development setup.
- [ ] Production setup.

### 14.3 Developer API documentation

- [ ] Inertia facade.
- [ ] `InertiaResponse`.
- [ ] Page props.
- [ ] Shared props.
- [ ] Lazy props.
- [ ] Controller integration.
- [ ] Exception handling.
- [ ] Session integration.
- [ ] Validation integration.
- [ ] Spring Security integration.
- [ ] Configuration reference.

### 14.4 Frontend documentation

- [ ] Vue installation.
- [ ] React installation.
- [ ] Component resolution.
- [ ] Link navigation.
- [ ] Forms.
- [ ] Uploads.
- [ ] Progress events.
- [ ] Page lifecycle.
- [ ] TypeScript support.

### 14.5 Deployment documentation

- [ ] Maven build.
- [ ] Production frontend build.
- [ ] Vite manifest.
- [ ] JAR packaging.
- [ ] Reverse proxy configuration.
- [ ] Environment variables.
- [ ] Asset hosting.
- [ ] Production troubleshooting.

### 14.6 Documentation quality

- [ ] All code snippets compile.
- [ ] All examples are tested.
- [ ] All configuration keys are documented. The authoritative list is §21.
- [ ] All public APIs have JavaDoc.
- [ ] Document known limitations. The authoritative list is §22.
- [ ] Document compatibility matrix. The authoritative table is §23.
- [ ] Include migration notes between releases.

---

## 15. P0 — Maven Central Publication

The library must be publishable as a standard Maven dependency.

### 15.1 Maven metadata

Configure publication metadata in the parent POM:

- [ ] `groupId` — `io.github.jimmyferiawan`
- [ ] `artifactId`
- [ ] `version`
- [ ] `name`
- [ ] `description`
- [ ] `url`
- [ ] `licenses` — Apache-2.0
- [ ] `developers`
- [ ] `scm`
- [ ] `distributionManagement` or the selected publishing configuration.

### 15.2 Publication artifacts

For every publishable Java module:

- [ ] Generate binary JAR.
- [ ] Generate sources JAR.
- [ ] Generate JavaDoc JAR.
- [ ] Generate POM.
- [ ] Generate checksums.
- [ ] Generate signatures.
- [ ] Verify artifact metadata.
- [ ] Verify dependency metadata.
- [ ] Verify generated JAR contents.

Do not publish example applications as library artifacts unless explicitly intended.

### 15.3 Maven Central account and namespace

- [ ] Maven Central Portal account. Already exists.
- [ ] Namespace `io.github.jimmyferiawan`. Already verified.
- [ ] Configure publishing credentials.
- [ ] Configure GPG signing.
- [ ] Store signing credentials securely.
- [ ] Configure CI/CD secrets.
- [ ] Configure Maven publishing plugin.
- [ ] Configure release validation.
- [ ] Test publication using the available staging or validation workflow.

### 15.4 Release workflow

Create release automation:

```text
Developer
   |
   v
Create release tag
   |
   v
GitHub Actions
   |
   v
Run tests
   |
   v
Run Maven verify
   |
   v
Generate sources and JavaDoc
   |
   v
Sign artifacts
   |
   v
Publish to Maven Central Portal
   |
   v
Validate publication
   |
   v
Release available to developers
```

Tasks:

- [ ] Implement Git tag trigger.
- [ ] Validate semantic version.
- [ ] Run complete tests.
- [ ] Build release artifacts.
- [ ] Sign artifacts.
- [ ] Publish to Central Portal.
- [ ] Verify publication status.
- [ ] Create GitHub release.
- [ ] Generate release notes.
- [ ] Update CHANGELOG.
- [ ] Verify dependency resolution from Maven Central.

### 15.5 Consumer installation test

The final test must use the published dependency from Maven Central.

```xml
<dependency>
    <groupId>io.github.jimmyferiawan</groupId>
    <artifactId>javelin-inertia-spring-boot-starter</artifactId>
    <version>1.0.0</version>
</dependency>
```

Verify:

- [ ] No custom repository configuration is needed for Maven Central.
- [ ] Dependency resolves from a clean local Maven repository.
- [ ] Transitive dependencies resolve correctly.
- [ ] Starter auto-configuration works.
- [ ] Vue example runs.
- [ ] React example runs.
- [ ] Production JAR works.

Use an isolated Maven repository for the clean-resolution test, not the developer's existing local cache.

---

## 16. P1 — CI/CD and Quality Gates

### 16.1 Continuous integration

Create GitHub Actions workflow.

- [ ] Java 17 build.
- [ ] Java 21 build.
- [ ] Supported Spring Boot compatibility tests.
- [ ] Maven unit tests.
- [ ] Integration tests.
- [ ] Static analysis.
- [ ] Dependency vulnerability scanning.
- [ ] Frontend build tests.
- [ ] Example project tests.
- [ ] Package validation.

### 16.2 Quality gates

A build must fail when:

- [ ] Compilation fails.
- [ ] Tests fail.
- [ ] JavaDoc generation fails.
- [ ] Artifact metadata is invalid.
- [ ] Security checks identify blocking vulnerabilities.
- [ ] Frontend compilation fails.
- [ ] Example projects cannot start.

### 16.3 Release quality

- [ ] Follow semantic versioning.
- [ ] Maintain CHANGELOG.
- [ ] Tag releases.
- [ ] Publish release notes.
- [ ] Maintain compatibility matrix.
- [ ] Provide deprecation policy.

---

## 17. P2 — Additional Distribution and Developer Experience

- [ ] Publish source code on GitHub.
- [ ] Create GitHub Discussions.
- [ ] Create GitHub issue templates.
- [ ] Create contribution guidelines.
- [ ] Create documentation website.
- [ ] Generate API documentation.
- [ ] Provide starter templates.
- [ ] Provide Spring Initializr-compatible integration if appropriate.
- [ ] Provide upgrade guides.
- [ ] Provide migration guides.

There is no npm publication step. The frontend is the official `@inertiajs/*` package.

---

## 18. Definition of Done

The project is considered production-ready when all conditions below are satisfied.

### Backend

- [ ] Spring Boot starter installs successfully.
- [ ] Inertia controller API works.
- [ ] Initial requests return valid Thymeleaf HTML.
- [ ] Subsequent requests return compatible Inertia JSON.
- [ ] Shared props work.
- [ ] Validation works.
- [ ] Redirects work.
- [ ] Partial reload works.
- [ ] Asset versioning works.
- [ ] Spring Security integration works.

### Frontend

- [ ] Vue 3 works.
- [ ] React works.
- [ ] SPA navigation works.
- [ ] Browser history works.
- [ ] Form submission works.
- [ ] Validation errors display correctly.
- [ ] Upload progress works.
- [ ] Production Vite build works.

### Distribution

- [ ] Maven artifacts are published.
- [ ] Sources JAR is available.
- [ ] JavaDoc JAR is available.
- [ ] Signatures are available.
- [ ] Dependency resolves from Maven Central.
- [ ] Clean consumer installation passes.

### Documentation

- [ ] README complete.
- [ ] Installation guide complete.
- [ ] API reference complete.
- [ ] Vue example complete.
- [ ] React example complete.
- [ ] Authentication example complete.
- [ ] Deployment guide complete.
- [ ] Troubleshooting guide complete.

---

## 19. Implementation Priority

| Priority | Scope | Expected outcome |
| --- | --- | --- |
| P0 | Maven foundation | Project builds |
| P0 | Inertia Core | Backend response API |
| P0 | Spring Boot integration | Controller integration |
| P0 | Thymeleaf renderer | Initial HTML |
| P0 | Protocol implementation | Compatible JSON/HTML responses |
| P0 | Testing | Verified core behavior |
| P1 | Vue 3 integration | Vue application works |
| P1 | React integration | React application works |
| P1 | Vite integration | Development and production assets |
| P1 | Authentication and validation | Enterprise-ready workflows |
| P1 | Example projects | Runnable demonstrations |
| P0 | Documentation | External developer onboarding |
| P0 | Maven Central | Public distribution |
| P1 | CI/CD | Automated quality and release |
| P2 | Advanced features | Extended protocol capabilities |

### 19.1 Milestones

| # | Contents | Done when |
| --- | --- | --- |
| M0 | Decide groupId, license, versions | Section 1.3 is final |
| M1 | Root POM, wrapper, four empty modules | `./mvnw verify` green from a fresh checkout |
| M2 | Core: page, props, serialization, version | §12.1 green |
| M3 | Spring: return-value handler, detection, status matrix | §12.4 green |
| M4 | Thymeleaf + payload escaping | XSS payload suite green |
| M5 | Vite manifest + asset version | Dev and production assets correct |
| M6 | Vue example end-to-end | Playwright: navigation, form, validation |
| M7 | React example + auth/validation | Same, plus login/logout || M8 | Docs, CI, publish | Resolves from a clean Maven repository |

M8 status: documentation, CI and the release configuration are in place. Publishing itself needs
the Maven Central credentials, a GPG key, and the first tag; the consumer installation test in
§15.5 can only pass after that first release exists.

M2–M4 carry the real risk. §11 (P2) should not start before M6, because deferred and merge props cannot be verified without a working frontend.

---

## 20. Important Technical Constraints

1. Do not implement a proprietary protocol. Follow the official Inertia protocol.
2. Do not create a new frontend router if the official Inertia frontend runtime can be reused.
3. Thymeleaf must only render the initial HTML document, not individual Vue/React pages.
4. Keep Spring Boot dependencies outside the core module.
5. Keep frontend code independent from Java runtime dependencies.
6. Do not expose sensitive server-side data through shared props.
7. Implement correct HTML escaping and JSON serialization.
8. Test both initial and subsequent requests.
9. Verify actual compatibility against the selected official Inertia frontend package version.
10. Do not claim full Inertia compatibility until the relevant protocol features and integration tests pass.
11. Document unsupported features explicitly. The authoritative list is §22.
12. Do not publish an unstable artifact as a production release.

---

## 21. Configuration Reference

All keys are prefixed `javelin.inertia.` and bound by `InertiaProperties`. This table is the authoritative list; `docs/configuration.md` must match it exactly.

| Key | Type | Default | Meaning |
| --- | --- | --- | --- |
| `enabled` | boolean | `true` | Registers the return-value handler and renderer. |
| `root-template` | String | `inertia` | Thymeleaf template name, resolved under `templates/`. |
| `default-title` | String | `Javelin Inertia` | Title used when no `title` prop is present. |
| `version` | String | unset | Explicit asset version. Wins over the manifest hash. |
| `vite.enabled` | boolean | `false` | Enables Vite asset resolution. Opt-in, so a JSON-only application needs no frontend build. |
| `vite.dev-server-url` | String | unset | When set, development mode is active and the manifest is ignored. |
| `vite.manifest-path` | String | `classpath:static/.vite/manifest.json` | Manifest location in production. |
| `vite.entry` | String | `src/main.ts` | Manifest key of the entry point. |
| `vite.base` | String | `/` | Public base path prepended to emitted asset files. |

---

## 22. Unsupported in v1

These are excluded on purpose. Do not implement them, and do not claim them.

| Feature | Reason | Revisit when |
| --- | --- | --- |
| Deferred props | Requires a second partial reload and `deferredProps` in the page object; no Thymeleaf/MVC path exists without async rendering. | After M6, if a concrete need appears. |
| Streaming responses | Requires async servlet support and a streaming client contract. | Same. |
| SSR | Requires a Node render server and a separate deployment story. | Out of scope for this library. |
| Server-side component validation | The server has no component registry. | Never; it is a client concern. |
| History encryption | Depends on a client-side implementation detail of the official package. | If the official package exposes a server hook. |
| npm packages | No added value over the official `@inertiajs/*` packages. | If a wrapper ever saves real user code. |

---

## 23. Compatibility Matrix

| Javelin Inertia | Spring Boot | Java | `@inertiajs/vue3` | `@inertiajs/react` |
| --- | --- | --- | --- | --- |
| 1.0.x | 3.5.x | 17, 21 | ^3.11 | ^3.11 |

Update this table in the same commit that changes any pinned version. CI must fail if the table and the POM disagree.

---

## Official References

- Inertia Protocol: https://inertiajs.com/the-protocol
- Inertia Server-side Setup: https://inertiajs.com/server-side-setup
- Inertia Client-side Setup: https://inertiajs.com/client-side-setup
- Spring Boot Reference: https://docs.spring.io/spring-boot/reference/
- Thymeleaf Documentation: https://www.thymeleaf.org/documentation.html
- Vite Documentation: https://vite.dev/guide/
- Maven Central Portal: https://central.sonatype.com/

**Final deliverable:** A reusable Spring Boot Inertia adapter published to Maven Central under `io.github.jimmyferiawan`, with Vue 3 and React support via the official Inertia packages, Thymeleaf root rendering, complete documentation, automated testing, and runnable example applications.
