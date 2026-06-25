<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getMyNotices, markNoticeRead, type SysNotice } from '@/api/notice'

const loading = ref(false)
const list = ref<SysNotice[]>([])
const page = ref({ pageNum: 1, pageSize: 20, total: 0, pages: 0 })

const load = async () => {
  loading.value = true
  try {
    const res = await getMyNotices(page.value.pageNum, page.value.pageSize)
    list.value = res.list
    page.value.total = res.total
    page.value.pages = res.pages
  } finally {
    loading.value = false
  }
}

const markRead = async (notice: SysNotice) => {
  if (notice.isRead === 1) return
  await markNoticeRead(notice.id)
  notice.isRead = 1
}

onMounted(load)
</script>

<template>
  <div class="page">
    <div class="container">
      <h1 class="title">我的通知</h1>
      <p class="subtitle">查看系统通知和认领审核结果。</p>

      <div v-if="loading" class="empty">加载中...</div>
      <div v-else-if="!list.length" class="empty">暂无通知</div>
      <div v-else class="list">
        <div
          v-for="notice in list"
          :key="notice.id"
          class="card"
          :class="{ 'card--unread': notice.isRead === 0 }"
          @click="markRead(notice)"
        >
          <div class="card__head">
            <span class="card__title">{{ notice.title }}</span>
            <span v-if="notice.isRead === 0" class="dot"></span>
          </div>
          <p class="card__content">{{ notice.content }}</p>
          <span class="card__time">{{ notice.createTime }}</span>
        </div>
      </div>

      <div class="pager">
        <button :disabled="page.pageNum <= 1" @click="page.pageNum--; load()">上一页</button>
        <span class="pager__info">{{ page.pageNum }} / {{ page.pages || 1 }}</span>
        <button :disabled="page.pageNum >= page.pages" @click="page.pageNum++; load()">下一页</button>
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

.empty {
  color: #8c7e6f;
  padding: 40px 0;
  text-align: center;
  font-size: 14px;
}

.list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.card {
  background: #ffffff;
  border: 1px solid #e7e0d8;
  border-radius: 14px;
  padding: 16px 20px;
  cursor: pointer;
  transition: box-shadow 0.15s ease;
}

.card:hover {
  box-shadow: 0 2px 12px rgba(43, 33, 24, 0.08);
}

.card--unread {
  border-color: #c8b89a;
  background: #fdfaf5;
}

.card--unread .card__title {
  font-weight: 600;
}

.card__head {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
}

.card__title {
  font-size: 15px;
  font-weight: 500;
  color: #2b2118;
}

.dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #c0392b;
  flex-shrink: 0;
}

.card__content {
  color: #4a3c2e;
  line-height: 1.7;
  margin: 0 0 10px;
  font-size: 14px;
}

.card__time {
  color: #8c7e6f;
  font-size: 12px;
}

.pager {
  margin-top: 26px;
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
}
</style>
