<template>
  <div class="page">
    <PageHeader title="职位管理" subtitle="发布、编辑、上下架与查看投递">
      <el-button type="primary" @click="openCreate">
        <el-icon><Plus /></el-icon>
        新建职位
      </el-button>
    </PageHeader>

    <section class="filter-card card">
      <el-select
        v-model="statusFilter"
        placeholder="全部状态"
        clearable
        style="width: 160px"
        @change="applyFilter"
      >
        <el-option
          v-for="status in JOB_STATUSES"
          :key="status"
          :label="enumLabel(JOB_STATUS, status)"
          :value="status"
        />
      </el-select>
      <el-button text @click="resetFilter">重置</el-button>
    </section>

    <section class="table-card card">
      <el-table v-loading="loading" :data="jobs" row-key="id">
        <el-table-column prop="title" label="职位" min-width="180" />
        <el-table-column prop="city" label="城市" width="100">
          <template #default="{ row }">{{ display(row.city) }}</template>
        </el-table-column>
        <el-table-column label="薪资" width="110">
          <template #default="{ row }">{{ formatSalary(row.salaryMin, row.salaryMax) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <StatusTag :value="row.status" :map="JOB_STATUS" />
          </template>
        </el-table-column>
        <el-table-column prop="applyCount" label="投递" width="80" />
        <el-table-column prop="invitationCount" label="邀约" width="80" />
        <el-table-column prop="viewCount" label="浏览" width="80" />
        <el-table-column label="更新时间" width="150">
          <template #default="{ row }">{{ formatDateTime(row.updatedAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="300" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status !== 'DELETED'"
              link
              type="primary"
              @click="openEdit(row)"
            >
              编辑
            </el-button>
            <el-button
              v-if="row.status === 'ONLINE'"
              link
              type="warning"
              @click="toggleStatus(row, 'OFFLINE')"
            >
              下架
            </el-button>
            <el-button
              v-else-if="row.status === 'DRAFT' || row.status === 'OFFLINE'"
              link
              type="success"
              @click="toggleStatus(row, 'ONLINE')"
            >
              上架
            </el-button>
            <el-button link type="primary" @click="openApplications(row)">
              投递
            </el-button>
            <el-button
              v-if="row.status !== 'DELETED'"
              link
              type="danger"
              @click="removeJob(row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
        <template #empty>
          <EmptyState
            title="还没有职位"
            description="发布第一个职位，开始接收投递。"
            action-text="新建职位"
            :icon="Suitcase"
            @action="openCreate"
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

    <el-dialog
      v-model="dialogVisible"
      :title="editingId ? '编辑职位' : '新建职位'"
      width="720px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-position="top"
      >
        <div class="form-grid">
          <el-form-item label="职位名称" prop="title" class="span-2">
            <el-input v-model="form.title" maxlength="100" placeholder="如：Java 后端开发工程师" />
          </el-form-item>
          <el-form-item label="城市" prop="city">
            <el-input v-model="form.city" maxlength="50" placeholder="如：济南" />
          </el-form-item>
          <el-form-item label="招聘人数" prop="headcount">
            <el-input-number
              v-model="form.headcount"
              :min="1"
              :max="999"
              controls-position="right"
              style="width: 100%"
            />
          </el-form-item>
          <el-form-item label="薪资下限（元/月）" prop="salaryMin">
            <el-input-number
              v-model="form.salaryMin"
              :min="0"
              :step="1000"
              controls-position="right"
              style="width: 100%"
            />
          </el-form-item>
          <el-form-item label="薪资上限（元/月）" prop="salaryMax">
            <el-input-number
              v-model="form.salaryMax"
              :min="0"
              :step="1000"
              controls-position="right"
              style="width: 100%"
            />
          </el-form-item>
          <el-form-item label="经验要求" prop="expRequired">
            <el-select v-model="form.expRequired" clearable placeholder="不限" style="width: 100%">
              <el-option v-for="item in EXP_REQUIRED" :key="item" :label="item" :value="item" />
            </el-select>
          </el-form-item>
          <el-form-item label="学历要求" prop="educationRequired">
            <el-select
              v-model="form.educationRequired"
              clearable
              placeholder="不限"
              style="width: 100%"
            >
              <el-option
                v-for="item in EDUCATION_REQUIRED"
                :key="item"
                :label="item"
                :value="item"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="技能标签（最多 15 个）" prop="skills" class="span-2">
            <el-select
              v-model="form.skills"
              multiple
              filterable
              allow-create
              default-first-option
              reserve-keyword
              :multiple-limit="15"
              placeholder="输入技能后按回车，如 Java、Spring Boot"
              style="width: 100%"
            />
          </el-form-item>
          <el-form-item v-if="!editingId" label="发布状态" prop="status">
            <el-select v-model="form.status" style="width: 100%">
              <el-option label="立即上架" value="ONLINE" />
              <el-option label="存为草稿" value="DRAFT" />
            </el-select>
          </el-form-item>
          <el-form-item label="职位描述" prop="description" class="span-2">
            <el-input
              v-model="form.description"
              type="textarea"
              :rows="8"
              maxlength="5000"
              show-word-limit
              placeholder="岗位职责、任职要求、团队介绍"
            />
          </el-form-item>
        </div>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveJob">
          {{ editingId ? '保存修改' : '创建职位' }}
        </el-button>
      </template>
    </el-dialog>

    <el-drawer v-model="applicationsVisible" title="职位投递" size="620px">
      <div v-loading="applicationsLoading">
        <el-table :data="applications" row-key="id">
          <el-table-column prop="seekerName" label="候选人" width="110" />
          <el-table-column prop="resumeId" label="简历" width="80" />
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <StatusTag :value="row.status" :map="APPLICATION_STATUS" />
            </template>
          </el-table-column>
          <el-table-column label="匹配分" width="90">
            <template #default="{ row }">{{ display(row.matchScore) }}</template>
          </el-table-column>
          <el-table-column label="投递时间" width="150">
            <template #default="{ row }">{{ formatDateTime(row.createdAt) }}</template>
          </el-table-column>
          <template #empty>
            <EmptyState title="暂无投递" description="该职位还没有收到投递。" :icon="Document" />
          </template>
        </el-table>

        <div v-if="applicationsTotal > applicationsSize" class="pagination">
          <el-pagination
            background
            layout="prev, pager, next"
            :current-page="applicationsPage"
            :page-size="applicationsSize"
            :total="applicationsTotal"
            @current-change="loadApplications"
          />
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Document, Plus, Suitcase } from '@element-plus/icons-vue'
import {
  createAdminJob,
  deleteAdminJob,
  getAdminJob,
  listAdminJobs,
  listJobApplications,
  updateAdminJob,
  updateJobStatus,
} from '@/api/job'
import {
  APPLICATION_STATUS,
  EDUCATION_REQUIRED,
  EXP_REQUIRED,
  JOB_STATUS,
  JOB_STATUSES,
  enumLabel,
} from '@/utils/enums'
import { display, formatDateTime, formatSalary } from '@/utils/format'
import EmptyState from '@/components/EmptyState.vue'
import PageHeader from '@/components/PageHeader.vue'
import StatusTag from '@/components/StatusTag.vue'

