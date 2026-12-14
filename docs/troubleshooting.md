# Troubleshooting

## The page is blank

Symptom: the HTML arrives, `#app` is empty, no console errors.

Causes, in order of likelihood:

1. **No script tag in the document.** `javelin.inertia.vite.enabled` is `false` while you expect
   built assets. Check the page source for `<script type="module">`.
2. **The manifest was not in the JAR.** `npm run build` ran after `./mvnw package`. Rebuild in the
   right order.
3. **The mount element id does not match.** The template uses `id="app"`; if you customised the
   root template, keep the id or change it in `main.ts` too.
4. **`resolve` returned nothing** for the component name. The client throws
   `Unknown Inertia component: X` — look for it in the console, it may be filtered.

## 406 Not Acceptable

Symptom: every `InertiaResponse` endpoint answers 406, other endpoints are fine.

Cause: `RequestResponseBodyMethodProcessor` claimed the return value because the controller is a
`@RestController` and the Inertia handler was registered *after* the built-in ones.

The adapter registers its handler through `WebMvcRegistrations`, which prepends it. If you wrote
your own `WebMvcConfigurer` that calls `addReturnValueHandlers` or overrode
`RequestMappingHandlerAdapter`, you may have replaced the adapter's ordering. Remove the override
or add the Inertia handler first yourself.

## 409 on every navigation

Symptom: the client keeps reloading, `X-Inertia-Version` in the request differs from the
response.

Cause: the asset version changed. Usually the manifest hash changes on each build, which is
correct — but if you build on every request or the manifest is regenerated per deployment in a
non-reproducible way, the version flaps.

Fix: pin `javelin.inertia.version`, or make the frontend build part of the deployment rather than
something that runs per instance.

## `Unknown Inertia component: Users/Index`

The server sent a component name the client cannot resolve.

- Check `resolve` in `main.ts`: `import.meta.glob('./pages/**/*.vue')` and
  ``pages[`./pages/${name}.vue`]`` must agree on the folder and extension.
- On Windows, `import.meta.glob` paths use forward slashes; do not build the key with
  `path.join`.

The server does not validate component names — it has no registry.

## Form fields are always empty / every field "required"

Symptom: the form posts, the server reports every field as missing.

Cause: `useForm` posts JSON, the controller binds with `@ModelAttribute`.

Fix: `@Valid @RequestBody UserForm form, BindingResult result`.

If you need multipart, use `@ModelAttribute` and send `forceFormData: true` from the client.

## `jsessionid` in the URL

Symptom: `url` in the page object looks like `/users/create;jsessionid=...`.

Fix:

```yaml
server:
  servlet:
    session:
      tracking-modes: cookie
```

Session ids in URLs also leak through `Referer` headers and browser history, so this is worth
fixing regardless of Inertia.

## 403 on POST

Symptom: form submissions are rejected, `GET` works.

Cause: CSRF. The client sends `X-XSRF-TOKEN` from the `XSRF-TOKEN` cookie, which requires:

```java
http.csrf(csrf -> csrf.csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse()));
```

With the default `HttpSessionCsrfTokenRepository` there is no readable cookie, so the header is
never sent.

## Thymeleaf: "Error resolving template"

`javelin.inertia.root-template` names a template that does not exist. The default is `inertia`,
resolved as `classpath:/templates/inertia.html`. Either it is missing from your resources, or you
set a custom name without creating the file.

## `No Inertia context is bound to this thread`

`Inertia.share`, `Inertia.version` or `Inertia.render(...).toPage(...)` was called outside a
request. Typical causes:

- A scheduled job or startup runner calling `Inertia.share`
- A test calling the controller method directly instead of through MockMvc
- An async task that lost the request thread

Shared props are per request by design. For a test, use `MockMvc` or bind a context with
`InertiaContextHolder.set(new InertiaContext(request, config))` and clear it in `@AfterEach`.

If it happens while rendering your own error page, check that you did not replace
`InertiaContextFilter` with a plain `OncePerRequestFilter`: that base class skips error dispatches,
so a container forward to `/error` runs without a context. The built-in filter handles those
dispatches and reports the URL the visitor asked for.

## Only one page renders, navigation does nothing

Symptom: the first page works, clicking a link does a full page load.

Cause: a plain `<a href>` instead of the Inertia `Link` component. `Link` intercepts the click and
performs a visit; an anchor asks the browser for a new document.

## Vite dev server assets 404

Symptom: the document points at `http://localhost:5173/...` and the browser cannot reach it.

The URL is resolved by the browser, not the server. If you open the app from another machine or a
container, `localhost` is wrong: set `dev-server-url` to an address the browser can reach.

## Known limitations

Deliberate, documented, not planned for this version:

| Not supported | Why | Workaround |
| --- | --- | --- |
| Deferred props | Needs a second partial reload and `deferredProps` in the page object; no Thymeleaf/MVC path without async rendering | Load the data eagerly, or use `router.reload({ only: [...] })` |
| Streaming responses | Needs async servlet support and a streaming client contract | None |
| SSR | Needs a Node render server and a separate deployment | None; the HTML shell is server-rendered, the app is not |
| Server-side component validation | The server has no component registry | The client throws a clear error |
| Merge props / infinite scroll | Not implemented in this version | Manual `router.reload` |
| History encryption | Depends on a client-side implementation detail | None |
| Global validation advice | Would change unrelated `@RestController` behaviour | Add three lines in your own `@ControllerAdvice` |

If you need one of these, say so in an issue — the list is a decision, not a bug report.
