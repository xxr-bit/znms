<template>
  <div class="page">
    <PageHeader title="职位广场" subtitle="浏览在招职位，找到适合你的机会" />

    <section class="filter-card card">
      <div class="filter-row">
        <el-input
          v-model="filters.keyword"
          placeholder="搜索职位或技能"
          clearable
          class="filter-keyword"
          @keyup.enter="applyFilters"
          @clear="applyFilters"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>

        <el-input
          v-model="filters.city"
          placeholder="城市"
          clearable
          class="filter-city"
          @keyup.enter="applyFilters"
          @clear="applyFilters"
        >
          <template #prefix>
            <el-icon><Location /></el-icon>
          </template>
        </el-input>

        <el-select
          v-model="filters.expRequired"
          placeholder="经验要求"
          clearable
          class="filter-exp"
          @change="applyFilters"
        >
          <el-option
            v-for="item in EXP_REQUIRED"
            :key="item"
            :label="item"
            :value="item"
          />
        </el-select>

        <el-button type="primary" @click="applyFilters">
          <el-icon><Search /></el-icon>
          搜索
        </el-button>
        <el-button v-if="hasFilters" text @click="resetFilters">重置</el-button>
      </div>
    </section>

    <div v-if="loading" class="job-list">
      <div v-for="n in 5" :key="n" class="job-card skeleton-card card"></div>
    </div>

    <section v-else-if="error" class="error-card card">
      <el-icon :size="34"><WarningFilled /></el-icon>
      <h3>加载失败，请检查网络</h3>
      <el-button type="primary" @click="load">重试</el-button>
    </section>

    <section v-else-if="!jobs.length" class="empty-card card">
      <EmptyState
        :icon="Search"
        :title="hasFilters ? '暂无符合条件的职位' : '暂时没有在招职位'"
        :description="
          hasFilters
            ? '换个关键词、城市或经验要求试试。'
            : '招聘方还没有发布在招职位，稍后再来看看。'
        "
        :action-text="hasFilters ? '清空筛选' : ''"
        @action="resetFilters"
      />
    </section>

    <template v-else>
      <div class="job-list">
        <article
          v-for="job in jobs"
          :key="job.id"
          class="job-card card"
          @click="openJob(job)"
        >
          <div class="job-top">
            <div class="job-title-wrap">
              <h3>{{ job.title }}</h3>
              <p class="job-company">
                {{ job.company?.name || '—' }}
                <span v-if="job.company?.industry">· {{ job.company.industry }}</span>
              </p>
            </div>
            <div class="job-salary">{{ formatSalary(job.salaryMin, job.salaryMax) }}</div>
          </div>

          <div class="job-meta">
            <span>
              <el-icon><Location /></el-icon>
              {{ display(job.city) }}
            </span>
            <span>
              <el-icon><Briefcase /></el-icon>
              {{ display(job.expRequired) }}
            </span>
            <span>
              <el-icon><School /></el-icon>
              {{ display(job.educationRequired) }}
            </span>
          </div>

          <div v-if="job.skills?.length" class="job-tags">
            <el-tag
              v-for="skill in job.skills.slice(0, 5)"
              :key="skill"
              size="small"
              effect="plain"
            >
              {{ skill }}
            </el-tag>
          </div>

          <div class="job-foot">
            <span class="job-date">发布于 {{ formatDate(job.publishedAt) }}</span>
            <StatusTag
              v-if="job.applied"
              :value="job.applicationStatus || 'SUBMITTED'"
              :map="APPLICATION_STATUS"
            />
          </div>
        </article>
      </div>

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
    </template>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import {
  Briefcase,
  Location,
  School,
  Search,
  WarningFilled,
} from '@element-plus/icons-vue'
import { listJobs } from '@/api/job'
import { APPLICATION_STATUS, EXP_REQUIRED } from '@/utils/enums'
import { display, formatDate, formatSalary } from '@/utils/format'
import EmptyState from '@/components/EmptyState.vue'
import PageHeader from '@/components/PageHeader.vue'
import StatusTag from '@/components/StatusTag.vue'

const router = useRouter()

const filters = reactive({
  keyword: '',
  city: '',
  expRequired: '',
})

const jobs = ref([])
const loading = ref(true)
const error = ref(false)
const page = ref(1)
const size = 10
const total = ref(0)

const hasFilters = computed(
  () =>
    Boolean(filters.keyword.trim()) ||
    Boolean(filters.city.trim()) ||
    Boolean(filters.expRequired),
)

function openJob(job) {
  router.push(`/app/jobs/${job.id}`)
}

async function load() {
  loading.value = true
  error.value = false
  try {
    const params = { page: page.value, size }
    if (filters.keyword.trim()) params.keyword = filters.keyword.trim()
    if (filters.city.trim()) params.city = filters.city.trim()
    if (filters.expRequired) params.expRequired = filters.expRequired

    const data = await listJobs(params)
    jobs.value = data?.list || []
    total.value = Number(data?.total) || 0
  } catch {
    error.value = true
    jobs.value = []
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
  filters.keyword = ''
  filters.city = ''
  filters.expRequired = ''
  page.value = 1
  load()
}

function handlePageChange(nextPage) {
  page.value = nextPage
  load()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

onMounted(load)
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;

.filter-card {
  padding: 16px 18px;
  margin-bottom: 18px;
}

.filter-row {
  display: flex;
  align-items: center;
  gap: 10px;
}

.filter-keyword {
  flex: 1.4;
}

.filter-city {
  flex: 0.8;
}

.filter-exp {
  width: 150px;
}

.job-list {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.job-card {
  display: flex;
  flex-direction: column;
  padding: 20px;
  cursor: pointer;
  transition: transform 0.15s ease, box-shadow 0.15s ease;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 12px 28px rgba(15, 23, 42, 0.08);
  }
}

.job-top {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
}

.job-title-wrap {
  min-width: 0;

  h3 {
    overflow: hidden;
    color: $text-primary;
    font-size: 17px;
    font-weight: 600;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
}

.job-company {
  margin-top: 5px;
  overflow: hidden;
  color: $text-secondary;
  font-size: 12px;
  text-overflow: ellipsis;
  white-space: nowrap;

  span {
    color: $text-placeholder;
  }
}

.job-salary {
  flex: none;
  color: $primary;
  font-size: 16px;
  font-weight: 650;
}

.job-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 14px;
  margin-top: 16px;
  color: $text-secondary;
  font-size: 12px;

  span {
    display: inline-flex;
    align-items: center;
    gap: 4px;
  }

  .el-icon {
    color: $text-placeholder;
  }
}

.job-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-top: 14px;
}

.job-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-top: 16px;
  padding-top: 12px;
  border-top: 1px solid $border-light;
}

.job-date {
  color: $text-placeholder;
  font-size: 11px;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 26px;
}

.empty-card {
  padding: 12px;
}

.error-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 14px;
  padding: 60px;
  color: $text-secondary;

  h3 {
    color: $text-primary;
    font-size: 16px;
  }
}

.skeleton-card {
  height: 196px;
  background: linear-gradient(90deg, #f1f5f9 25%, #e2e8f0 37%, #f1f5f9 63%);
  background-size: 400% 100%;
  animation: shimmer 1.4s ease infinite;
  cursor: default;
}

@keyframes shimmer {
  0% {
    background-position: 100% 50%;
  }
  100% {
    background-position: 0 50%;
  }
}
</style>