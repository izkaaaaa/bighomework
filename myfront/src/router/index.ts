import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/login',
      name: 'login',
      component: () => import('@/views/LoginView.vue'),
      meta: { title: '登录', guest: true },
    },
    {
      path: '/register',
      name: 'register',
      component: () => import('@/views/RegisterView.vue'),
      meta: { title: '注册', guest: true },
    },
    {
      path: '/',
      component: () => import('@/components/AppShell.vue'),
      redirect: '/home',
      children: [
        {
          path: 'home',
          name: 'home',
          component: () => import('@/views/HomeView.vue'),
          meta: { title: '大厅', auth: true },
        },
        {
          path: 'items/:id',
          name: 'itemDetail',
          component: () => import('@/views/ItemDetailView.vue'),
          meta: { title: '物品详情', auth: true },
        },
        {
          path: 'publish',
          name: 'publish',
          component: () => import('@/views/ItemPublishView.vue'),
          meta: { title: '发布信息', auth: true },
        },
        {
          path: 'my-claims',
          name: 'myClaims',
          component: () => import('@/views/MyClaimsView.vue'),
          meta: { title: '我的认领', auth: true },
        },
        {
          path: 'my-notices',
          name: 'myNotices',
          component: () => import('@/views/MyNoticesView.vue'),
          meta: { title: '我的通知', auth: true },
        },
        {
          path: 'admin',
          name: 'admin',
          component: () => import('@/views/AdminDashboardView.vue'),
          meta: { title: '管理后台', auth: true, role: 1 },
        },
        {
          path: 'admin/categories',
          name: 'adminCategories',
          component: () => import('@/views/AdminCategoriesView.vue'),
          meta: { title: '分类管理', auth: true, role: 1 },
        },
      ],
    },
    { path: '/:pathMatch(.*)*', redirect: '/home' },
  ],
})

router.beforeEach((to) => {
  const userStore = useUserStore()
  document.title = (to.meta.title as string) || '校园失物招领'

  if (to.meta.guest && userStore.isLoggedIn) {
    return '/home'
  }

  if (to.meta.auth && !userStore.isLoggedIn) {
    return '/login'
  }

  if ((to.meta.role as number) && userStore.userInfo?.role !== (to.meta.role as number)) {
    return '/home'
  }

  return true
})

export default router
