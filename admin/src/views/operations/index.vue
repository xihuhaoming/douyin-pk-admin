<template>
  <div class="page">
    <div class="page-head">
      <h1>操作日志</h1>
      <el-button :loading="loading" @click="load">刷新</el-button>
    </div>

    <el-table :data="rows" v-loading="loading" style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="created_at" label="时间" min-width="165">
        <template #default="{ row }">{{ formatTime(row.created_at) }}</template>
      </el-table-column>
      <el-table-column prop="operator" label="操作人" min-width="120" />
      <el-table-column label="动作" width="140">
        <template #default="{ row }">
          <el-tag :type="row.action === 'POINTS_ADJUST' ? 'warning' : 'primary'" effect="plain" size="small">
            {{ row.action === 'POINTS_ADJUST' ? '积分补发' : '礼物补录' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="target_user" label="目标观众" min-width="160" />
      <el-table-column prop="anchor" label="主播" min-width="140" />
      <el-table-column prop="detail" label="详情" min-width="280" />
    </el-table>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { api, type OperationRow } from '@/api'
import { formatTime } from '@/utils/time'

const loading = ref(false)
const rows = ref<OperationRow[]>([])

async function load() {
  loading.value = true
  try {
    rows.value = await api.operations(200)
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '加载失败')
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.page { display: flex; flex-direction: column; gap: 20px; }
.page-head { display: flex; align-items: center; justify-content: space-between; }
h1 { margin: 0; font-size: 24px; font-weight: 800; color: #111827; }
</style>
