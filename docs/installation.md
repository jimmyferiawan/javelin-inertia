# Installation

## Maven dependency

```xml
<dependency>
    <groupId>io.github.jimmyferiawan</groupId>
    <artifactId>javelin-inertia-spring-boot-starter</artifactId>
    <version>1.0.0</version>
</dependency>
```

The starter brings in:

| Artifact | Why |
| --- | --- |
| `javelin-inertia-core` | Page model and protocol. No Spring dependency. |
| `javelin-inertia-spring-boot-autoconfigure` | Spring MVC integration and auto-configuration |
| `javelin-inertia-thymeleaf` | Root HTML document renderer |
| `spring-boot-starter-web` | Spring MVC |
| `spring-boot-starter-thymeleaf` | Template engine for the root document |

If you only serve JSON and never need the initial HTML document, depend on
`javelin-inertia-spring-boot-autoconfigure` instead and skip Thymeleaf. A request without
`X-Inertia` then fails with a message telling you that no renderer is present.

## Required Spring Boot dependencies

Spring Boot 3.5.x. `spring-boot-starter-web` and `spring-boot-starter-thymeleaf` are the only
ones the adapter needs. `spring-boot-starter-validation` is needed only if you use Bean
Validation in your forms.

## Vue

```bash
npm install @inertiajs/vue3 vue
npm install -D vite @vitejs/plugin-vue typescript
```

## React

```bash
npm install @inertiajs/react react react-dom
npm install -D vite @vitejs/plugin-react typescript @types/react @types/react-dom
```

React 18 and 19 both work; only the `react` and `react-dom` versions differ.

## Thymeleaf configuration

Nothing to configure. The adapter uses the `SpringTemplateEngine` that Spring Boot already
creates and renders the template named by `javelin.inertia.root-template` (default `inertia`),
which resolves to `classpath:/templates/inertia.html`.

The default template ships inside `javelin-inertia-thymeleaf`. To change it, copy it into your
own `src/main/resources/templates/` — your file wins because it is earlier on the classpath.

Your template must contain:

```html
<div id="app"></div>
<script type="application/json" data-page="app" th:utext="${pageJson}">{}</script>
```

The mount element id is fixed at `app`. The `pageJson` variable is already escaped for the
script context; do not apply `th:escape` or use it anywhere else.

## Vite configuration

Development: set `javelin.inertia.vite.dev-server-url` to the Vite server. The manifest is
ignored and the client loads `/@vite/client` plus your entry point from that origin.

Production: build with `manifest: true` so Vite writes `.vite/manifest.json` next to the hashed
assets, and let that directory be on the classpath. Default location:

```
src/main/resources/static/.vite/manifest.json
```

which the adapter reads as `classpath:static/.vite/manifest.json`.

## Development setup

```yaml
# application-dev.yml
javelin:
  inertia:
    vite:
      dev-server-url: http://localhost:5173
```

```bash
npm run dev
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

## Production setup

```bash
npm run build     # writes assets and the manifest into src/main/resources/static
./mvnw package
java -jar target/app.jar
```

`javelin.inertia.vite.enabled` defaults to `false`. Turn it on in production so the document
loads your built assets:

```yaml
javelin:
  inertia:
    vite:
      enabled: true
      entry: src/main.ts
```

With Vite resolution disabled, the document renders with no script tags and the asset version
stays `dev`. That is correct for an API-only deployment and a broken page otherwise.
