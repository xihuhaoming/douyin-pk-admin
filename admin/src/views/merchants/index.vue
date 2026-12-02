<template>
  <div class="page">
    <div class="page-head">
      <div>
        <div class="title-row">
          <h1>商户管理</h1>
          <span class="status-dot" />
          <span class="status-text">12 家商户</span>
        </div>
        <p class="page-sub">共 12 家商户 · 9 家营业中 · 3 家已停用</p>
      </div>
      <el-button
        v-if="auth.hasPermission('merchant:create')"
        type="primary"
        @click="openCreate"
      >
        新增商户
      </el-button>
    </div>

    <section class="card">
      <div class="toolbar">
        <el-input
          v-model="keyword"
          placeholder="搜索商户名称 / 联系人"
          clearable
          class="search-input"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-select v-model="statusFilter" class="status-select">
          <el-option label="全部状态" value="all" />
          <el-option label="营业中" value="active" />
          <el-option label="已停用" value="disabled" />
        </el-select>
      </div>

      <el-table :data="filteredMerchants" style="width: 100%">
        <el-table-column prop="name" label="商户名称" min-width="180" />
        <el-table-column prop="contact" label="联系人" width="120" />
        <el-table-column prop="phone" label="联系电话" width="150" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag
              :type="row.status === 'active' ? 'success' : 'info'"
              effect="plain"
              size="small"
            >
              {{ row.status === 'active' ? '营业中' : '已停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button text size="small" @click="openEdit(row)">编辑</el-button>
            <el-button text size="small" @click="toggleStatus(row)">
              {{ row.status === 'active' ? '停用' : '启用' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>

    <el-dialog
      v-model="dialogVisible"
      :title="editingId ? '编辑商户' : '新增商户'"
      width="460px"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-position="top"
      >
        <el-form-item label="商户名称" prop="name">
          <el-input v-model="form.name" placeholder="如：城东建材" />
        </el-form-item>
        <el-form-item label="联系人" prop="contact">
          <el-input v-model="form.contact" placeholder="联系人姓名" />
        </el-form-item>
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="form.phone" placeholder="手机号" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveMerchant">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, reactive, ref } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'

interface Merchant {
  id: number
  name: string
  contact: string
  phone: string
  status: 'active' | 'disabled'
  createdAt: string
}

const auth = useAuthStore()

const keyword = ref('')
const statusFilter = ref<'all' | 'active' | 'disabled'>('all')

const merchants = ref<Merchant[]>([
  {
    id: 1,
    name: '城东建材',
    contact: '王工',
    phone: '13800138001',
    status: 'active',
    createdAt: '2026-11-01 09:12',
  },
  {
    id: 2,
    name: '锦绣建材',
    contact: '李经理',
    phone: '13800138002',
    status: 'active',
    createdAt: '2026-11-03 14:20',
  },
  {
    id: 3,
    name: '滨江建材',
    contact: '赵姐',
    phone: '13800138003',
    status: 'active',
    createdAt: '2026-11-08 10:05',
  },
  {
    id: 4,
    name: '老陈建材',
    contact: '陈老板',
    phone: '13800138004',
    status: 'disabled',
    createdAt: '2026-10-21 16:40',
  },
  {
    id: 5,
    name: '高新建材',
    contact: '刘工',
    phone: '13800138005',
    status: 'active',
    createdAt: '2026-11-12 08:36',
  },
])

const filteredMerchants = computed(() => {
  const kw = keyword.value.trim()
  return merchants.value.filter((item) => {
    const matchKeyword =
      !kw || item.name.includes(kw) || item.contact.includes(kw)
    const matchStatus =
      statusFilter.value === 'all' || item.status === statusFilter.value
    return matchKeyword && matchStatus
  })
})

const dialogVisible = ref(false)
const editingId = ref<number | null>(null)
const formRef = ref<FormInstance>()

const form = reactive({
  name: '',
  contact: '',
  phone: '',
})

const rules: FormRules = {
  name: [{ required: true, message: '请输入商户名称', trigger: 'blur' }],
  contact: [{ required: true, message: '请输入联系人', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    {
      pattern: /^1[3-9]\d{9}$/,
      message: '手机号格式不正确',
      trigger: 'blur',
    },
  ],
}

function openCreate() {
  editingId.value = null
  form.name = ''
  form.contact = ''
  form.phone = ''
  dialogVisible.value = true
}

function openEdit(row: Merchant) {
  editingId.value = row.id
  form.name = row.name
  form.contact = row.contact
  form.phone = row.phone
  dialogVisible.value = true
}

async function saveMerchant() {
  if (!formRef.value) return

  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  if (editingId.value) {
    const target = merchants.value.find((item) => item.id === editingId.value)
    if (target) {
      target.name = form.name
      target.contact = form.contact
      target.phone = form.phone
    }
    ElMessage.success('商户已更新')
  } else {
    merchants.value.unshift({
      id: Date.now(),
      name: form.name,
      contact: form.contact,
      phone: form.phone,
      status: 'active',
      createdAt: new Date().toLocaleString('zh-CN', { hour12: false }),
    })
    ElMessage.success('商户已创建')
  }

  dialogVisible.value = false
}

function toggleStatus(row: Merchant) {
  row.status = row.status === 'active' ? 'disabled' : 'active'
  ElMessage.success(row.status === 'active' ? '已启用' : '已停用')
}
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
