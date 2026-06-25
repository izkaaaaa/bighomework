<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores'

const router = useRouter()
const userStore = useUserStore()

const form = ref({ username: '', password: '' })
const loading = ref(false)
const errorMsg = ref('')

const submit = async () => {
  errorMsg.value = ''
  
  // 简单验证
  if (!form.value.username.trim()) {
    errorMsg.value = '请输入用户名'
    return
  }
  if (!form.value.password) {
    errorMsg.value = '请输入密码'
    return
  }
  
  loading.value = true
  try {
    console.log('正在登录...', form.value)
    await userStore.login(form.value)
    console.log('登录成功!')
    console.log('token:', userStore.token)
    console.log('isLoggedIn:', userStore.isLoggedIn)
    await router.push('/home')
    console.log('跳转完成，当前路径:', router.currentRoute.value.path)
  } catch (error: any) {
    console.error('登录失败:', error)
    errorMsg.value = error?.message || '登录失败，请重试'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="wrap">
    <div class="card">
      <h1 class="heading">登录</h1>
      <p class="sub">进入校园失物招领</p>

      <form class="form" @submit.prevent="submit">
        <label class="field">
          <span class="label">用户名</span>
          <input v-model="form.username" class="input" placeholder="请输入用户名" autocomplete="username" />
        </label>
        <label class="field">
          <span class="label">密码</span>
          <input v-model="form.password" type="password" class="input" placeholder="请输入密码" autocomplete="current-password" />
        </label>

        <div v-if="errorMsg" class="error-box">
          {{ errorMsg }}
        </div>

        <button class="btn" :disabled="loading" type="submit">
          {{ loading ? '登录中...' : '登录' }}
        </button>
      </form>

      <div class="alt">
        还没有账号？
        <router-link class="link" to="/register">注册</router-link>
      </div>
    </div>
  </div>
</template>

<style scoped>
.wrap {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 28px;
  background: #f7f5f2;
  color: #2b2118;
}

.card {
  width: 100%;
  max-width: 400px;
}

.heading {
  font-size: 32px;
  font-weight: 500;
  letter-spacing: 0.3px;
  margin: 0 0 6px;
}

.sub {
  color: #7a6b5a;
  margin: 0 0 30px;
  font-size: 14px;
  letter-spacing: 0.2px;
}

.form {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.field {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.label {
  font-size: 13px;
  color: #5c4f40;
  letter-spacing: 0.2px;
}

.input {
  padding: 12px 14px;
  border: 1px solid #e7e0d8;
  border-radius: 10px;
  background: #ffffff;
  font-size: 14px;
  outline: none;
  color: #2b2118;
}

.input::placeholder {
  color: #b5a998;
}

.input:focus {
  border-color: #a68b6c;
}

.btn {
  margin-top: 6px;
  padding: 13px;
  background: #2b2118;
  color: #f7f5f2;
  border: none;
  border-radius: 10px;
  font-size: 14px;
  letter-spacing: 0.3px;
  cursor: pointer;
}

.btn:disabled {
  opacity: 0.65;
  cursor: not-allowed;
}

.alt {
  margin-top: 20px;
  color: #7a6b5a;
  font-size: 13px;
}

.error-box {
  padding: 12px 14px;
  background: #fee2e2;
  border: 1px solid #fca5a5;
  border-radius: 8px;
  color: #dc2626;
  font-size: 13px;
  text-align: center;
}

.link {
  color: #8c6b4a;
  text-decoration: underline;
  text-underline-offset: 3px;
}
</style>
