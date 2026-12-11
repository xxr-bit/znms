<template>
  <div class="page talent-detail-page">
    <button class="back-link" type="button" @click="goBack">
      <el-icon><ArrowLeft /></el-icon>
      返回人才库
    </button>

    <div v-if="loading" class="card loading-card">
      <el-skeleton :rows="8" animated />
    </div>

    <section v-else-if="error" class="card error-card">
      <el-icon :size="32"><WarningFilled /></el-icon>
      <h3>候选人不存在或未公开</h3>
      <el-button type="primary" @click="goBack">返回人才库</el-button>
    </section>

    <template v-else-if="detail">
      <section class="hero card">
        <div class="hero-main">
          <div class="hero-title">
            <h1>{{ detail.name }}</h1>
            <el-tag v-if="detail.resumePublic" size="small" type="success" effect="light">
              简历公开
            </el-tag>
          </div>
          <div class="hero-meta">
            <span>{{ display(detail.targetPosition) }}</span>
            <span>{{ display(detail.yearsExp) }} 年</span>
            <span>{{ display(detail.educationLevel) }}</span>
            <span>{{ display(detail.city) }}</span>
          </div>
          <div class="contact-row">
            <span class="contact-label">联系方式</span>
            <span>{{ display(detail.phone) }}</span>
            <span>{{ display(detail.email) }}</span>
            <el-tag v-if="!detail.contactUnlocked" size="small" type="info" effect="plain">
              未解锁，已打码
            </el-tag>
            <el-tag v-else size="small" type="success" effect="light">已解锁</el-tag>
          </div>
        </div>

        <div class="hero-actions">
          <el-button type="primary" @click="openInvite">发起邀约</el-button>
        </div>
      </section>

      <div class="detail-grid">
        <div class="main-column">
          <section v-if="detail.ruleMatch" class="card match-card">
            <div class="card-head">
              <div>
                <h2>规则匹配</h2>
                <p>技能 70% + 经验 15% + 学历 15%</p>
              </div>
              <el-tag type="warning" effect="light">规则匹配，非 AI 评分</el-tag>
            </div>

            <div class="match-score-row">
              <strong class="match-total">{{ detail.ruleMatch.totalScore }}</strong>
              <span>总分</span>
            </div>

            <div class="dimension-list">
              <div class="dimension">
                <div class="dimension-head"><span>技能</span><b>{{ detail.ruleMatch.dimensions?.skill ?? '—' }}</b></div>
                <el-progress :percentage="detail.ruleMatch.dimensions?.skill || 0" :show-text="false" :stroke-width="7" />
              </div>
              <div class="dimension">
                <div class="dimension-head"><span>经验</span><b>{{ detail.ruleMatch.dimensions?.experience ?? '—' }}</b></div>
                <el-progress :percentage="detail.ruleMatch.dimensions?.experience || 0" :show-text="false" :stroke-width="7" color="#8b5cf6" />
              </div>
              <div class="dimension">
                <div class="dimension-head"><span>学历</span><b>{{ detail.ruleMatch.dimensions?.education ?? '—' }}</b></div>
                <el-progress :percentage="detail.ruleMatch.dimensions?.education || 0" :show-text="false" :stroke-width="7" color="#0ea5e9" />
              </div>
            </div>

            <div class="two-col">
              <div>
                <h3>命中项</h3>
                <div class="tag-list">
                  <el-tag v-for="hit in detail.ruleMatch.hits" :key="hit" type="success" effect="light" size="small">
                    {{ hit }}
                  </el-tag>
                  <span v-if="!detail.ruleMatch.hits?.length" class="muted">—</span>
                </div>
              </div>
              <div>
                <h3>差距项</h3>
                <div class="tag-list">
                  <el-tag v-for="gap in detail.ruleMatch.gaps" :key="gap" type="warning" effect="light" size="small">
                    {{ gap }}
                  </el-tag>
                  <span v-if="!detail.ruleMatch.gaps?.length" class="muted">—</span>
                </div>
              </div>
            </div>
          </section>

          <section class="card resume-card">
            <h2>简历详情</h2>

            <div class="resume-block">
              <h3>基本信息</h3>
              <div class="info-grid">
                <div><span>姓名</span><b>{{ display(detail.resume?.basic?.fullName || detail.name) }}</b></div>
                <div><span>求职意向</span><b>{{ display(detail.resume?.basic?.jobIntention) }}</b></div>
                <div><span>城市</span><b>{{ display(detail.resume?.basic?.city) }}</b></div>
                <div><span>学历</span><b>{{ display(detail.resume?.basic?.educationLevel) }}</b></div>
                <div><span>工作年限</span><b>{{ display(detail.resume?.basic?.yearsExp) }}</b></div>
              </div>
              <p v-if="detail.resume?.basic?.selfEvaluation" class="long-text">
                {{ detail.resume.basic.selfEvaluation }}
              </p>
            </div>

            <div v-if="detail.resume?.educations?.length" class="resume-block">
              <h3>教育经历</h3>
              <article v-for="item in detail.resume.educations" :key="item.id" class="resume-item">
                <div class="item-head"><strong>{{ item.school }}</strong><span>{{ item.startDate }} — {{ item.endDate }}</span></div>
                <p>{{ item.major }} · {{ item.degree }}</p>
                <p v-if="item.description" class="long-text">{{ item.description }}</p>
              </article>
            </div>

            <div v-if="detail.resume?.experiences?.length" class="resume-block">
              <h3>实习 / 工作经历</h3>
              <article v-for="item in detail.resume.experiences" :key="item.id" class="resume-item">
                <div class="item-head"><strong>{{ item.company }}</strong><span>{{ item.startDate }} — {{ item.endDate }}</span></div>
                <p>{{ item.position }}</p>
                <p v-if="item.description" class="long-text">{{ item.description }}</p>
                <p v-if="item.achievements" class="long-text">成果：{{ item.achievements }}</p>
              </article>
            </div>

            <div v-if="detail.resume?.projects?.length" class="resume-block">
              <h3>项目经历</h3>
              <article v-for="item in detail.resume.projects" :key="item.id" class="resume-item">
                <div class="item-head"><strong>{{ item.projectName }}</strong><span>{{ item.startDate }} — {{ item.endDate }}</span></div>
                <p>{{ item.roleName }} · {{ item.techStack }}</p>
                <p v-if="item.description" class="long-text">{{ item.description }}</p>
                <p v-if="item.achievements" class="long-text">成果：{{ item.achievements }}</p>
              </article>
            </div>

            <div v-if="detail.resume?.skills?.length" class="resume-block">
              <h3>技能</h3>
              <div class="tag-list">
                <el-tag v-for="item in detail.resume.skills" :key="item.id" effect="plain" size="small">
                  {{ item.skillName }} · {{ item.level }}
                </el-tag>
              </div>
            </div>
          </section>
        </div>

        <aside class="side-column">
          <section v-if="detail.reportSummary" class="card report-card">
            <div class="card-head">
              <div>
                <h2>报告摘要</h2>
                <p>仅显示授权报告的综合结果，不含逐题内容</p>
              </div>
            </div>
            <div class="report-score">
              <strong>{{ detail.reportSummary.overallScore }}</strong>
              <el-tag :type="gradeType" effect="dark" size="large">
                {{ detail.reportSummary.grade }}
              </el-tag>
            </div>
            <div ref="radarRef" class="radar"></div>
          </section>

          <section v-else class="card no-report-card">
            <h2>报告摘要</h2>
            <p>该候选人尚未把报告授权给本企业，或暂无已生成报告。</p>
          </section>

          <section class="card tip-card">
            <h3>查看说明</h3>
            <p>查看候选人详情会写入敏感访问审计日志；联系方式仅在邀约被接受且候选人允许时解密。</p>
          </section>
        </aside>
      </div>
    </template>

    <el-dialog
      v-model="inviteVisible"
      title="发起邀约"
      width="560px"
      :close-on-click-modal="false"
    >
      <p class="dialog-tip">向「{{ detail?.name }}」发起沟通邀约，有效期 7 天。</p>
      <el-form ref="inviteFormRef" :model="inviteForm" :rules="inviteRules" label-position="top">
        <el-form-item label="职位" prop="jobId">
          <el-select v-model="inviteForm.jobId" placeholder="选择在招职位" style="width: 100%">
            <el-option
              v-for="job in onlineJobs"
              :key="job.id"
              :label="job.title"
              :value="job.id"
            />
          </el-select>
          <div v-if="!onlineJobs.length" class="field-hint">暂无在招职位，请先在职位管理中上架职位。</div>
        </el-form-item>
        <el-form-item label="留言" prop="message">
          <el-input
            v-model="inviteForm.message"
            type="textarea"
            :rows="4"
            maxlength="500"
            show-word-limit
            placeholder="简单介绍岗位与沟通意向"
          />
        </el-form-item>
        <el-form-item label="期望沟通时间" prop="expectedTime">
          <el-date-picker
            v-model="inviteForm.expectedTime"
            type="datetime"
            value-format="YYYY-MM-DDTHH:mm:ssZ"
            placeholder="可选，须晚于当前时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-alert
          v-if="inviteError"
          :title="inviteError"
          type="error"
          :closable="false"
          show-icon
        />
      </el-form>
      <template #footer>
        <el-button @click="inviteVisible = false">取消</el-button>
        <el-button type="primary" :loading="inviting" @click="submitInvite">发起邀约</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, WarningFilled } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { getTalent } from '@/api/talent'
