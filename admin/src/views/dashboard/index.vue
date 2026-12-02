<template>
  <div class="page">
    <div class="page-head">
      <div>
        <div class="title-row">
          <h1>运营概览</h1>
          <span class="status-dot" />
          <span class="status-text">运行中</span>
        </div>
        <p class="page-sub">多商户进销存 · 99.9% 可用 · 最近更新 2 分钟前</p>
      </div>
      <el-button type="primary">导出报表</el-button>
    </div>

    <div class="stats-grid">
      <div class="stat-card" v-for="stat in stats" :key="stat.label">
        <div class="stat-label">{{ stat.label }}</div>
        <div class="stat-value">{{ stat.value }}</div>
        <div class="stat-delta" :class="stat.tone">{{ stat.delta }}</div>
      </div>
    </div>

    <div class="grid">
      <section class="card map-card">
        <div class="card-head">
          <div>
            <h2>配送热力</h2>
            <p>最近 24 小时订单分布</p>
          </div>
          <div class="segmented">
            <button
              v-for="tab in mapTabs"
              :key="tab"
              type="button"
              class="seg-btn"
              :class="{ active: activeMapTab === tab }"
              @click="activeMapTab = tab"
            >
              {{ tab }}
            </button>
          </div>
        </div>

        <div class="map-canvas">
          <span class="route-line line-a" />
          <span class="route-line line-b" />
          <span class="map-pin pin-a">12 单</span>
          <span class="map-pin pin-b">8 单</span>
          <span class="map-pin pin-c">16 单</span>

          <div class="map-legend">
            <span><i class="legend-dot" /> 配送中</span>
            <span><i class="legend-dot coral" /> 待配送</span>
          </div>
        </div>
      </section>

      <section class="card inspector-card">
        <div class="card-head">
          <div>
            <h2>筛选器</h2>
            <p>按商户、仓库和时间查看</p>
          </div>
        </div>

        <div class="field">
          <label>商户</label>
          <el-select v-model="filters.merchant" placeholder="选择商户">
            <el-option label="全部商户" value="all" />
            <el-option label="城东建材" value="chengdong" />
            <el-option label="锦绣建材" value="jinxiu" />
          </el-select>
        </div>

        <div class="field">
          <label>仓库</label>
          <el-select v-model="filters.warehouse" placeholder="选择仓库">
            <el-option label="商家仓库" value="merchant" />
            <el-option label="配送员随身仓" value="courier" />
          </el-select>
        </div>

        <div class="field">
          <label>时间范围</label>
          <el-select v-model="filters.range" placeholder="选择时间">
            <el-option label="今天" value="today" />
            <el-option label="近 7 天" value="7d" />
            <el-option label="近 30 天" value="30d" />
          </el-select>
        </div>

        <div class="inspector-divider" />

        <div class="inspector-row">
          <span>在线配送员</span>
          <strong>42</strong>
        </div>
        <div class="inspector-row">
          <span>平均送达时长</span>
          <strong>38 分钟</strong>
        </div>
        <div class="inspector-row">
          <span>库存预警</span>
          <strong class="coral-text">8</strong>
        </div>
      </section>
    </div>

    <section class="card table-card">
      <div class="card-head">
        <div>
          <h2>最近订单</h2>
          <p>最新 5 条配送单</p>
        </div>
        <el-button text>查看全部</el-button>
      </div>

      <el-table :data="recentOrders" style="width: 100%">
        <el-table-column prop="orderNo" label="订单号" width="170" />
        <el-table-column prop="customer" label="客户" min-width="170" />
        <el-table-column prop="merchant" label="商户" min-width="140" />
        <el-table-column prop="amount" label="金额" width="110" />
        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="row.statusType" effect="plain" size="small">
              {{ row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="time" label="时间" width="120" />
      </el-table>
    </section>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'

interface StatItem {
  label: string
  value: string
  delta: string
  tone: 'up' | 'warn'
}

interface RecentOrder {
  orderNo: string
  customer: string
  merchant: string
  amount: string
  status: string
  statusType: 'success' | 'warning' | 'info' | 'danger'
  time: string
}

const stats: StatItem[] = [
  { label: '今日订单', value: '128', delta: '+12.5% 较昨日', tone: 'up' },
  { label: '待配送', value: '26', delta: '6 单即将超时', tone: 'warn' },
  { label: '库存预警', value: '8', delta: '2 项低于安全线', tone: 'warn' },
  { label: '活跃配送员', value: '42', delta: '在线率 87%', tone: 'up' },
]

const mapTabs = ['订单量', '配送中', '库存']
const activeMapTab = ref('订单量')

const filters = reactive({
  merchant: 'all',
  warehouse: 'merchant',
  range: 'today',
})

const recentOrders: RecentOrder[] = [
  {
    orderNo: 'PS20261130001',
    customer: '城东工地 · 王工',
    merchant: '城东建材',
    amount: '¥ 3,280',
    status: '待配送',
    statusType: 'warning',
    time: '10:30',
  },
  {
    orderNo: 'PS20261130002',
    customer: '锦绣家园 · 李经理',
    merchant: '锦绣建材',
    amount: '¥ 1,860',
    status: '配送中',
    statusType: 'info',
    time: '10:12',
  },
  {
    orderNo: 'PS20261130003',
    customer: '老陈建材 · 陈老板',
    merchant: '城东建材',
    amount: '¥ 920',
    status: '已送达',
    statusType: 'success',
    time: '09:48',
  },
  {
    orderNo: 'PS20261130004',
    customer: '滨江花园 · 赵姐',
    merchant: '滨江建材',
    amount: '¥ 2,140',
    status: '待配送',
    statusType: 'warning',
    time: '09:20',
  },
  {
    orderNo: 'PS20261130005',
    customer: '高新工地 · 刘工',
    merchant: '锦绣建材',
    amount: '¥ 5,600',
    status: '异常',
    statusType: 'danger',
    time: '08:55',
  },
]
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

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
}

.stat-card {
  padding: 20px;
  background: #ffffff;
  border: 1px solid #eceef2;
  border-radius: 12px;
}

.stat-label {
  font-size: 12px;
  color: #8f8a86;
}

.stat-value {
  margin-top: 10px;
  font-size: 32px;
  font-weight: 800;
  letter-spacing: -0.8px;
  color: #111827;
}

.stat-delta {
  margin-top: 8px;
  font-size: 12px;
  color: #9ca3af;
}

.stat-delta.up {
  color: #16a34a;
}

.stat-delta.warn {
  color: #c2413b;
}

.grid {
  display: grid;
  grid-template-columns: minmax(0, 1.6fr) minmax(300px, 1fr);
  gap: 16px;
}

.card {
  padding: 20px;
  background: #ffffff;
  border: 1px solid #eceef2;
  border-radius: 12px;
}

.card-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 18px;
}

