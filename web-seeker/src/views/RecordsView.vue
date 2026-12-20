<template>
  <div class="page">
    <PageHeader
      title="记录中心"
      subtitle="面试历史、投递记录与邀约收件箱"
    />

    <section class="records-card card">
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane name="interviews">
          <template #label>
            <span class="tab-label">面试历史</span>
          </template>

          <div v-if="interviewsLoading" class="skeleton-list">
            <div v-for="n in 3" :key="n" class="skeleton-row"></div>
          </div>

          <div v-else-if="interviewsError" class="tab-error">
            <el-icon :size="30"><WarningFilled /></el-icon>
            <p>加载失败，请检查网络</p>
            <el-button type="primary" plain @click="loadInterviews()">重试</el-button>
          </div>

          <div v-else-if="!interviews.length" class="empty-wrap">
            <EmptyState
              title="还没有面试记录"
              description="先从一次模拟面试开始，看看 AI 面试官会问什么。"
              action-text="开始模拟面试"
              :icon="Microphone"
              @action="router.push('/app/interviews/new')"
            />
          </div>

          <template v-else>
            <div class="record-list">
              <article v-for="item in interviews" :key="item.id" class="record-row">
                <div class="record-main">
                  <div class="record-title-line">
                    <strong>{{ item.jobTitle || '模拟面试' }}</strong>
                    <StatusTag :value="item.status" :map="SESSION_STATUS" />
                  </div>
                  <div class="record-meta">
                    <span>{{ enumLabel(INTERVIEW_TYPE, item.interviewType) }}</span>
                    <span>{{ enumLabel(DIFFICULTY, item.difficulty) }}</span>
                    <span>{{ item.questionCount }} 题</span>
                    <span>{{ fromNow(item.startedAt) }}</span>
                    <span v-if="item.overallScore != null" class="score">
                      得分 {{ item.overallScore }}
                    </span>
                  </div>
                </div>
                <div class="record-side">
                  <el-button
                    v-if="item.reportId"
                    text
                    type="primary"
                    @click="router.push(`/app/reports/${item.reportId}`)"
                  >
                    查看报告
                  </el-button>
                  <el-button
                    v-if="item.status !== 'IN_PROGRESS'"
                    text
                    type="danger"
                    @click="handleDeleteInterview(item)"
                  >
                    删除
                  </el-button>
                </div>
              </article>
            </div>

            <div v-if="interviewsTotal > size" class="pagination">
              <el-pagination
                background
                layout="prev, pager, next, total"
                :current-page="interviewsPage"
                :page-size="size"
                :total="interviewsTotal"
                @current-change="loadInterviews"
              />
            </div>
          </template>
        </el-tab-pane>

        <el-tab-pane name="applications">
          <template #label>
            <span class="tab-label">投递记录</span>
          </template>

          <div v-if="applicationsLoading" class="skeleton-list">
            <div v-for="n in 3" :key="n" class="skeleton-row"></div>
          </div>

          <div v-else-if="applicationsError" class="tab-error">
            <el-icon :size="30"><WarningFilled /></el-icon>
            <p>加载失败，请检查网络</p>
            <el-button type="primary" plain @click="loadApplications()">重试</el-button>
          </div>

          <div v-else-if="!applications.length" class="empty-wrap">
            <EmptyState
              title="还没有投递记录"
              description="去职位广场看看，找到适合的岗位投出第一份简历。"
              action-text="去职位广场"
              :icon="Suitcase"
              @action="router.push('/app/jobs')"
            />
          </div>

          <template v-else>
            <div class="record-list">
              <article v-for="item in applications" :key="item.id" class="record-row">
                <div class="record-main">
                  <div class="record-title-line">
                    <strong>{{ item.job?.title || '职位' }}</strong>
                    <StatusTag :value="item.status" :map="APPLICATION_STATUS" />
                  </div>
                  <div class="record-meta">
                    <span>{{ item.job?.company?.name || '—' }}</span>
                    <span>投递于 {{ fromNow(item.createdAt) }}</span>
                    <span v-if="item.matchScore != null">匹配分 {{ item.matchScore }}</span>
                  </div>
                </div>
                <div class="record-side">
                  <el-button
                    v-if="canWithdraw(item)"
                    text
                    type="danger"
                    @click="handleWithdraw(item)"
                  >
                    撤回投递
                  </el-button>
                </div>
              </article>
            </div>

            <div v-if="applicationsTotal > size" class="pagination">
              <el-pagination
                background
                layout="prev, pager, next, total"
                :current-page="applicationsPage"
                :page-size="size"
                :total="applicationsTotal"
                @current-change="loadApplications"
              />
            </div>
          </template>
        </el-tab-pane>

        <el-tab-pane name="invitations">
          <template #label>
            <span class="tab-label">邀约收件箱</span>
            <el-badge
              v-if="notificationStore.invitation"
              :value="notificationStore.invitation"
              :max="99"
              class="tab-badge"
            />
          </template>

          <div v-if="invitationsLoading" class="skeleton-list">
            <div v-for="n in 3" :key="n" class="skeleton-row"></div>
          </div>

          <div v-else-if="invitationsError" class="tab-error">
            <el-icon :size="30"><WarningFilled /></el-icon>
            <p>加载失败，请检查网络</p>
            <el-button type="primary" plain @click="loadInvitations()">重试</el-button>
          </div>

          <div v-else-if="!invitations.length" class="empty-wrap">
            <EmptyState
              title="暂无邀约"
              description="投递后如果招聘方感兴趣，会在这里向你发出邀约。"
              :icon="Message"
            />
          </div>

          <template v-else>
            <div class="record-list">
              <article v-for="item in invitations" :key="item.id" class="record-row">
                <div class="record-main">
                  <div class="record-title-line">
                    <strong>
                      {{ item.company?.name || '企业' }} · {{ item.job?.title || '职位' }}
                    </strong>
                    <StatusTag :value="item.status" :map="INVITATION_STATUS" />
                  </div>
                  <p v-if="item.message" class="invite-message">{{ item.message }}</p>
                  <div class="record-meta">
                    <span>期望时间 {{ formatDateTime(item.expectedTime) }}</span>
                    <span v-if="item.status === 'PENDING'">
                      剩余 {{ remainingTime(item.expiresAt) }}
                    </span>
                    <span>{{ fromNow(item.createdAt) }}</span>
                  </div>
                </div>
                <div v-if="canRespond(item)" class="record-side">
                  <el-button text type="primary" @click="handleAccept(item)">接受</el-button>
                  <el-button text type="danger" @click="handleReject(item)">拒绝</el-button>
                </div>
              </article>
            </div>

            <div v-if="invitationsTotal > size" class="pagination">
              <el-pagination
                background
                layout="prev, pager, next, total"
                :current-page="invitationsPage"
                :page-size="size"
                :total="invitationsTotal"
                @current-change="loadInvitations"
              />
            </div>
          </template>
        </el-tab-pane>
      </el-tabs>
    </section>
  </div>
