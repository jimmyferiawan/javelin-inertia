import Layout from '../components/Layout'

export default function Dashboard({ title, userCount }: { title: string; userCount: number }) {
  return (
    <Layout>
      <h1>{title}</h1>
      <p>{userCount} users in the store.</p>
    </Layout>
  )
}
