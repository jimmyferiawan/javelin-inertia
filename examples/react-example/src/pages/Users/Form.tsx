import { Link, useForm } from '@inertiajs/react'
import Layout from '../../components/Layout'

interface User {
  id: number
  name: string
  email: string
}

export default function UsersForm({
  title,
  user,
  action
}: {
  title: string
  user: User | null
  action: string
}) {
  const form = useForm({
    name: user?.name ?? '',
    email: user?.email ?? ''
  })

  function submit(event: React.FormEvent) {
    event.preventDefault()
    if (user) {
      form.put(action)
    } else {
      form.post(action)
    }
  }

  return (
    <Layout>
      <h1>{title}</h1>

      <form onSubmit={submit}>
        <p>
          <label htmlFor="name">Name</label>
          <input
            id="name"
            type="text"
            value={form.data.name}
            onChange={(event) => form.setData('name', event.target.value)}
          />
          {form.errors.name ? <span className="error">{form.errors.name}</span> : null}
        </p>

        <p>
          <label htmlFor="email">Email</label>
          <input
            id="email"
            type="email"
            value={form.data.email}
            onChange={(event) => form.setData('email', event.target.value)}
          />
          {form.errors.email ? <span className="error">{form.errors.email}</span> : null}
        </p>

        <p>
          <button type="submit" disabled={form.processing}>
            {user ? 'Save' : 'Create'}
          </button>
          <Link href="/users">Cancel</Link>
        </p>
      </form>
    </Layout>
  )
}