</template>

<script setup>
import { onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Message,
  Microphone,
  Suitcase,
  WarningFilled,
} from '@element-plus/icons-vue'
import { deleteInterview, listInterviews } from '@/api/interview'
import { listApplications, withdrawApplication } from '@/api/application'
import {
  acceptInvitation,
  listInvitations,
  rejectInvitation,
} from '@/api/invitation'
import { useNotificationStore } from '@/stores/notification'
import {
  APPLICATION_STATUS,
  DIFFICULTY,
  INTERVIEW_TYPE,
  INVITATION_STATUS,
  SESSION_STATUS,
  enumLabel,
} from '@/utils/enums'
import { formatDateTime, fromNow, remainingTime } from '@/utils/format'
import EmptyState from '@/components/EmptyState.vue'
import PageHeader from '@/components/PageHeader.vue'
import StatusTag from '@/components/StatusTag.vue'

const route = useRoute()
const router = useRouter()
const notificationStore = useNotificationStore()

const validTabs = ['interviews', 'applications', 'invitations']
const activeTab = ref(
  validTabs.includes(route.query.tab) ? route.query.tab : 'interviews',
)
const size = 10

const interviews = ref([])
const interviewsLoading = ref(false)
const interviewsError = ref(false)
const interviewsPage = ref(1)
const interviewsTotal = ref(0)

const applications = ref([])
const applicationsLoading = ref(false)
const applicationsError = ref(false)
const applicationsPage = ref(1)
const applicationsTotal = ref(0)

const invitations = ref([])
const invitationsLoading = ref(false)
const invitationsError = ref(false)
const invitationsPage = ref(1)
const invitationsTotal = ref(0)

function canWithdraw(item) {
  return item.status === 'SUBMITTED' || item.status === 'VIEWED'
}

function canRespond(item) {
  if (item.status !== 'PENDING' || !item.expiresAt) return false
  return new Date(item.expiresAt).getTime() > Date.now()
}

async function loadInterviews(page = interviewsPage.value) {
  interviewsLoading.value = true
  interviewsError.value = false
  interviewsPage.value = page
  try {
    const data = await listInterviews({ page, size })
    interviews.value = data?.list || []
    interviewsTotal.value = Number(data?.total) || 0
  } catch {
    interviewsError.value = true
    interviews.value = []
    interviewsTotal.value = 0
  } finally {
    interviewsLoading.value = false
  }
}

