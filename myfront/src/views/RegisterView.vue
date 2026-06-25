<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores'

const router = useRouter()
const userStore = useUserStore()

const form = ref({ username: '', realName: '', password: '', phone: '' })
const loading = ref(false)

const submit = async () => {
  loading.value = true
  try {
    await userStore.register(form.value)
    router.replace('/login')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="wrap">
    <div class="card">
      <h1 class="heading">注册</h1>
      <p class="sub">创建账号后即可发布和认领</p>

      <form class="form" @submit.prevent="submit">
        <label class="field">
          <span class="label">用户名</span>
          <input v-model="form.username" class="input" placeholder="用于登录" />
        </label>
        <label class="field">
          <span class="label">真实姓名</span>
          <input v-model="form.realName" class="input" placeholder="便于身份核实" />
        </label>
        <label class="field">
          <span class="label">密码</span>
          <input v-model="form.password" type="password" class="input" placeholder="至少 6 位" />
        </label>
        <label class="field">
          <span class="label">手机号（选填）</span>
          <input v-model="form.phone" class="input" placeholder="用于联系" />
        </label>

        <button class="btn" :disabled="loading" type="submit">
          {{ loading ? '注册中...' : '注册' }}
        </button>
      </form>

      <div class="alt">
        已有账号？
        <router-link class="link" to="/login">登录</router-link>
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

.link {
  color: #8c6b4a;
  text-decoration: underline;
  text-underline-offset: 3px;
}
</style>
