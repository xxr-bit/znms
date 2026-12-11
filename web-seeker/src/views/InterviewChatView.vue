<template>
  <div class="page interview-page">
    <div v-if="loading" class="interview-skeleton card">
      <el-skeleton :rows="8" animated />
    </div>

    <div v-else-if="error" class="interview-error card">
      <el-icon :size="34"><WarningFilled /></el-icon>
      <h2>{{ error }}</h2>
      <el-button type="primary" @click="load">重试</el-button>
      <el-button @click="router.push('/app/records?tab=interviews')">返回记录中心</el-button>
    </div>

    <template v-else-if="session">
      <header class="interview-top card">
        <div class="top-left">
          <el-button text class="back-btn" @click="leave">
            <el-icon><ArrowLeft /></el-icon>
            退出
          </el-button>
          <div class="top-title">
            <h1>{{ session.jobTitle || '模拟面试' }}</h1>
            <p>
              {{ enumLabel(INTERVIEW_TYPE, session.interviewType) }}
              · {{ enumLabel(DIFFICULTY, session.difficulty) }}
              · {{ session.questionCount }} 题
            </p>
          </div>
        </div>

        <div class="top-progress">
          <div class="progress-label">
            <span>第 {{ currentQuestion }} / {{ session.questionCount }} 题</span>
            <span class="timer">{{ elapsedText }}</span>
          </div>
          <el-progress
            :percentage="progress"
            :show-text="false"
            :stroke-width="6"
            color="#4f46e5"
          />
        </div>

        <el-button type="danger" plain class="no-print" @click="handleFinish">
          提前结束
        </el-button>
      </header>

      <section ref="messagesRef" class="messages-card card">
        <div class="messages">
          <div
            v-for="msg in messages"
            :key="msg.id ?? msg._key"
            class="message-row"
            :class="msg.speaker === 'CANDIDATE' ? 'candidate' : 'interviewer'"
          >
            <span class="avatar">{{ msg.speaker === 'CANDIDATE' ? '我' : 'AI' }}</span>
            <div class="bubble-wrap">
              <div class="bubble">
                <span v-if="msg.isFollowUp" class="followup-tag">追问</span>
                <div class="bubble-text">{{ msg.content }}</div>
              </div>
              <span class="msg-time">{{ formatMsgTime(msg.createdAt) }}</span>
            </div>
          </div>

          <div v-if="streaming.active" class="message-row interviewer">
            <span class="avatar">AI</span>
            <div class="bubble-wrap">
              <div class="bubble">
                <div class="bubble-text">
                  {{ streaming.content || '…' }}
                </div>
              </div>
              <span v-if="thinking" class="thinking">面试官正在思考…</span>
            </div>
          </div>

          <div v-if="streamError" class="stream-error">
            <p>{{ streamError }}</p>
            <el-button type="primary" plain size="small" @click="retryStream">
              重试
            </el-button>
          </div>
        </div>
      </section>

      <footer class="composer card no-print">
        <el-input
          v-model="answer"
          type="textarea"
          :rows="3"
          maxlength="2000"
          show-word-limit
          resize="none"
          placeholder="输入你的回答，Enter 发送，Shift+Enter 换行"
          :disabled="!canInput"
          @keydown="handleKeydown"
        />
        <div class="composer-foot">
          <span class="input-hint">{{ inputHint }}</span>
          <el-button
            type="primary"
            :loading="submitting"
            :disabled="!canSend"
            @click="sendAnswer"
          >
            发送
          </el-button>
        </div>
      </footer>
    </template>
  </div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import { ArrowLeft, WarningFilled } from '@element-plus/icons-vue'
import {
  buildStreamUrl,
  finishInterview,
  getInterview,
  getInterviewMessages,
  submitAnswer,
} from '@/api/interview'
import { getToken } from '@/utils/token'
import { DIFFICULTY, INTERVIEW_TYPE, enumLabel } from '@/utils/enums'

const route = useRoute()
const router = useRouter()

const interviewId = route.params.id
const session = ref(null)
const messages = ref([])
const loading = ref(true)
const error = ref('')

const answer = ref('')
const submitting = ref(false)
const waiting = ref(false)
const thinking = ref(false)
const streamError = ref('')

const streaming = ref({ active: false, content: '' })
const messagesRef = ref(null)
const lastSeq = ref(0)
const refreshing = ref(false)

let eventSource = null
let thinkingTimer = null
let clientTimeout = null
let elapsedTimer = null
let elapsedSeconds = ref(0)
let closingIntentionally = false