async function loadApplications(page = applicationsPage.value) {
  applicationsLoading.value = true
  applicationsError.value = false
  applicationsPage.value = page
  try {
    const data = await listApplications({ page, size })
    applications.value = data?.list || []
    applicationsTotal.value = Number(data?.total) || 0
  } catch {
    applicationsError.value = true
    applications.value = []
    applicationsTotal.value = 0
  } finally {
    applicationsLoading.value = false
  }
}

async function loadInvitations(page = invitationsPage.value) {
  invitationsLoading.value = true
  invitationsError.value = false
  invitationsPage.value = page
  try {
    const data = await listInvitations({ page, size })
    invitations.value = data?.list || []
    invitationsTotal.value = Number(data?.total) || 0
  } catch {
    invitationsError.value = true
    invitations.value = []
    invitationsTotal.value = 0
  } finally {
    invitationsLoading.value = false
  }
}

function handleTabChange(name) {
  if (name === 'interviews') loadInterviews(1)
  else if (name === 'applications') loadApplications(1)
  else if (name === 'invitations') loadInvitations(1)
}

async function handleDeleteInterview(item) {
  try {
    await ElMessageBox.confirm(
      `确定删除「${item.jobTitle || '这场面试'}」的面试记录吗？删除后报告也会隐藏。`,
      '删除面试记录',
      { type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消' },
    )
  } catch {
    return
  }

  await deleteInterview(item.id)
  ElMessage.success('已删除面试记录')
  await loadInterviews()
}

async function handleWithdraw(item) {
  try {
    await ElMessageBox.confirm(
      `确定撤回投递「${item.job?.title || '该职位'}」吗？撤回后可以再次投递。`,
      '撤回投递',
      { type: 'warning', confirmButtonText: '撤回', cancelButtonText: '取消' },
    )
  } catch {
    return
  }

  await withdrawApplication(item.id)
  ElMessage.success('已撤回投递')
  await loadApplications()
}

async function handleAccept(item) {
  try {
    await ElMessageBox.confirm(
      `接受后，招聘方可能根据你的隐私设置看到联系方式。确定接受「${item.company?.name || '该企业'}」的邀约吗？`,
      '接受邀约',
      { type: 'info', confirmButtonText: '接受', cancelButtonText: '取消' },
    )
  } catch {
    return
  }

  await acceptInvitation(item.id)
  ElMessage.success('已接受邀约')
  await loadInvitations()
  notificationStore.fetchUnread()
}

async function handleReject(item) {
  let reason = ''
  try {
    const result = await ElMessageBox.prompt(
      '可选填写拒绝原因（最多 200 字）',
      '拒绝邀约',
      {
        inputPlaceholder: '可选',
        inputValidator: (value) => !value || value.length <= 200,
        confirmButtonText: '拒绝',
        cancelButtonText: '取消',
        type: 'warning',
      },
    )
    reason = result.value || ''
  } catch {
    return
  }

  await rejectInvitation(item.id, reason)
  ElMessage.success('已拒绝邀约')
  await loadInvitations()
  notificationStore.fetchUnread()
}

watch(
  () => route.query.tab,
  (tab) => {
    if (validTabs.includes(tab) && tab !== activeTab.value) {
      activeTab.value = tab
      handleTabChange(tab)
    }
  },
)

onMounted(() => {
  handleTabChange(activeTab.value)
  notificationStore.fetchUnread()
})
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;

.records-card {
  padding: 18px 22px 22px;
}

.tab-label {
  font-size: 14px;
}

.tab-badge {
  margin-left: 6px;

  :deep(.el-badge__content) {
    border: none;
  }
}

.record-list {
  padding-top: 4px;
}

.record-row {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 20px;
  padding: 16px 6px;
  border-bottom: 1px solid $border-light;

  &:last-child {
    border-bottom: none;
  }

  &:hover {
    background: $border-light;
    border-radius: 8px;
  }
}

.record-main {
  min-width: 0;
  flex: 1;
}

.record-title-line {
  display: flex;
  align-items: center;
  gap: 10px;

  strong {
    overflow: hidden;
    color: $text-primary;
    font-size: 14px;
    font-weight: 600;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
}

.record-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-top: 7px;
  color: $text-secondary;
  font-size: 12px;

  .score {
    color: $primary;
    font-weight: 600;
  }
}

.record-side {
  display: flex;
  flex-shrink: 0;
  align-items: center;
  gap: 2px;
}

.invite-message {
  margin-top: 7px;
  color: $text-regular;
  font-size: 12px;
  line-height: 1.6;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

.empty-wrap {
  padding: 10px;
}

.tab-error {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  padding: 52px 20px;
  color: $text-secondary;
  font-size: 13px;
}

.skeleton-list {
  padding-top: 6px;
}

.skeleton-row {
  height: 64px;
  margin-bottom: 10px;
  background: linear-gradient(90deg, #f1f5f9 25%, #e2e8f0 37%, #f1f5f9 63%);
  background-size: 400% 100%;
  border-radius: 8px;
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
</style>