import { listAdminJobs } from '@/api/job'
import { createInvitation } from '@/api/invitation'
import { GRADE } from '@/utils/enums'
import { display } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const seekerId = route.params.seekerId
const jobId = route.query.jobId

const loading = ref(true)
const error = ref(false)
const detail = ref(null)
const radarRef = ref(null)
let radar = null

const inviteVisible = ref(false)
const inviteFormRef = ref(null)
const inviting = ref(false)
const inviteError = ref('')
const onlineJobs = ref([])

const inviteForm = reactive({
  jobId: null,
  message: '',
  expectedTime: '',
})

const inviteRules = {
  jobId: [{ required: true, message: '请选择职位', trigger: 'change' }],
  message: [{ max: 500, message: '留言最多 500 字', trigger: 'blur' }],
}

const gradeType = computed(() => GRADE[detail.value?.reportSummary?.grade]?.type || 'info')

async function load() {
  loading.value = true
  error.value = false
  try {
    detail.value = await getTalent(seekerId, jobId)
  } catch {
    error.value = true
    detail.value = null
  } finally {
    loading.value = false
    if (detail.value?.reportSummary) {
      await nextTick()
      renderRadar()
    }
  }
}

function renderRadar() {
  if (!radarRef.value || !detail.value?.reportSummary) return
  if (radar) radar.dispose()
  radar = echarts.init(radarRef.value)
  const dims = detail.value.reportSummary.dimensions || {}
  radar.setOption({
    tooltip: { show: false },
    radar: {
      indicator: [
        { name: '专业知识', min: 0, max: 100 },
        { name: '表达逻辑', min: 0, max: 100 },
        { name: '项目深度', min: 0, max: 100 },
        { name: '岗位匹配', min: 0, max: 100 },
        { name: '应变', min: 0, max: 100 },
      ],
      radius: '62%',
      splitNumber: 4,
      axisName: { color: '#6b7280', fontSize: 10 },
      splitLine: { lineStyle: { color: '#e5e7eb' } },
      splitArea: { areaStyle: { color: ['#ffffff', '#f8fafc'] } },
    },
    series: [
      {
        type: 'radar',
        symbol: 'circle',
        symbolSize: 4,
        data: [
          {
            value: [
              Number(dims.professional) || 0,
              Number(dims.expression) || 0,
              Number(dims.project) || 0,
              Number(dims.match) || 0,
              Number(dims.adaptability) || 0,
            ],
            itemStyle: { color: '#4f46e5' },
            lineStyle: { color: '#4f46e5', width: 2 },
            areaStyle: { color: 'rgba(79, 70, 229, 0.18)' },
          },
        ],
      },
    ],
  })
}

