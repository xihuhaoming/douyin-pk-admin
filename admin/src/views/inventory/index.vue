<template>
  <div class="page">
    <div class="page-head">
      <div>
        <div class="title-row">
          <h1>库存管理</h1>
          <span class="status-dot warn" />
          <span class="status-text warn">2 项低库存</span>
        </div>
        <p class="page-sub">商家仓库 + 配送员随身仓 · 共 4 个仓库</p>
      </div>
      <el-button type="primary">入库 / 调拨</el-button>
    </div>

    <div class="stats-grid">
      <div class="stat-card" v-for="stat in stats" :key="stat.label">
        <div class="stat-label">{{ stat.label }}</div>
        <div class="stat-value" :class="{ warn: stat.warn }">{{ stat.value }}</div>
      </div>
    </div>

    <section class="card">
      <div class="toolbar">
        <el-input
          v-model="keyword"
          placeholder="搜索商品 / 规格"
          clearable
          class="search-input"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-select v-model="warehouseFilter" class="status-select">
          <el-option label="全部仓库" value="all" />
          <el-option label="商家仓库" value="商家仓库" />
          <el-option label="配送员随身仓" value="配送员随身仓" />
        </el-select>
      </div>

      <el-table :data="filteredStocks" style="width: 100%">
        <el-table-column prop="name" label="商品" min-width="140" />
        <el-table-column prop="spec" label="规格" min-width="160" />
        <el-table-column prop="warehouse" label="仓库" width="150" />
        <el-table-column prop="qty" label="库存" width="100">
          <template #default="{ row }">
            <span :class="{ 'low-text': row.qty <= row.warn }">
              {{ row.qty }} {{ row.unit }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="warn" label="预警线" width="100">
          <template #default="{ row }">{{ row.warn }} {{ row.unit }}</template>
        </el-table-column>
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-tag
              :type="row.qty <= row.warn ? 'danger' : 'success'"
              effect="plain"
              size="small"
            >
              {{ row.qty <= row.warn ? '库存偏低' : '正常' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import { Search } from '@element-plus/icons-vue'

interface StockRow {
  id: number
  name: string
  spec: string
  warehouse: string
  qty: number
  unit: string
  warn: number
}

const keyword = ref('')
const warehouseFilter = ref('all')

const stats = [
  { label: '商品 SKU', value: '36', warn: false },
  { label: '总库存', value: '1,284', warn: false },
  { label: '库存预警', value: '2', warn: true },
  { label: '今日出库', value: '86', warn: false },
]

const stocks: StockRow[] = [
  {
    id: 1,
    name: '水泥',
    spec: 'P.O42.5 / 50kg',
    warehouse: '商家仓库',
    qty: 120,
    unit: '袋',
    warn: 30,
  },
  {
    id: 2,
    name: '螺纹钢',
    spec: 'HRB400 Φ12',
    warehouse: '商家仓库',
    qty: 18,
    unit: '捆',
    warn: 20,
  },
  {
    id: 3,
    name: '瓷砖',
    spec: '800×800 浅灰',
    warehouse: '配送员随身仓',
    qty: 30,
    unit: '箱',
    warn: 10,
  },
  {
    id: 4,
    name: '防水涂料',
    spec: '20kg / 桶',
    warehouse: '配送员随身仓',
    qty: 8,
    unit: '桶',
    warn: 10,
  },
  {
    id: 5,
    name: '腻子粉',
    spec: '20kg / 袋',
    warehouse: '商家仓库',
    qty: 64,
    unit: '袋',
    warn: 20,
  },
]

const filteredStocks = computed(() => {
  const kw = keyword.value.trim()
  return stocks.filter((item) => {
    const matchKeyword =
      !kw || item.name.includes(kw) || item.spec.includes(kw)
    const matchWarehouse =
      warehouseFilter.value === 'all' ||
      item.warehouse === warehouseFilter.value
    return matchKeyword && matchWarehouse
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

.status-dot.warn {
  background: #f59e0b;
  box-shadow: 0 0 0 3px #fef3c7;
}

.status-text {
  font-size: 12px;
  color: #16a34a;
}

.status-text.warn {
  color: #b45309;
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

.stat-value.warn {
  color: #c2413b;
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
  width: 160px;
}

.low-text {
  color: #c2413b;
  font-weight: 600;
}

@media (max-width: 1100px) {
  .stats-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 640px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }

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
