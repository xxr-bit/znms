<template>
  <div class="page">
    <PageHeader title="邀约管理" subtitle="查看已发起的邀约，撤销待回应邀约" />

    <section class="filter-card card">
      <el-select
        v-model="filters.status"
        placeholder="全部状态"
        clearable
        style="width: 150px"
        @change="applyFilters"
      >
        <el-option
          v-for="status in Object.keys(INVITATION_STATUS)"
          :key="status"
          :label="INVITATION_STATUS[status].label"
          :value="status"
        />
      </el-select>

      <el-select
        v-model="filters.jobId"
        placeholder="全部职位"
        clearable
        filterable
        style="width: 220px"
        @change="applyFilters"
      >
        <el-option v-for="job in jobs" :key="job.id" :label="job.title" :value="job.id" />
      </el-select>

      <el-button text @click="resetFilters">重置</el-button>
    </section>

    <section class="table-card card">
      <el-table v-loading="loading" :data="invitations" row-key="id">
        <el-table-column prop="seekerName" label="候选人" width="110" />
        <el-table-column prop="jobTitle" label="职位" min-width="160" />
        <el-table-column prop="message" label="留言" min-width="200">
          <template #default="{ row }">
            <span class="message-text">{{ display(row.message) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <StatusTag :value="row.status" :map="INVITATION_STATUS" />
          </template>
        </el-table-column>
        <el-table-column label="期望时间" width="150">
          <template #default="{ row }">{{ formatDateTime(row.expectedTime) }}</template>
        </el-table-column>
        <el-table-column label="剩余有效期" width="120">
          <template #default="{ row }">
            <span v-if="row.status === 'PENDING'">{{ remainingTime(row.expiresAt) }}</span>
            <span v-else class="muted">—</span>
          </template>
        </el-table-column>
        <el-table-column label="发起时间" width="150">
          <template #default="{ row }">{{ formatDateTime(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 'PENDING'"
              link
              type="danger"
              @click="handleCancel(row)"
            >
              撤销
            </el-button>
            <span v-else class="muted">—</span>
          </template>
        </el-table-column>
        <template #empty>
          <EmptyState
            title="暂无邀约"
            description="在人才库中查看候选人并发起邀约。"
            action-text="去人才库"
            :icon="Message"
            @action="$router.push('/admin/talent')"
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
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Message } from '@element-plus/icons-vue'
import { cancelInvitation, listAdminInvitations } from '@/api/invitation'
import { listAdminJobs } from '@/api/job'
import { INVITATION_STATUS } from '@/utils/enums'
import { display, formatDateTime, remainingTime } from '@/utils/format'
import EmptyState from '@/components/EmptyState.vue'
import PageHeader from '@/components/PageHeader.vue'
import StatusTag from '@/components/StatusTag.vue'

const invitations = ref([])
const jobs = ref([])
const loading = ref(false)
const page = ref(1)
const size = 10
const total = ref(0)

const filters = reactive({
  status: '',
  jobId: null,
})

async function load() {
  loading.value = true
  try {
    const data = await listAdminInvitations({
      page: page.value,
      size,
      status: filters.status || undefined,
      jobId: filters.jobId || undefined,
    })
    invitations.value = data?.list || []
    total.value = Number(data?.total) || 0
  } catch {
    invitations.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

async function loadJobs() {
  try {
    const data = await listAdminJobs({ page: 1, size: 100 })
    jobs.value = data?.list || []
  } catch {
    jobs.value = []
  }
}

function applyFilters() {
  page.value = 1
  load()
}

function resetFilters() {
  filters.status = ''
  filters.jobId = null
  page.value = 1
  load()
}

function handlePageChange(nextPage) {
  page.value = nextPage
  load()
}

async function handleCancel(row) {
  try {
    await ElMessageBox.confirm(
      `撤销后「${row.seekerName}」将无法再回应这条邀约。确定撤销吗？`,
      '撤销邀约',
      { type: 'warning', confirmButtonText: '撤销', cancelButtonText: '取消' },
    )
  } catch {
    return
  }

  await cancelInvitation(row.id)
  ElMessage.success('邀约已撤销')
  await load()
}

onMounted(() => {
  loadJobs()
  load()
})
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

.message-text {
  display: -webkit-box;
  overflow: hidden;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  color: $text-secondary;
  font-size: 12px;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 16px;
}
</style>