# React

React 18 and 19 through the official `@inertiajs/react` package. There is no Javelin React
package: the backend speaks the official protocol, so the official client is all you need.

## Install

```bash
npm install @inertiajs/react react react-dom
npm install -D vite @vitejs/plugin-react typescript @types/react @types/react-dom
```

## Bootstrap

`src/main.tsx`:

```tsx
import { createRoot } from 'react-dom/client'
import { createInertiaApp } from '@inertiajs/react'

createInertiaApp({
  resolve: (name) => {
    const pages = import.meta.glob('./pages/**/*.tsx', { eager: true })
    const page = pages[`./pages/${name}.tsx`]
    if (!page) {
      throw new Error(`Unknown Inertia component: ${name}`)
    }
    return page
  },
  setup({ el, App, props }) {
    createRoot(el).render(<App {...props} />)
  }
})
```

`el` is the `#app` element from the root document. Do not hardcode a selector.

`StrictMode` is safe to use; the example app runs with it.

## Component resolution

`Inertia.render("Users/Index")` becomes `./pages/Users/Index.tsx`. The mapping lives in your
`resolve` function, so the convention is yours.

## Props

```tsx
interface Pagination {
  data: { id: number; name: string }[]
  page: number
  lastPage: number
}

export default function UsersIndex({ title, users }: { title: string; users: Pagination }) {
  return (
    <>
      <h1>{title}</h1>
      {users.data.map((user) => (
        <li key={user.id}>{user.name}</li>
      ))}
    </>
  )
}
```

Props are what the controller passed to `.with(...)`, plus `errors`, `flash` and your shared
props. `usePage()` gives you all of them:

```tsx
import { usePage } from '@inertiajs/react'

const { props } = usePage<{ auth?: { user: string } }>()
```

## Links

```tsx
import { Link } from '@inertiajs/react'

<Link href="/users">Users</Link>
<Link href="/users/1" method="put" as="button">Update</Link>
```

## Forms

```tsx
import { useForm } from '@inertiajs/react'

const form = useForm({ name: '', email: '' })

function submit(event: React.FormEvent) {
  event.preventDefault()
  form.post('/users')
}
```

Controlled inputs need `setData`:

```tsx
<input
  value={form.data.name}
  onChange={(event) => form.setData('name', event.target.value)}
/>
{form.errors.name ? <span>{form.errors.name}</span> : null}
```

`useForm` posts JSON. The controller must read it with `@RequestBody`.

## Uploads

```tsx
form.post('/avatar', { forceFormData: true })
```

## Progress

```tsx
import { router } from '@inertiajs/react'

router.on('progress', (event) => {
  console.log(event.detail.progress.percentage)
})
```

## React 19

Verified with React 19.3. The only differences from React 18 are the `react` and `react-dom`
versions in `package.json`. No adapter configuration changes.

## Equivalence with Vue

Both examples in this repository hit the same backend API and pass the same server-side test
suite. The backend has no branch for the frontend framework: only the page payload and the
response headers cross the boundary.
