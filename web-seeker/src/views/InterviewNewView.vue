<template>
  <div class="page">
    <PageHeader
      title="面试配置"
      subtitle="选择简历、目标岗位与面试参数，开始一场 AI 模拟面试"
    />

    <div v-if="loading" class="loading-grid">
      <div class="loading-main">
        <div v-for="n in 4" :key="n" class="skeleton-card card"></div>
      </div>
      <div class="skeleton-card card summary-skeleton"></div>
    </div>

    <div v-else class="config-grid">
      <div class="config-main">
        <section class="section card">
          <div class="section-head">
            <span class="step">01</span>
            <div>
              <h2>选择简历</h2>
              <p>只列出已解析成功的简历</p>
            </div>
          </div>

          <el-alert
            v-if="resumesError"
            title="简历加载失败，请刷新重试"
            type="error"
            :closable="false"
            show-icon
          />

          <template v-else>
            <el-select
              v-model="selectedResumeId"
              placeholder="选择一份已解析的简历"
              style="width: 100%"
              :loading="resumesLoading"
            >
              <el-option
                v-for="item in successResumes"
                :key="item.id"
                :label="item.title"
                :value="item.id"
              >
                <span>{{ item.title }}</span>
                <el-tag v-if="item.isDefault" size="small" effect="plain" class="option-tag">
                  默认
                </el-tag>
              </el-option>
            </el-select>

            <div v-if="!resumesLoading && !successResumes.length" class="empty-inline">
              <span>还没有解析成功的简历，先上传一份再开始面试。</span>
              <el-button type="primary" plain size="small" @click="router.push('/app/resumes')">
                去上传简历
              </el-button>
            </div>
          </template>
        </section>

        <section class="section card">
          <div class="section-head">
            <span class="step">02</span>
            <div>
              <h2>目标岗位 / JD</h2>
              <p>选择在招职位，或粘贴自定义 JD</p>
            </div>
          </div>

          <el-radio-group v-model="mode" class="mode-switch" @change="handleModeChange">
            <el-radio-button value="job">选择职位</el-radio-button>
            <el-radio-button value="custom">自定义 JD</el-radio-button>
          </el-radio-group>

          <template v-if="mode === 'job'">
            <el-alert
              v-if="jobsError"
              title="职位加载失败，可切换到「自定义 JD」继续"
              type="warning"
              :closable="false"
              show-icon
              class="section-alert"
            />

            <el-select
              v-model="selectedJobId"
              placeholder="选择一个在招职位"
              clearable
              filterable
              style="width: 100%"
              :loading="jobsLoading"
              @change="handleJobChange"
            >
              <el-option
                v-for="item in jobs"
                :key="item.id"
                :label="`${item.title} · ${item.company?.name || ''}`"
                :value="item.id"
              />
            </el-select>

            <div v-if="selectedJobDetail" class="job-preview">
              <div class="job-preview-head">
                <strong>{{ selectedJobDetail.title }}</strong>
                <span>{{ formatSalary(selectedJobDetail.salaryMin, selectedJobDetail.salaryMax) }}</span>
              </div>
              <p class="job-preview-meta">
                {{ selectedJobDetail.company?.name || '—' }}
                · {{ display(selectedJobDetail.city) }}
                · {{ display(selectedJobDetail.expRequired) }}
                · {{ display(selectedJobDetail.educationRequired) }}
              </p>
              <div class="jd-preview">{{ selectedJobDetail.description || '该职位暂无 JD 描述' }}</div>
            </div>

            <div v-else-if="!jobsLoading && !selectedJobId" class="empty-inline">
              <span>选择职位后会自动带入该职位的 JD。</span>
            </div>
          </template>

          <template v-else>
            <el-input
              v-model="jdText"
              type="textarea"
              :rows="8"
              maxlength="5000"
              show-word-limit
              placeholder="粘贴目标岗位 JD（1–5000 字）"
            />
          </template>
        </section>

        <section class="section card">
          <div class="section-head">
            <span class="step">03</span>
            <div>
              <h2>面试类型</h2>
              <p>选择本场面试的考察方向</p>
            </div>
          </div>

          <div class="type-grid">
            <button
              v-for="item in interviewTypes"
              :key="item.value"
              type="button"
              class="type-card"
              :class="{ active: interviewType === item.value }"
              @click="interviewType = item.value"
            >
              <span class="type-code">{{ item.value }}</span>
              <strong>{{ item.label }}</strong>
              <small>{{ item.desc }}</small>
            </button>
          </div>
        </section>

        <section class="section card">
          <div class="section-head">
            <span class="step">04</span>
            <div>
              <h2>难度与题数</h2>
              <p>难度影响题目深度，题数决定面试长度</p>
            </div>
          </div>

          <div class="option-row">
            <span class="option-label">难度</span>
            <el-radio-group v-model="difficulty">
              <el-radio-button
                v-for="item in difficulties"
                :key="item.value"
                :value="item.value"
              >
                {{ item.label }}
              </el-radio-button>
            </el-radio-group>
          </div>

          <div class="option-row">
            <span class="option-label">题数</span>
            <el-radio-group v-model="questionCount">
              <el-radio-button
                v-for="count in QUESTION_COUNTS"
                :key="count"
                :value="count"
              >
                {{ count }} 题
              </el-radio-button>
            </el-radio-group>
          </div>
        </section>
      </div>

      <aside class="summary-column">
        <section class="summary card">
          <div class="summary-head">
            <h2>本场面试</h2>
            <span class="summary-kicker">SUMMARY</span>
          </div>

          <div class="quota-box" :class="{ empty: remainingQuota === 0 }">
            <span>今日剩余次数</span>
            <strong v-if="remainingQuota != null">
              {{ remainingQuota }}
              <small>/ {{ dashboard?.quota?.interviewLimit ?? '—' }} 次</small>
            </strong>
            <strong v-else>—</strong>
            <el-progress
              v-if="dashboard?.quota"
              :percentage="quotaPercent"
              :show-text="false"
              :stroke-width="6"
              :color="remainingQuota > 0 ? '#4f46e5' : '#ef4444'"
            />
            <p>创建成功立即扣减 1 次，提前结束不退。</p>
          </div>

          <div class="summary-list">
            <div class="summary-row">
              <span>简历</span>
              <b>{{ selectedResumeTitle }}</b>
            </div>
            <div class="summary-row">
              <span>目标</span>
              <b>{{ targetLabel }}</b>
            </div>
            <div class="summary-row">
              <span>类型</span>
              <b>{{ typeLabel }}</b>
            </div>
            <div class="summary-row">
              <span>难度</span>
              <b>{{ difficultyLabel }}</b>
            </div>
            <div class="summary-row">
              <span>题数</span>
              <b>{{ questionCount }} 题</b>
            </div>
          </div>

          <el-alert
            v-if="submitError"
            :title="submitError"
            type="error"
            :closable="false"
            show-icon
            class="summary-alert"
          />

          <el-button
            type="primary"
            size="large"
            class="start-btn"
            :loading="submitting"
            :disabled="!canSubmit"
            @click="submit"
          >
            开始面试
          </el-button>

          <p v-if="disableReason" class="disable-reason">{{ disableReason }}</p>
          <p v-else class="start-hint">点击后创建场次并进入面试对话。</p>
        </section>
      </aside>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getJob, listJobs } from '@/api/job'
