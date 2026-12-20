<template>
  <div class="page">
    <PageHeader title="审计日志" subtitle="登录、操作与敏感访问记录" />

    <section class="filter-card card">
      <el-select v-model="filters.type" placeholder="全部类型" clearable style="width: 150px" @change="applyFilters">
        <el-option
          v-for="type in AUDIT_TYPES"
          :key="type"
          :label="AUDIT_LOG_TYPE[type].label"
          :value="type"
        />
      </el-select>

      <el-input-number
        v-model="filters.operatorId"
        :min="0"
        placeholder="操作人 ID"
        controls-position="right"
        style="width: 150px"
      />

      <el-date-picker
        v-model="timeRange"
        type="datetimerange"
        value-format="YYYY-MM-DDTHH:mm:ssZ"
        start-placeholder="开始时间"
        end-placeholder="结束时间"
        style="width: 360px"
        @change="applyFilters"
      />

      <el-button type="primary" @click="applyFilters">筛选</el-button>
      <el-button text @click="resetFilters">重置</el-button>
    </section>

    <section class="table-card card">
      <el-table v-loading="loading" :data="logs" :row-key="rowKey">
        <el-table-column type="expand">
          <template #default="{ row }">
            <div class="detail-box">
              <pre>{{ prettyDetail(row.detail) }}</pre>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="类型" width="120">
          <template #default="{ row }">
            <StatusTag :value="row.type" :map="AUDIT_LOG_TYPE" />
          </template>
        </el-table-column>
        <el-table-column label="操作人" width="140">
          <template #default="{ row }">
            {{ row.operatorName || '—' }}
            <span v-if="row.operatorId" class="muted">#{{ row.operatorId }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="action" label="动作" min-width="150" />
        <el-table-column label="目标" width="160">
          <template #default="{ row }">
            <span v-if="row.targetType">{{ row.targetType }} #{{ row.targetId ?? '—' }}</span>
            <span v-else class="muted">—</span>
          </template>
        </el-table-column>
        <el-table-column label="IP" width="140">
          <template #default="{ row }">{{ display(row.ip) }}</template>
        </el-table-column>
        <el-table-column label="时间" width="160">
          <template #default="{ row }">{{ formatDateTime(row.createdAt) }}</template>
        </el-table-column>
        <template #empty>
          <EmptyState
            title="暂无审计日志"
            description="调整筛选条件后再试。"
            :icon="Document"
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
import { Document } from '@element-plus/icons-vue'
import { listAuditLogs } from '@/api/audit'
import { AUDIT_LOG_TYPE, AUDIT_TYPES } from '@/utils/enums'
import { display, formatDateTime } from '@/utils/format'
import EmptyState from '@/components/EmptyState.vue'
import PageHeader from '@/components/PageHeader.vue'
import StatusTag from '@/components/StatusTag.vue'

const logs = ref([])
const loading = ref(false)
const page = ref(1)
const size = 10
const total = ref(0)
const timeRange = ref([])

const filters = reactive({
  type: '',
  operatorId: null,
})

async function load() {
  loading.value = true
  try {
    const data = await listAuditLogs({
      page: page.value,
      size,
      type: filters.type || undefined,
      operatorId: filters.operatorId || undefined,
      startTime: timeRange.value?.[0] || undefined,
      endTime: timeRange.value?.[1] || undefined,
    })
    logs.value = data?.list || []
    total.value = Number(data?.total) || 0
  } catch {
    logs.value = []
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
  filters.type = ''
  filters.operatorId = null
  timeRange.value = []
  page.value = 1
  load()
}

function handlePageChange(nextPage) {
  page.value = nextPage
  load()
}

function rowKey(row) {
  return `${row.type}-${row.id}-${row.createdAt}`
}

function prettyDetail(detail) {
  if (detail == null) return '—'
  try {
    return JSON.stringify(detail, null, 2)
  } catch {
    return String(detail)
  }
}

onMounted(load)
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;

.filter-card {
  display: flex;
  flex-wrap: wrap;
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

.detail-box {
  padding: 10px 20px 16px;
  background: $bg-page;

  pre {
    margin: 0;
    color: $text-secondary;
    font-family: 'SFMono-Regular', Consolas, monospace;
    font-size: 11px;
    line-height: 1.6;
    white-space: pre-wrap;
    word-break: break-word;
  }
}
</style>