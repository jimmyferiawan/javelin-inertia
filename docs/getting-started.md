# Getting started

This walks through an empty Spring Boot project to a page that renders in Vue, with SPA
navigation working.

## 1. Create the project

Use [start.spring.io](https://start.spring.io) or your IDE. Requirements:

- Java 17 or newer
- Spring Boot 3.5.x
- Dependencies: **Spring Web**, **Thymeleaf**

## 2. Add Javelin Inertia

```xml
<dependency>
    <groupId>io.github.jimmyferiawan</groupId>
    <artifactId>javelin-inertia-spring-boot-starter</artifactId>
    <version>1.0.0</version>
</dependency>
```

Nothing else to register: auto-configuration activates when a servlet `DispatcherServlet` is on
the classpath.

## 3. Add the frontend

```bash
npm create vite@latest frontend -- --template vue-ts
cd frontend
npm install
npm install @inertiajs/vue3
```

`vite.config.ts`, pointing the build output at the Spring Boot classpath:

```ts
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  build: {
    manifest: true,
    outDir: '../src/main/resources/static',
    emptyOutDir: true,
    rollupOptions: { input: 'src/main.ts' }
  }
})
```

## 4. Bootstrap Inertia

`src/main.ts`:

```ts
import { createApp, h } from 'vue'
import { createInertiaApp } from '@inertiajs/vue3'

createInertiaApp({
  resolve: (name) => {
    const pages = import.meta.glob('./pages/**/*.vue', { eager: true })
    const page = pages[`./pages/${name}.vue`]
    if (!page) throw new Error(`Unknown Inertia component: ${name}`)
    return page.default
  },
  setup({ el, App, props, plugin }) {
    createApp({ render: () => h(App, props) }).use(plugin).mount(el)
  }
})
```

`src/pages/Users/Index.vue`:

```vue
<script setup lang="ts">
defineProps<{ title: string; users: { id: number; name: string }[] }>()
</script>

<template>
  <h1>{{ title }}</h1>
  <ul>
    <li v-for="user in users" :key="user.id">{{ user.name }}</li>
  </ul>
</template>
```

## 5. Return the page

```java
@Controller
public class UserController {

    @GetMapping("/users")
    public InertiaResponse index() {
        return Inertia.render("Users/Index")
            .with("title", "Users")
            .with("users", List.of(
                Map.of("id", 1, "name", "Ada Lovelace"),
                Map.of("id", 2, "name", "Grace Hopper")));
    }
}
```

The component name `Users/Index` maps to `src/pages/Users/Index.vue`.

## 6. Run it

Development, two terminals:

```bash
npm run dev          # Vite on 5173
```

```bash
./mvnw spring-boot:run -Dspring-boot.run.arguments=--javelin.inertia.vite.dev-server-url=http://localhost:5173
```

Or set it once in `application-dev.yml` and use a profile. Open http://localhost:8080/users.

Production:

```bash
npm run build
./mvnw package
java -jar target/app.jar
```

## What to read next

- [Partial reloads](partial-reloads.md) — stop loading data you do not display
- [Validation](validation.md) — form errors without a redirect dance
- [Redirects](redirects.md) — why 303 appears in your logs
- [Troubleshooting](troubleshooting.md) — blank page, 406, unknown component
