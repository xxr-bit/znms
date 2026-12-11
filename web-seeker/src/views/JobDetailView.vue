<template>
  <div class="page">
    <button class="back-link" type="button" @click="router.push('/app/jobs')">
      <el-icon><ArrowLeft /></el-icon>
      返回职位广场
    </button>

    <div v-if="loading" class="detail-skeleton card"></div>

    <section v-else-if="error" class="error-card card">
      <el-icon :size="36"><WarningFilled /></el-icon>
      <h3>职位不存在或已下架</h3>
      <p>该职位可能已被删除、下架，或链接有误。</p>
      <el-button type="primary" @click="router.push('/app/jobs')">返回职位广场</el-button>
    </section>

    <template v-else-if="job">
      <section class="hero card">
        <div class="hero-main">
          <div class="hero-title-row">
            <h1>{{ job.title }}</h1>
            <span class="salary">{{ formatSalary(job.salaryMin, job.salaryMax) }}</span>
          </div>
          <p class="company">
            {{ job.company?.name || '—' }}
            <span v-if="job.company?.industry">· {{ job.company.industry }}</span>
          </p>

          <div class="meta-row">
            <span><el-icon><Location /></el-icon>{{ display(job.city) }}</span>
            <span><el-icon><Briefcase /></el-icon>{{ display(job.expRequired) }}</span>
            <span><el-icon><School /></el-icon>{{ display(job.educationRequired) }}</span>
            <span><el-icon><User /></el-icon>招 {{ job.headcount ?? '—' }} 人</span>
            <span><el-icon><Clock /></el-icon>{{ formatDate(job.publishedAt) }}</span>
          </div>

          <div v-if="job.skills?.length" class="skill-row">
            <el-tag
              v-for="skill in job.skills"
              :key="skill"
              size="small"
              effect="light"
            >
              {{ skill }}
            </el-tag>
          </div>
        </div>

        <div class="hero-actions">
          <el-button
            type="primary"
            size="large"
            class="apply-btn"
            :disabled="job.applied || applying"
            @click="openApply"
          >
            {{ job.applied ? '已投递' : '投递简历' }}
          </el-button>
          <el-button size="large" @click="useJdForInterview">
            用此 JD 模拟面试
          </el-button>
          <StatusTag
            v-if="job.applied"
            :value="job.applicationStatus || 'SUBMITTED'"
            :map="APPLICATION_STATUS"
          />
        </div>
      </section>

      <div class="detail-grid">
        <section class="jd-card card">
          <h2>职位描述</h2>
          <div class="jd-text">{{ job.description || '暂无职位描述' }}</div>

          <template v-if="job.skills?.length">
            <h3 class="section-title">技能要求</h3>
            <div class="skill-row">
              <el-tag
                v-for="skill in job.skills"
                :key="skill"
                size="small"
                effect="plain"
              >
                {{ skill }}
              </el-tag>
            </div>
          </template>
        </section>

        <aside class="company-card card">
          <h2>企业信息</h2>
          <div class="company-name">{{ job.company?.name || '—' }}</div>
          <div class="company-meta">
            <span v-if="job.company?.industry">{{ job.company.industry }}</span>
            <span v-if="job.company?.scale">{{ job.company.scale }}</span>
            <span v-if="job.company?.city">{{ job.company.city }}</span>
          </div>

          <el-divider />

          <div class="info-row">
            <span>招聘人数</span>
            <b>{{ job.headcount ?? '—' }}</b>
          </div>
          <div class="info-row">
            <span>发布时间</span>
            <b>{{ formatDate(job.publishedAt) }}</b>
          </div>
          <div class="info-row">
            <span>投递状态</span>
            <StatusTag
              v-if="job.applied"
              :value="job.applicationStatus || 'SUBMITTED'"
              :map="APPLICATION_STATUS"
            />
            <span v-else class="muted">未投递</span>
          </div>
        </aside>
      </div>
    </template>

    <el-dialog
      v-model="applyVisible"
      title="投递简历"
      width="520px"
      :close-on-click-modal="false"
      class="apply-dialog"
    >
      <div v-if="resumesLoading" class="dialog-loading">正在加载简历…</div>

      <template v-else-if="!successResumes.length">
        <el-empty description="还没有解析成功的简历" :image-size="76">
          <el-button type="primary" @click="goUpload">去上传简历</el-button>
        </el-empty>
      </template>

      <template v-else>
        <p class="dialog-tip">
          选择一份已解析成功的简历，投递到「{{ job?.title }}」。
        </p>
        <el-select
          v-model="selectedResumeId"
          placeholder="选择简历"
          style="width: 100%"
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

        <el-alert
          v-if="applicationError"
          :title="applicationError"
          type="error"
          :closable="false"
          show-icon
          class="dialog-alert"
        />
      </template>

      <template #footer>
        <el-button @click="applyVisible = false">取消</el-button>
        <el-button
          type="primary"
          :loading="applying"
          :disabled="!selectedResumeId || !successResumes.length"
          @click="submitApply"
        >
          确认投递
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  ArrowLeft,
  Briefcase,
  Clock,
  Location,
  School,
  User,
  WarningFilled,
} from '@element-plus/icons-vue'
import { getJob } from '@/api/job'
import { createApplication } from '@/api/application'
import { listResumes } from '@/api/resume'
import { APPLICATION_STATUS } from '@/utils/enums'
import { display, formatDate, formatSalary } from '@/utils/format'
import StatusTag from '@/components/StatusTag.vue'

