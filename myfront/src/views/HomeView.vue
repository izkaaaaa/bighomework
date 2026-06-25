<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { listCategories } from '@/api/category'
import { pageItems, type ItemQuery } from '@/api/item'

const router = useRouter()
const query = ref<ItemQuery>({})
const loading = ref(false)
const categories = ref<Array<{ id: number; categoryName: string }>>([])
const items = ref<Array<any>>([])
const page = ref({ pageNum: 1, pageSize: 12, total: 0, pages: 0 })

const statuses = [
  { label: '全部', value: undefined },
  { label: '待认领', value: 0 },
  { label: '已认领', value: 1 },
  { label: '已过期', value: 2 },
]

const loadCategories = async () => {
  categories.value = await listCategories()
}

const load = async () => {
  loading.value = true
  try {
    const res = await pageItems(query.value, page.value.pageNum, page.value.pageSize)
    items.value = res.list
    page.value.total = res.total
    page.value.pages = res.pages
  } finally {
    loading.value = false
  }
}

const toDetail = (id: number) => router.push(`/items/${id}`)

const selectCategory = (id?: number) => {
  query.value.categoryId = id
  page.value.pageNum = 1
  load()
}

const changeType = (type?: 0 | 1) => {
  query.value.type = type
  page.value.pageNum = 1
  load()
}

const changeStatus = (status?: 0 | 1 | 2) => {
  query.value.status = status
  page.value.pageNum = 1
  load()
}

onMounted(async () => {
  await Promise.all([loadCategories(), load()])
})
</script>

<template>
  <div class="home">
    <section class="hero">
      <div class="container">
        <h1 class="title">失物招领</h1>
        <p class="desc">记录、发布、认领，让物品更快回到主人身边。</p>
        <div class="actions">
          <button class="primary" @click="router.push('/publish')">发布信息</button>
        </div>
      </div>
    </section>

    <section class="section">
      <div class="container">
        <div class="filters">
          <div class="filter">
            <span class="filter__label">状态</span>
            <div class="chips">
              <button
                v-for="item in statuses"
                :key="String(item.value)"
                class="chip"
                :class="{ 'chip--current': query.status === item.value }"
                @click="changeStatus(item.value)"
              >
                {{ item.label }}
              </button>
            </div>
          </div>
          <div class="filter">
            <span class="filter__label">类型</span>
            <div class="chips">
              <button class="chip" :class="{ 'chip--current': !query.type }" @click="changeType()">全部</button>
              <button class="chip" :class="{ 'chip--current': query.type === 0 }" @click="changeType(0)">寻物</button>
              <button class="chip" :class="{ 'chip--current': query.type === 1 }" @click="changeType(1)">招领</button>
            </div>
          </div>
          <div class="filter">
            <span class="filter__label">分类</span>
            <div class="chips">
              <button class="chip" :class="{ 'chip--current': !query.categoryId }" @click="selectCategory()">全部</button>
              <button
                v-for="cat in categories"
                :key="cat.id"
                class="chip"
                :class="{ 'chip--current': query.categoryId === cat.id }"
                @click="selectCategory(cat.id)"
              >
                {{ cat.categoryName }}
              </button>
            </div>
          </div>
        </div>

        <div class="list">
          <div v-if="loading" class="empty">加载中...</div>
          <div v-else-if="!items.length" class="empty">暂无相关记录</div>
          <div v-for="item in items" :key="item.id" class="row" @click="toDetail(item.id)">
            <div class="row__body">
              <div class="row__meta">
                <span class="tag">{{ item.type === 0 ? '寻物' : '招领' }}</span>
                <span class="status">{{ item.status === 0 ? '待认领' : item.status === 1 ? '已认领' : '已过期' }}</span>
                <span class="place">{{ item.location }}</span>
              </div>
              <h3 class="row__title">{{ item.title }}</h3>
              <p class="row__excerpt">{{ item.description }}</p>
            </div>
            <div class="row__foot">
              <span class="time">{{ item.publishTime }}</span>
              <span class="author" v-if="item.publisherName">{{ item.publisherName }}</span>
            </div>
          </div>
        </div>

        <div class="pager">
          <button :disabled="page.pageNum <= 1" @click="page.pageNum--; load()">上一页</button>
          <span class="pager__info">{{ page.pageNum }} / {{ page.pages || 1 }}</span>
          <button :disabled="page.pageNum >= page.pages" @click="page.pageNum++; load()">下一页</button>
        </div>
      </div>
    </section>
  </div>
