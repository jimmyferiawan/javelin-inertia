<script setup lang="ts">
import { Link, useForm } from '@inertiajs/vue3'
import Layout from '../../components/Layout.vue'

interface User {
  id: number
  name: string
  email: string
}

const props = defineProps<{
  title: string
  user: User | null
  action: string
}>()

const form = useForm({
  name: props.user?.name ?? '',
  email: props.user?.email ?? ''
})

function submit() {
  if (props.user) {
    form.put(props.action)
  } else {
    form.post(props.action)
  }
}
</script>

<template>
  <Layout>
    <h1>{{ title }}</h1>

    <form @submit.prevent="submit">
      <p>
        <label for="name">Name</label>
        <input id="name" v-model="form.name" type="text" />
        <span v-if="form.errors.name" class="error">{{ form.errors.name }}</span>
      </p>

      <p>
        <label for="email">Email</label>
        <input id="email" v-model="form.email" type="email" />
        <span v-if="form.errors.email" class="error">{{ form.errors.email }}</span>
      </p>

      <p>
        <button type="submit" :disabled="form.processing">
          {{ props.user ? 'Save' : 'Create' }}
        </button>
        <Link href="/users">Cancel</Link>
      </p>
    </form>
  </Layout>
</template>
