# Vue

Vue 3 through the official `@inertiajs/vue3` package. There is no Javelin Vue package: the
backend speaks the official protocol, so the official client is all you need.

## Install

```bash
npm install @inertiajs/vue3 vue
npm install -D vite @vitejs/plugin-vue typescript
```

## Bootstrap

`src/main.ts`:

```ts
import { createApp, h } from 'vue'
import { createInertiaApp } from '@inertiajs/vue3'

createInertiaApp({
  resolve: (name) => {
    const pages = import.meta.glob('./pages/**/*.vue', { eager: true })
    const page = pages[`./pages/${name}.vue`]
    if (!page) {
      throw new Error(`Unknown Inertia component: ${name}`)
    }
    return page.default
  },
  setup({ el, App, props, plugin }) {
    createApp({ render: () => h(App, props) })
      .use(plugin)
      .mount(el)
  }
})
```

`el` is the `#app` element from the root document. Do not hardcode a selector; the adapter's
template uses `id="app"`.

## Component resolution

`Inertia.render("Users/Index")` becomes `./pages/Users/Index.vue`. The mapping lives entirely in
your `resolve` function, so any convention works — nested folders, prefixes, a barrel file.

Throwing a clear error when the page is missing turns a silent blank screen into a message in the
console. The server cannot do this check: it has no component registry.

## Props

```vue
<script setup lang="ts">
defineProps<{
  title: string
  users: { data: { id: number; name: string }[]; page: number; lastPage: number }
}>()
</script>
```

Props are what the controller passed to `.with(...)`, plus `errors`, `flash` and your shared
props. There is no separate store; `usePage()` gives you everything.

```ts
import { usePage } from '@inertiajs/vue3'

const page = usePage()
const user = page.props.auth?.user
```

## Links

```vue
<script setup lang="ts">
import { Link } from '@inertiajs/vue3'
</script>

<template>
  <Link href="/users">Users</Link>
  <Link href="/users/1" method="put" as="button">Update</Link>
</template>
```

`Link` renders an anchor and intercepts the click. It keeps focus and keyboard behaviour, so do
not replace it with a `div` and a click handler.

## Forms

```vue
<script setup lang="ts">
import { useForm } from '@inertiajs/vue3'

const form = useForm({ name: '', email: '' })

function submit() {
  form.post('/users')
}
</script>

<template>
  <form @submit.prevent="submit">
    <input v-model="form.name" />
    <span v-if="form.errors.name">{{ form.errors.name }}</span>
    <button :disabled="form.processing">Save</button>
  </form>
</template>
```

`useForm` posts JSON. The controller must read it with `@RequestBody`, not `@ModelAttribute`.
Errors set by `InertiaFlash.errors(...)` on the previous request appear as `form.errors`.

## Uploads

```ts
const form = useForm({ avatar: null as File | null })
form.post('/avatar', { forceFormData: true })
```

`forceFormData` makes the client send `multipart/form-data`, which is the only case where
`@ModelAttribute` is the right choice on the server.

## Progress

```ts
import { router } from '@inertiajs/vue3'

router.on('progress', (event) => {
  console.log(event.detail.progress.percentage)
})
```

Provided by the official package. The adapter does not emit anything extra.

## TypeScript

`defineProps<T>()` gives you typed props. If you want a shared type file, describe the page
payload once and import it in every page; the adapter does not generate types, because the prop
shape is a runtime value assembled by your controllers.