</template>

<style scoped>
.home {
  color: #2b2118;
}

.hero {
  background: #efe9df;
  border-bottom: 1px solid #e3dbd0;
}

.container {
  max-width: 1100px;
  margin: 0 auto;
  padding: 0 28px;
}

.hero .container {
  padding-top: 42px;
  padding-bottom: 42px;
}

.title {
  font-size: 38px;
  font-weight: 500;
  letter-spacing: 0.4px;
  margin: 0 0 10px;
}

.desc {
  color: #6b5d4f;
  margin: 0 0 22px;
  font-size: 15px;
  letter-spacing: 0.2px;
}

.actions {
  display: flex;
  gap: 12px;
}

.primary {
  padding: 12px 18px;
  background: #2b2118;
  color: #f7f5f2;
  border: none;
  border-radius: 10px;
  cursor: pointer;
  font-family: inherit;
  font-size: 14px;
  letter-spacing: 0.3px;
}

.primary:hover {
  background: #3d3126;
}

.empty {
  color: #8c7e6f;
  padding: 26px 0;
  text-align: center;
  font-size: 14px;
  letter-spacing: 0.2px;
}

.filters {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-top: 10px;
  margin-bottom: 20px;
}

.filter {
  display: flex;
  align-items: center;
  gap: 10px;
}

.chips {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.filter__label {
  color: #8c7e6f;
  font-size: 13px;
  display: inline-block;
}

.chip {
  border: 1px solid #e7e0d8;
  background: transparent;
  padding: 7px 12px;
  border-radius: 999px;
  color: #5c4f40;
  cursor: pointer;
  font-family: inherit;
  font-size: 13px;
}

.chip:hover {
  background: #ede7df;
}

.chip--current {
  background: #2b2118;
  color: #f7f5f2;
  border-color: #2b2118;
}

.chip--current:hover {
  background: #3d3126;
}

.list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.row {
  background: #ffffff;
  border: 1px solid #e7e0d8;
  border-radius: 14px;
  padding: 18px 20px;
  cursor: pointer;
  transition: transform 0.15s ease, border-color 0.2s ease;
}

.row:hover {
  border-color: #d6cbc0;
  transform: translateY(-1px);
}

.row__body {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.row__meta {
  display: flex;
  gap: 10px;
  align-items: center;
}

.tag {
  display: inline-flex;
  padding: 4px 10px;
  background: #f2ede6;
  color: #6b5d4f;
  border-radius: 999px;
  font-size: 12px;
  letter-spacing: 0.2px;
}

.status {
  color: #8c7e6f;
  font-size: 12px;
}

.place {
  color: #8c7e6f;
  font-size: 13px;
}

.row__title {
  font-size: 16px;
  font-weight: 500;
  margin: 2px 0 0;
  letter-spacing: 0.2px;
}

.row__excerpt {
  color: #6b5d4f;
  margin: 0;
  font-size: 14px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.row__foot {
  margin-top: 12px;
  display: flex;
  justify-content: space-between;
  color: #8c7e6f;
  font-size: 12px;
}

.time {
  font-family: system-ui, -apple-system, 'PingFang SC', 'Microsoft YaHei', sans-serif;
}

.author {
  font-family: system-ui, -apple-system, 'PingFang SC', 'Microsoft YaHei', sans-serif;
}

.empty {
  color: #8c7e6f;
  padding: 26px 0;
  text-align: center;
  font-size: 14px;
  letter-spacing: 0.2px;
}

.pager {
  margin-top: 22px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 14px;
}

.pager button {
  border: 1px solid #e7e0d8;
  background: transparent;
  padding: 9px 14px;
  border-radius: 9px;
  color: #5c4f40;
  cursor: pointer;
  font-family: inherit;
  font-size: 13px;
}

.pager button:hover:not(:disabled) {
  background: #ede7df;
}

.pager button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.pager__info {
  color: #6b5d4f;
  font-size: 13px;
  min-width: 60px;
  text-align: center;
  font-family: system-ui, -apple-system, 'PingFang SC', 'Microsoft YaHei', sans-serif;
}
</style>