import { listResumes } from '@/api/resume'
import { getDashboard } from '@/api/dashboard'
import { createInterview } from '@/api/interview'
import { QUESTION_COUNTS } from '@/utils/enums'
import { display, formatSalary } from '@/utils/format'
import PageHeader from '@/components/PageHeader.vue'

const route = useRoute()
const router = useRouter()

const loading = ref(true)
const resumes = ref([])
const resumesLoading = ref(false)
const resumesError = ref(false)

const jobs = ref([])
const jobsLoading = ref(false)
const jobsError = ref(false)

const dashboard = ref(null)
const dashboardLoading = ref(false)
const dashboardError = ref(false)

const mode = ref('job')
const selectedResumeId = ref(null)
const selectedJobId = ref(null)
const selectedJobDetail = ref(null)
const jdText = ref('')

const interviewType = ref('TECH')
const difficulty = ref('MID')
const questionCount = ref(5)

const submitting = ref(false)
const submitError = ref('')

const interviewTypes = [
  { value: 'TECH', label: '技术面', desc: '技术基础、项目与编码' },
  { value: 'HR', label: 'HR 面', desc: '动机、沟通与职业规划' },
  { value: 'MIXED', label: '综合面', desc: '技术 + HR 综合考察' },
]

const difficulties = [
  { value: 'JUNIOR', label: '初级' },
  { value: 'MID', label: '中级' },
  { value: 'SENIOR', label: '高级' },
]

const successResumes = computed(() =>
  resumes.value.filter((item) => item.parseStatus === 'SUCCESS'),
)

const remainingQuota = computed(() => {
  const quota = dashboard.value?.quota
  if (!quota) return null
  return Math.max(0, Number(quota.interviewLimit || 0) - Number(quota.interviewUsed || 0))
})

const quotaPercent = computed(() => {
  const quota = dashboard.value?.quota
  if (!quota || !quota.interviewLimit) return 0
  return Math.min(100, Math.round((quota.interviewUsed / quota.interviewLimit) * 100))
})

const selectedResumeTitle = computed(
  () => successResumes.value.find((item) => item.id === selectedResumeId.value)?.title || '未选择',
)