const currentQuestion = computed(() => {
  if (!session.value) return 0
  return Math.min(
    session.value.questionCount || 1,
    Math.max(1, Number(session.value.currentSeq) || 1),
  )
})

const progress = computed(() => {
  if (!session.value?.questionCount) return 0
  return Math.min(100, Math.round((currentQuestion.value / session.value.questionCount) * 100))
})

const canInput = computed(
  () =>
    session.value?.status === 'IN_PROGRESS' &&
    !waiting.value &&
    !streaming.value.active &&
    !streamError.value &&
    !submitting.value &&
    !refreshing.value,
)

const canSend = computed(
  () => canInput.value && answer.value.trim().length > 0 && answer.value.length <= 2000,
)

const inputHint = computed(() => {
  if (streamError.value) return '连接异常，请先重试'
  if (waiting.value || streaming.value.active) return '面试官正在思考…'
  if (refreshing.value) return '正在同步消息…'
  if (submitting.value) return '正在提交回答…'
  return 'Enter 发送 / Shift+Enter 换行'
})

const elapsedText = computed(() => {
  const minutes = Math.floor(elapsedSeconds.value / 60)
  const seconds = elapsedSeconds.value % 60
  return `${String(minutes).padStart(2, '0')}:${String(seconds).padStart(2, '0')}`
})

function formatMsgTime(value) {
  return value ? dayjs(value).format('HH:mm') : ''
}

function scrollToBottom() {
  nextTick(() => {
    const el = messagesRef.value
    if (el) el.scrollTop = el.scrollHeight
  })
}

function updateLastSeq(list) {
  const seqs = (list || [])
    .map((item) => Number(item.seqNo))
    .filter((seq) => Number.isFinite(seq))
  if (seqs.length) {
    lastSeq.value = Math.max(lastSeq.value, ...seqs)
  }
}

async function refreshHistory() {
  try {
    const data = await getInterviewMessages(interviewId)
    if (data?.messages) {
      messages.value = data.messages
      updateLastSeq(data.messages)
      scrollToBottom()
    }
  } catch {
    // 同步失败时保留本地消息，下次流式仍使用已知 afterSeq
  }
}

function clearTimers() {
  if (thinkingTimer) {
    window.clearTimeout(thinkingTimer)
    thinkingTimer = null
  }
  if (clientTimeout) {
    window.clearTimeout(clientTimeout)
    clientTimeout = null
  }
}

function closeStream() {
  closingIntentionally = true
  if (eventSource) {
    eventSource.close()
    eventSource = null
  }
  clearTimers()
  streaming.value.active = false
  thinking.value = false
}

function setStreamFailure(message) {
  closeStream()
  streamError.value = message
  waiting.value = false
}

function resetClientTimeout() {
  if (clientTimeout) window.clearTimeout(clientTimeout)
  clientTimeout = window.setTimeout(() => {
    setStreamFailure('响应超时，请重试')
  }, 60000)
}

function handleToken(event) {
  if (!streaming.value.active) return
  let payload
  try {
    payload = JSON.parse(event.data)
  } catch {
    return
  }
  if (thinking.value) {
    thinking.value = false
    if (thinkingTimer) {
      window.clearTimeout(thinkingTimer)
      thinkingTimer = null
    }
  }
  streaming.value.content += payload.text || ''
  resetClientTimeout()
  scrollToBottom()
}

async function handleDone(event) {
  if (!streaming.value.active) return
  let payload
  try {
    payload = JSON.parse(event.data)
  } catch {
    return
  }

  const content = streaming.value.content
  closeStream()

  if (!messages.value.some((item) => item.id === payload.messageId)) {
    messages.value.push({
      id: payload.messageId,
      questionId: payload.questionId,
      speaker: 'INTERVIEWER',
      content,
      isFollowUp: payload.action === 'FOLLOW_UP',
      createdAt: new Date().toISOString(),
    })
  }

  if (session.value) {
    session.value.currentSeq = payload.currentSeq ?? session.value.currentSeq
  }

  streaming.value.content = ''

  if (payload.finished) {
    waiting.value = true
    scrollToBottom()
    try {
      const latest = await getInterview(interviewId)
      if (latest?.reportId) {
        await router.replace(`/app/reports/${latest.reportId}`)
      } else {
        setStreamFailure('面试已结束，但报告尚未生成，请稍后在记录中心查看')
      }
    } catch {
      setStreamFailure('面试已结束，但获取报告失败，请稍后在记录中心查看')
    }
    return
  }

  refreshing.value = true
  try {
    await refreshHistory()
  } finally {
    refreshing.value = false
  }

  waiting.value = false
  streamError.value = ''
  scrollToBottom()
}

