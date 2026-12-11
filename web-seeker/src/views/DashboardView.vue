<template>
  <div class="page dashboard">
    <section class="welcome card">
      <div class="welcome-copy">
        <span class="welcome-kicker">DASHBOARD</span>
        <h1>你好，{{ userStore.displayName }}</h1>
        <p>今天也来练一场面试吧。你的简历与评估报告默认不公开，是否授权由你决定。</p>
      </div>
      <router-link to="/app/interviews/new" class="welcome-cta">
        <el-icon><Microphone /></el-icon>
        开始模拟面试
      </router-link>
    </section>

    <div v-if="loading" class="loading-block">
      <div class="skeleton-card card"></div>
      <div class="skeleton-grid">
        <div class="skeleton-card card"></div>
        <div class="skeleton-card card"></div>
        <div class="skeleton-card card"></div>
      </div>
    </div>

    <template v-else-if="data">
      <section class="stats-grid">
        <article class="stat-card card">
          <div class="stat-head">
            <span>今日模拟面试</span>
            <el-icon><Microphone /></el-icon>
          </div>
          <div class="stat-value">
            {{ data.quota.interviewUsed }}
            <small>/ {{ data.quota.interviewLimit }} 次</small>
          </div>
          <el-progress
            :percentage="quotaPercent(data.quota.interviewUsed, data.quota.interviewLimit)"
            :show-text="false"
            :stroke-width="6"
            color="#4f46e5"
          />
          <p class="stat-foot">每日 00:00 重置</p>
        </article>

        <article class="stat-card card">
          <div class="stat-head">
            <span>今日简历解析</span>
            <el-icon><Document /></el-icon>
          </div>
          <div class="stat-value">
            {{ data.quota.parseUsed }}
            <small>/ {{ data.quota.parseLimit }} 次</small>
          </div>
          <el-progress
            :percentage="quotaPercent(data.quota.parseUsed, data.quota.parseLimit)"
            :show-text="false"
            :stroke-width="6"
            color="#8b5cf6"
          />
          <p class="stat-foot">上传成功后立即扣减</p>
        </article>

        <article class="stat-card card">
          <div class="stat-head">
            <span>待回应邀约</span>
            <el-icon><Message /></el-icon>
          </div>
          <div class="stat-value">
            {{ data.unreadInvitations }}
            <small>条</small>
          </div>
          <router-link
            class="stat-link"
            :to="{ path: '/app/records', query: { tab: 'invitations' } }"
          >
            去查看
            <el-icon><ArrowRight /></el-icon>
          </router-link>
          <p class="stat-foot">接受后按隐私设置展示联系方式</p>
        </article>

        <article class="stat-card card">
          <div class="stat-head">
            <span>未读通知</span>
            <el-icon><Bell /></el-icon>
          </div>
          <div class="stat-value">
            {{ data.unreadNotifications }}
            <small>条</small>
          </div>
          <p class="stat-foot">点击顶栏铃铛查看最近通知</p>
        </article>
      </section>

      <section class="quick-grid">
        <router-link to="/app/resumes" class="quick-card card">
          <span class="quick-icon"><el-icon><Document /></el-icon></span>
          <span class="quick-copy">
            <strong>上传简历</strong>
            <small>解析成结构化信息</small>
          </span>
          <el-icon class="quick-arrow"><ArrowRight /></el-icon>
        </router-link>

        <router-link to="/app/interviews/new" class="quick-card card">
          <span class="quick-icon"><el-icon><Microphone /></el-icon></span>
          <span class="quick-copy">
            <strong>开始模拟面试</strong>
            <small>技术面 / HR 面 / 综合面</small>
          </span>
          <el-icon class="quick-arrow"><ArrowRight /></el-icon>
        </router-link>

        <router-link
          :to="{ path: '/app/records', query: { tab: 'interviews' } }"
          class="quick-card card"
        >
          <span class="quick-icon"><el-icon><DataAnalysis /></el-icon></span>
          <span class="quick-copy">
            <strong>查看报告</strong>
            <small>五维评分与逐题点评</small>
          </span>
          <el-icon class="quick-arrow"><ArrowRight /></el-icon>
        </router-link>
      </section>

      <div class="dashboard-columns">
        <section class="recent card">
          <header class="section-head">
            <div>
              <h2>最近面试</h2>
              <p>最近 3 场模拟面试</p>
            </div>
            <router-link :to="{ path: '/app/records', query: { tab: 'interviews' } }">
              查看全部
            </router-link>
          </header>

          <div v-if="!recentInterviews.length" class="recent-empty">
            <EmptyState
              title="还没有面试记录"
              description="先从一次模拟面试开始，看看 AI 面试官会问什么。"
              action-text="开始模拟面试"
              :icon="Microphone"
              @action="$router.push('/app/interviews/new')"
            />
          </div>

          <button
            v-for="item in recentInterviews"
            :key="item.id"
            type="button"
            class="interview-row"
            @click="openInterview(item)"
          >
            <span class="interview-main">
              <strong>{{ item.jobTitle || '模拟面试' }}</strong>
              <small>{{ fromNow(item.startedAt) }}</small>
            </span>
            <span class="interview-side">
              <span v-if="item.overallScore != null" class="score">
                {{ item.overallScore }}
                <small>分</small>
              </span>
              <StatusTag :value="item.status" :map="SESSION_STATUS" />
            </span>
          </button>
        </section>

        <aside class="side-column">
          <section v-if="!data.hasResume" class="empty-card card">
            <span class="empty-icon"><el-icon><DocumentAdd /></el-icon></span>
            <h3>还没有简历</h3>
            <p>还没有简历，先上传一份开始吧。</p>
            <router-link to="/app/resumes" class="side-cta">上传简历</router-link>
          </section>

          <section v-if="data.unreadInvitations" class="invite-card card">
            <div class="invite-head">
              <span class="invite-icon"><el-icon><BellFilled /></el-icon></span>
              <div>
                <h3>你有 {{ data.unreadInvitations }} 条新邀约</h3>
                <p>招聘方正在等你回应，接受后可进一步沟通。</p>
              </div>
            </div>
            <router-link
              :to="{ path: '/app/records', query: { tab: 'invitations' } }"
              class="invite-link"
            >
              去查看邀约
              <el-icon><ArrowRight /></el-icon>
            </router-link>
          </section>

          <section class="tip-card card">
            <span class="tip-kicker">小提示</span>
            <h3>报告默认不对招聘方开放</h3>
            <p>只有你在报告页逐份授权后，企业才能看到摘要。随时可以撤销。</p>
            <router-link to="/app/settings">管理隐私设置</router-link>
          </section>
        </aside>
      </div>
    </template>

    <section v-else class="error-card card">
      <el-icon :size="34"><WarningFilled /></el-icon>
      <h3>加载失败，请检查网络</h3>
      <el-button type="primary" @click="load">重试</el-button>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import {
  ArrowRight,
  Bell,
  BellFilled,
  DataAnalysis,
  Document,
  DocumentAdd,
  Message,
  Microphone,
  WarningFilled,
} from '@element-plus/icons-vue'
import { getDashboard } from '@/api/dashboard'
import { useUserStore } from '@/stores/user'
import { useNotificationStore } from '@/stores/notification'
import { SESSION_STATUS } from '@/utils/enums'
import { fromNow } from '@/utils/format'
import EmptyState from '@/components/EmptyState.vue'
import StatusTag from '@/components/StatusTag.vue'

