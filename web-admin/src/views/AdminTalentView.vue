<template>
  <div class="page">
    <PageHeader title="人才库" subtitle="筛选公开简历，查看规则匹配与候选人详情" />

    <section class="filter-card card">
      <div class="filter-grid">
        <el-select
          v-model="filters.jobId"
          placeholder="选择职位计算匹配分"
          clearable
          filterable
          class="filter-item"
        >
          <el-option
            v-for="job in jobs"
            :key="job.id"
            :label="job.title"
            :value="job.id"
          />
        </el-select>

        <el-input v-model="filters.keyword" placeholder="姓名 / 技能 / 项目关键词" clearable />

        <el-input v-model="filters.targetPosition" placeholder="目标岗位（逗号分隔）" clearable />

        <div class="range-item">
          <el-input-number
            v-model="filters.yearsExpMin"
            :min="0"
            :max="50"
            :precision="1"
            placeholder="年限下限"
            controls-position="right"
          />
          <span>—</span>
          <el-input-number
            v-model="filters.yearsExpMax"
            :min="0"
            :max="50"
            :precision="1"
            placeholder="年限上限"
            controls-position="right"
          />
        </div>

        <el-select
          v-model="filters.educationLevels"
          multiple
          collapse-tags
          placeholder="学历"
          class="filter-item"
        >
          <el-option v-for="item in EDUCATION_LEVELS" :key="item" :label="item" :value="item" />
        </el-select>

        <el-select
          v-model="filters.skills"
          multiple
          filterable
          allow-create
          default-first-option
          collapse-tags
          placeholder="技能（回车添加）"
          class="filter-item"
        />

        <div class="range-item">
          <el-input-number
            v-model="filters.matchMin"
            :min="0"
            :max="100"
            placeholder="匹配分下限"
            controls-position="right"
          />
          <span>—</span>
          <el-input-number
            v-model="filters.matchMax"
            :min="0"
            :max="100"
            placeholder="匹配分上限"
            controls-position="right"
          />
        </div>

        <el-select v-model="filters.sort" class="filter-item">
          <el-option label="按匹配度" value="match" />
          <el-option label="按最近活跃" value="active" />
          <el-option label="按完整度" value="complete" />
        </el-select>

        <label class="switch-item">
          <el-switch v-model="filters.onlyApplied" />
          <span>只看已投递</span>
        </label>

        <div class="filter-actions">
          <el-button type="primary" @click="applyFilters">筛选</el-button>
          <el-button text @click="resetFilters">重置</el-button>
        </div>
      </div>
    </section>

    <section class="table-card card">
      <div class="table-hint">
        <el-icon><InfoFilled /></el-icon>
        匹配分为「规则匹配」结果，非 AI 评分；只有选择职位且该职位配置技能时才计算。
      </div>

      <el-table v-loading="loading" :data="talent" row-key="seekerId" @row-click="openDetail">
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column prop="targetPosition" label="目标岗位" min-width="150">
          <template #default="{ row }">{{ display(row.targetPosition) }}</template>
        </el-table-column>
        <el-table-column label="年限" width="90">
          <template #default="{ row }">{{ display(row.yearsExp) }}</template>
        </el-table-column>
        <el-table-column label="学历" width="90">
          <template #default="{ row }">{{ display(row.educationLevel) }}</template>
        </el-table-column>
        <el-table-column label="技能" min-width="200">
          <template #default="{ row }">
            <div class="skill-tags">
              <el-tag
                v-for="skill in (row.skills || []).slice(0, 5)"
                :key="skill"
                size="small"
                effect="plain"
              >
                {{ skill }}
              </el-tag>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="completenessScore" label="完整度" width="90" />
        <el-table-column label="匹配分" width="90">
          <template #default="{ row }">
            <span v-if="row.matchScore != null" class="match-score">{{ row.matchScore }}</span>
            <span v-else class="muted">—</span>
          </template>
        </el-table-column>
        <el-table-column label="最近活跃" width="130">
          <template #default="{ row }">{{ fromNow(row.lastActiveAt) }}</template>
        </el-table-column>
        <el-table-column label="投递" width="80">
          <template #default="{ row }">
            <el-tag v-if="row.applied" size="small" type="success" effect="light">已投递</el-tag>
            <span v-else class="muted">—</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="90" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click.stop="openDetail(row)">查看</el-button>
          </template>
        </el-table-column>
        <template #empty>
          <EmptyState
            title="暂无候选人"
            description="试试调整筛选条件，或等待更多求职者公开简历。"
            action-text="清空筛选"
            :icon="User"
            @action="resetFilters"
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
import { useRouter } from 'vue-router'
import { InfoFilled, User } from '@element-plus/icons-vue'
import { listAdminJobs } from '@/api/job'
import { listTalent } from '@/api/talent'
import { EDUCATION_LEVELS } from '@/utils/enums'
import { display, fromNow } from '@/utils/format'
import EmptyState from '@/components/EmptyState.vue'
import PageHeader from '@/components/PageHeader.vue'

