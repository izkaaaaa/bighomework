<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const menu = [
  { path: '/home', label: '大厅' },
  { path: '/publish', label: '发布' },
  { path: '/my-claims', label: '我的认领' },
  { path: '/my-notices', label: '通知' },
]

const links = computed(() => {
  if (userStore.isAdmin) {
    return [
      ...menu,
      { path: '/admin', label: '管理' },
      { path: '/admin/categories', label: '分类管理' },
    ]
  }
  return menu
})

const isActive = (path: string) => route.path === path || route.path.startsWith(`${path}/`)
</script>

<template>
  <div class="page">
    <header class="header">
      <div class="container header__inner">
        <div class="brand" @click="router.push('/home')">校园失物招领</div>
        <nav class="topnav">
          <button
            v-for="item in links"
            :key="item.path"
            class="topnav__item"
            :class="{ 'topnav__item--current': isActive(item.path) }"
            @click="router.push(item.path)"
          >
            {{ item.label }}
          </button>
        </nav>
        <div class="user">
          <span class="user__name">{{ userStore.userInfo?.realName }}</span>
          <button class="ghost" @click="userStore.clearToken(); router.replace('/login')">退出</button>
        </div>
      </div>
    </header>

    <main class="main">
      <router-view />
    </main>
  </div>
</template>

<style scoped>
.page {
  min-height: 100vh;
  background: #f7f5f2;
  color: #2b2118;
  font-family: 'Georgia', 'Songti SC', 'SimSun', 'Times New Roman', serif;
}

.container {
  max-width: 1100px;
  margin: 0 auto;
  padding: 0 28px;
}

.header {
  border-bottom: 1px solid #e7e0d8;
  background: rgba(247, 245, 242, 0.85);
  backdrop-filter: blur(10px);
  position: sticky;
  top: 0;
  z-index: 20;
}

.header__inner {
  display: grid;
  grid-template-columns: auto 1fr auto;
  align-items: center;
  gap: 28px;
  height: 64px;
}

.brand {
  font-size: 19px;
  letter-spacing: 0.4px;
  font-weight: 600;
  cursor: pointer;
  color: #1a1209;
}

.topnav {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
}

.topnav__item {
  border: none;
  background: transparent;
  padding: 10px 14px;
  color: #6b5d4f;
  cursor: pointer;
  font-family: inherit;
  font-size: 14px;
  letter-spacing: 0.2px;
  border-radius: 10px;
  transition: background 0.2s ease, color 0.2s ease;
}

.topnav__item:hover {
  background: #ede7df;
  color: #2b2118;
}

.topnav__item--current {
  background: #2b2118;
  color: #f7f5f2;
}

.topnav__item--current:hover {
  background: #3d3126;
  color: #f7f5f2;
}

.user {
  display: flex;
  align-items: center;
  gap: 14px;
  justify-self: end;
  color: #6b5d4f;
  font-family: system-ui, -apple-system, 'PingFang SC', 'Microsoft YaHei', sans-serif;
  font-size: 13px;
}

.user__name {
  font-weight: 500;
}

.ghost {
  border: 1px solid #e7e0d8;
  background: transparent;
  padding: 7px 12px;
  border-radius: 9px;
  color: #6b5d4f;
  cursor: pointer;
  font-family: inherit;
  transition: background 0.2s ease;
}

.ghost:hover {
  background: #ede7df;
}

.main {
  padding: 36px 0 60px;
}
</style>
