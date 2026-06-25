<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { pageItems, listExpiredItems } from '@/api/item'
import { approveClaim, rejectClaim, getPendingClaims } from '@/api/claim'

const activeItems = ref<any[]>([])
const expiredItems = ref<any[]>([])
const pendingClaims = ref<any[]>([])
const loading = ref(true)
const expiredLoading = ref(false)
const auditLoading = ref(false)
const showRejectModal = ref(false)
const rejectReason = ref('')
const currentRejectClaim = ref<any>(null)

const loadActive = async () => {
  loading.value = true
  try {
    const res = await pageItems({ status: 0 }, 1, 50)
    activeItems.value = res.list
  } finally {
    loading.value = false
  }
}

const loadExpired = async () => {
  expiredLoading.value = true
  try {
    expiredItems.value = await listExpiredItems(30)
  } finally {
    expiredLoading.value = false
  }
}

const loadPending = async () => {
  const res = await getPendingClaims(1, 100)
  pendingClaims.value = res.list
}

const doApprove = async (claimId: number) => {
  auditLoading.value = true
  try {
    await approveClaim(claimId)
    await Promise.all([loadPending(), loadActive()])
  } finally {
    auditLoading.value = false
  }
}

const openRejectModal = (claim: any) => {
  currentRejectClaim.value = claim
  rejectReason.value = ''
  showRejectModal.value = true
}

const doReject = async () => {
  auditLoading.value = true
  try {
    await rejectClaim(currentRejectClaim.value.id, rejectReason.value)
    showRejectModal.value = false
    await Promise.all([loadPending(), loadActive()])
  } finally {
    auditLoading.value = false
  }
}

onMounted(async () => {
  await Promise.all([loadActive(), loadExpired(), loadPending()])
})
</script>

<template>
  <div class="page">
    <div class="container">
      <h1 class="title">管理后台</h1>
      <p class="subtitle">查看活跃信息、逾期未认领记录，以及处理认领审核。</p>

      <section class="panel">
        <div class="panel__head">
          <h2 class="panel__title">待审核认领申请</h2>
          <span class="badge" v-if="pendingClaims.length">{{ pendingClaims.length }} 条</span>
        </div>
        <div v-if="!pendingClaims.length" class="empty">暂无待审核申请</div>
        <div v-else class="table">
          <div class="table__head">
            <span class="table__cell table__cell--title">物品</span>
            <span class="table__cell">认领人</span>
            <span class="table__cell">证明材料</span>
            <span class="table__cell">申请时间</span>
            <span class="table__cell">操作</span>
          </div>
          <div v-for="claim in pendingClaims" :key="claim.id" class="table__row">
            <span class="table__cell table__cell--title">{{ claim.itemTitle }}</span>
            <span class="table__cell">{{ claim.claimantName || '-' }}</span>
            <span class="table__cell table__cell--proof">{{ claim.proof }}</span>
            <span class="table__cell">{{ claim.applyTime }}</span>
            <span class="table__cell">
              <button class="link" :disabled="auditLoading" @click="doApprove(claim.id)">通过</button>
              <button class="link link--danger" :disabled="auditLoading" @click="openRejectModal(claim)">驳回</button>
            </span>
          </div>
        </div>
      </section>

      <section class="panel">
        <div class="panel__head">
          <h2 class="panel__title">逾期未认领</h2>
          <button class="ghost" :disabled="expiredLoading" @click="loadExpired">
            {{ expiredLoading ? '加载中...' : '刷新' }}
          </button>
        </div>
        <div v-if="expiredLoading" class="empty">加载中...</div>
        <div v-else-if="!expiredItems.length" class="empty">暂无逾期记录</div>
        <div v-else class="table">
          <div class="table__head">
            <span class="table__cell table__cell--title">标题</span>
            <span class="table__cell">逾期天数</span>
            <span class="table__cell">发布人</span>
          </div>
          <div v-for="item in expiredItems" :key="item.id" class="table__row">
            <span class="table__cell table__cell--title">{{ item.title }}</span>
            <span class="table__cell">{{ item.expiredDays }} 天</span>
            <span class="table__cell">{{ item.publisherName || '-' }}</span>
          </div>
        </div>
      </section>

      <div class="modal-mask" v-if="showRejectModal" @click.self="showRejectModal = false">
        <div class="modal">
          <h3 class="modal__title">驳回认领申请</h3>
          <p class="modal__desc">请填写驳回理由，将通知认领申请人。</p>
          <textarea
            v-model="rejectReason"
            class="textarea"
            placeholder="请输入驳回理由（选填）"
            rows="3"
          />
          <div class="modal__actions">
            <button class="ghost" @click="showRejectModal = false">取消</button>
            <button class="btn btn--danger" :disabled="auditLoading" @click="doReject">
              {{ auditLoading ? '提交中...' : '确认驳回' }}
            </button>
          </div>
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
  max-width: 1100px;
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

