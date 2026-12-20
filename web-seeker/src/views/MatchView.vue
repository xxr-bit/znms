<template>
  <div class="page">
    <PageHeader
      title="匹配分析"
      subtitle="选择简历与 JD，让 AI 从技能、经验、学历、项目四个维度评估匹配度"
    />

    <div class="match-grid">
      <section class="form-card card">
        <div class="card-head">
          <h2>分析设置</h2>
          <span class="card-kicker">MATCH SETUP</span>
        </div>

        <el-form label-position="top" @submit.prevent="analyze">
          <el-form-item label="选择简历">
            <el-select
              v-model="selectedResumeId"
              placeholder="选择一份已解析的简历"
              style="width: 100%"
              :disabled="analyzing"
            >
              <el-option
                v-for="item in successResumes"
                :key="item.id"
                :label="item.title"
                :value="item.id"
              />
            </el-select>
            <div v-if="resumesLoading" class="field-hint">加载简历中…</div>
            <div v-else-if="!successResumes.length" class="field-hint warn">
              还没有解析成功的简历，
              <router-link to="/app/resumes">去上传</router-link>
            </div>
          </el-form-item>

          <el-form-item label="从职位带入 JD（可选）">
            <el-select
              v-model="selectedJobId"
              placeholder="选择一个在招职位，自动带入 JD"
              clearable
              filterable
              style="width: 100%"
              :disabled="analyzing || jobsLoading"
              :loading="jobsLoading"
              @change="applyJobSource"
            >
              <el-option
                v-for="item in jobs"
                :key="item.id"
                :label="`${item.title} · ${item.company?.name || ''}`"
                :value="item.id"
              />
            </el-select>
            <div class="field-hint">选择后自动带入职位 JD，也可以直接粘贴。</div>
          </el-form-item>

          <el-form-item label="JD 内容">
            <div class="source-row">
              <span v-if="sourceJob" class="source">
                <el-tag size="small" type="success" effect="light">
                  来源：{{ sourceJob.title }}
                </el-tag>
                <el-button link type="primary" size="small" :disabled="analyzing" @click="clearSource">
                  清除
                </el-button>
              </span>
              <el-tag v-else size="small" effect="plain">手动粘贴</el-tag>
            </div>

            <el-input
              v-model="jdText"
              type="textarea"
              :rows="9"
              maxlength="5000"
              show-word-limit
              placeholder="粘贴岗位 JD，或从上方选择一个职位自动带入"
              :disabled="analyzing"
            />
          </el-form-item>

          <el-alert
            v-if="formError"
            :title="formError"
            type="warning"
            :closable="false"
            show-icon
            class="form-alert"
          />

          <el-button
            type="primary"
            size="large"
            class="analyze-btn"
            :loading="analyzing"
            :disabled="!canAnalyze"
            @click="analyze"
          >
            {{ analyzing ? 'AI 正在分析…' : '开始分析' }}
          </el-button>
          <p class="analyze-hint">分析通常需要 3–15 秒，请稍候。</p>
        </el-form>
      </section>

      <section class="result-column">
        <div v-if="analyzing" class="result-card card state-card">
          <el-icon class="is-loading spinner" :size="36"><Loading /></el-icon>
          <h3>AI 正在分析</h3>
          <p>正在比对技能、经验、学历与项目，预计 3–15 秒。</p>
        </div>

        <div v-else-if="error" class="result-card card state-card error-state">
          <el-icon :size="36"><WarningFilled /></el-icon>
          <h3>分析失败</h3>
          <p>{{ error }}</p>
          <el-button type="primary" @click="analyze">重试</el-button>
        </div>

        <article v-else-if="result" class="result-card card">
          <header class="result-head">
            <div>
              <span class="result-kicker">MATCH RESULT</span>
              <h2>匹配结果</h2>
            </div>
            <div class="score-big">
              {{ result.totalScore }}
              <small>分</small>
            </div>
          </header>

          <div class="grade-row">
            <el-tag :type="gradeType" size="large" effect="dark">{{ result.grade }}</el-tag>
            <span class="result-model">模型：{{ result.model || 'deepseek-flash' }}</span>
          </div>

          <div class="dimensions">
            <div v-for="dim in dimensions" :key="dim.key" class="dimension">
              <div class="dim-head">
                <span>{{ dim.label }} <small>权重 {{ dim.weight }}</small></span>
                <b>{{ dim.score }}</b>
              </div>
              <el-progress
                :percentage="dim.score"
                :show-text="false"
                :stroke-width="8"
                :color="dim.color"
              />
            </div>
          </div>

          <div class="two-col">
            <div class="point-block">
              <h3>命中项</h3>
              <div v-if="result.hits?.length" class="tag-list">
                <el-tag
                  v-for="hit in result.hits"
                  :key="hit"
                  type="success"
                  effect="light"
                  size="small"
                >
                  {{ hit }}
                </el-tag>
              </div>
              <p v-else class="muted">—</p>
            </div>

            <div class="point-block">
              <h3>差距项</h3>
              <div v-if="result.gaps?.length" class="tag-list">
                <el-tag
                  v-for="gap in result.gaps"
                  :key="gap"
                  type="warning"
                  effect="light"
                  size="small"
                >
                  {{ gap }}
                </el-tag>
              </div>
              <p v-else class="muted">—</p>
            </div>
          </div>

          <div class="suggestions">
            <h3>改进建议</h3>
            <ol v-if="result.suggestions?.length">
              <li v-for="(item, index) in result.suggestions" :key="index">
                {{ item }}
              </li>
            </ol>
            <p v-else class="muted">—</p>
          </div>

          <footer class="result-foot">
            <span>分析时间：{{ fromNow(result.createdAt) }}</span>
            <el-button link type="primary" @click="resetResult">重新分析</el-button>
          </footer>
        </article>

        <div v-else class="result-card card state-card empty-state">
          <el-icon :size="42"><Aim /></el-icon>
          <h3>看看你和岗位有多匹配</h3>
          <p>
            选择一份已解析的简历，粘贴目标岗位 JD，AI 会给出总分、四维评分、命中项与差距项，以及可执行的改进建议。
          </p>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import {
  Aim,
  Loading,
  WarningFilled,
} from '@element-plus/icons-vue'
import { listResumes } from '@/api/resume'
import { listJobs, getJob } from '@/api/job'
import { createMatch } from '@/api/match'
import { MATCH_GRADE } from '@/utils/enums'
import { fromNow } from '@/utils/format'
import PageHeader from '@/components/PageHeader.vue'

