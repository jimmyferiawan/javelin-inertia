<script setup lang="ts">
import { Link } from '@inertiajs/vue3'
import Layout from '../../components/Layout.vue'

interface User {
  id: number
  name: string
  email: string
}

defineProps<{ title: string; user: User }>()
</script>

<template>
  <Layout>
    <h1>{{ title }}</h1>

    <p>Email: {{ user.email }}</p>

    <p>
      <Link :href="`/users/${user.id}/edit`">Edit</Link>
      <Link href="/users">Back to list</Link>
    </p>
  </Layout>
</template>
