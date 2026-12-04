# Deployment

## Build order

The frontend build must run before the Java package step, because the manifest and the hashed
assets go into `src/main/resources/static`.

```bash
npm ci
npm run build
./mvnw clean package
```

If you run Maven first, the JAR has no manifest and, with `javelin.inertia.vite.enabled=true`,
the application fails at startup with a message naming the missing path.

## Maven build

```bash
./mvnw -DskipTests package          # JAR without running tests
./mvnw verify                       # tests, checkstyle, sources, javadoc
./mvnw -Prelease deploy             # sign and upload to the Maven Central Portal
```

The Maven Wrapper is committed, so a machine with only a JDK can build.

## Production frontend build

`vite.config.ts`:

```ts
export default defineConfig({
  plugins: [vue()],
  build: {
    manifest: true,
    outDir: 'src/main/resources/static',
    emptyOutDir: true,
    rollupOptions: { input: 'src/main.ts' }
  }
})
```

Output:

```
src/main/resources/static/
├── .vite/manifest.json
└── assets/
    ├── main-CQbrsMLd.css
    └── main-Dc0D1ZRF.js
```

## JAR packaging

`spring-boot-maven-plugin` produces an executable JAR with `static/` and `templates/` inside:

```bash
java -jar target/app.jar
```

For a servlet container deployment, exclude the plugin's repackage goal and ship a WAR instead.

## Environment variables

Spring Boot maps environment variables to properties, so every key in
[configuration](configuration.md) can be set without touching a file:

```bash
JAVELIN_INERTIA_VITE_ENABLED=true
JAVELIN_INERTIA_VITE_ENTRY=src/main.ts
JAVELIN_INERTIA_DEFAULT_TITLE=Acme
```

Useful in containers where the same image runs in several environments.

## Reverse proxy

The client needs the real request URI to build `url`, and the real host for absolute redirects.
Forward the standard headers and keep them:

```nginx
location / {
    proxy_pass http://app:8080;
    proxy_set_header Host $host;
    proxy_set_header X-Forwarded-Proto $scheme;
    proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
}
```

and in Spring:

```yaml
server:
  forward-headers-strategy: framework
```

Without this, `url` can come back as `/` and version-mismatch redirects point at the wrong host.

## Asset hosting

Two options:

1. **Inside the JAR** (default). Simple, one artifact to deploy, Spring serves `/assets/**`.
2. **On a CDN.** Set `javelin.inertia.vite.base` to the CDN origin, for example
   `https://cdn.example.com/app/`, and upload the `assets/` directory there. The manifest stays
   in the JAR; only the URLs change.

With a CDN, set a long cache lifetime on hashed filenames. They never change content, so
`Cache-Control: public, max-age=31536000, immutable` is correct.

## Session configuration

If the client ever posts from a page served over a different host, session cookies need
`SameSite` and `Secure`. Also disable URL rewriting so session ids do not leak into redirect
targets and then into the Inertia `url` prop:

```yaml
server:
  servlet:
    session:
      tracking-modes: cookie
      cookie:
        http-only: true
        secure: true
        same-site: lax
```

## Health and readiness

The adapter adds no endpoints. Use Spring Boot Actuator as usual; `/actuator/**` is untouched
because only `InertiaResponse` and `InertiaLocation` are intercepted.

## Checklist

- [ ] `npm run build` before `./mvnw package`
- [ ] `javelin.inertia.vite.enabled=true` in production
- [ ] `javelin.inertia.vite.entry` matches the Vite input
- [ ] `server.forward-headers-strategy=framework` behind a proxy
- [ ] `tracking-modes: cookie`
- [ ] CSRF cookie readable if the client posts (`withHttpOnlyFalse()`)
- [ ] Hashed assets served with a long cache lifetime