const jobs = ref([])
const loading = ref(false)
const page = ref(1)
const size = 10
const total = ref(0)
const statusFilter = ref('')

const dialogVisible = ref(false)
const editingId = ref(null)
const saving = ref(false)
const formRef = ref(null)

const form = reactive({
  title: '',
  description: '',
  city: '',
  salaryMin: null,
  salaryMax: null,
  expRequired: '',
  educationRequired: '',
  headcount: 1,
  skills: [],
  status: 'ONLINE',
})

function validateSalaryMax(rule, value, callback) {
  if (value != null && form.salaryMin != null && value < form.salaryMin) {
    callback(new Error('薪资上限不能低于下限'))
  } else {
    callback()
  }
}

const rules = {
  title: [
    { required: true, message: '请输入职位名称', trigger: 'blur' },
    { max: 100, message: '职位名称最多 100 字', trigger: 'blur' },
  ],
  description: [
    { required: true, message: '请输入职位描述', trigger: 'blur' },
    { max: 5000, message: '职位描述最多 5000 字', trigger: 'blur' },
  ],
  salaryMax: [{ validator: validateSalaryMax, trigger: 'change' }],
}

const applicationsVisible = ref(false)
const applicationsLoading = ref(false)
const applications = ref([])
const applicationsPage = ref(1)
const applicationsSize = 10
const applicationsTotal = ref(0)
const currentJobId = ref(null)

