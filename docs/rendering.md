# Rendering

## The page object

Every response carries this structure:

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

| Field | Source |
| --- | --- |
| `component` | the argument to `Inertia.render` |
| `props` | shared props merged with page props, filtered for partial reloads |
| `url` | the current request URI, including the query string |
| `version` | the configured or manifest-derived asset version |

Key order is stable: `component`, `props`, `url`, `version`.

## HTML for the first load

A request without `X-Inertia` renders the root document:

```html
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Users</title>
    <link rel="stylesheet" href="/assets/main-CQbrsMLd.css">
</head>
<body>
<div id="app"></div>
<script type="application/json" data-page="app">{"component":"Users/Index", ...}</script>
<script type="module" src="/assets/main-Dc0D1ZRF.js"></script>
</body>
</html>
```

The payload lives in a `<script type="application/json">` node, which is the format the current
official client reads. Props are never rendered as markup, so no prop can inject HTML.

## JSON for navigation

A request with `X-Inertia: true` gets the page object as `application/json`, plus:

```
X-Inertia: true
Vary: X-Inertia
```

`Vary: X-Inertia` is on every response the adapter writes, including errors, so a shared cache
cannot hand HTML to an Inertia request.

## Title

The `<title>` comes from the `title` prop when present and is a non-blank string, otherwise from
`javelin.inertia.default-title`.

```java
Inertia.render("Users/Index").with("title", "Users");   // <title>Users</title>
```

The frontend `<Head>` component owns the title after hydration. Do not try to keep both in sync;
the server only needs the correct title for the first paint and for crawlers.

## Custom root template

Set `javelin.inertia.root-template` to a template name and put that file in
`src/main/resources/templates/`. Available variables:

| Variable | Type | Notes |
| --- | --- | --- |
| `pageJson` | String | The page object as JSON, already escaped for a script context |
| `title` | String | Resolved title |
| `assets` | `AssetTags` | `styles`, `modules`, `preloads` — lists of URLs |

`AssetTags` contains URLs, never markup. The template builds the tags:

```html
<link rel="stylesheet" th:each="href : ${assets.styles}" th:href="${href}">
<link rel="modulepreload" th:each="href : ${assets.preloads}" th:href="${href}">
<script type="module" th:each="src : ${assets.modules}" th:src="${src}"></script>
```

## Why `th:utext` appears exactly once

`pageJson` is written with `th:utext` because JSON must not be HTML-escaped. The renderer has
already replaced every character that could break out of the script element:

| Character | Emitted as |
| --- | --- |
| `<` | `\u003C` |
| `>` | `\u003E` |
| `&` | `\u0026` |
| U+2028 | `\u2028` |
| U+2029 | `\u2029` |

Jackson escapes quotes and backslashes. Together this makes `</script>`, `<!--` and `<script>`
inert. Never use `th:utext` anywhere else in the template.

## Response headers you may see

| Header | When |
| --- | --- |
| `X-Inertia: true` | Inertia JSON response |
| `Vary: X-Inertia` | every response the adapter writes |
| `X-Inertia-Location` | 409, telling the client to do a full visit |
| `Location` | 302 or 303 redirect |
