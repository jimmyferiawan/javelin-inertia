<script setup lang="ts">
import { computed } from 'vue'
import { Link, usePage } from '@inertiajs/vue3'

const page = usePage()
const flash = computed(() => (page.props.flash ?? {}) as Record<string, string>)
const errors = computed(() => (page.props.errors ?? {}) as Record<string, string>)
</script>

<template>
  <div class="shell">
    <nav>
      <Link href="/">Dashboard</Link>
      <Link href="/users">Users</Link>
    </nav>

    <p v-if="flash.success" class="flash">{{ flash.success }}</p>

    <p v-if="errors.message" class="error">{{ errors.message }}</p>

    <main>
      <slot />
    </main>
  </div>
</template>

<style>
body {
  font-family: system-ui, sans-serif;
  margin: 0;
  background: #f6f7f9;
  color: #1c1f23;
}

.shell {
  max-width: 46rem;
  margin: 0 auto;
  padding: 1.5rem;
}

nav {
  display: flex;
  gap: 1rem;
  padding-bottom: 1rem;
  border-bottom: 1px solid #dcdfe4;
  margin-bottom: 1.5rem;
}

nav a {
  color: #1c1f23;
  text-decoration: none;
  font-weight: 600;
}

.flash {
  background: #e3f5e9;
  border: 1px solid #9ed4b1;
  padding: 0.6rem 0.8rem;
  border-radius: 6px;
}

.error {
  color: #a4262c;
  margin: 0.25rem 0 0;
  font-size: 0.875rem;
}

table {
  width: 100%;
  border-collapse: collapse;
}

th,
td {
  text-align: left;
  padding: 0.5rem;
  border-bottom: 1px solid #dcdfe4;
}

button {
  font: inherit;
  padding: 0.4rem 0.8rem;
  border: 1px solid #1c1f23;
  background: #1c1f23;
  color: #fff;
  border-radius: 6px;
  cursor: pointer;
}

button.secondary {
  background: transparent;
  color: #1c1f23;
}

td a {
  margin-right: 0.5rem;
}

input {
  font: inherit;
  padding: 0.4rem 0.6rem;
  border: 1px solid #b6bcc4;
  border-radius: 6px;
  width: 100%;
  box-sizing: border-box;
}
</style>