const targetLabel = computed(() => {
  if (mode.value === 'custom') return '自定义 JD'
  if (selectedJobDetail.value) return selectedJobDetail.value.title
  if (selectedJobId.value) return `职位 #${selectedJobId.value}`
  return '未选择职位'
})

const typeLabel = computed(
  () => interviewTypes.find((item) => item.value === interviewType.value)?.label || '—',
)

const difficultyLabel = computed(
  () => difficulties.find((item) => item.value === difficulty.value)?.label || '—',
)

const hasJd = computed(() => {
  if (mode.value === 'job') return Boolean(selectedJobId.value)
  return jdText.value.trim().length > 0
})

const canSubmit = computed(
  () =>
    !loading.value &&
    !submitting.value &&
    successResumes.value.length > 0 &&
    remainingQuota.value != null &&
    remainingQuota.value > 0 &&
    hasJd.value &&
    (mode.value !== 'custom' || jdText.value.length <= 5000),
)

const disableReason = computed(() => {
  if (loading.value) return '正在加载…'
  if (resumesLoading.value || jobsLoading.value || dashboardLoading.value) return '正在加载数据…'
  if (resumesError.value) return '简历加载失败，请刷新重试'
  if (!successResumes.value.length) return '请先上传并解析一份简历'
  if (dashboardError.value || remainingQuota.value == null) return '无法获取今日面试次数，请刷新重试'
  if (remainingQuota.value <= 0) return '今日面试次数已用完，明日 00:00 重置'
  if (mode.value === 'job' && !selectedJobId.value) return '请选择一个职位，或切换到自定义 JD'
  if (mode.value === 'custom' && !jdText.value.trim()) return '请填写 JD 内容'
  if (mode.value === 'custom' && jdText.value.length > 5000) return 'JD 内容最多 5000 字'
  if (submitting.value) return '正在创建面试…'
  return ''
})

async function loadResumes() {
  resumesLoading.value = true
  resumesError.value = false
  try {
    const data = await listResumes()
    resumes.value = data || []
    if (!selectedResumeId.value && successResumes.value.length) {
      const preferred =
        successResumes.value.find((item) => item.isDefault) || successResumes.value[0]
      selectedResumeId.value = preferred.id
    }
  } catch {
    resumesError.value = true
    resumes.value = []
  } finally {
    resumesLoading.value = false
  }
}

async function loadJobs() {
  jobsLoading.value = true
  jobsError.value = false
  try {
    const data = await listJobs({ page: 1, size: 100 })
    jobs.value = data?.list || []
  } catch {
    jobsError.value = true
    jobs.value = []
  } finally {
    jobsLoading.value = false
  }
}

async function loadDashboard() {
  dashboardLoading.value = true
  dashboardError.value = false
  try {
    dashboard.value = await getDashboard()
  } catch {
    dashboardError.value = true
    dashboard.value = null
  } finally {
    dashboardLoading.value = false
  }
}

async function handleJobChange(jobId) {
  selectedJobDetail.value = null
  if (!jobId) return

  try {
    const job = await getJob(Number(jobId))
    selectedJobDetail.value = job
    if (!jobs.value.some((item) => item.id === job.id)) {
      jobs.value = [job, ...jobs.value]
    }
  } catch {
    selectedJobId.value = null
  }
}

function handleModeChange() {
  submitError.value = ''
}

async function submit() {
  if (!canSubmit.value) {
    submitError.value = disableReason.value || '请完善面试配置'
    return
  }

  submitting.value = true
  submitError.value = ''

  try {
    const payload = {
      resumeId: Number(selectedResumeId.value),
      interviewType: interviewType.value,
      difficulty: difficulty.value,
      questionCount: questionCount.value,
    }
    if (mode.value === 'job') {
      payload.jobId = Number(selectedJobId.value)
    } else {
      payload.jdText = jdText.value.trim()
    }

    const data = await createInterview(payload)
    ElMessage.success('面试已创建')
    await router.push(`/app/interviews/${data.id}`)
  } catch (err) {
    if (err.code === 1005) {
      submitError.value = '今日面试次数已用完，明日 00:00 重置'
      await loadDashboard()
    } else if (err.code === 1006) {
      submitError.value = '简历未解析成功或未提供 JD，请检查配置'
    } else if (err.code === 1009) {
      submitError.value = '出题失败，请稍后重试'
    } else {
      submitError.value = err.message || '创建面试失败，请稍后重试'
    }
  } finally {
    submitting.value = false
  }
}

async function loadAll() {
  loading.value = true
  try {
    await Promise.all([loadResumes(), loadJobs(), loadDashboard()])

    const jobId = Number(route.query.jobId)
    if (jobId) {
      mode.value = 'job'
      selectedJobId.value = jobId
      await handleJobChange(jobId)
    }
  } finally {
    loading.value = false
  }
}

onMounted(loadAll)
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;