function resetForm() {
  form.title = ''
  form.description = ''
  form.city = ''
  form.salaryMin = null
  form.salaryMax = null
  form.expRequired = ''
  form.educationRequired = ''
  form.headcount = 1
  form.skills = []
  form.status = 'ONLINE'
}

function openCreate() {
  editingId.value = null
  resetForm()
  dialogVisible.value = true
}

async function openEdit(row) {
  editingId.value = row.id
  resetForm()
  try {
    const data = await getAdminJob(row.id)
    form.title = data.title || ''
    form.description = data.description || ''
    form.city = data.city || ''
    form.salaryMin = data.salaryMin ?? null
    form.salaryMax = data.salaryMax ?? null
    form.expRequired = data.expRequired || ''
    form.educationRequired = data.educationRequired || ''
    form.headcount = data.headcount ?? 1
    form.skills = data.skills || []
    form.status = data.status || 'ONLINE'
    dialogVisible.value = true
  } catch {
    // 错误提示由请求层统一处理
  }
}

async function saveJob() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  saving.value = true
  try {
    const payload = {
      title: form.title.trim(),
      description: form.description.trim(),
      city: form.city.trim(),
      salaryMin: form.salaryMin,
      salaryMax: form.salaryMax,
      expRequired: form.expRequired || null,
      educationRequired: form.educationRequired || null,
      headcount: form.headcount,
      skills: form.skills,
    }
    if (editingId.value) {
      await updateAdminJob(editingId.value, payload)
      ElMessage.success('职位已更新')
    } else {
      await createAdminJob({ ...payload, status: form.status })
      ElMessage.success('职位已创建')
    }
    dialogVisible.value = false
    await load()
  } catch {
    // 错误提示由请求层统一处理
  } finally {
    saving.value = false
  }
}

async function toggleStatus(row, status) {
  await updateJobStatus(row.id, status)
  ElMessage.success(status === 'ONLINE' ? '职位已上架' : '职位已下架')
  await load()
}

async function removeJob(row) {
  try {
    await ElMessageBox.confirm(
      `确定删除「${row.title}」吗？删除后求职者端不可见，已有投递保留。`,
      '删除职位',
      { type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消' },
    )
  } catch {
    return
  }

  await deleteAdminJob(row.id)
  ElMessage.success('职位已删除')
  await load()
}

async function load() {
  loading.value = true
  try {
    const data = await listAdminJobs({
      page: page.value,
      size,
      status: statusFilter.value || undefined,
    })
    jobs.value = data?.list || []
    total.value = Number(data?.total) || 0
  } catch {
    jobs.value = []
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
  statusFilter.value = ''
  page.value = 1
  load()
}

function handlePageChange(nextPage) {
  page.value = nextPage
  load()
}

async function loadApplications(nextPage = applicationsPage.value) {
  applicationsLoading.value = true
  applicationsPage.value = nextPage
  try {
    const data = await listJobApplications(currentJobId.value, {
      page: nextPage,
      size: applicationsSize,
    })
    applications.value = data?.list || []
    applicationsTotal.value = Number(data?.total) || 0
  } catch {
    applications.value = []
    applicationsTotal.value = 0
  } finally {
    applicationsLoading.value = false
  }
}

function openApplications(row) {
  currentJobId.value = row.id
  applicationsVisible.value = true
  applicationsPage.value = 1
  loadApplications(1)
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

.form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 0 18px;
}

.span-2 {
  grid-column: span 2;
}
</style>