.card-head h2 {
  margin: 0;
  font-size: 15px;
  font-weight: 700;
  color: #111827;
}

.card-head p {
  margin: 6px 0 0;
  font-size: 12px;
  color: #9ca3af;
}

.segmented {
  display: flex;
  gap: 2px;
  padding: 3px;
  background: #f3f4f6;
  border-radius: 8px;
}

.seg-btn {
  padding: 5px 10px;
  border: none;
  background: transparent;
  border-radius: 6px;
  font-size: 12px;
  color: #6b7280;
  cursor: pointer;
}

.seg-btn.active {
  background: #111827;
  color: #ffffff;
}

.map-canvas {
  position: relative;
  min-height: 300px;
  overflow: hidden;
  background-color: #fafafa;
  background-image: radial-gradient(#d1d5db 1px, transparent 1px);
  background-size: 12px 12px;
  border-radius: 10px;
}

.route-line {
  position: absolute;
  height: 1px;
  border-top: 1px dashed #ff5f5b;
  transform-origin: left;
  opacity: 0.55;
}

.line-a {
  left: 20%;
  top: 40%;
  width: 34%;
  transform: rotate(18deg);
}

.line-b {
  left: 51%;
  top: 56%;
  width: 30%;
  transform: rotate(-24deg);
}

.map-pin {
  position: absolute;
  padding: 6px 10px;
  background: #ffffff;
  border: 1px solid #eceef2;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 600;
  color: #111827;
  box-shadow: 0 6px 16px rgba(17, 24, 39, 0.06);
}

.pin-a {
  left: 22%;
  top: 38%;
}

.pin-b {
  left: 50%;
  top: 54%;
  color: #c2413b;
}

.pin-c {
  top: 26%;
  right: 12%;
  color: #c2413b;
}

.map-legend {
  position: absolute;
  bottom: 14px;
  left: 16px;
  display: flex;
  gap: 16px;
  font-size: 11px;
  color: #8f8a86;
}

.legend-dot {
  display: inline-block;
  width: 6px;
  height: 6px;
  margin-right: 5px;
  background: #111827;
  border-radius: 50%;
}

.legend-dot.coral {
  background: #ff5f5b;
}

.field {
  margin-bottom: 16px;
}

.field label {
  display: block;
  margin-bottom: 6px;
  font-size: 12px;
  color: #6b7280;
}

.field :deep(.el-select) {
  width: 100%;
}

.inspector-divider {
  height: 1px;
  margin: 18px 0;
  background: #f0f1f3;
}

.inspector-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8px 0;
  font-size: 13px;
  color: #6b7280;
}

.inspector-row strong {
  color: #111827;
}

.coral-text {
  color: #c2413b !important;
}

.table-card {
  padding: 20px;
}

@media (max-width: 1100px) {
  .stats-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 640px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }

  .page-head {
    flex-direction: column;
  }
}
</style>
