<script setup lang="ts">
import { Link } from '@inertiajs/vue3'
import Layout from '../../components/Layout.vue'

defineProps<{ title: string; id: number }>()
</script>

<template>
  <Layout>
    <h1>{{ title }}</h1>
    <p>No user with id {{ id }}.</p>
    <p><Link href="/users">Back to list</Link></p>
  </Layout>
</template>
