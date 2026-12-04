import { Link } from '@inertiajs/react'
import Layout from '../../components/Layout'

interface User {
  id: number
  name: string
  email: string
}

export default function UsersShow({ title, user }: { title: string; user: User }) {
  return (
    <Layout>
      <h1>{title}</h1>

      <p>Email: {user.email}</p>

      <p>
        <Link href={`/users/${user.id}/edit`}>Edit</Link>
        <Link href="/users">Back to list</Link>
      </p>
    </Layout>
  )
}
