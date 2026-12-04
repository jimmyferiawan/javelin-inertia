<script setup lang="ts">
import { Link } from '@inertiajs/vue3'
import Layout from '../components/Layout.vue'

defineProps<{ title: string; userCount: number }>()
</script>

<template>
  <Layout>
    <h1>{{ title }}</h1>
    <p>{{ userCount }} users in the store.</p>
    <p><Link href="/users">Browse users</Link></p>
  </Layout>
</template>