const route = useRoute()
const router = useRouter()

const jobId = route.params.id
const job = ref(null)
const loading = ref(true)
const error = ref(false)

const applyVisible = ref(false)
const resumesLoading = ref(false)
const resumes = ref([])
const selectedResumeId = ref(null)
const applying = ref(false)
const applicationError = ref('')

const successResumes = computed(() =>
  resumes.value.filter((item) => item.parseStatus === 'SUCCESS'),
)

async function loadJob() {
  loading.value = true
  error.value = false
  try {
    job.value = await getJob(jobId)
  } catch {
    error.value = true
    job.value = null
  } finally {
    loading.value = false
  }
}

async function loadResumes() {
  resumesLoading.value = true
  applicationError.value = ''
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

function openApply() {
  if (job.value?.applied) return
  applyVisible.value = true
  if (!resumes.value.length) {
    loadResumes()
  }
}

function goUpload() {
  applyVisible.value = false
  router.push('/app/resumes')
}

async function submitApply() {
  if (!selectedResumeId.value || applying.value) return
  applying.value = true
  applicationError.value = ''
  try {
    const data = await createApplication({
      jobId: Number(jobId),
      resumeId: selectedResumeId.value,
    })
    ElMessage.success(
      data?.matchScore != null ? `投递成功，匹配分 ${data.matchScore}` : '投递成功',
    )
    applyVisible.value = false
    await loadJob()
  } catch (err) {
    if (err.code === 1010) {
      job.value = { ...job.value, applied: true, applicationStatus: 'SUBMITTED' }
      applyVisible.value = false
      await loadJob()
    } else if (err.code === 1006) {
      applicationError.value = '该简历未解析成功，请选择其他简历。'
      await loadResumes()
    } else {
      applicationError.value = err.message || '投递失败，请稍后重试。'
    }
  } finally {
    applying.value = false
  }
}

function useJdForInterview() {
  router.push({ path: '/app/interviews/new', query: { jobId } })
}

onMounted(loadJob)
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;

.back-link {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  margin-bottom: 16px;
  padding: 0;
  color: $text-secondary;
  font-size: 13px;
  background: transparent;
  border: none;
  cursor: pointer;

  &:hover {
    color: $primary;
  }
}

.hero {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 30px;
  padding: 28px 30px;
  margin-bottom: 18px;
  background:
    radial-gradient(circle at 92% 12%, rgba(139, 92, 246, 0.1), transparent 32%),
    #fff;
}

.hero-main {
  min-width: 0;
  flex: 1;
}

.hero-title-row {
  display: flex;
  align-items: baseline;
  gap: 16px;

  h1 {
    font-size: 28px;
    letter-spacing: -0.03em;
  }
}

.salary {
  color: $primary;
  font-size: 20px;
  font-weight: 650;
}

.company {
  margin-top: 8px;
  color: $text-regular;
  font-size: 14px;

  span {
    color: $text-secondary;
  }
}

.meta-row {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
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

.skill-row {
  display: flex;
  flex-wrap: wrap;
  gap: 7px;
  margin-top: 16px;
}

.hero-actions {
  display: flex;
  flex-shrink: 0;
  flex-direction: column;
  align-items: stretch;
  gap: 10px;
  width: 190px;

  :deep(.el-button + .el-button) {
    margin-left: 0;
  }
}

.detail-grid {
  display: grid;
  grid-template-columns: 1.55fr 0.85fr;
  gap: 18px;
  align-items: start;
}

.jd-card,
.company-card {
  padding: 24px;
}

.jd-card h2,
.company-card h2 {
  font-size: 17px;
}

.jd-text {
  margin-top: 16px;
  color: $text-regular;
  font-size: 14px;
  line-height: 1.95;
  white-space: pre-wrap;
  word-break: break-word;
}

.section-title {
  margin-top: 26px;
  font-size: 14px;
}

.company-name {
  margin-top: 14px;
  color: $text-primary;
  font-size: 17px;
  font-weight: 600;
}

.company-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 10px;
  color: $text-secondary;
  font-size: 12px;
}

.info-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 10px 0;
  color: $text-secondary;
  font-size: 13px;

  b {
    color: $text-primary;
    font-weight: 500;
  }
}

.dialog-tip {
  margin-bottom: 14px;
  color: $text-secondary;
  font-size: 13px;
}

.dialog-loading {
  padding: 30px 0;
  color: $text-placeholder;
  font-size: 13px;
  text-align: center;
}

.dialog-alert {
  margin-top: 14px;
}

.option-tag {
  margin-left: 8px;
}

.detail-skeleton {
  height: 240px;
  background: linear-gradient(90deg, #f1f5f9 25%, #e2e8f0 37%, #f1f5f9 63%);
  background-size: 400% 100%;
  animation: shimmer 1.4s ease infinite;
}

@keyframes shimmer {
  0% {
    background-position: 100% 50%;
  }
  100% {
    background-position: 0 50%;
  }
}

.error-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  padding: 70px 30px;
  color: $text-secondary;
  text-align: center;

  h3 {
    color: $text-primary;
    font-size: 17px;
  }

  p {
    font-size: 13px;
  }
}
</style>