async function handleStreamErrorEvent(event) {
  if (event.data == null) return
  let payload = {}
  try {
    payload = JSON.parse(event.data)
  } catch {}

  if (payload.code === 1006) {
    // 最后一题作答后后端可能直接结束场次，不再推送 done；先查 session
    try {
      const latest = await getInterview(interviewId)
      if (latest?.status && latest.status !== 'IN_PROGRESS') {
        closeStream()
        if (latest.reportId) {
          await router.replace(`/app/reports/${latest.reportId}`)
          return
        }
      }
    } catch {
      // 查询失败则按普通 1006 处理
    }
    setStreamFailure('未收到面试官回复，请重试')
  } else if (payload.code === 1009) {
    setStreamFailure('生成失败，请重试')
  } else {
    setStreamFailure(payload.message || '面试官连接异常，请重试')
  }
}

function handleEventSourceError() {
  if (closingIntentionally) return
  if (eventSource) {
    eventSource.close()
    eventSource = null
  }
  clearTimers()
  streaming.value.active = false
  thinking.value = false
  streamError.value = '连接中断，请重试'
  waiting.value = false
}

function openStream() {
  closeStream()
  closingIntentionally = false
  streamError.value = ''
  waiting.value = true
  thinking.value = true
  streaming.value = { active: true, content: '' }

  const es = new EventSource(buildStreamUrl(interviewId, getToken(), lastSeq.value))
  eventSource = es

  es.addEventListener('token', handleToken)
  es.addEventListener('done', handleDone)
  es.addEventListener('error', handleStreamErrorEvent)
  es.onerror = handleEventSourceError

  thinkingTimer = window.setTimeout(() => {
    if (streaming.value.active && !streaming.value.content) {
      setStreamFailure('未收到面试官回复，请重试')
    }
  }, 15000)

  resetClientTimeout()
  scrollToBottom()
}

function retryStream() {
  if (!streamError.value) return
  streamError.value = ''
  openStream()
}

async function sendAnswer() {
  if (!canSend.value || submitting.value) return

  const content = answer.value.trim()
  submitting.value = true
  streamError.value = ''

  try {
    await submitAnswer(interviewId, content)
    messages.value.push({
      _key: `local-${Date.now()}`,
      speaker: 'CANDIDATE',
      content,
      createdAt: new Date().toISOString(),
      isFollowUp: false,
    })
    answer.value = ''
    waiting.value = true
    scrollToBottom()
    openStream()
  } catch {
    streamError.value = '发送失败，请重试'
  } finally {
    submitting.value = false
  }
}

function handleKeydown(event) {
  if (event.key === 'Enter' && !event.shiftKey) {
    event.preventDefault()
    sendAnswer()
  }
}

async function load() {
  loading.value = true
  error.value = ''
  try {
    const data = await getInterviewMessages(interviewId)
    const nextSession = data?.session
    if (!nextSession) {
      error.value = '面试记录不存在'
      return
    }

    if (nextSession.status !== 'IN_PROGRESS') {
      if (nextSession.reportId) {
        await router.replace(`/app/reports/${nextSession.reportId}`)
      } else {
        error.value = '这场面试已经结束'
      }
      return
    }

    session.value = nextSession
    messages.value = data.messages || []
    lastSeq.value = 0
    updateLastSeq(messages.value)
    elapsedSeconds.value = Math.max(
      0,
      dayjs().diff(dayjs(nextSession.startedAt), 'second'),
    )

    scrollToBottom()

    const last = messages.value[messages.value.length - 1]
    if (!last || last.speaker === 'CANDIDATE') {
      openStream()
    }
  } catch {
    error.value = '面试加载失败，请重试'
  } finally {
    loading.value = false
  }
}

function leave() {
  router.push('/app/records?tab=interviews')
}

