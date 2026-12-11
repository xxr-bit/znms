<template>
  <div class="page report-page">
    <div v-if="loading" class="report-skeleton card">
      <el-skeleton :rows="9" animated />
    </div>

    <div v-else-if="error" class="report-error card">
      <el-icon :size="34"><WarningFilled /></el-icon>
      <h2>{{ error }}</h2>
      <el-button type="primary" @click="load">重试</el-button>
      <el-button @click="router.push('/app/records?tab=interviews')">返回记录中心</el-button>
    </div>

    <template v-else-if="report">
      <header class="report-top card">
        <div>
          <span class="report-kicker">INTERVIEW REPORT</span>
          <h1>评估报告</h1>
          <p>
            报告 #{{ report.id }}
            <span v-if="report.createdAt">· 生成于 {{ fromNow(report.createdAt) }}</span>
          </p>
        </div>

        <div class="report-actions no-print">
          <el-button
            v-if="report.status === 'FAILED'"
            type="primary"
            @click="retryGenerate"
          >
            重新生成
          </el-button>
          <el-button
            v-if="report.status === 'SUCCESS'"
            type="primary"
            plain
            @click="openGrantDialog"
          >
            授权给企业
          </el-button>
          <el-button
            v-if="report.status === 'SUCCESS'"
            @click="printReport"
          >
            打印
          </el-button>
          <el-button @click="router.push('/app/records?tab=interviews')">
            返回记录中心
          </el-button>
        </div>
      </header>

      <section v-if="report.status === 'GENERATING'" class="generating-card card">
        <el-icon class="is-loading spinner" :size="34"><Loading /></el-icon>
        <h2>报告生成中</h2>
        <p>AI 正在整理本场面试的评分与点评，通常需要几秒到一分钟。</p>
        <el-progress
          :percentage="pollPercent"
          :show-text="false"
          :stroke-width="6"
          color="#4f46e5"
          class="poll-progress"
        />
        <span class="poll-hint">
          {{ pollTimeout ? '生成时间较长，可稍后在记录中心查看' : `已等待 ${pollElapsed} 秒` }}
        </span>
      </section>

      <section v-else-if="report.status === 'FAILED'" class="failed-card card">
        <el-icon :size="34"><WarningFilled /></el-icon>
        <h2>报告生成失败</h2>
        <p>可以重新生成，不会重新进行面试。</p>
        <el-button type="primary" @click="retryGenerate">重新生成</el-button>
      </section>

      <template v-else-if="report.status === 'SUCCESS'">
        <section class="score-card card">
          <div class="score-block">
            <span class="score-kicker">综合得分</span>
            <div class="score-number">{{ report.overallScore ?? '—' }}</div>
            <el-tag :type="gradeType" size="large" effect="dark">
              {{ report.grade || '—' }}
            </el-tag>
          </div>

          <div class="summary-block">
            <span class="score-kicker">总评</span>
            <p>{{ report.summary || '暂无总评' }}</p>
          </div>

          <div class="radar-block">
            <div ref="radarRef" class="radar"></div>
          </div>
        </section>

        <section class="grants-card card">
          <div class="grants-head">
            <div>
              <h2>已授权企业</h2>
              <p>报告默认不对招聘方开放，只有你授权的企业可见。</p>
            </div>
            <el-button link type="primary" class="no-print" @click="openGrantDialog">
              管理授权
            </el-button>
          </div>

          <div v-if="activeGrants.length" class="grant-tags">
            <el-tag
              v-for="grant in activeGrants"
              :key="grant.companyId"
              type="success"
              effect="light"
              closable
              @close="handleRevoke(grant)"
            >
              {{ grant.companyName }}
            </el-tag>
          </div>
          <p v-else class="muted">尚未授权给任何企业。</p>
        </section>

        <section class="questions-card card">
          <div class="block-head">
            <h2>逐题点评</h2>
            <span>{{ report.questions?.length || 0 }} 题</span>
          </div>

          <article
            v-for="question in report.questions"
            :key="question.questionId"
            class="question-item"
          >
            <header class="question-head">
              <span class="question-seq">第 {{ question.seqNo }} 题</span>
              <strong class="question-score">{{ question.score }} 分</strong>
            </header>
            <p class="question-text">{{ question.questionText }}</p>

            <div class="eval-grid">
              <div class="eval-item">
                <span class="eval-label">亮点</span>
                <p>{{ question.highlights || '—' }}</p>
              </div>
              <div class="eval-item">
                <span class="eval-label">问题</span>
                <p>{{ question.issues || '—' }}</p>
              </div>
              <div class="eval-item span-2">
                <span class="eval-label">参考答案要点</span>
                <p>{{ question.referencePoints || '—' }}</p>
              </div>
            </div>
          </article>

          <p v-if="!report.questions?.length" class="muted">暂无逐题点评。</p>
        </section>

        <div class="bottom-grid">
          <section class="improvements-card card">
            <div class="block-head">
              <h2>改进清单</h2>
            </div>
            <ul v-if="report.improvements?.length" class="improvement-list">
              <li v-for="(item, index) in report.improvements" :key="index">
                <el-tag :type="priorityType(item.priority)" size="small" effect="light">
                  {{ item.priority }}
                </el-tag>
                <span>{{ item.content }}</span>
              </li>
            </ul>
            <p v-else class="muted">暂无改进建议。</p>
          </section>

          <section class="recommendations-card card">
            <div class="block-head">
              <h2>推荐方向</h2>
            </div>
            <ul v-if="report.recommendations?.length" class="recommendation-list">
              <li v-for="(item, index) in report.recommendations" :key="index">
                {{ item }}
              </li>
            </ul>
            <p v-else class="muted">暂无推荐方向。</p>
          </section>
        </div>
      </template>
    </template>

    <el-dialog
      v-model="grantVisible"
      title="授权报告给企业"
      width="520px"
      :close-on-click-modal="false"
      class="no-print"
    >
      <p class="dialog-tip">
        选择企业后，招聘方可以查看本报告摘要；你可以随时撤销授权。
      </p>

      <el-alert
        v-if="companiesError"
        title="企业列表加载失败"
        type="error"
        :closable="false"
        show-icon
      />

      <el-select
        v-else
        v-model="selectedCompanyIds"
        multiple
        filterable
        placeholder="选择一个或多个企业"
        style="width: 100%"
        :loading="companiesLoading"
      >
        <el-option
          v-for="company in companies"
          :key="company.id"
          :label="company.name"
          :value="company.id"
        >
          <span>{{ company.name }}</span>
          <span v-if="company.industry" class="company-industry">
            {{ company.industry }}
          </span>
        </el-option>
      </el-select>

      <p v-if="!companiesLoading && !companiesError && !companies.length" class="dialog-empty">
        暂无可授权的企业。
      </p>

      <template #footer>
        <el-button @click="grantVisible = false">取消</el-button>
        <el-button
          type="primary"
          :loading="granting"
          :disabled="!selectedCompanyIds.length"
          @click="submitGrant"
        >
          确认授权
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Loading, WarningFilled } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import {
  getReport,
  grantReport,
  listVisibleCompanies,
  retryReport,
  revokeGrant,
} from '@/api/report'
import { GRADE } from '@/utils/enums'
import { fromNow } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const reportId = route.params.id

