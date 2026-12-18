<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h1>运营概览</h1>
        <p class="page-sub">对局、观众与积分数据一览</p>
      </div>
      <el-button :loading="loading" @click="load">刷新数据</el-button>
    </div>

    <div class="stats-grid">
      <div class="stat-card" v-for="stat in stats" :key="stat.label">
        <div class="stat-label" :class="stat.tone">{{ stat.label }}</div>
        <div class="stat-value">{{ stat.value }}</div>
        <div class="stat-delta">{{ stat.delta }}</div>
      </div>
    </div>

    <section class="card">
      <div class="card-head">
        <div>
          <h2>最近对局</h2>
          <p>最新 10 场，点击行可看完整榜单</p>
        </div>
        <router-link to="/matches">查看全部 →</router-link>
      </div>

      <el-table :data="matches" style="width: 100%" @row-click="openMatch">
        <el-table-column prop="match_id" label="对局 ID" min-width="180" />
        <el-table-column prop="anchor_open_id" label="主播" min-width="140" />
        <el-table-column prop="winner" label="胜方" width="90">
          <template #default="{ row }">
            <el-tag
              :class="row.winner === 'red' ? 'side-tag-red' : row.winner === 'blue' ? 'side-tag-blue' : ''"
              effect="plain"
              size="small"
            >
              {{ row.winner === 'red' ? '红方' : row.winner === 'blue' ? '蓝方' : '-' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="pool_score" label="积分池" width="110" />
        <el-table-column prop="ended_at" label="结束时间" min-width="170">
          <template #default="{ row }">{{ formatTime(row.ended_at) }}</template>
        </el-table-column>
      </el-table>
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { api, type MatchRow } from '@/api'
import { formatTime } from '@/utils/time'

const router = useRouter()
const loading = ref(false)
const matches = ref<MatchRow[]>([])

const stats = computed(() => [
  { label: '对局总数', value: String(matches.value.length), delta: '最近 10 场', tone: '' },
  {
    label: '累计积分池',
    value: matches.value.reduce((sum, row) => sum + Number(row.pool_score || 0), 0).toFixed(0),
    delta: '最近 10 场合计',
    tone: '',
  },
  {
    label: '红方胜场',
    value: String(matches.value.filter((row) => row.winner === 'red').length),
    delta: '最近 10 场',
    tone: 'text-red-side',
  },
  {
    label: '蓝方胜场',
    value: String(matches.value.filter((row) => row.winner === 'blue').length),
    delta: '最近 10 场',
    tone: 'text-blue-side',
  },
])

async function load() {
  loading.value = true
  try {
    matches.value = await api.matches('', 10)
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '加载失败')
  } finally {
    loading.value = false
  }
}

function openMatch(row: MatchRow) {
  router.push('/matches/' + row.match_id)
}

onMounted(load)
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
}

h1 {
  margin: 0;
  font-size: 28px;
  font-weight: 800;
  color: #111827;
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
  background: #fff;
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
  color: #111827;
}

.stat-delta {
  margin-top: 8px;
  font-size: 12px;
  color: #9ca3af;
}

.card {
  padding: 20px;
  background: #fff;
  border: 1px solid #eceef2;
  border-radius: 12px;
}

.card-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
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

@media (max-width: 1100px) {
  .stats-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}
</style>
