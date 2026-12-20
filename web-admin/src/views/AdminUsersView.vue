<template>
  <div class="page">
    <PageHeader title="账户管理" subtitle="封禁 / 解封、调整角色与重置密码" />

    <section class="filter-card card">
      <el-select v-model="filters.role" placeholder="全部角色" clearable style="width: 140px" @change="applyFilters">
        <el-option
          v-for="role in Object.keys(ROLE)"
          :key="role"
          :label="ROLE[role].label"
          :value="role"
        />
      </el-select>
      <el-select v-model="filters.status" placeholder="全部状态" clearable style="width: 140px" @change="applyFilters">
        <el-option
          v-for="status in ['ACTIVE', 'BANNED', 'PENDING']"
          :key="status"
          :label="USER_STATUS[status].label"
          :value="status"
        />
      </el-select>
      <el-input
        v-model="filters.keyword"
        placeholder="用户名 / 邮箱 / 企业名"
        clearable
        style="width: 240px"
        @keyup.enter="applyFilters"
      />
      <el-button type="primary" @click="applyFilters">筛选</el-button>
      <el-button text @click="resetFilters">重置</el-button>
    </section>

    <section class="table-card card">
      <el-table v-loading="loading" :data="users" row-key="id">
        <el-table-column prop="username" label="用户名" min-width="130" />
        <el-table-column prop="email" label="邮箱" min-width="170" />
        <el-table-column label="手机" width="130">
          <template #default="{ row }">{{ display(row.phone) }}</template>
        </el-table-column>
        <el-table-column label="角色" width="100">
          <template #default="{ row }">
            <StatusTag :value="row.role" :map="ROLE" />
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <StatusTag :value="row.status" :map="USER_STATUS" />
          </template>
        </el-table-column>
        <el-table-column label="所属企业" min-width="150">
          <template #default="{ row }">{{ display(row.companyName) }}</template>
        </el-table-column>
        <el-table-column label="注册时间" width="150">
          <template #default="{ row }">{{ formatDateTime(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="最近登录" width="150">
          <template #default="{ row }">{{ fromNow(row.lastLoginAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button
              link
              :type="row.status === 'BANNED' ? 'success' : 'danger'"
              @click="toggleBan(row)"
            >
              {{ row.status === 'BANNED' ? '解封' : '封禁' }}
            </el-button>
            <el-button
              v-if="row.role !== 'ADMIN'"
              link
              type="primary"
              @click="openRoleDialog(row)"
            >
              角色
            </el-button>
            <el-button link type="warning" @click="resetPassword(row)">重置密码</el-button>
          </template>
        </el-table-column>
        <template #empty>
          <EmptyState title="暂无用户" description="调整筛选条件后再试。" :icon="UserFilled" />
        </template>
      </el-table>

      <div v-if="total > size" class="pagination">
        <el-pagination
          background
          layout="prev, pager, next, total"
          :current-page="page"
          :page-size="size"
          :total="total"
          @current-change="handlePageChange"
        />
      </div>
    </section>

    <el-dialog v-model="roleVisible" title="调整角色" width="460px" :close-on-click-modal="false">
      <p class="dialog-tip">
        将「{{ currentUser?.username }}」的角色调整为：
      </p>
      <el-form label-position="top">
        <el-form-item label="目标角色">
          <el-select v-model="roleForm.role" style="width: 100%">
            <el-option label="求职者" value="SEEKER" />
            <el-option label="招聘方" value="RECRUITER" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="roleForm.role === 'RECRUITER'" label="所属企业">
          <el-select v-model="roleForm.companyId" filterable placeholder="选择已通过审核的企业" style="width: 100%">
            <el-option
              v-for="company in companies"
              :key="company.id"
              :label="company.name"
              :value="company.id"
            />
          </el-select>
          <div v-if="!companies.length" class="field-hint">暂无可选企业，请先完成企业审核。</div>
        </el-form-item>
      </el-form>
      <el-alert v-if="roleError" :title="roleError" type="error" :closable="false" show-icon />
      <template #footer>
        <el-button @click="roleVisible = false">取消</el-button>
        <el-button type="primary" :loading="roleSaving" @click="submitRole">确认调整</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="tempVisible" title="临时密码" width="440px" :close-on-click-modal="false" @closed="tempPassword = ''">
      <el-alert
        title="临时密码仅显示一次"
        description="关闭弹窗后无法再次查看，请立即复制并交给用户。"
        type="warning"
        :closable="false"
        show-icon
      />
      <div class="temp-password">{{ tempPassword }}</div>
      <template #footer>
        <el-button @click="copyTempPassword">复制</el-button>
        <el-button type="primary" @click="tempVisible = false">我已保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { UserFilled } from '@element-plus/icons-vue'