const report = ref(null)
const loading = ref(true)
const error = ref('')

const radarRef = ref(null)
let chart = null
let pollTimer = null
let pollStart = 0
const pollElapsed = ref(0)
const pollTimeout = ref(false)

const grantVisible = ref(false)
const companies = ref([])
const companiesLoading = ref(false)
const companiesError = ref(false)
const selectedCompanyIds = ref([])
const granting = ref(false)

const activeGrants = computed(() =>
  (report.value?.grants || []).filter((grant) => grant.status === 'ACTIVE'),
)

const gradeType = computed(() => GRADE[report.value?.grade]?.type || 'info')

const pollPercent = computed(() => Math.min(95, Math.round((pollElapsed.value / 90) * 100)))

function priorityType(priority) {
  if (priority === '高') return 'danger'
  if (priority === '中') return 'warning'
  return 'info'
}

function stopPolling() {
  if (pollTimer) {
    window.clearInterval(pollTimer)
    pollTimer = null
  }
}

function renderRadar() {
  nextTick(() => {
    if (!radarRef.value) return
    if (chart) {
      chart.dispose()
      chart = null
    }

    const dims = report.value?.dimensions || {}
    chart = echarts.init(radarRef.value)
    chart.setOption({
      tooltip: { show: false },
      radar: {
        indicator: [
          { name: '专业知识', min: 0, max: 100, alignTicks: false },
          { name: '表达逻辑', min: 0, max: 100, alignTicks: false },
          { name: '项目深度', min: 0, max: 100, alignTicks: false },
          { name: '岗位匹配', min: 0, max: 100, alignTicks: false },
          { name: '应变', min: 0, max: 100, alignTicks: false },
        ],
        radius: '64%',
        splitNumber: 4,
        alignTicks: false,
        axisName: { color: '#6b7280', fontSize: 11 },
        splitLine: { lineStyle: { color: '#e5e7eb' } },
        splitArea: { areaStyle: { color: ['#ffffff', '#f8fafc'] } },
      },
      series: [
        {
          type: 'radar',
          symbol: 'circle',
          symbolSize: 5,
          data: [
            {
              value: [
                Number(dims.professional) || 0,
                Number(dims.expression) || 0,
                Number(dims.project) || 0,
                Number(dims.match) || 0,
                Number(dims.adaptability) || 0,
              ],
              name: '本场得分',
              itemStyle: { color: '#4f46e5' },
              lineStyle: { color: '#4f46e5', width: 2 },
              areaStyle: { color: 'rgba(79, 70, 229, 0.18)' },
            },
          ],
        },
      ],
    })
  })
}