const route = useRoute()

const resumes = ref([])
const resumesLoading = ref(false)
const selectedResumeId = ref(null)

const jobs = ref([])
const jobsLoading = ref(false)
const selectedJobId = ref(null)
const sourceJob = ref(null)

const jdText = ref('')
const analyzing = ref(false)
const result = ref(null)
const error = ref('')
const formError = ref('')

const successResumes = computed(() =>
  resumes.value.filter((item) => item.parseStatus === 'SUCCESS'),
)

const canAnalyze = computed(
  () =>
    Boolean(selectedResumeId.value) &&
    jdText.value.trim().length > 0 &&
    jdText.value.length <= 5000 &&
    !analyzing.value,
)

const gradeType = computed(() => MATCH_GRADE[result.value?.grade]?.type || 'info')

const dimensions = computed(() => {
  const scores = result.value?.dimensions || {}
  return [
    { key: 'skill', label: '技能匹配', weight: '40%', color: '#4f46e5', score: scores.skill ?? 0 },
    { key: 'experience', label: '经验匹配', weight: '25%', color: '#8b5cf6', score: scores.experience ?? 0 },
    { key: 'education', label: '学历匹配', weight: '15%', color: '#0ea5e9', score: scores.education ?? 0 },
    { key: 'project', label: '项目匹配', weight: '20%', color: '#10b981', score: scores.project ?? 0 },
  ]
})

async function loadResumes() {
  resumesLoading.value = true
  try {
    const data = await listResumes()
    resumes.value = data || []
    if (!selectedResumeId.value && successResumes.value.length) {
      const preferred =
        successResumes.value.find((item) => item.isDefault) || successResumes.value[0]
      selectedResumeId.value = preferred.id
    }
  } catch {
    resumes.value = []
  } finally {
    resumesLoading.value = false
  }
}

async function loadJobs() {
  jobsLoading.value = true
  try {
    const data = await listJobs({ page: 1, size: 100 })
    jobs.value = data?.list || []
  } catch {
    jobs.value = []
  } finally {
    jobsLoading.value = false
  }
}

async function applyJobSource(jobId) {
  if (!jobId) {
    sourceJob.value = null
    return
  }

  try {
    const job = await getJob(Number(jobId))
    sourceJob.value = job
    selectedJobId.value = job.id
    jdText.value = job.description || ''
    if (!jobs.value.some((item) => item.id === job.id)) {
      jobs.value = [job, ...jobs.value]
    }
  } catch {
    sourceJob.value = null
    selectedJobId.value = null
  }
}

