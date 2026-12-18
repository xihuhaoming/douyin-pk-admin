<template>
  <div class="page">
    <div class="page-head">
      <h1>观众数据</h1>
      <el-input v-model="filters.keyword" placeholder="openid / 昵称" clearable style="width: 220px" />
      <el-input v-model="filters.anchor" placeholder="主播 openid" clearable style="width: 220px" />
      <el-button type="primary" :loading="loading" @click="load">查询</el-button>
    </div>

    <el-table :data="rows" v-loading="loading" style="width: 100%" @row-click="openViewer">
      <el-table-column prop="user_id" label="观众 openid" min-width="180" />
      <el-table-column prop="nickname" label="昵称" min-width="130" />
      <el-table-column label="段位" width="100">
        <template #default="{ row }">{{ row.level_name || '无' }}</template>
      </el-table-column>
      <el-table-column prop="total_gift_count" label="送礼数" width="100" />
      <el-table-column prop="total_gift_value" label="送礼金额" width="110" />
      <el-table-column prop="total_score" label="累计积分" width="110" />
      <el-table-column prop="win_points" label="胜点" width="90" />
      <el-table-column prop="balance" label="积分余额" width="110" />
      <el-table-column prop="last_seen_at" label="最近活跃" min-width="165">
        <template #default="{ row }">{{ formatTime(row.last_seen_at) }}</template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { api, type ViewerRow } from '@/api'
import { formatTime } from '@/utils/time'

const router = useRouter()
const loading = ref(false)
const filters = reactive({ keyword: '', anchor: '' })
const rows = ref<ViewerRow[]>([])

async function load() {
  loading.value = true
  try {
    rows.value = await api.viewers(filters)
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '加载失败')
  } finally {
    loading.value = false
  }
}

function openViewer(row: ViewerRow) {
  router.push('/viewers/' + encodeURIComponent(row.user_id))
}

onMounted(load)
</script>

<style scoped>
.page { display: flex; flex-direction: column; gap: 20px; }
.page-head { display: flex; align-items: center; gap: 12px; }
h1 { margin: 0 auto 0 0; font-size: 24px; font-weight: 800; color: #111827; }
</style>