const router = useRouter()
const userStore = useUserStore()
const notificationStore = useNotificationStore()

const loading = ref(true)
const data = ref(null)

const recentInterviews = computed(() => data.value?.recentInterviews || [])

function quotaPercent(used, limit) {
  if (!limit) return 0
  return Math.min(100, Math.round((used / limit) * 100))
}

function openInterview(item) {
  if (item.reportId) {
    router.push(`/app/reports/${item.reportId}`)
  } else if (item.status === 'IN_PROGRESS') {
    router.push(`/app/interviews/${item.id}`)
  } else {
    router.push({ path: '/app/records', query: { tab: 'interviews' } })
  }
}

async function load() {
  loading.value = true
  try {
    data.value = await getDashboard()
    notificationStore.fetchUnread()
  } catch {
    data.value = null
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;

.dashboard {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.welcome {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
  padding: 28px 30px;
  background:
    radial-gradient(circle at 88% 20%, rgba(139, 92, 246, 0.1), transparent 34%),
    #fff;
}

.welcome-kicker {
  color: $primary;
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 0.16em;
}

.welcome-copy h1 {
  margin-top: 8px;
  font-size: 27px;
  letter-spacing: -0.03em;
}

.welcome-copy p {
  margin-top: 8px;
  color: $text-secondary;
  font-size: 13px;
}

.welcome-cta {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  flex-shrink: 0;
  height: 44px;
  padding: 0 20px;
  color: #fff;
  font-size: 14px;
  font-weight: 600;
  background: $primary;
  border-radius: $radius-btn;
  box-shadow: $shadow-primary;

  &:hover {
    background: $primary-dark;
  }
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.stat-card {
  padding: 20px;
}

.stat-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  color: $text-secondary;
  font-size: 13px;

  .el-icon {
    color: $text-placeholder;
    font-size: 18px;
  }
}

.stat-value {
  margin: 14px 0 12px;
  color: $text-primary;
  font-size: 30px;
  font-weight: 650;
  letter-spacing: -0.03em;

  small {
    color: $text-secondary;
    font-size: 13px;
    font-weight: 400;
  }
}

.stat-foot {
  margin-top: 10px;
  color: $text-placeholder;
  font-size: 11px;
}

.stat-link {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  margin-top: 2px;
  color: $primary;
  font-size: 13px;
  font-weight: 600;
}

.quick-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}

.quick-card {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 18px 20px;
  transition: transform 0.15s ease, box-shadow 0.15s ease;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 10px 24px rgba(15, 23, 42, 0.08);
  }
}

.quick-icon {
  display: grid;
  place-items: center;
  width: 42px;
  height: 42px;
  color: $primary;
  font-size: 20px;
  background: $primary-light;
  border-radius: 12px;
}

.quick-copy {
  display: flex;
  min-width: 0;
  flex-direction: column;

  strong {
    font-size: 14px;
  }

  small {
    margin-top: 3px;
    color: $text-secondary;
    font-size: 12px;
  }
}

.quick-arrow {
  margin-left: auto;
  color: $text-placeholder;
}

.dashboard-columns {
  display: grid;
  grid-template-columns: 1.55fr 0.85fr;
  gap: 20px;
  align-items: start;
}

.recent {
  padding: 22px;
}

.section-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  padding-bottom: 14px;
  border-bottom: 1px solid $border-light;

  h2 {
    font-size: 17px;
  }

  p {
    margin-top: 4px;
    color: $text-secondary;
    font-size: 12px;
  }

  a {
    color: $primary;
    font-size: 12px;
    font-weight: 600;
  }
}