function clearSource() {
  sourceJob.value = null
  selectedJobId.value = null
  jdText.value = ''
}

async function analyze() {
  if (analyzing.value) return

  formError.value = ''
  if (!selectedResumeId.value) {
    formError.value = '请先选择一份已解析成功的简历。'
    return
  }
  if (!jdText.value.trim()) {
    formError.value = '请填写 JD 内容。'
    return
  }
  if (jdText.value.length > 5000) {
    formError.value = 'JD 内容最多 5000 字。'
    return
  }

  analyzing.value = true
  error.value = ''
  result.value = null

  try {
    const payload = {
      resumeId: Number(selectedResumeId.value),
      jdText: jdText.value.trim(),
    }
    if (sourceJob.value) {
      payload.jobId = sourceJob.value.id
    }
    result.value = await createMatch(payload)
  } catch (err) {
    error.value = err.message || '分析失败，请稍后重试。'
  } finally {
    analyzing.value = false
  }
}

function resetResult() {
  result.value = null
  error.value = ''
  formError.value = ''
}

onMounted(async () => {
  await Promise.all([loadResumes(), loadJobs()])

  const jobId = route.query.jobId
  if (jobId) {
    await applyJobSource(jobId)
  }
})
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;

.match-grid {
  display: grid;
  grid-template-columns: 0.92fr 1.08fr;
  gap: 18px;
  align-items: start;
}

.form-card {
  padding: 24px;
}

.card-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin-bottom: 20px;

  h2 {
    font-size: 18px;
  }
}

.card-kicker {
  color: $primary;
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 0.14em;
}

.field-hint {
  margin-top: 6px;
  color: $text-placeholder;
  font-size: 12px;

  &.warn {
    color: $warning;
  }

  a {
    color: $primary;
    font-weight: 600;
  }
}

.source-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8px;
}

.source {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.form-alert {
  margin-bottom: 14px;
}

.analyze-btn {
  width: 100%;
  height: 44px;
  margin-top: 2px;
}

.analyze-hint {
  margin-top: 10px;
  color: $text-placeholder;
  font-size: 11px;
  text-align: center;
}

.result-column {
  min-width: 0;
}

.result-card {
  padding: 26px;
}

.state-card {
  display: flex;
  min-height: 420px;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 50px 36px;
  text-align: center;

  h3 {
    margin-top: 16px;
    font-size: 18px;
  }

  p {
    max-width: 420px;
    margin-top: 10px;
    color: $text-secondary;
    font-size: 13px;
    line-height: 1.8;
  }
}

.empty-state {
  color: $primary;

  h3,
  p {
    color: $text-primary;
  }

  p {
    color: $text-secondary;
  }
}

.spinner {
  color: $primary;
}

.error-state {
  color: $danger;

  .el-button {
    margin-top: 18px;
  }
}

.result-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 20px;
  padding-bottom: 18px;
  border-bottom: 1px solid $border-light;

  h2 {
    margin-top: 5px;
    font-size: 20px;
  }
}

.result-kicker {
  color: $primary;
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 0.14em;
}

.score-big {
  color: $primary;
  font-size: 46px;
  font-weight: 700;
  line-height: 1;
  letter-spacing: -0.04em;

  small {
    margin-left: 2px;
    color: $text-secondary;
    font-size: 13px;
    font-weight: 400;
  }
}

.grade-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-top: 16px;
}

.result-model {
  color: $text-placeholder;
  font-size: 11px;
}

.dimensions {
  display: flex;
  flex-direction: column;
  gap: 14px;
  margin-top: 22px;
}

.dim-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin-bottom: 7px;
  color: $text-regular;
  font-size: 12px;

  small {
    color: $text-placeholder;
    font-size: 10px;
  }

  b {
    color: $text-primary;
    font-size: 13px;
  }
}

.two-col {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 20px;
  margin-top: 24px;
}

.point-block h3,
.suggestions h3 {
  margin-bottom: 10px;
  font-size: 13px;
}

.tag-list {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.suggestions {
  margin-top: 24px;

  ol {
    margin: 0;
    padding-left: 20px;
  }

  li {
    margin-top: 7px;
    color: $text-regular;
    font-size: 13px;
    line-height: 1.7;
  }
}

.result-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-top: 24px;
  padding-top: 14px;
  border-top: 1px solid $border-light;
  color: $text-placeholder;
  font-size: 11px;
}
</style>