import {
  listAdminUsers,
  resetUserPassword,
  updateUserRole,
  updateUserStatus,
} from '@/api/user'
import { listAdminCompanies } from '@/api/companies'
import { ROLE, USER_STATUS } from '@/utils/enums'
import { display, formatDateTime, fromNow } from '@/utils/format'
import EmptyState from '@/components/EmptyState.vue'
import PageHeader from '@/components/PageHeader.vue'
import StatusTag from '@/components/StatusTag.vue'

const users = ref([])
const loading = ref(false)
const page = ref(1)
const size = 10
const total = ref(0)

const filters = reactive({
  role: '',
  status: '',
  keyword: '',
})

const roleVisible = ref(false)
const roleSaving = ref(false)
const roleError = ref('')
const currentUser = ref(null)
const companies = ref([])
const roleForm = reactive({ role: 'SEEKER', companyId: null })

const tempVisible = ref(false)
const tempPassword = ref('')

async function load() {
  loading.value = true
  try {
    const data = await listAdminUsers({
      page: page.value,
      size,
      role: filters.role || undefined,
      status: filters.status || undefined,
      keyword: filters.keyword.trim() || undefined,
    })
    users.value = data?.list || []
    total.value = Number(data?.total) || 0
  } catch {
    users.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function applyFilters() {
  page.value = 1
  load()
}

function resetFilters() {
  filters.role = ''
  filters.status = ''
  filters.keyword = ''
  page.value = 1
  load()
}

function handlePageChange(nextPage) {
  page.value = nextPage
  load()
}

async function toggleBan(row) {
  if (row.status === 'BANNED') {
    try {
      await ElMessageBox.confirm(`解封「${row.username}」？`, '解封账户', {
        type: 'info',
        confirmButtonText: '解封',
        cancelButtonText: '取消',
      })
    } catch {
      return
    }
    try {
      await updateUserStatus(row.id, { status: 'ACTIVE' })
    } catch {
      return
    }
    ElMessage.success('已解封')
    await load()
    return
  }

  let reason = ''
  try {
    const result = await ElMessageBox.prompt('可选填写封禁原因', '封禁账户', {
      inputPlaceholder: '如：发布违规内容',
      confirmButtonText: '封禁',
      cancelButtonText: '取消',
      type: 'warning',
    })
    reason = result.value || ''
  } catch {
    return
  }

  try {
    await updateUserStatus(row.id, { status: 'BANNED', reason })
  } catch {
    return
  }
  ElMessage.success('已封禁')
  await load()
}

async function loadCompanies() {
  try {
    const data = await listAdminCompanies({ page: 1, size: 100, auditStatus: 'APPROVED' })
    companies.value = data?.list || []
  } catch {
    companies.value = []
  }
}

async function openRoleDialog(row) {
  currentUser.value = row
  roleError.value = ''
  roleForm.role = row.role === 'RECRUITER' ? 'RECRUITER' : 'SEEKER'
  roleForm.companyId = null
  roleVisible.value = true
  if (!companies.value.length) await loadCompanies()
}

async function submitRole() {
  if (roleForm.role === 'RECRUITER' && !roleForm.companyId) {
    roleError.value = '转为招聘方需要选择所属企业'
    return
  }

  roleSaving.value = true
  roleError.value = ''
  try {
    await updateUserRole(currentUser.value.id, {
      role: roleForm.role,
      ...(roleForm.role === 'RECRUITER' ? { companyId: roleForm.companyId } : {}),
    })
    ElMessage.success('角色已调整')
    roleVisible.value = false
    await load()
  } catch (err) {
    roleError.value = err.message || '调整失败'
  } finally {
    roleSaving.value = false
  }
}

async function resetPassword(row) {
  try {
    await ElMessageBox.confirm(
      `重置「${row.username}」的密码？旧令牌会立即失效。`,
      '重置密码',
      { type: 'warning', confirmButtonText: '重置', cancelButtonText: '取消' },
    )
  } catch {
    return
  }

  try {
    const data = await resetUserPassword(row.id)
    tempPassword.value = data?.tempPassword || ''
    tempVisible.value = true
  } catch {
    // 错误提示由请求层统一处理
  }
}

async function copyTempPassword() {
  try {
    await navigator.clipboard.writeText(tempPassword.value)
    ElMessage.success('已复制')
  } catch {
    ElMessage.warning('复制失败，请手动选择复制')
  }
}

onMounted(load)
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;

.filter-card {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 14px 18px;
  margin-bottom: 16px;
}

.table-card {
  padding: 8px 16px 18px;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 16px;
}

.dialog-tip {
  margin-bottom: 14px;
  color: $text-secondary;
  font-size: 12px;
}

.field-hint {
  margin-top: 6px;
  color: $warning;
  font-size: 11px;
}

.temp-password {
  margin: 18px 0 4px;
  padding: 16px;
  color: $primary;
  font-family: 'SFMono-Regular', Consolas, monospace;
  font-size: 26px;
  font-weight: 700;
  letter-spacing: 0.12em;
  text-align: center;
  background: $primary-light;
  border-radius: 10px;
}
</style>