<template>
  <div class="app-shell">
    <aside class="app-sidebar">
      <router-link to="/app/dashboard" class="brand">
        <span class="brand-mark">智</span>
        <span class="brand-text">
          <strong>智面</strong>
          <small>求职者端</small>
        </span>
      </router-link>

      <el-menu :default-active="activeMenu" router class="app-menu">
        <el-menu-item v-for="item in menus" :key="item.path" :index="item.path">
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.label }}</span>
          <el-badge
            v-if="item.path === '/app/records' && notificationStore.invitation"
            :value="notificationStore.invitation"
            :max="99"
            class="menu-badge"
          />
        </el-menu-item>
      </el-menu>

      <div class="sidebar-footer">
        <router-link to="/app/interviews/new" class="sidebar-tip">
          <el-icon><Microphone /></el-icon>
          <span>来一场 AI 模拟面试</span>
        </router-link>
        <p class="sidebar-version">智面 v1.0</p>
      </div>
    </aside>

    <div class="app-main">
      <header class="app-topbar">
        <h1 class="topbar-title">{{ pageTitle }}</h1>

        <div class="topbar-actions">
          <el-popover
            v-model:visible="panelVisible"
            placement="bottom-end"
            :width="380"
            trigger="click"
            :teleported="false"
            popper-class="notification-panel"
            @show="loadNotifications"
          >
            <template #reference>
              <el-badge
                :value="notificationStore.notification"
                :max="99"
                :hidden="!notificationStore.notification"
                class="bell-badge"
              >
                <button class="icon-button" type="button" aria-label="通知">
                  <el-icon :size="19"><Bell /></el-icon>
                </button>
              </el-badge>
            </template>

            <div class="notify-panel">
              <div class="notify-head">
                <span>通知</span>
                <el-button
                  link
                  type="primary"
                  size="small"
                  :disabled="!notifications.length"
                  @click="handleMarkAll"
                >
                  全部标为已读
                </el-button>
              </div>

              <div v-if="notificationsLoading" class="notify-placeholder">加载中…</div>
              <div v-else-if="notificationsError" class="notify-placeholder">
                通知加载失败
                <el-button link type="primary" size="small" @click="loadNotifications">
                  重试
                </el-button>
              </div>
              <div v-else-if="!notifications.length" class="notify-placeholder">暂无通知</div>
              <div v-else class="notify-list">
                <button
                  v-for="item in notifications"
                  :key="item.id"
                  type="button"
                  class="notify-item"
                  :class="{ unread: !item.isRead }"
                  @click="handleNotificationClick(item)"
                >
                  <span class="notify-dot" :class="{ show: !item.isRead }"></span>
                  <span class="notify-body">
                    <span class="notify-title">{{ item.title }}</span>
                    <span v-if="item.content" class="notify-text">{{ item.content }}</span>
                    <span class="notify-time">{{ fromNow(item.createdAt) }}</span>
                  </span>
                </button>
              </div>
            </div>
          </el-popover>

          <el-dropdown trigger="click" @command="handleUserCommand">
            <button class="user-chip" type="button">
              <span class="avatar">{{ userStore.avatarChar }}</span>
              <span class="user-name">{{ userStore.displayName }}</span>
              <el-icon class="chevron"><ArrowDown /></el-icon>
            </button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="settings">设置</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>

      <main class="app-content">
        <router-view v-slot="{ Component }">
          <transition name="page-fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </main>
    </div>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  ArrowDown,
  Bell,
  Clock,
  DataAnalysis,
  Document,
  HomeFilled,
  Microphone,
  Setting,
  Suitcase,
} from '@element-plus/icons-vue'
import { listNotifications, markAllNotificationsRead, markNotificationRead } from '@/api/notification'
import { useUserStore } from '@/stores/user'
import { usePrivacyStore } from '@/stores/privacy'
import { useNotificationStore } from '@/stores/notification'
import { fromNow } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const privacyStore = usePrivacyStore()
const notificationStore = useNotificationStore()

