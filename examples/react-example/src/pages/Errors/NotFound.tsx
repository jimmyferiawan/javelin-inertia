import { Link } from '@inertiajs/react'
import Layout from '../../components/Layout'

export default function NotFound({ title, id }: { title: string; id: number }) {
  return (
    <Layout>
      <h1>{title}</h1>
      <p>No user with id {id}.</p>
      <p>
        <Link href="/users">Back to list</Link>
      </p>
    </Layout>
  )
}