async function loadOnlineJobs() {
  try {
    const data = await listAdminJobs({ page: 1, size: 100, status: 'ONLINE' })
    onlineJobs.value = data?.list || []
  } catch {
    onlineJobs.value = []
  }
}

async function openInvite() {
  inviteVisible.value = true
  inviteError.value = ''
  inviteForm.jobId = onlineJobs.value[0]?.id || null
  if (!onlineJobs.value.length) await loadOnlineJobs()
  if (!inviteForm.jobId && onlineJobs.value.length) {
    inviteForm.jobId = onlineJobs.value[0].id
  }
}

async function submitInvite() {
  const valid = await inviteFormRef.value?.validate().catch(() => false)
  if (!valid) return

  inviting.value = true
  inviteError.value = ''
  try {
    await createInvitation({
      seekerId: Number(seekerId),
      jobId: Number(inviteForm.jobId),
      message: inviteForm.message.trim() || undefined,
      expectedTime: inviteForm.expectedTime || undefined,
    })
    ElMessage.success('邀约已发起')
    inviteVisible.value = false
  } catch (err) {
    inviteError.value = err.message || '发起邀约失败'
  } finally {
    inviting.value = false
  }
}

function goBack() {
  router.push({
    path: '/admin/talent',
    query: jobId ? { jobId } : {},
  })
}

