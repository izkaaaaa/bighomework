<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getItem, getItemClaims, claimItem, removeItem } from '@/api/item'
import { useUserStore } from '@/stores/user'
import { showMessage } from '@/utils/message'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const detail = ref<any>(null)
const claims = ref<Array<any>>([])
const loading = ref(true)
const proof = ref('')
const submitting = ref(false)
const actionLoading = ref(false)

const isOwner = computed(() => detail.value && userStore.userInfo && detail.value.userId === userStore.userInfo?.id)
const allowClaim = computed(() =>
  detail.value &&
  detail.value.type === 1 &&
  detail.value.status === 0 &&
  !isOwner.value
)

const statusLabel = computed(() => {
  if (!detail.value) return ''
  return detail.value.status === 0 ? '待认领' : detail.value.status === 1 ? '已认领' : '已过期'
})

onMounted(async () => {
  const id = Number(route.params.id)
  detail.value = await getItem(id)
  claims.value = (await getItemClaims(id)).list
  loading.value = false
})

const doClaim = async () => {
  submitting.value = true
  try {
    if (!proof.value.trim()) {
      showMessage('请填写证明材料', 'warning')
      return
    }
    await claimItem({ itemId: Number(route.params.id), proof: proof.value.trim() })
    proof.value = ''
    claims.value = (await getItemClaims(Number(route.params.id))).list
    detail.value = await getItem(Number(route.params.id))
    showMessage('认领申请已提交', 'success')
  } catch (error) {
    // handled globally
  } finally {
    submitting.value = false
  }
}

const doDelete = async () => {
  if (!confirm('确定删除该发布吗？')) return
  actionLoading.value = true
  try {
    await removeItem(Number(route.params.id))
    showMessage('删除成功', 'success')
    router.replace('/home')
  } catch (error) {
    // handled globally
  } finally {
    actionLoading.value = false
  }
}
</script>

<template>
  <div class="page">
    <div class="container">
      <button class="back" @click="router.back()">返回</button>

      <div v-if="loading" class="empty">加载中...</div>
      <div v-else-if="detail" class="detail">
        <div class="detail__header">
          <div class="detail__tags">
            <span class="tag">{{ detail.type === 0 ? '寻物' : '招领' }}</span>
            <span class="tag tag--status">{{ statusLabel }}</span>
          </div>
          <h1 class="title">{{ detail.title }}</h1>
          <p class="meta">{{ detail.location }} · {{ detail.publishTime }} · {{ detail.publisherName }}</p>
        </div>

        <div class="detail__body">
          <p class="text">{{ detail.description }}</p>
          <img v-if="detail.imagePath" :src="detail.imagePath" class="image" />
        </div>

        <div v-if="detail.type === 0 && !isOwner" class="contact-card">
          <div class="contact-card__icon">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M22 16.92v3a2 2 0 01-2.18 2 19.79 19.79 0 01-8.63-3.07A19.5 19.5 0 013.07 9.81a19.79 19.79 0 01-3.07-8.68A2 2 0 012 1h3a2 2 0 012 1.72c.127.96.361 1.903.7 2.81a2 2 0 01-.45 2.11L6.91 8.91a16 16 0 006.18 6.18l1.27-1.27a2 2 0 012.11-.45c.907.339 1.85.573 2.81.7A2 2 0 0122 16.92z"/>
            </svg>
          </div>
          <div class="contact-card__info">
            <p class="contact-card__label">发布者联系方式</p>
            <p class="contact-card__phone">{{ detail.publisherPhone || '暂无' }}</p>
            <p class="contact-card__tip">如有线索，请直接联系发布者</p>
          </div>
        </div>

        <div v-if="isOwner" class="owner-actions">
          <button class="ghost ghost--danger" :disabled="actionLoading" @click="doDelete">删除</button>
        </div>

        <section v-if="detail.type === 1" class="claim">
          <h2 class="claim__title">认领信息</h2>
          <div v-if="allowClaim" class="claim__form">
            <textarea v-model="proof" class="textarea" placeholder="请说明物品特征、取物时间和地点" />
            <button class="btn" :disabled="submitting" @click="doClaim">
              {{ submitting ? '提交中...' : '提交认领' }}
            </button>
          </div>
          <div v-else-if="!isOwner" class="hint">当前状态暂不可认领</div>

          <div class="claim__list">
            <div v-if="!claims.length" class="empty">暂无认领</div>
            <div v-for="claim in claims" :key="claim.id" class="claim__item">
              <div class="claim__item__head">
                <span class="claim__item__name">{{ claim.claimantName }}</span>
                <span class="claim__item__time">{{ claim.applyTime }}</span>
              </div>
              <p class="claim__item__proof">{{ claim.proof }}</p>
              <div class="claim__item__foot" v-if="claim.auditTime">
                <span class="claim__item__audit">审核时间：{{ claim.auditTime }}</span>
              </div>
            </div>
          </div>
        </section>
      </div>

      <div v-else class="empty">未找到该记录</div>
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