.recent-empty {
  padding: 6px 0;
}

.interview-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  width: 100%;
  padding: 15px 8px;
  text-align: left;
  background: transparent;
  border: none;
  border-bottom: 1px solid $border-light;
  cursor: pointer;

  &:last-child {
    border-bottom: none;
  }

  &:hover {
    background: $border-light;
    border-radius: 8px;
  }
}

.interview-main {
  display: flex;
  min-width: 0;
  flex-direction: column;

  strong {
    overflow: hidden;
    font-size: 14px;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  small {
    margin-top: 4px;
    color: $text-secondary;
    font-size: 12px;
  }
}

.interview-side {
  display: flex;
  flex-shrink: 0;
  align-items: center;
  gap: 12px;
}

.score {
  color: $primary;
  font-size: 20px;
  font-weight: 650;

  small {
    color: $text-secondary;
    font-size: 11px;
    font-weight: 400;
  }
}

.side-column {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.empty-card,
.invite-card,
.tip-card {
  padding: 20px;
}

.empty-card {
  text-align: center;

  h3 {
    margin-top: 12px;
    font-size: 15px;
  }

  p {
    margin: 7px 0 16px;
    color: $text-secondary;
    font-size: 12px;
  }
}

.empty-icon {
  display: grid;
  place-items: center;
  width: 48px;
  height: 48px;
  margin: 0 auto;
  color: $primary;
  font-size: 22px;
  background: $primary-light;
  border-radius: 14px;
}

.side-cta {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  height: 36px;
  padding: 0 16px;
  color: #fff;
  font-size: 13px;
  font-weight: 600;
  background: $primary;
  border-radius: $radius-btn;
}

.invite-card {
  background: linear-gradient(135deg, #eef2ff, #f5f3ff);
  border-color: #e0e7ff;
}

.invite-head {
  display: flex;
  gap: 12px;
}

.invite-icon {
  display: grid;
  place-items: center;
  flex: none;
  width: 38px;
  height: 38px;
  color: $primary;
  font-size: 18px;
  background: #fff;
  border-radius: 10px;
}

.invite-head h3 {
  font-size: 14px;
}

.invite-head p {
  margin-top: 5px;
  color: $text-secondary;
  font-size: 12px;
  line-height: 1.6;
}

.invite-link {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  margin-top: 14px;
  color: $primary;
  font-size: 13px;
  font-weight: 600;
}

.tip-kicker {
  color: $text-placeholder;
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 0.12em;
}

.tip-card h3 {
  margin-top: 8px;
  font-size: 14px;
}

.tip-card p {
  margin: 8px 0 14px;
  color: $text-secondary;
  font-size: 12px;
  line-height: 1.7;
}

.tip-card a {
  color: $primary;
  font-size: 12px;
  font-weight: 600;
}

.loading-block {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.skeleton-card {
  height: 120px;
  background: linear-gradient(90deg, #f1f5f9 25%, #e2e8f0 37%, #f1f5f9 63%);
  background-size: 400% 100%;
  animation: shimmer 1.4s ease infinite;
}

.skeleton-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;

  .skeleton-card {
    height: 160px;
  }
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
  gap: 14px;
  padding: 60px;
  color: $text-secondary;

  h3 {
    color: $text-primary;
    font-size: 16px;
  }
}
</style>