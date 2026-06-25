<script setup lang="ts">
import { ref, onMounted } from 'vue'
import {
  listCategories,
  createCategory,
  updateCategory,
  deleteCategory,
  type CategoryItem,
} from '@/api/category'
import { showMessage } from '@/utils/message'

const categories = ref<CategoryItem[]>([])
const loading = ref(true)
const submitting = ref(false)

const showModal = ref(false)
const isEditing = ref(false)
const editingId = ref<number | null>(null)
const form = ref({ categoryName: '', sortOrder: 0 })

const openAdd = () => {
  isEditing.value = false
  editingId.value = null
  form.value = { categoryName: '', sortOrder: categories.value.length }
  showModal.value = true
}

const openEdit = (cat: CategoryItem) => {
  isEditing.value = true
  editingId.value = cat.id
  form.value = { categoryName: cat.categoryName, sortOrder: cat.sortOrder }
  showModal.value = true
}

const load = async () => {
  loading.value = true
  try {
    categories.value = await listCategories()
  } finally {
    loading.value = false
  }
}

const doSubmit = async () => {
  if (!form.value.categoryName.trim()) {
    showMessage('请填写分类名称', 'warning')
    return
  }
  submitting.value = true
  try {
    if (isEditing.value && editingId.value !== null) {
      await updateCategory(editingId.value, form.value)
      showMessage('修改成功', 'success')
    } else {
      await createCategory(form.value)
      showMessage('新增成功', 'success')
    }
    showModal.value = false
    await load()
  } finally {
    submitting.value = false
  }
}

const doDelete = async (id: number) => {
  if (!confirm('确定删除该分类吗？')) return
  try {
    await deleteCategory(id)
    showMessage('删除成功', 'success')
    await load()
  } catch {
    // global error
  }
}

onMounted(load)
</script>

<template>
  <div class="page">
    <div class="container">
      <div class="head">
        <div>
          <h1 class="title">分类管理</h1>
          <p class="desc">管理失物招领的物品分类，修改后主页标签将同步更新。</p>
        </div>
        <button class="btn" @click="openAdd">新增分类</button>
      </div>

      <div v-if="loading" class="empty">加载中...</div>
      <div v-else-if="!categories.length" class="empty">暂无分类</div>
      <div v-else class="list">
        <div class="list__head">
          <span class="col col--name">分类名称</span>
          <span class="col col--order">排序值</span>
          <span class="col col--action">操作</span>
        </div>
        <div v-for="cat in categories" :key="cat.id" class="list__row">
          <span class="col col--name">{{ cat.categoryName }}</span>
          <span class="col col--order">{{ cat.sortOrder }}</span>
          <span class="col col--action">
            <button class="link" @click="openEdit(cat)">编辑</button>
            <button class="link link--danger" @click="doDelete(cat.id)">删除</button>
          </span>
        </div>
      </div>
    </div>

    <!-- Modal -->
    <div class="modal-mask" v-if="showModal" @click.self="showModal = false">
      <div class="modal">
        <h3 class="modal__title">{{ isEditing ? '编辑分类' : '新增分类' }}</h3>
        <div class="field">
          <label class="field__label">分类名称</label>
          <input
            v-model="form.categoryName"
            class="input"
            placeholder="例如：证件、电子产品、书籍"
            maxlength="20"
          />
        </div>
        <div class="field">
          <label class="field__label">排序值</label>
          <input
            v-model.number="form.sortOrder"
            type="number"
            class="input input--small"
            placeholder="越小越靠前"
          />
        </div>
        <div class="modal__actions">
          <button class="ghost" @click="showModal = false">取消</button>
          <button class="btn" :disabled="submitting" @click="doSubmit">
            {{ submitting ? '提交中...' : '保存' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.page {
  color: #2b2118;
  background: #f7f5f2;
}

.container {
  max-width: 700px;
  margin: 0 auto;
  padding: 0 28px;
}

.head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: 24px;
}

.title {
  font-size: 28px;
  font-weight: 500;
  margin: 0 0 4px;
  letter-spacing: 0.3px;
}

.desc {
  color: #7a6b5a;
  margin: 0;
  font-size: 13px;
}

.empty {
  color: #8c7e6f;
  padding: 48px 0;
  text-align: center;
  font-size: 14px;
}

.list {
  background: #ffffff;
  border: 1px solid #e7e0d8;
  border-radius: 14px;
  overflow: hidden;
}

.list__head {
  display: grid;
  grid-template-columns: 1fr 100px 120px;
  background: #f7f5f2;
  padding: 12px 18px;
  gap: 12px;
}

.list__row {
  display: grid;
  grid-template-columns: 1fr 100px 120px;
  padding: 14px 18px;
  gap: 12px;
  border-top: 1px solid #f2ede6;
  align-items: center;
}

.col {
  font-size: 14px;
  color: #5c4f40;
}

.col--name {
  font-weight: 500;
  color: #2b2118;
}

.col--order {
  color: #8c7e6f;
  font-size: 13px;
}

.col--action {
  display: flex;
  gap: 12px;
}

.link {
  border: none;
  background: transparent;
  color: #8c6b4a;
  cursor: pointer;
  font-family: inherit;
  font-size: 13px;
  padding: 0;
}

.link--danger {
  color: #a44a38;
}

.link:hover {
  text-decoration: underline;
  text-underline-offset: 3px;
}

/* Modal */
.modal-mask {
  position: fixed;
  inset: 0;
  background: rgba(43, 33, 24, 0.45);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 200;
}

.modal {
  background: #fff;
  border-radius: 16px;
  padding: 28px 26px;
  width: 400px;
  max-width: 90vw;
  box-shadow: 0 8px 32px rgba(43, 33, 24, 0.2);
}

.modal__title {
  font-size: 18px;
  font-weight: 500;
  margin: 0 0 20px;
  color: #2b2118;
}

.field {
  margin-bottom: 14px;
}

.field__label {
  display: block;
  font-size: 13px;
  color: #6b5d4f;
  margin-bottom: 6px;
}

.input {
  width: 100%;
  padding: 10px 13px;
  border: 1px solid #e7e0d8;
  border-radius: 9px;
  background: #ffffff;
  color: #2b2118;
  font-size: 14px;
  outline: none;
  box-sizing: border-box;
  font-family: inherit;
}

.input:focus {
  border-color: #a68b6c;
}

.input--small {
  width: 120px;
}

.modal__actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 20px;
}

.ghost {
  border: 1px solid #e7e0d8;
  background: transparent;
  padding: 10px 16px;
  border-radius: 9px;
  color: #5c4f40;
  cursor: pointer;
  font-family: inherit;
  font-size: 14px;
}

.ghost:hover {
  background: #ede7df;
}

.btn {
  padding: 10px 18px;
  background: #2b2118;
  color: #f7f5f2;
  border: none;
  border-radius: 9px;
  cursor: pointer;
  font-family: inherit;
  font-size: 14px;
}

.btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}
</style>