.back {
  border: 1px solid #e7e0d8;
  background: transparent;
  padding: 9px 14px;
  border-radius: 9px;
  color: #5c4f40;
  cursor: pointer;
  font-family: inherit;
  font-size: 13px;
  margin-bottom: 22px;
}

.back:hover {
  background: #ede7df;
}

.empty {
  color: #8c7e6f;
  padding: 40px 0;
  text-align: center;
  font-size: 14px;
}

.detail {
  background: #ffffff;
  border: 1px solid #e7e0d8;
  border-radius: 14px;
  padding: 22px 24px;
}

.detail__header {
  border-bottom: 1px solid #f2ede6;
  padding-bottom: 18px;
  margin-bottom: 18px;
}

.detail__tags {
  display: flex;
  gap: 10px;
  margin-bottom: 10px;
}

.tag {
  display: inline-flex;
  padding: 5px 11px;
  background: #f2ede6;
  color: #6b5d4f;
  border-radius: 999px;
  font-size: 12px;
}

.tag--status {
  background: #ece5db;
  color: #5c4f40;
}

.title {
  font-size: 26px;
  font-weight: 500;
  margin: 0 0 8px;
  letter-spacing: 0.3px;
}

.meta {
  color: #8c7e6f;
  margin: 0;
  font-size: 13px;
  font-family: system-ui, -apple-system, 'PingFang SC', 'Microsoft YaHei', sans-serif;
}

.detail__body {
  margin-bottom: 24px;
}

.text {
  color: #3d3126;
  line-height: 1.75;
  margin: 0 0 18px;
  font-size: 15px;
  letter-spacing: 0.2px;
}

.image {
  width: 100%;
  max-height: 360px;
  object-fit: cover;
  border-radius: 12px;
  border: 1px solid #e7e0d8;
}

.owner-actions {
  display: flex;
  gap: 12px;
  justify-content: flex-end;
  margin-bottom: 22px;
}

.contact-card {
  display: flex;
  align-items: flex-start;
  gap: 14px;
  background: linear-gradient(135deg, #f0ebe3 0%, #e8e0d4 100%);
  border: 1px solid #d8cfc2;
  border-radius: 12px;
  padding: 16px 18px;
  margin-bottom: 22px;
}

.contact-card__icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  background: #2b2118;
  color: #f7f5f2;
  border-radius: 10px;
  flex-shrink: 0;
}

.contact-card__info {
  flex: 1;
}

.contact-card__label {
  font-size: 12px;
  color: #8c7e6f;
  margin: 0 0 4px;
}

.contact-card__phone {
  font-size: 18px;
  font-weight: 600;
  color: #2b2118;
  margin: 0 0 4px;
  letter-spacing: 1px;
}

.contact-card__tip {
  font-size: 12px;
  color: #8c7e6f;
  margin: 0;
}

.ghost {
  border: 1px solid #e7e0d8;
  background: transparent;
  padding: 10px 14px;
  border-radius: 9px;
  color: #5c4f40;
  cursor: pointer;
  font-family: inherit;
  font-size: 13px;
}

.ghost:hover:not(:disabled) {
  background: #ede7df;
}

.ghost:disabled {
  opacity: 0.65;
  cursor: not-allowed;
}

.ghost--danger {
  color: #a44a38;
}

.ghost--danger:hover:not(:disabled) {
  background: #f2e3df;
}

.hint {
  color: #8c7e6f;
  margin: 0 0 16px;
  font-size: 13px;
}

.claim {
  border-top: 1px solid #f2ede6;
  padding-top: 22px;
}

.claim__title {
  font-size: 18px;
  font-weight: 500;
  margin: 0 0 14px;
  letter-spacing: 0.3px;
}

.claim__form {
  display: flex;
  gap: 12px;
  align-items: flex-start;
  margin-bottom: 14px;
}

.textarea {
  flex: 1;
  min-height: 88px;
  padding: 12px 14px;
  border: 1px solid #e7e0d8;
  border-radius: 10px;
  background: #ffffff;
  color: #2b2118;
  font-size: 14px;
  outline: none;
  resize: vertical;
}

.textarea::placeholder {
  color: #b5a998;
}

.textarea:focus {
  border-color: #a68b6c;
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
  white-space: nowrap;
}

.btn:disabled {
  opacity: 0.65;
  cursor: not-allowed;
}

.claim__list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.claim__item {
  background: #fdfcfa;
  border: 1px solid #efe9df;
  border-radius: 12px;
  padding: 14px 16px;
}

.claim__item__head {
  display: flex;
  justify-content: space-between;
  color: #6b5d4f;
  font-size: 13px;
  font-family: system-ui, -apple-system, 'PingFang SC', 'Microsoft YaHei', sans-serif;
}

.claim__item__name {
  font-weight: 500;
  color: #5c4f40;
}

.claim__item__time {
  color: #8c7e6f;
}

.claim__item__proof {
  margin: 10px 0 0;
  color: #3d3126;
  font-size: 14px;
  line-height: 1.65;
}

.claim__item__foot {
  margin-top: 10px;
  color: #8c7e6f;
  font-size: 12px;
}
</style>