function startPolling() {
  stopPolling()
  pollStart = Date.now()
  pollElapsed.value = 0
  pollTimeout.value = false
  pollTimer = window.setInterval(pollOnce, 2000)
}

async function pollOnce() {
  pollElapsed.value = Math.floor((Date.now() - pollStart) / 1000)
  if (pollElapsed.value >= 90) {
    stopPolling()
    pollTimeout.value = true
    return
  }

  try {
    const data = await getReport(reportId)
    report.value = data

    if (data?.status !== 'GENERATING') {
      stopPolling()
      if (data?.status === 'SUCCESS') renderRadar()
    }
  } catch {
    // 单次轮询失败不终止，等待下一次
  }
}

async function load() {
  loading.value = true
  error.value = ''
  try {
    report.value = await getReport(reportId)
  } catch {
    error.value = '报告加载失败，请重试'
  } finally {
    loading.value = false
    if (report.value?.status === 'SUCCESS') {
      renderRadar()
    } else if (report.value?.status === 'GENERATING') {
      startPolling()
    }
  }
}

async function retryGenerate() {
  try {
    await retryReport(reportId)
    ElMessage.success('已重新提交生成')
    report.value = { ...report.value, status: 'GENERATING' }
    startPolling()
  } catch {
    // 错误提示由请求层统一处理
  }
}

async function loadCompanies() {
  companiesLoading.value = true
  companiesError.value = false
  try {
    companies.value = (await listVisibleCompanies()) || []
  } catch {
    companiesError.value = true
    companies.value = []
  } finally {
    companiesLoading.value = false
  }
}

function openGrantDialog() {
  grantVisible.value = true
  selectedCompanyIds.value = []
  if (!companies.value.length) loadCompanies()
}

async function submitGrant() {
  if (!selectedCompanyIds.value.length || granting.value) return
  granting.value = true
  try {
    const data = await grantReport(reportId, selectedCompanyIds.value)
    report.value = { ...report.value, grants: data || [] }
    selectedCompanyIds.value = []
    grantVisible.value = false
    ElMessage.success('授权成功')
  } catch {
    // 错误提示由请求层统一处理
  } finally {
    granting.value = false
  }
}

async function handleRevoke(grant) {
  try {
    await ElMessageBox.confirm(
      `撤销后「${grant.companyName}」将立即无法查看这份报告。确定撤销吗？`,
      '撤销报告授权',
      { type: 'warning', confirmButtonText: '撤销', cancelButtonText: '取消' },
    )
  } catch {
    return
  }

  try {
    const data = await revokeGrant(reportId, grant.companyId)
    report.value = { ...report.value, grants: data || [] }
    ElMessage.success('已撤销授权')
  } catch {
    // 错误提示由请求层统一处理
  }
}

function printReport() {
  window.print()
}

function handleResize() {
  chart?.resize()
}

function handleVisibility() {
  if (!report.value) return
  if (document.hidden) {
    stopPolling()
  } else if (report.value.status === 'GENERATING' && !pollTimeout.value) {
    startPolling()
  }
}

onMounted(() => {
  load()
  window.addEventListener('resize', handleResize)
  document.addEventListener('visibilitychange', handleVisibility)
})

onBeforeUnmount(() => {
  stopPolling()
  if (chart) {
    chart.dispose()
    chart = null
  }
  window.removeEventListener('resize', handleResize)
  document.removeEventListener('visibilitychange', handleVisibility)
})
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;

.report-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.report-skeleton {
  padding: 30px;
}

.report-error {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 14px;
  padding: 70px 30px;
  color: $text-secondary;
  text-align: center;

  h2 {
    color: $text-primary;
    font-size: 18px;
  }
}

