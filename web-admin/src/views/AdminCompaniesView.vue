<template>
  <div class="page">
    <PageHeader title="企业审核" subtitle="审核招聘方企业，驳回需填写原因" />

    <section class="filter-card card">
      <el-select
        v-model="auditStatus"
        placeholder="全部审核状态"
        clearable
        style="width: 170px"
        @change="applyFilter"
      >
        <el-option
          v-for="status in AUDIT_STATUSES"
          :key="status"
          :label="AUDIT_STATUS[status].label"
          :value="status"
        />
      </el-select>
      <el-button text @click="resetFilter">重置</el-button>
    </section>

    <section class="table-card card">
      <el-table v-loading="loading" :data="companies" row-key="id">
        <el-table-column prop="name" label="企业名称" min-width="180" />
        <el-table-column label="行业" width="120">
          <template #default="{ row }">{{ display(row.industry) }}</template>
        </el-table-column>
        <el-table-column label="城市" width="100">
          <template #default="{ row }">{{ display(row.city) }}</template>
        </el-table-column>
        <el-table-column label="审核状态" width="110">
          <template #default="{ row }">
            <StatusTag :value="row.auditStatus" :map="AUDIT_STATUS" />
          </template>
        </el-table-column>
        <el-table-column label="驳回原因" min-width="160">
          <template #default="{ row }">{{ display(row.auditRemark) }}</template>
        </el-table-column>
        <el-table-column prop="recruiterCount" label="关联账号" width="100" />
        <el-table-column label="创建时间" width="160">
          <template #default="{ row }">{{ formatDateTime(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openAudit(row)">审核</el-button>
          </template>
        </el-table-column>
        <template #empty>
          <EmptyState
            title="暂无企业"
            description="招聘方注册后会出现在这里。"
            :icon="OfficeBuilding"
          />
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

    <el-dialog v-model="auditVisible" title="企业审核" width="480px" :close-on-click-modal="false">
      <p class="dialog-tip">
        {{ currentCompany?.name }} · 当前状态
        <StatusTag
          v-if="currentCompany"
          :value="currentCompany.auditStatus"
          :map="AUDIT_STATUS"
        />
      </p>

      <el-form label-position="top">
        <el-form-item label="审核结果">
          <el-radio-group v-model="auditForm.auditStatus">
            <el-radio-button value="APPROVED">通过</el-radio-button>
            <el-radio-button value="REJECTED">驳回</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="auditForm.auditStatus === 'REJECTED'" label="驳回原因">
          <el-input
            v-model="auditForm.remark"
            type="textarea"
            :rows="3"
            maxlength="200"
            show-word-limit
            placeholder="请填写驳回原因"
          />
        </el-form-item>
      </el-form>

      <el-alert v-if="auditError" :title="auditError" type="error" :closable="false" show-icon />

      <template #footer>
        <el-button @click="auditVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitAudit">提交审核</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { OfficeBuilding } from '@element-plus/icons-vue'
import { auditCompany, listAdminCompanies } from '@/api/companies'
import { AUDIT_STATUS, AUDIT_STATUSES } from '@/utils/enums'
import { display, formatDateTime } from '@/utils/format'
import EmptyState from '@/components/EmptyState.vue'
import PageHeader from '@/components/PageHeader.vue'
import StatusTag from '@/components/StatusTag.vue'

const companies = ref([])
const loading = ref(false)
const page = ref(1)
const size = 10
const total = ref(0)
const auditStatus = ref('')

const auditVisible = ref(false)
const auditError = ref('')
const saving = ref(false)
const currentCompany = ref(null)
const auditForm = reactive({
  auditStatus: 'APPROVED',
  remark: '',
})

async function load() {
  loading.value = true
  try {
    const data = await listAdminCompanies({
      page: page.value,
      size,
      auditStatus: auditStatus.value || undefined,
    })
    companies.value = data?.list || []
    total.value = Number(data?.total) || 0
  } catch {
    companies.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function applyFilter() {
  page.value = 1
  load()
}

function resetFilter() {
  auditStatus.value = ''
  page.value = 1
  load()
}

function handlePageChange(nextPage) {
  page.value = nextPage
  load()
}

function openAudit(row) {
  currentCompany.value = row
  auditError.value = ''
  auditForm.auditStatus = 'APPROVED'
  auditForm.remark = ''
  auditVisible.value = true
}

async function submitAudit() {
  if (auditForm.auditStatus === 'REJECTED' && !auditForm.remark.trim()) {
    auditError.value = '驳回时必须填写原因'
    return
  }

  saving.value = true
  auditError.value = ''
  try {
    await auditCompany(currentCompany.value.id, {
      auditStatus: auditForm.auditStatus,
      remark: auditForm.remark.trim(),
    })
    ElMessage.success('审核已提交')
    auditVisible.value = false
    await load()
  } catch (err) {
    auditError.value = err.message || '提交失败'
  } finally {
    saving.value = false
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
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 14px;
  color: $text-secondary;
  font-size: 12px;
}
</style>