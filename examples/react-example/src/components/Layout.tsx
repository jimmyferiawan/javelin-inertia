import type { ReactNode } from 'react'
import { Link, usePage } from '@inertiajs/react'

interface PageProps {
  flash?: Record<string, string>
  errors?: Record<string, string>
  [key: string]: unknown
}

export default function Layout({ children }: { children: ReactNode }) {
  const { props } = usePage<PageProps>()
  const flash = props.flash ?? {}
  const errors = props.errors ?? {}

  return (
    <div className="shell">
      <nav>
        <Link href="/">Dashboard</Link>
        <Link href="/users">Users</Link>
      </nav>

      {flash.success ? <p className="flash">{flash.success}</p> : null}
      {errors.message ? <p className="error">{errors.message}</p> : null}

      <main>{children}</main>
    </div>
  )
}
