# Contributing

## Requirements

- JDK 17 (21 also works)
- Node.js 20 or newer, only for the example applications
- No Maven installation needed: use the committed wrapper

## Build

```bash
./mvnw verify
```

That runs compilation, unit tests, protocol conformance tests, checkstyle, and attaches sources
and javadoc JARs. It does not touch the examples, so it needs no Node.js.

Examples:

```bash
./mvnw -DskipTests install
./mvnw -f examples/vue-example/pom.xml verify
./mvnw -f examples/react-example/pom.xml verify
```

Frontend work inside an example:

```bash
cd examples/vue-example
npm install
npm run build      # required before the example serves assets
npm run dev        # with the app started using --spring.profiles.active=dev
```

## Before you open a pull request

- `./mvnw verify` passes.
- New behaviour has a test that fails without your change.
- Protocol behaviour is asserted in `ProtocolConformanceTest`, not only in a controller test.
- Public API has javadoc; `./mvnw -DskipTests package` must produce a javadoc JAR.
- If you change a pinned version, update the compatibility table in `README.md` and `TASK.md`.

## Where things go

| Change | Module |
| --- | --- |
| Page model, props, protocol rules | `javelin-inertia-core` |
| Spring MVC, Vite, flash, validation | `javelin-inertia-spring-boot-autoconfigure` |
| Root document, payload escaping | `javelin-inertia-thymeleaf` |
| Dependency aggregation | `javelin-inertia-spring-boot-starter` |

Core must not depend on Spring. Thymeleaf must stay optional. If a change needs Spring in core,
the design is wrong.

## Commit messages

One commit per milestone. Conventional prefix, then what changed and why:

```
feat(core): add page, props and request context

M2: ...

Covers TASK 12.1: ...
```

Keep the subject under 72 characters. Explain the reason in the body, not the diff.

## Reporting bugs

Include:

- Javelin Inertia version, Spring Boot version, Java version
- Vue or React, and the `@inertiajs/*` version
- The failing request as `curl` with headers
- The page JSON the server returned
- Whether it reproduces in `examples/`

A reproducible example is worth more than a description.

## License

By contributing you agree that your work is licensed under Apache 2.0, the same as the project.