.panel {
  background: #ffffff;
  border: 1px solid #e7e0d8;
  border-radius: 14px;
  padding: 22px 24px;
  margin-bottom: 22px;
}

.panel__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 14px;
}

.panel__title {
  font-size: 18px;
  font-weight: 500;
  margin: 0;
  letter-spacing: 0.3px;
}

.ghost {
  border: 1px solid #e7e0d8;
  background: transparent;
  padding: 8px 14px;
  border-radius: 9px;
  color: #5c4f40;
  cursor: pointer;
  font-family: inherit;
  font-size: 13px;
}

.ghost:hover {
  background: #f2ede6;
}

.empty {
  color: #8c7e6f;
  padding: 28px 0;
  text-align: center;
  font-size: 14px;
}

.table {
  display: flex;
  flex-direction: column;
  gap: 1px;
  background: #efe9df;
  border: 1px solid #e7e0d8;
  border-radius: 12px;
  overflow: hidden;
}

.table__head,
.table__row {
  display: grid;
  grid-template-columns: 2fr 1fr 2.5fr 1.6fr 1fr;
  background: #ffffff;
}

.table__cell--proof {
  color: #5c4f40;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.table__head {
  background: #f7f5f2;
}

.table__cell {
  padding: 12px 14px;
  font-size: 13px;
  color: #5c4f40;
}

.table__cell--title {
  font-weight: 500;
  color: #2b2118;
}

.link {
  border: none;
  background: transparent;
  color: #8c6b4a;
  cursor: pointer;
  font-family: inherit;
  font-size: 13px;
  margin-right: 10px;
}

.link--danger {
  color: #a44a38;
}

.link:hover {
  text-decoration: underline;
  text-underline-offset: 3px;
}

.badge {
  padding: 4px 10px;
  background: #ede7df;
  color: #6b5d4f;
  border-radius: 999px;
  font-size: 12px;
}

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
  width: 420px;
  max-width: 90vw;
  box-shadow: 0 8px 32px rgba(43, 33, 24, 0.2);
}

.modal__title {
  font-size: 18px;
  font-weight: 500;
  margin: 0 0 6px;
  color: #2b2118;
}

.modal__desc {
  color: #8c7e6f;
  font-size: 13px;
  margin: 0 0 16px;
}

.textarea {
  width: 100%;
  padding: 11px 14px;
  border: 1px solid #e7e0d8;
  border-radius: 10px;
  background: #ffffff;
  color: #2b2118;
  font-size: 14px;
  outline: none;
  resize: vertical;
  box-sizing: border-box;
  font-family: inherit;
}

.textarea:focus {
  border-color: #a68b6c;
}

.modal__actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 16px;
}

.btn {
  padding: 10px 18px;
  border: none;
  border-radius: 10px;
  cursor: pointer;
  font-family: inherit;
  font-size: 14px;
}

.btn--danger {
  background: #a44a38;
  color: #fff;
}

.btn--danger:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}
</style>