function handleResize() {
  radar?.resize()
}

onMounted(() => {
  load()
  loadOnlineJobs()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  if (radar) {
    radar.dispose()
    radar = null
  }
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;

.talent-detail-page {
  max-width: 1120px;
}

.back-link {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  margin-bottom: 14px;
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

.loading-card {
  padding: 26px;
}

.error-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  padding: 60px;
  color: $text-secondary;
}

.hero {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 24px;
  padding: 24px 26px;
  margin-bottom: 16px;
}

.hero-title {
  display: flex;
  align-items: center;
  gap: 10px;

  h1 {
    font-size: 24px;
    letter-spacing: -0.02em;
  }
}

.hero-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 14px;
  margin-top: 8px;
  color: $text-secondary;
  font-size: 12px;
}

.contact-row {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 10px;
  margin-top: 12px;
  color: $text-regular;
  font-size: 12px;
}

.contact-label {
  color: $text-placeholder;
}

.detail-grid {
  display: grid;
  grid-template-columns: 1.45fr 0.55fr;
  gap: 16px;
  align-items: start;
}

.main-column,
.side-column {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.card-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 14px;

  h2 {
    font-size: 16px;
  }

  p {
    margin-top: 4px;
    color: $text-secondary;
    font-size: 11px;
  }
}

.match-card,
.resume-card,
.report-card,
.no-report-card,
.tip-card {
  padding: 20px 22px;
}

.match-score-row {
  display: flex;
  align-items: baseline;
  gap: 8px;
  margin-bottom: 14px;
  color: $text-secondary;
  font-size: 11px;
}

.match-total {
  color: $primary;
  font-size: 34px;
  font-weight: 700;
  line-height: 1;
}

.dimension-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.dimension-head {
  display: flex;
  justify-content: space-between;
  margin-bottom: 5px;
  color: $text-regular;
  font-size: 12px;

  b {
    color: $text-primary;
  }
}

.two-col {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
  margin-top: 16px;

  h3 {
    margin-bottom: 8px;
    font-size: 12px;
  }
}

.tag-list {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.resume-card h2,
.report-card h2,
.no-report-card h2,
.tip-card h3 {
  font-size: 16px;
}

.resume-block {
  padding-top: 16px;
  margin-top: 16px;
  border-top: 1px solid $border-light;

  h3 {
    margin-bottom: 10px;
    font-size: 13px;
  }
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px;

  div {
    display: flex;
    flex-direction: column;
    gap: 3px;
  }

  span {
    color: $text-placeholder;
    font-size: 10px;
  }

  b {
    color: $text-regular;
    font-size: 12px;
    font-weight: 500;
  }
}

.resume-item {
  padding: 10px 0;
  border-bottom: 1px solid $border-light;

  &:last-child {
    border-bottom: none;
  }

  p {
    margin-top: 4px;
    color: $text-secondary;
    font-size: 12px;
    line-height: 1.7;
  }
}

.item-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 12px;

  strong {
    font-size: 13px;
  }

  span {
    color: $text-placeholder;
    font-size: 11px;
  }
}

.long-text {
  white-space: pre-wrap;
  word-break: break-word;
}

.report-score {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 6px;

  strong {
    color: $primary;
    font-size: 38px;
    line-height: 1;
  }
}

.radar {
  width: 100%;
  height: 240px;
}

.no-report-card,
.tip-card {
  p {
    margin-top: 8px;
    color: $text-secondary;
    font-size: 12px;
    line-height: 1.7;
  }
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
</style>