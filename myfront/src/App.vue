<script setup lang="ts">
import { onMounted } from 'vue'
import { useUserStore } from '@/stores'
import router from '@/router'

const userStore = useUserStore()

onMounted(() => {
  if (!userStore.isLoggedIn && router.currentRoute.value.path !== '/login' && router.currentRoute.value.path !== '/register') {
    router.replace('/login')
  }
})
</script>

<template>
  <router-view />
</template>

<style>
:root {
  color-scheme: light;
  font-family: 'PingFang SC', 'Microsoft YaHei', system-ui, -apple-system, sans-serif;
  line-height: 1.5;
  background: #f5f7fa;
  color: #1f2937;
}

* {
  box-sizing: border-box;
}

body {
  margin: 0;
}

a {
  color: #2563eb;
  text-decoration: none;
}

.app-message {
  position: fixed;
  left: 50%;
  top: 24px;
  transform: translateX(-50%) translateY(-20px);
  padding: 12px 18px;
  border-radius: 12px;
  color: #fff;
  font-weight: 500;
  opacity: 0;
  box-shadow: 0 10px 30px rgba(15, 23, 42, 0.18);
  transition: transform 0.2s ease, opacity 0.2s ease;
  z-index: 9999;
}

.app-message-visible {
  opacity: 1;
  transform: translateX(-50%) translateY(0);
}

.app-message-success {
  background: linear-gradient(135deg, #16a34a, #22c55e);
}

.app-message-error {
  background: linear-gradient(135deg, #dc2626, #ef4444);
}

.app-message-warning {
  background: linear-gradient(135deg, #d97706, #f59e0b);
}

.app-message-info {
  background: linear-gradient(135deg, #2563eb, #60a5fa);
}
</style>
