<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { listCategories } from '@/api/category'
import { createItem, type ItemPayload } from '@/api/item'
import { showMessage } from '@/utils/message'

const router = useRouter()
const categories = ref<Array<{ id: number; categoryName: string }>>([])
const submitting = ref(false)
const form = ref<ItemPayload>({
  categoryId: 0,
  title: '',
  description: '',
  location: '',
  type: 0,
  imagePath: '',
})

const loadCategories = async () => {
  categories.value = await listCategories()
}

const submitForm = async () => {
  submitting.value = true
  try {
    if (!form.value.title.trim() || !form.value.description.trim() || !form.value.location.trim()) {
      showMessage('请填写标题、详细描述和地点', 'warning')
      return
    }
    if (!form.value.categoryId) {
      showMessage('请选择物品分类', 'warning')
      return
    }
    await createItem({
      categoryId: form.value.categoryId,
      title: form.value.title.trim(),
      description: form.value.description.trim(),
      location: form.value.location.trim(),
      type: form.value.type,
      imagePath: form.value.imagePath.trim() || undefined,
    })
    showMessage('发布成功，返回首页', 'success')
    router.replace('/home')
  } catch (error) {
    // 全局消息已由请求拦截器提示
  } finally {
    submitting.value = false
  }
}

onMounted(loadCategories)
</script>

<template>
  <div class="page">
    <div class="container">
      <h1 class="title">发布信息</h1>
      <p class="subtitle">请尽量描述清楚地点、时间和物品特征。</p>

      <form class="form" @submit.prevent="submitForm">
        <label class="field">
          <span class="field__label">类型</span>
          <select v-model="form.type" class="field__input">
            <option :value="0">寻物</option>
            <option :value="1">招领</option>
          </select>
        </label>

        <label class="field">
          <span class="field__label">分类</span>
          <select v-model="form.categoryId" class="field__input">
            <option :value="0">请选择分类</option>
            <option v-for="cat in categories" :key="cat.id" :value="cat.id">{{ cat.categoryName }}</option>
          </select>
        </label>

        <label class="field">
          <span class="field__label">标题</span>
          <input v-model="form.title" class="field__input" placeholder="简明扼要地描述物品" maxlength="100" />
        </label>

        <label class="field">
          <span class="field__label">地点</span>
          <input v-model="form.location" class="field__input" placeholder="例如：图书馆三楼、操场看台" />
        </label>

        <label class="field">
          <span class="field__label">详细描述</span>
          <textarea v-model="form.description" class="field__input field__textarea" placeholder="颜色、品牌、时间、包装物等关键信息" />
        </label>

        <label class="field">
          <span class="field__label">图片链接（选填）</span>
          <input v-model="form.imagePath" class="field__input" placeholder="粘贴可访问的图片地址" />
        </label>

        <div class="actions">
          <button class="btn" :disabled="submitting" type="submit">
            {{ submitting ? '提交中...' : '发布' }}
          </button>
          <button class="ghost" type="button" @click="router.back()">返回</button>
        </div>
      </form>
    </div>
  </div>
</template>

<style scoped>
.page {
  color: #2b2118;
  background: #f7f5f2;
}

.container {
  max-width: 900px;
  margin: 0 auto;
  padding: 0 28px;
}

.title {
  font-size: 30px;
  font-weight: 500;
  margin: 0 0 6px;
  letter-spacing: 0.3px;
}

.subtitle {
  color: #7a6b5a;
  margin: 0 0 28px;
  font-size: 14px;
}

.form {
  background: #ffffff;
  border: 1px solid #e7e0d8;
  border-radius: 14px;
  padding: 22px 24px;
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.field {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.field__label {
  font-size: 13px;
  color: #5c4f40;
}

.field__input {
  padding: 12px 14px;
  border: 1px solid #e7e0d8;
  border-radius: 10px;
  background: #ffffff;
  color: #2b2118;
  font-size: 14px;
  outline: none;
}

.field__input::placeholder {
  color: #b5a998;
}

.field__textarea {
  min-height: 120px;
  resize: vertical;
}

.field__input:focus {
  border-color: #a68b6c;
}

.actions {
  display: flex;
  gap: 12px;
  justify-content: flex-end;
  margin-top: 4px;
}

.btn {
  padding: 12px 18px;
  background: #2b2118;
  color: #f7f5f2;
  border: none;
  border-radius: 10px;
  cursor: pointer;
  font-family: inherit;
  font-size: 14px;
}

.btn:disabled {
  opacity: 0.65;
  cursor: not-allowed;
}

.ghost {
  padding: 12px 18px;
  background: transparent;
  color: #5c4f40;
  border: 1px solid #e7e0d8;
  border-radius: 10px;
  cursor: pointer;
  font-family: inherit;
  font-size: 14px;
}

.ghost:hover {
  background: #f2ede6;
}
</style>