.config-grid {
  display: grid;
  grid-template-columns: 1.42fr 0.58fr;
  gap: 18px;
  align-items: start;
}

.config-main {
  min-width: 0;
}

.section {
  padding: 22px 24px;
  margin-bottom: 16px;
}

.section-head {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  margin-bottom: 18px;

  h2 {
    font-size: 17px;
  }

  p {
    margin-top: 4px;
    color: $text-secondary;
    font-size: 12px;
  }
}

.step {
  display: grid;
  place-items: center;
  flex: none;
  width: 28px;
  height: 28px;
  color: $primary;
  font-size: 11px;
  font-weight: 700;
  background: $primary-light;
  border-radius: 8px;
}

.option-tag {
  margin-left: 8px;
}

.empty-inline {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
  margin-top: 12px;
  padding: 12px 14px;
  color: $text-secondary;
  font-size: 12px;
  background: $bg-page;
  border-radius: 8px;
}

.section-alert {
  margin-bottom: 12px;
}

.mode-switch {
  margin-bottom: 14px;
}

.job-preview {
  margin-top: 14px;
  padding: 16px;
  background: $bg-page;
  border: 1px solid $border-light;
  border-radius: 10px;
}

.job-preview-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 12px;

  strong {
    font-size: 14px;
  }

  span {
    color: $primary;
    font-size: 13px;
    font-weight: 600;
  }
}

.job-preview-meta {
  margin-top: 6px;
  color: $text-secondary;
  font-size: 12px;
}

.jd-preview {
  max-height: 150px;
  margin-top: 12px;
  overflow-y: auto;
  color: $text-regular;
  font-size: 12px;
  line-height: 1.8;
  white-space: pre-wrap;
}

.type-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 10px;
}

.type-card {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 5px;
  padding: 14px 15px;
  text-align: left;
  background: #fff;
  border: 1px solid $border;
  border-radius: 10px;
  cursor: pointer;
  transition: border-color 0.15s ease, background 0.15s ease;

  &:hover {
    border-color: #c7d2fe;
  }

  &.active {
    background: $primary-light;
    border-color: $primary;
  }

  strong {
    color: $text-primary;
    font-size: 14px;
  }

  small {
    color: $text-secondary;
    font-size: 11px;
    line-height: 1.5;
  }
}

.type-code {
  color: $primary;
  font-size: 9px;
  font-weight: 700;
  letter-spacing: 0.12em;
}

.option-row {
  display: flex;
  align-items: center;
  gap: 18px;
  margin-top: 16px;
}

.option-label {
  width: 40px;
  flex: none;
  color: $text-secondary;
  font-size: 13px;
}

.summary-column {
  position: sticky;
  top: 88px;
}

.summary {
  padding: 22px;
}

.summary-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin-bottom: 16px;

  h2 {
    font-size: 17px;
  }
}

.summary-kicker {
  color: $primary;
  font-size: 9px;
  font-weight: 700;
  letter-spacing: 0.14em;
}

.quota-box {
  padding: 14px;
  background: $primary-light;
  border-radius: 10px;

  > span {
    color: $text-secondary;
    font-size: 11px;
  }

  > strong {
    display: block;
    margin: 4px 0 8px;
    color: $text-primary;
    font-size: 28px;
    letter-spacing: -0.03em;

    small {
      color: $text-secondary;
      font-size: 12px;
      font-weight: 400;
    }
  }

  p {
    margin-top: 8px;
    color: $text-secondary;
    font-size: 10px;
  }

  &.empty {
    background: #fef2f2;

    > strong {
      color: $danger;
    }
  }
}

.summary-list {
  margin-top: 16px;
  padding-top: 6px;
  border-top: 1px solid $border-light;
}

.summary-row {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  padding: 9px 0;
  color: $text-secondary;
  font-size: 12px;

  b {
    max-width: 170px;
    overflow: hidden;
    color: $text-primary;
    font-weight: 500;
    text-align: right;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
}

.summary-alert {
  margin-top: 12px;
}

.start-btn {
  width: 100%;
  height: 46px;
  margin-top: 14px;
}

.disable-reason {
  margin-top: 10px;
  color: $warning;
  font-size: 11px;
  line-height: 1.5;
  text-align: center;
}

.start-hint {
  margin-top: 10px;
  color: $text-placeholder;
  font-size: 11px;
  text-align: center;
}

.loading-grid {
  display: grid;
  grid-template-columns: 1.42fr 0.58fr;
  gap: 18px;
}

.loading-main {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.skeleton-card {
  height: 150px;
  background: linear-gradient(90deg, #f1f5f9 25%, #e2e8f0 37%, #f1f5f9 63%);
  background-size: 400% 100%;
  animation: shimmer 1.4s ease infinite;
}

.summary-skeleton {
  height: 460px;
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