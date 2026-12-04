import { Link, router } from '@inertiajs/react'
import Layout from '../../components/Layout'

interface User {
  id: number
  name: string
  email: string
}

interface Pagination {
  data: User[]
  page: number
  perPage: number
  total: number
  lastPage: number
}

export default function UsersIndex({ title, users }: { title: string; users: Pagination }) {
  function destroy(id: number) {
    if (confirm('Delete this user?')) {
      router.delete(`/users/${id}`)
    }
  }

  return (
    <Layout>
      <h1>{title}</h1>

      <p>
        <Link href="/users/create">New user</Link>
      </p>

      <table>
        <thead>
          <tr>
            <th>Name</th>
            <th>Email</th>
            <th></th>
          </tr>
        </thead>
        <tbody>
          {users.data.map((user) => (
            <tr key={user.id}>
              <td>
                <Link href={`/users/${user.id}`}>{user.name}</Link>
              </td>
              <td>{user.email}</td>
              <td>
                <Link href={`/users/${user.id}/edit`}>Edit</Link>
                <button className="secondary" onClick={() => destroy(user.id)}>
                  Delete
                </button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>

      <p>
        Page {users.page} of {users.lastPage} ({users.total} total)
      </p>

      <p>
        {users.page > 1 ? <Link href={`/users?page=${users.page - 1}`}>Previous</Link> : null}
        {users.page < users.lastPage ? (
          <Link href={`/users?page=${users.page + 1}`}>Next</Link>
        ) : null}
      </p>
    </Layout>
  )
}
