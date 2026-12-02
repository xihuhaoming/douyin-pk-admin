<template>
  <div class="page">
    <div class="page-head">
      <div>
        <div class="title-row">
          <h1>订单管理</h1>
          <span class="status-dot" />
          <span class="status-text">今日 128 单</span>
        </div>
        <p class="page-sub">待配送 26 · 配送中 18 · 已送达 79 · 异常 5</p>
      </div>
      <el-button type="primary">新建订单</el-button>
    </div>

    <section class="card">
      <div class="toolbar">
        <el-input
          v-model="keyword"
          placeholder="搜索订单号 / 客户"
          clearable
          class="search-input"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-select v-model="statusFilter" class="status-select">
          <el-option label="全部状态" value="all" />
          <el-option label="待配送" value="pending" />
          <el-option label="配送中" value="delivering" />
          <el-option label="已送达" value="done" />
          <el-option label="异常" value="error" />
        </el-select>
      </div>

      <el-table :data="filteredOrders" style="width: 100%">
        <el-table-column prop="orderNo" label="订单号" width="180" />
        <el-table-column prop="customer" label="客户" min-width="160" />
        <el-table-column prop="merchant" label="商户" min-width="140" />
        <el-table-column prop="courier" label="配送员" width="110" />
        <el-table-column prop="amount" label="金额" width="110" />
        <el-table-column prop="statusText" label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="row.statusType" effect="plain" size="small">
              {{ row.statusText }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="下单时间" width="180" />
      </el-table>
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import { Search } from '@element-plus/icons-vue'

type OrderStatus = 'pending' | 'delivering' | 'done' | 'error'

interface OrderRow {
  orderNo: string
  customer: string
  merchant: string
  courier: string
  amount: string
  status: OrderStatus
  statusText: string
  statusType: 'warning' | 'info' | 'success' | 'danger'
  createdAt: string
}

const keyword = ref('')
const statusFilter = ref<'all' | OrderStatus>('all')

const orders: OrderRow[] = [
  {
    orderNo: 'PS20261130001',
    customer: '城东工地 · 王工',
    merchant: '城东建材',
    courier: '张师傅',
    amount: '¥ 3,280',
    status: 'pending',
    statusText: '待配送',
    statusType: 'warning',
    createdAt: '2026-11-30 10:02',
  },
  {
    orderNo: 'PS20261130002',
    customer: '锦绣家园 · 李经理',
    merchant: '锦绣建材',
    courier: '李师傅',
    amount: '¥ 1,860',
    status: 'delivering',
    statusText: '配送中',
    statusType: 'info',
    createdAt: '2026-11-30 09:48',
  },
  {
    orderNo: 'PS20261130003',
    customer: '老陈建材 · 陈老板',
    merchant: '城东建材',
    courier: '王师傅',
    amount: '¥ 920',
    status: 'done',
    statusText: '已送达',
    statusType: 'success',
    createdAt: '2026-11-30 09:20',
  },
  {
    orderNo: 'PS20261130004',
    customer: '滨江花园 · 赵姐',
    merchant: '滨江建材',
    courier: '赵师傅',
    amount: '¥ 2,140',
    status: 'pending',
    statusText: '待配送',
    statusType: 'warning',
    createdAt: '2026-11-30 08:56',
  },
  {
    orderNo: 'PS20261130005',
    customer: '高新工地 · 刘工',
    merchant: '锦绣建材',
    courier: '刘师傅',
    amount: '¥ 5,600',
    status: 'error',
    statusText: '异常',
    statusType: 'danger',
    createdAt: '2026-11-30 08:31',
  },
]

const filteredOrders = computed(() => {
  const kw = keyword.value.trim()
  return orders.filter((item) => {
    const matchKeyword =
      !kw || item.orderNo.includes(kw) || item.customer.includes(kw)
    const matchStatus =
      statusFilter.value === 'all' || item.status === statusFilter.value
    return matchKeyword && matchStatus
  })
})
</script>

<style lang="scss" scoped>
.page {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.page-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 24px;
}

.title-row {
  display: flex;
  align-items: center;
  gap: 10px;
}

h1 {
  margin: 0;
  font-size: 28px;
  font-weight: 800;
  letter-spacing: -0.6px;
  color: #111827;
}

.status-dot {
  width: 7px;
  height: 7px;
  background: #22c55e;
  border-radius: 50%;
  box-shadow: 0 0 0 3px #dcfce7;
}

.status-text {
  font-size: 12px;
  color: #16a34a;
}

.page-sub {
  margin: 8px 0 0;
  font-size: 13px;
  color: #8f8a86;
}

.card {
  padding: 20px;
  background: #ffffff;
  border: 1px solid #eceef2;
  border-radius: 12px;
}

.toolbar {
  display: flex;
  gap: 12px;
  margin-bottom: 18px;
}

.search-input {
  max-width: 320px;
}

.status-select {
  width: 140px;
}

@media (max-width: 640px) {
  .page-head {
    flex-direction: column;
  }

  .toolbar {
    flex-direction: column;
  }

  .search-input,
  .status-select {
    width: 100%;
    max-width: none;
  }
}
</style>
