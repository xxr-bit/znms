<template>
  <div class="admin-shell">
    <aside class="admin-sidebar">
      <router-link to="/admin/dashboard" class="brand">
        <span class="brand-mark">智</span>
        <span class="brand-text">
          <strong>智面</strong>
          <small>管理端</small>
        </span>
      </router-link>

      <el-menu :default-active="activeMenu" router class="admin-menu">
        <el-menu-item v-for="item in menus" :key="item.path" :index="item.path">
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.label }}</span>
        </el-menu-item>
      </el-menu>

      <div class="sidebar-footer">
        <span class="role-tag">{{ roleLabel }}</span>
        <p class="sidebar-version">智面 Admin v1.0</p>
      </div>
    </aside>

    <div class="admin-main">
      <header class="admin-topbar">
        <div class="topbar-left">
          <h1>{{ pageTitle }}</h1>
          <el-tag v-if="company" size="small" effect="plain" type="info">
            {{ company.name }}
          </el-tag>
        </div>

        <div class="topbar-right">
          <el-tag size="small" :type="roleTagType" effect="light">{{ roleLabel }}</el-tag>
          <el-dropdown trigger="click" @command="handleCommand">
            <button class="user-chip" type="button">
              <span class="avatar">{{ userStore.avatarChar }}</span>
              <span class="user-name">{{ userStore.displayName }}</span>
              <el-icon class="chevron"><ArrowDown /></el-icon>
            </button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>

      <main class="admin-content">
        <el-alert
          v-if="restricted"
          :title="companyAlertTitle"
          :description="companyAlertDescription"
          type="warning"
          :closable="false"
          show-icon
          class="company-alert"
        />
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  ArrowDown,
  Document,
  HomeFilled,
  Message,
  OfficeBuilding,
  Suitcase,
  User,
  UserFilled,
} from '@element-plus/icons-vue'
import { getAdminCompany } from '@/api/company'
import { useAdminUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useAdminUserStore()

const company = ref(null)

const recruiterMenus = [
  { path: '/admin/dashboard', label: '主页', icon: HomeFilled },
  { path: '/admin/company', label: '企业资料', icon: OfficeBuilding },
  { path: '/admin/jobs', label: '职位管理', icon: Suitcase },
  { path: '/admin/talent', label: '人才库', icon: User },
  { path: '/admin/invitations', label: '邀约管理', icon: Message },
]

const adminMenus = [
  { path: '/admin/dashboard', label: '主页', icon: HomeFilled },
  { path: '/admin/users', label: '账户管理', icon: UserFilled },
  { path: '/admin/companies', label: '企业审核', icon: OfficeBuilding },
  { path: '/admin/audit', label: '审计日志', icon: Document },
]

const pageTitle = computed(() => route.meta.title || '管理端')
const roleLabel = computed(() => (userStore.isAdmin ? '平台超管' : '招聘方'))
const roleTagType = computed(() => (userStore.isAdmin ? 'danger' : 'primary'))

const restricted = computed(
  () =>
    userStore.isRecruiter &&
    company.value &&
    company.value.auditStatus !== 'APPROVED',
)

const companyAlertTitle = computed(() => {
  if (!company.value) return ''
  return company.value.auditStatus === 'REJECTED'
    ? '企业审核未通过'
    : '企业审核中'
})

const companyAlertDescription = computed(() => {
  if (!company.value) return ''
  if (company.value.auditStatus === 'REJECTED') {
    return `当前仅可查看企业资料；驳回原因：${company.value.auditRemark || '—'}`
  }
  return '当前仅可查看企业资料，审核通过后开放职位、人才库与邀约功能。'
})

const menus = computed(() => {
  if (restricted.value) return [recruiterMenus[1]]
  return userStore.isAdmin ? adminMenus : recruiterMenus
})

const activeMenu = computed(() => {
  if (route.path.startsWith('/admin/talent')) return '/admin/talent'
  return route.path
})

async function loadCompany() {
  if (!userStore.isRecruiter) return
  try {
    company.value = await getAdminCompany()
    if (
      company.value &&
      company.value.auditStatus !== 'APPROVED' &&
      route.path !== '/admin/company'
    ) {
      await router.replace('/admin/company')
    }
  } catch {
    company.value = null
  }
}

async function handleCommand(command) {
  if (command !== 'logout') return
  await userStore.logout()
  ElMessage.success('已退出登录')
  router.replace('/admin/login')
}

onMounted(async () => {
  if (userStore.token && !userStore.user) {
    try {
      await userStore.fetchMe()
    } catch {
      // 401 已由请求层统一跳转
    }
  }
  await loadCompany()
})
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;

.admin-shell {
  min-width: 1280px;
  min-height: 100vh;
  background: $bg-page;
}

.admin-sidebar {
  position: fixed;
  inset: 0 auto 0 0;
  z-index: 20;
  display: flex;
  flex-direction: column;
  width: $sidebar-width;
  padding: 20px 12px 16px;
  background: #fff;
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

.admin-menu {
  flex: 1;
  border-right: none;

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

.sidebar-footer {
  padding: 14px 6px 0;
  border-top: 1px solid $border-light;
  text-align: center;
}

.role-tag {
  color: $primary;
  font-size: 11px;
  font-weight: 600;
}

.sidebar-version {
  margin-top: 8px;
  color: $text-placeholder;
  font-size: 11px;
}

.admin-main {
  min-height: 100vh;
  margin-left: $sidebar-width;
}

.admin-topbar {
  position: sticky;
  top: 0;
  z-index: 10;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 64px;
  padding: 0 32px;
  background: rgba(255, 255, 255, 0.94);
  border-bottom: 1px solid $border;
  backdrop-filter: blur(8px);

  h1 {
    font-size: 18px;
    font-weight: 600;
  }
}

.topbar-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.topbar-right {
  display: flex;
  align-items: center;
  gap: 14px;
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
  max-width: 120px;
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

.admin-content {
  padding: 24px 32px 48px;
}

.company-alert {
  max-width: $content-max;
  margin: 0 auto 16px;
}
</style>