const menus = [
  { path: '/app/dashboard', label: '工作台', icon: HomeFilled },
  { path: '/app/resumes', label: '简历中心', icon: Document },
  { path: '/app/jobs', label: '职位广场', icon: Suitcase },
  { path: '/app/match', label: '匹配分析', icon: DataAnalysis },
  { path: '/app/interviews/new', label: '模拟面试', icon: Microphone },
  { path: '/app/records', label: '记录中心', icon: Clock },
  { path: '/app/settings', label: '设置', icon: Setting },
]

const panelVisible = ref(false)
const notifications = ref([])
const notificationsLoading = ref(false)
const notificationsError = ref(false)
let unreadTimer = null

const pageTitle = computed(() => route.meta.title || '智面')

const activeMenu = computed(() => {
  const path = route.path
  if (path.startsWith('/app/interviews')) return '/app/interviews/new'
  if (path.startsWith('/app/reports')) return '/app/records'
  return path
})

async function loadNotifications() {
  notificationsLoading.value = true
  notificationsError.value = false
  try {
    const data = await listNotifications({ page: 1, size: 10 })
    notifications.value = data?.list || []
    await notificationStore.fetchUnread()
  } catch {
    notifications.value = []
    notificationsError.value = true
  } finally {
    notificationsLoading.value = false
  }
}

async function handleNotificationClick(item) {
  if (!item.isRead) {
    try {
      await markNotificationRead(item.id)
      item.isRead = true
      notificationStore.notification = Math.max(0, notificationStore.notification - 1)
    } catch {
      return
    }
  }

  panelVisible.value = false

  if (item.bizType === 'REPORT' && item.bizId) {
    router.push(`/app/reports/${item.bizId}`)
  } else if (item.bizType === 'INVITATION') {
    router.push({ path: '/app/records', query: { tab: 'invitations' } })
  }
}

async function handleMarkAll() {
  await markAllNotificationsRead()
  notifications.value = notifications.value.map((item) => ({ ...item, isRead: true }))
  notificationStore.clearNotification()
  ElMessage.success('已全部标为已读')
}

async function handleUserCommand(command) {
  if (command === 'settings') {
    router.push('/app/settings')
    return
  }

  if (command === 'logout') {
    await userStore.logout()
    privacyStore.reset()
    notificationStore.reset()
    ElMessage.success('已退出登录')
    router.replace('/login')
  }
}

onMounted(async () => {
  if (userStore.token && !userStore.user) {
    try {
      await userStore.fetchMe()
    } catch {
      // 401 已由请求层统一跳转
    }
  }

  notificationStore.fetchUnread()
  unreadTimer = window.setInterval(() => notificationStore.fetchUnread(), 60000)
})

onBeforeUnmount(() => {
  if (unreadTimer) {
    window.clearInterval(unreadTimer)
    unreadTimer = null
  }
})

watch(() => route.fullPath, () => {
  if (panelVisible.value) {
    loadNotifications()
  } else {
    notificationStore.fetchUnread()
  }
})
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;

.app-shell {
  min-width: 1280px;
  min-height: 100vh;
  background: $bg-page;
}

.app-sidebar {
  position: fixed;
  inset: 0 auto 0 0;
  z-index: 20;
  display: flex;
  flex-direction: column;
  width: $sidebar-width;
  padding: 20px 12px 16px;
  background: $bg-sidebar;
  border-right: 1px solid $border;
}

.brand {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 4px 10px 22px;
}

