<script setup lang="ts">
import { Link, router } from '@inertiajs/vue3'
import Layout from '../../components/Layout.vue'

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

const props = defineProps<{ title: string; users: Pagination }>()

function destroy(id: number) {
  if (confirm('Delete this user?')) {
    router.delete(`/users/${id}`)
  }
}
</script>

<template>
  <Layout>
    <h1>{{ title }}</h1>

    <p><Link href="/users/create">New user</Link></p>

    <table>
      <thead>
        <tr>
          <th>Name</th>
          <th>Email</th>
          <th></th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="user in props.users.data" :key="user.id">
          <td><Link :href="`/users/${user.id}`">{{ user.name }}</Link></td>
          <td>{{ user.email }}</td>
          <td>
            <Link :href="`/users/${user.id}/edit`">Edit</Link>
            <button class="secondary" @click="destroy(user.id)">Delete</button>
          </td>
        </tr>
      </tbody>
    </table>

    <p>
      Page {{ props.users.page }} of {{ props.users.lastPage }}
      ({{ props.users.total }} total)
    </p>

    <p>
      <Link v-if="props.users.page > 1" :href="`/users?page=${props.users.page - 1}`">
        Previous
      </Link>
      <Link v-if="props.users.page < props.users.lastPage" :href="`/users?page=${props.users.page + 1}`">
        Next
      </Link>
    </p>
  </Layout>
</template>
