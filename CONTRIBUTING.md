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

## Releasing

Signing runs at the `verify` phase, so it also signs the parent POM. That is expected: Maven
Central needs the parent POM published alongside the modules.

`maven-gpg-plugin` only switches gpg into `--pinentry-mode loopback` when it has the passphrase.
Without it, gpg runs non-interactively and fails with `signing failed: No pinentry`.

```bash
export MAVEN_GPG_PASSPHRASE='your-key-passphrase'
bash scripts/release.sh 1.0.0
```

```powershell
$env:MAVEN_GPG_PASSPHRASE = 'your-key-passphrase'
bash scripts/release.sh 1.0.0
```

The script refuses to start without the variable, so the failure is immediate rather than after a
partial build.

`-Dgpg.passphrase=...` also works but leaks the passphrase into the process list and shell
history; the environment variable is the supported path.

## Versioning

The version lives in one place: `<version>` of the root `pom.xml`. Everything else is derived.

| Consumer | How it gets the version |
| --- | --- |
| Maven modules | inherit it from the parent POM |
| Examples | `scripts/sync-version.sh` rewrites `<javelin-inertia.version>` |
| README and docs | the same script rewrites the `<version>` in the dependency snippets |

To bump the version by hand:

```bash
./mvnw -B versions:set -DnewVersion=1.1.0 -DgenerateBackupPoms=false
bash scripts/sync-version.sh
```

`scripts/release.sh` and the release workflow do both steps for you.

`scripts/check-docs.sh` fails when a document or an example quotes a version that differs from
the root POM, so drift is caught in CI rather than in a user's build.

`versions:set` also refreshes `project.build.outputTimestamp`. That is expected: the timestamp
records when the release was cut, and pinning it keeps the artifacts reproducible for that
release.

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
