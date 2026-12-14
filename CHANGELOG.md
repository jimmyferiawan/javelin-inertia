# Changelog

All notable changes to this project are documented here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and the project follows
[Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added

- Core: `Inertia` facade, `InertiaResponse` builder, `InertiaPage`, `InertiaProps`
  (`lazy`, `optional`, `always`), `InertiaContext` and `InertiaContextHolder`,
  `InertiaLocation`, `InertiaHeaders`, Jackson response handler.
- Spring: auto-configuration, `InertiaProperties`, request context filter, return value handler
  for `InertiaResponse` and `InertiaLocation`, flash messages and validation errors.
- Thymeleaf: root document renderer, `inertia.html` template, payload escaping for `<`, `>`,
  `&`, U+2028 and U+2029.
- Vite: manifest parsing, development server assets, asset version derived from the manifest.
- Examples: runnable Vue 3 and React applications with CRUD, pagination, validation and flash.
- Documentation: getting started, installation, configuration, controllers, rendering, shared
  props, validation, authentication, redirects, partial reloads, asset versioning, Vue, React,
  deployment, troubleshooting.

### Fixed

- Spring: the request context filter now also handles error dispatches. A container forward to
  `/error` used to run without a context, so an error page that renders a page or reads a shared
  prop threw "No Inertia context is bound" and answered 500 instead of the intended status. The
  context also reports the URL that was requested, not `/error`.

### Notes

- No npm packages. Frontends use the official `@inertiajs/vue3` and `@inertiajs/react`.
- Deferred props, streaming, SSR and merge props are not supported. See the limitations table in
  `docs/troubleshooting.md`.

## Release history

Nothing released yet. The first release will be `1.0.0`.