async function handleFinish() {
  try {
    await ElMessageBox.confirm(
      '提前结束后会按已作答内容生成报告，且今日面试次数不退。确定结束吗？',
      '提前结束面试',
      { type: 'warning', confirmButtonText: '结束', cancelButtonText: '继续面试' },
    )
  } catch {
    return
  }

  closeStream()
  try {
    const data = await finishInterview(interviewId)
    if (data?.reportId) {
      ElMessage.success('面试已结束，正在生成报告')
      await router.replace(`/app/reports/${data.reportId}`)
      return
    }

    const latest = await getInterview(interviewId)
    if (latest?.reportId) {
      await router.replace(`/app/reports/${latest.reportId}`)
    } else {
      ElMessage.warning('面试已结束，请稍后在记录中心查看报告')
      router.push('/app/records?tab=interviews')
    }
  } catch (err) {
    if (err.code === 1006) {
      const latest = await getInterview(interviewId)
      if (latest?.reportId) {
        await router.replace(`/app/reports/${latest.reportId}`)
        return
      }
    }
    ElMessage.error('结束面试失败，请稍后重试')
  }
}

watch(
  () => streaming.value.content,
  () => scrollToBottom(),
)

onMounted(() => {
  load()
  elapsedTimer = window.setInterval(() => {
    if (session.value?.startedAt) {
      elapsedSeconds.value = Math.max(
        0,
        dayjs().diff(dayjs(session.value.startedAt), 'second'),
      )
    }
  }, 1000)
})

onBeforeUnmount(() => {
  closeStream()
  if (elapsedTimer) {
    window.clearInterval(elapsedTimer)
    elapsedTimer = null
  }
})
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;

.interview-page {
  display: flex;
  flex-direction: column;
  height: calc(100vh - 120px);
  min-height: 620px;
}

.interview-skeleton,
.interview-error {
  padding: 30px;
}

.interview-error {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 14px;
  height: 100%;
  color: $text-secondary;
  text-align: center;

  h2 {
    color: $text-primary;
    font-size: 18px;
  }
}

.interview-top {
  display: flex;
  align-items: center;
  gap: 24px;
  padding: 16px 20px;
  margin-bottom: 14px;
}

.top-left {
  display: flex;
  align-items: center;
  gap: 8px;
  min-width: 0;
  flex: 1;
}

.back-btn {
  padding-left: 0;
  color: $text-secondary;
}

.top-title {
  min-width: 0;

  h1 {
    overflow: hidden;
    font-size: 17px;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  p {
    margin-top: 3px;
    color: $text-secondary;
    font-size: 11px;
  }
}

.top-progress {
  width: 280px;
  flex: none;
}

.progress-label {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 6px;
  color: $text-secondary;
  font-size: 11px;
}

.timer {
  color: $primary;
  font-variant-numeric: tabular-nums;
  font-weight: 600;
}

.messages-card {
  display: flex;
  flex: 1;
  min-height: 0;
  padding: 0;
  overflow: hidden;
}

.messages {
  flex: 1;
  padding: 24px 28px;
  overflow-y: auto;
}

.message-row {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  margin-bottom: 20px;

  &.candidate {
    flex-direction: row-reverse;

    .bubble {
      color: $text-primary;
      background: $primary-light;
      border-color: #e0e7ff;
    }

    .bubble-wrap {
      align-items: flex-end;
    }
  }
}

.avatar {
  display: grid;
  place-items: center;
  flex: none;
  width: 32px;
  height: 32px;
  color: $text-secondary;
  font-size: 11px;
  font-weight: 600;
  background: $border-light;
  border-radius: 50%;
}

.candidate .avatar {
  color: #fff;
  background: $primary;
}

.bubble-wrap {
  display: flex;
  max-width: 72%;
  flex-direction: column;
  align-items: flex-start;
  gap: 4px;
}

.bubble {
  padding: 11px 14px;
  color: $text-regular;
  font-size: 13px;
  line-height: 1.75;
  background: #fff;
  border: 1px solid $border;
  border-radius: 2px 12px 12px 12px;
}

.candidate .bubble {
  border-radius: 12px 2px 12px 12px;
}

.bubble-text {
  white-space: pre-wrap;
  word-break: break-word;
}

.followup-tag {
  display: inline-block;
  margin-right: 6px;
  padding: 1px 6px;
  color: $warning;
  font-size: 10px;
  background: #fffbeb;
  border-radius: 4px;
}

.msg-time {
  color: $text-placeholder;
  font-size: 10px;
}

.thinking {
  color: $text-placeholder;
  font-size: 10px;
}

.stream-error {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  padding: 12px;
  color: $danger;
  font-size: 12px;
  background: #fef2f2;
  border-radius: 8px;
}

.composer {
  flex: none;
  padding: 14px 18px;
  margin-top: 14px;
}

.composer-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-top: 8px;
}

.input-hint {
  color: $text-placeholder;
  font-size: 11px;
}
</style>