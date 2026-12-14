<template>
  <div class="page">
    <div class="page-head">
      <h1>对局数据</h1>
      <el-input v-model="anchor" placeholder="按主播 openid 过滤" clearable style="width: 260px" @keyup.enter="load" />
      <el-button type="primary" :loading="loading" @click="load">查询</el-button>
    </div>

    <el-table :data="rows" v-loading="loading" style="width: 100%" @row-click="openMatch">
      <el-table-column prop="match_id" label="对局 ID" min-width="180" />
      <el-table-column prop="anchor_open_id" label="主播 openid" min-width="150" />
      <el-table-column prop="room_id" label="房间" min-width="140" />
      <el-table-column label="红方 / 蓝方" min-width="140">
        <template #default="{ row }">{{ row.red_score }} / {{ row.blue_score }}</template>
      </el-table-column>
      <el-table-column prop="pool_score" label="积分池" width="100" />
      <el-table-column label="胜方" width="90">
        <template #default="{ row }">
          <el-tag :type="row.winner === 'red' ? 'danger' : 'primary'" effect="plain" size="small">
            {{ row.winner === 'red' ? '红方' : row.winner === 'blue' ? '蓝方' : '-' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="started_at" label="开始" min-width="165" />
      <el-table-column prop="ended_at" label="结束" min-width="165" />
    </el-table>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { api, type MatchRow } from '@/api'

const router = useRouter()
const anchor = ref('')
const loading = ref(false)
const rows = ref<MatchRow[]>([])

async function load() {
  loading.value = true
  try {
    rows.value = await api.matches(anchor.value, 100)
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

<style scoped>
.page { display: flex; flex-direction: column; gap: 20px; }
.page-head { display: flex; align-items: center; gap: 12px; }
h1 { margin: 0 auto 0 0; font-size: 24px; font-weight: 800; color: #111827; }
</style>
