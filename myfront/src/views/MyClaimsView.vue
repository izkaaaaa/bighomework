<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getMyClaims } from '@/api/claim'

const loading = ref(false)
const list = ref<any[]>([])
const page = ref({ pageNum: 1, pageSize: 10, total: 0, pages: 0 })

const load = async () => {
  loading.value = true
  try {
    const res = await getMyClaims(page.value.pageNum, page.value.pageSize)
    list.value = res.list
    page.value.total = res.total
    page.value.pages = res.pages
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<template>
  <div class="page">
    <div class="container">
      <h1 class="title">我的认领</h1>
      <p class="subtitle">查看你提交的认领记录和审核进展。</p>

      <div v-if="loading" class="empty">加载中...</div>
      <div v-else-if="!list.length" class="empty">暂无认领记录</div>
      <div v-else class="list">
        <div v-for="claim in list" :key="claim.id" class="card">
          <div class="card__head">
            <h3 class="card__title">{{ claim.itemTitle || '已删除记录' }}</h3>
            <span class="badge" :class="{
              'badge--pending': claim.status === 0,
              'badge--approved': claim.status === 1,
              'badge--rejected': claim.status === 2,
            }">
              {{ claim.status === 0 ? '待审核' : claim.status === 1 ? '已通过' : '已驳回' }}
            </span>
          </div>

          <p class="proof">{{ claim.proof }}</p>

          <div v-if="claim.status === 1 && claim.publisherPhone" class="contact">
            <span class="contact__label">发布者联系方式</span>
            <span class="contact__phone">{{ claim.publisherPhone }}</span>
          </div>

          <div v-if="claim.status === 2 && claim.noticeContent" class="reason">
            <span class="reason__label">审核结果</span>
            <span class="reason__text">{{ claim.noticeContent }}</span>
          </div>

          <div class="card__foot">
            <span class="time">提交时间：{{ claim.applyTime }}</span>
            <span class="time" v-if="claim.auditTime">审核时间：{{ claim.auditTime }}</span>
          </div>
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
  gap: 14px;
}

.card {
  background: #ffffff;
  border: 1px solid #e7e0d8;
  border-radius: 14px;
  padding: 18px 20px;
}

.card__head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 10px;
}

.card__title {
  font-size: 16px;
  font-weight: 500;
  margin: 0;
  letter-spacing: 0.2px;
}

.badge {
  padding: 5px 11px;
  border-radius: 999px;
  font-size: 12px;
  white-space: nowrap;
}

.badge--pending {
  background: #f2ede6;
  color: #6b5d4f;
}

.badge--approved {
  background: #dff0e4;
  color: #3a6b4f;
}

.badge--rejected {
  background: #f5e3df;
  color: #a44a38;
}

.proof {
  color: #3d3126;
  line-height: 1.7;
  margin: 0 0 12px;
  font-size: 14px;
}

.contact {
  display: flex;
  align-items: center;
  gap: 10px;
  background: linear-gradient(135deg, #dff0e4 0%, #c8e4d4 100%);
  border: 1px solid #b0d4bc;
  border-radius: 10px;
  padding: 12px 16px;
  margin-bottom: 12px;
}

.contact__label {
  font-size: 12px;
  color: #3a6b4f;
}

.contact__phone {
  font-size: 17px;
  font-weight: 600;
  color: #2b5e3a;
  letter-spacing: 1px;
}

.reason {
  display: flex;
  gap: 10px;
  background: #fdf6f4;
  border: 1px solid #e8cec6;
  border-radius: 10px;
  padding: 12px 16px;
  margin-bottom: 12px;
}

.reason__label {
  font-size: 12px;
  color: #a44a38;
  white-space: nowrap;
}

.reason__text {
  font-size: 14px;
  color: #5c3028;
  line-height: 1.6;
}

.card__foot {
  display: flex;
  gap: 14px;
  color: #8c7e6f;
  font-size: 12px;
  font-family: system-ui, -apple-system, 'PingFang SC', 'Microsoft YaHei', sans-serif;
}

.time {
  white-space: nowrap;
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
  font-family: system-ui, -apple-system, 'PingFang SC', 'Microsoft YaHei', sans-serif;
}
</style>