.report-top {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 24px;
  padding: 22px 24px;

  h1 {
    margin-top: 5px;
    font-size: 25px;
    letter-spacing: -0.03em;
  }

  p {
    margin-top: 5px;
    color: $text-secondary;
    font-size: 12px;
  }
}

.report-kicker {
  color: $primary;
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 0.14em;
}

.report-actions {
  display: flex;
  flex-wrap: wrap;
  justify-content: flex-end;
  gap: 8px;
}

.generating-card,
.failed-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 60px 30px;
  text-align: center;

  h2 {
    margin-top: 16px;
    font-size: 19px;
  }

  p {
    max-width: 460px;
    margin-top: 8px;
    color: $text-secondary;
    font-size: 13px;
    line-height: 1.8;
  }
}

.spinner {
  color: $primary;
}

.poll-progress {
  width: 320px;
  max-width: 100%;
  margin-top: 22px;
}

.poll-hint {
  margin-top: 10px;
  color: $text-placeholder;
  font-size: 11px;
}

.score-card {
  display: grid;
  grid-template-columns: 0.7fr 0.95fr 1.1fr;
  gap: 24px;
  align-items: center;
  padding: 26px 28px;
}

.score-block {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 8px;
}

.score-kicker {
  color: $text-placeholder;
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 0.12em;
}

.score-number {
  color: $primary;
  font-size: 58px;
  font-weight: 700;
  line-height: 1;
  letter-spacing: -0.05em;
}

.summary-block {
  padding: 0 8px;
  border-left: 1px solid $border-light;

  p {
    margin-top: 10px;
    color: $text-regular;
    font-size: 13px;
    line-height: 1.85;
  }
}

.radar-block {
  min-width: 0;
}

.radar {
  width: 100%;
  height: 250px;
}

.grants-card {
  padding: 20px 24px;
}

.grants-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;

  h2 {
    font-size: 16px;
  }

  p {
    margin-top: 4px;
    color: $text-secondary;
    font-size: 11px;
  }
}

.grant-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 14px;
}

.questions-card {
  padding: 24px;
}

.block-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 14px;

  h2 {
    font-size: 17px;
  }

  span {
    color: $text-placeholder;
    font-size: 11px;
  }
}

.question-item {
  padding: 18px 0;
  border-top: 1px solid $border-light;

  &:first-of-type {
    border-top: none;
    padding-top: 4px;
  }
}

.question-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.question-seq {
  color: $text-secondary;
  font-size: 12px;
  font-weight: 600;
}

.question-score {
  color: $primary;
  font-size: 15px;
}

.question-text {
  margin-top: 8px;
  color: $text-primary;
  font-size: 13px;
  font-weight: 500;
  line-height: 1.7;
}

.eval-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
  margin-top: 14px;
}

.eval-item {
  padding: 12px 14px;
  background: $bg-page;
  border-radius: 8px;
}

.eval-label {
  color: $text-placeholder;
  font-size: 10px;
  font-weight: 600;
}

.eval-item p {
  margin-top: 5px;
  color: $text-regular;
  font-size: 12px;
  line-height: 1.7;
}

.span-2 {
  grid-column: span 2;
}

.bottom-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.improvements-card,
.recommendations-card {
  padding: 22px 24px;
}

.improvement-list,
.recommendation-list {
  margin: 0;
  padding: 0;
  list-style: none;

  li {
    display: flex;
    align-items: flex-start;
    gap: 9px;
    padding: 8px 0;
    color: $text-regular;
    font-size: 12px;
    line-height: 1.7;
    border-bottom: 1px solid $border-light;

    &:last-child {
      border-bottom: none;
    }
  }
}

.recommendation-list {
  li {
    counter-increment: rec;
    &::before {
      content: counter(rec) '.';
      flex: none;
      color: $primary;
      font-weight: 600;
    }
  }
  counter-reset: rec;
}

.dialog-tip {
  margin-bottom: 14px;
  color: $text-secondary;
  font-size: 12px;
  line-height: 1.7;
}

.dialog-empty {
  margin-top: 12px;
  color: $text-placeholder;
  font-size: 12px;
}

.company-industry {
  margin-left: 8px;
  color: $text-placeholder;
  font-size: 11px;
}

@media print {
  .report-page {
    gap: 12px;
  }

  .no-print,
  .report-actions,
  .grants-card .el-button {
    display: none !important;
  }

  .score-card,
  .questions-card,
  .grants-card,
  .improvements-card,
  .recommendations-card {
    box-shadow: none;
    break-inside: avoid;
  }

  .question-item {
    break-inside: avoid;
  }
}
</style>