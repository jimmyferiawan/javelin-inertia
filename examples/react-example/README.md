# Javelin Inertia — React example

A runnable CRUD application: dashboard, user list with pagination, user detail,
create/edit forms with validation, flash messages and SPA navigation.

## Requirements

- Java 17 or newer
- Maven 3.9 or newer (or use `./mvnw` from the repository root)
- Node.js 20 or newer

## Install

From the repository root, install the library into your local Maven repository once:

```bash
./mvnw -DskipTests install
```

Then install the frontend dependencies:

```bash
cd examples/react-example
npm install
```

## Development

Two terminals.

```bash
# 1. Vite dev server with hot reload
npm run dev
```

```bash
# 2. Spring Boot, pointing at the dev server
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

Open http://localhost:8080. The HTML comes from Thymeleaf; the JavaScript and CSS come
from the Vite dev server through `javelin.inertia.vite.dev-server-url`.

## Production build

```bash
npm run build
```

This writes hashed assets and `.vite/manifest.json` into `src/main/resources/static`.
Then:

```bash
./mvnw package
java -jar target/javelin-inertia-react-example-0.1.0-SNAPSHOT.jar
```

## How it fits together

| Piece | File |
| --- | --- |
| Controller returning Inertia pages | `src/main/java/example/react/UserController.java` |
| Shared props for every page | `src/main/java/example/react/SharedProps.java` |
| React bootstrap | `src/main.tsx` |
| Pages resolved by component name | `src/pages/**` |
| Vite manifest output | `vite.config.ts` |
| Asset and version configuration | `src/main/resources/application.yml` |

The root HTML document is the library default (`templates/inertia.html` shipped in
`javelin-inertia-thymeleaf`). Copy it into `src/main/resources/templates/` to customise
the head, title or mount element.

## Notes

Forms post JSON through `useForm`, so controllers read the body with `@RequestBody`.
Validation errors are stored with `InertiaFlash.errors(...)` and appear on the next
request as the `errors` prop; `useForm` picks them up as `form.errors`.

Redirects after a mutation are normal `302` responses that the library converts to
`303`, so the client follows them as an Inertia visit.

React 19 is used here. The same backend works with React 18; only the `react` and
`react-dom` versions in `package.json` change.