.brand-mark {
  display: grid;
  place-items: center;
  width: 38px;
  height: 38px;
  border-radius: 11px;
  color: #fff;
  font-size: 18px;
  font-weight: 700;
  background: linear-gradient(135deg, $primary, #8b5cf6);
  box-shadow: $shadow-primary;
}

.brand-text {
  display: flex;
  flex-direction: column;
  line-height: 1.2;

  strong {
    font-size: 18px;
    letter-spacing: 0.5px;
  }

  small {
    margin-top: 3px;
    color: $text-secondary;
    font-size: 12px;
  }
}

.app-menu {
  flex: 1;
  border-right: none;
  background: transparent;

  :deep(.el-menu-item) {
    height: 44px;
    margin: 4px 0;
    padding: 0 14px !important;
    border-radius: 8px;
    color: $text-regular;
    font-size: 14px;

    .el-icon {
      margin-right: 10px;
      font-size: 18px;
    }

    &:hover {
      background: $border-light;
      color: $text-primary;
    }

    &.is-active {
      background: $primary-light;
      color: $primary;
      font-weight: 600;
    }
  }
}

.menu-badge {
  margin-left: auto;

  :deep(.el-badge__content) {
    border: none;
  }
}

.sidebar-footer {
  padding: 12px 6px 0;
  border-top: 1px solid $border-light;
}

.sidebar-tip {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 12px;
  border-radius: 10px;
  color: $primary;
  font-size: 13px;
  background: $primary-light;

  &:hover {
    background: #e0e7ff;
  }
}

.sidebar-version {
  margin-top: 12px;
  color: $text-placeholder;
  font-size: 11px;
  text-align: center;
}

.app-main {
  min-height: 100vh;
  margin-left: $sidebar-width;
}

.app-topbar {
  position: sticky;
  top: 0;
  z-index: 10;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 64px;
  padding: 0 32px;
  background: rgba(255, 255, 255, 0.92);
  border-bottom: 1px solid $border;
  backdrop-filter: blur(8px);
}

.topbar-title {
  font-size: 18px;
  font-weight: 600;
}

.topbar-actions {
  display: flex;
  align-items: center;
  gap: 18px;
}

.icon-button {
  display: grid;
  place-items: center;
  width: 38px;
  height: 38px;
  padding: 0;
  color: $text-secondary;
  background: transparent;
  border: none;
  border-radius: 10px;
  cursor: pointer;

  &:hover {
    color: $text-primary;
    background: $border-light;
  }
}

.bell-badge {
  :deep(.el-badge__content) {
    border: none;
  }
}

.user-chip {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 4px 8px 4px 4px;
  background: transparent;
  border: 1px solid transparent;
  border-radius: 999px;
  cursor: pointer;

  &:hover {
    background: $border-light;
  }
}

.avatar {
  display: grid;
  place-items: center;
  width: 32px;
  height: 32px;
  border-radius: 50%;
  color: #fff;
  font-size: 13px;
  font-weight: 600;
  background: linear-gradient(135deg, $primary, #8b5cf6);
}

.user-name {
  max-width: 110px;
  overflow: hidden;
  color: $text-regular;
  font-size: 13px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.chevron {
  color: $text-placeholder;
  font-size: 12px;
}

.app-content {
  padding: 24px 32px 48px;
}

.notify-panel {
  margin: -6px -4px;
}

.notify-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 6px 8px 10px;
  border-bottom: 1px solid $border-light;
  font-weight: 600;
}

.notify-placeholder {
  padding: 28px 0;
  color: $text-placeholder;
  font-size: 13px;
  text-align: center;
}

.notify-list {
  max-height: 420px;
  padding-top: 4px;
  overflow-y: auto;
}

.notify-item {
  display: flex;
  gap: 10px;
  width: 100%;
  padding: 10px 8px;
  text-align: left;
  background: transparent;
  border: none;
  border-radius: 8px;
  cursor: pointer;

  &:hover {
    background: $border-light;
  }
}

.notify-dot {
  flex: none;
  width: 6px;
  height: 6px;
  margin-top: 7px;
  border-radius: 50%;
  background: transparent;

  &.show {
    background: $primary;
  }
}

.notify-body {
  display: flex;
  min-width: 0;
  flex-direction: column;
  gap: 3px;
}

.notify-title {
  color: $text-primary;
  font-size: 13px;
  font-weight: 500;
}

.notify-text {
  overflow: hidden;
  color: $text-secondary;
  font-size: 12px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.notify-time {
  color: $text-placeholder;
  font-size: 11px;
}

.page-fade-enter-active,
.page-fade-leave-active {
  transition: opacity 0.15s ease, transform 0.15s ease;
}

.page-fade-enter-from {
  opacity: 0;
  transform: translateY(4px);
}

.page-fade-leave-to {
  opacity: 0;
}
</style>