const router = useRouter()

const jobs = ref([])
const talent = ref([])
const loading = ref(false)
const page = ref(1)
const size = 10
const total = ref(0)

const filters = reactive({
  jobId: null,
  keyword: '',
  targetPosition: '',
  yearsExpMin: null,
  yearsExpMax: null,
  educationLevels: [],
  skills: [],
  matchMin: null,
  matchMax: null,
  sort: 'match',
  onlyApplied: false,
})

function buildParams() {
  const params = {
    page: page.value,
    size,
    sort: filters.sort,
  }
  if (filters.jobId) params.jobId = filters.jobId
  if (filters.keyword.trim()) params.keyword = filters.keyword.trim()
  if (filters.targetPosition.trim()) params.targetPosition = filters.targetPosition.trim()
  if (filters.yearsExpMin != null) params.yearsExpMin = filters.yearsExpMin
  if (filters.yearsExpMax != null) params.yearsExpMax = filters.yearsExpMax
  if (filters.educationLevels.length) {
    params.educationLevels = filters.educationLevels.join(',')
  }
  if (filters.skills.length) params.skills = filters.skills.join(',')
  if (filters.matchMin != null) params.matchMin = filters.matchMin
  if (filters.matchMax != null) params.matchMax = filters.matchMax
  if (filters.onlyApplied) params.onlyApplied = true
  return params
}

async function load() {
  loading.value = true
  try {
    const data = await listTalent(buildParams())
    talent.value = data?.list || []
    total.value = Number(data?.total) || 0
  } catch {
    talent.value = []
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
  filters.jobId = null
  filters.keyword = ''
  filters.targetPosition = ''
  filters.yearsExpMin = null
  filters.yearsExpMax = null
  filters.educationLevels = []
  filters.skills = []
  filters.matchMin = null
  filters.matchMax = null
  filters.sort = 'match'
  filters.onlyApplied = false
  page.value = 1
  load()
}

function handlePageChange(nextPage) {
  page.value = nextPage
  load()
}

function openDetail(row) {
  router.push({
    name: 'admin-talent-detail',
    params: { seekerId: row.seekerId },
    query: filters.jobId ? { jobId: filters.jobId } : {},
  })
}

onMounted(() => {
  loadJobs()
  load()
})
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;

.filter-card {
  padding: 16px 18px;
  margin-bottom: 16px;
}

.filter-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 10px;
  align-items: center;
}

.filter-item {
  width: 100%;
}

.range-item {
  display: flex;
  align-items: center;
  gap: 6px;

  :deep(.el-input-number) {
    flex: 1;
    min-width: 0;
  }

  span {
    color: $text-placeholder;
  }
}

.switch-item {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  color: $text-secondary;
  font-size: 12px;
  white-space: nowrap;
}

.filter-actions {
  display: flex;
  justify-content: flex-end;
  gap: 6px;
}

.table-card {
  padding: 12px 16px 18px;
}

.table-hint {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 10px;
  color: $text-placeholder;
  font-size: 11px;
}

.skill-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
}

.match-score {
  color: $primary;
  font-weight: 600;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 16px;
}

:deep(.el-table__row) {
  cursor: pointer;
}
</style>