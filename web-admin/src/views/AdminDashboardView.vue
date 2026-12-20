<template>
  <div class="page">
    <PageHeader
      title="主页"
      :subtitle="userStore.isAdmin ? '平台运营概览' : '招聘工作台概览'"
    />

    <div v-if="loading" class="stats-grid">
      <div v-for="n in 5" :key="n" class="stat-card skeleton"></div>
    </div>

    <section v-else-if="error" class="error-card card">
      <el-icon :size="32"><WarningFilled /></el-icon>
      <h3>数据加载失败</h3>
      <el-button type="primary" @click="load">重试</el-button>
    </section>

    <template v-else-if="data">
      <section class="stats-grid">
        <article v-for="item in stats" :key="item.key" class="stat-card card">
          <span class="stat-label">{{ item.label }}</span>
          <strong class="stat-value">{{ data[item.key] ?? 0 }}</strong>
          <span class="stat-foot">{{ item.foot }}</span>
        </article>
      </section>

      <section class="quick-grid">
        <router-link
          v-for="item in quickLinks"
          :key="item.path"
          :to="item.path"
          class="quick-card card"
        >
          <span class="quick-icon"><el-icon><component :is="item.icon" /></el-icon></span>
          <span class="quick-copy">
            <strong>{{ item.title }}</strong>
            <small>{{ item.desc }}</small>
          </span>
          <el-icon class="quick-arrow"><ArrowRight /></el-icon>
        </router-link>
      </section>

      <section class="hint-card card">
        <h3>{{ userStore.isAdmin ? '平台管理提示' : '招聘方提示' }}</h3>
        <p v-if="userStore.isAdmin">
          企业审核、账户封禁与角色调整都会写入审计日志；敏感访问日志可在「审计日志」中按类型筛选。
        </p>
        <p v-else>
          人才库仅展示简历公开且解析成功的求职者；匹配分为规则匹配，不是 AI 评分。
        </p>
      </section>
    </template>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import {
  ArrowRight,
  Document,
  Message,
  OfficeBuilding,
  Suitcase,
  User,
  UserFilled,
  WarningFilled,
} from '@element-plus/icons-vue'
import { getAdminDashboard } from '@/api/dashboard'
import { useAdminUserStore } from '@/stores/user'
import PageHeader from '@/components/PageHeader.vue'

const userStore = useAdminUserStore()

const loading = ref(true)
const error = ref(false)
const data = ref(null)

const stats = [
  { key: 'candidateCount', label: '候选人总数', foot: '人才库中公开且解析成功的简历' },
  { key: 'onlineJobCount', label: '在招职位', foot: '当前状态为 ONLINE 的职位' },
  { key: 'applicationCount', label: '投递数', foot: '收到的全部投递' },
  { key: 'invitationCount', label: '邀约数', foot: '已发起的全部邀约' },
  { key: 'acceptedInvitationCount', label: '已接受邀约', foot: '求职者已接受的邀约' },
]

const recruiterLinks = [
  { path: '/admin/jobs', title: '职位管理', desc: '发布、编辑与上下架职位', icon: Suitcase },
  { path: '/admin/talent', title: '人才库', desc: '筛选候选人并查看详情', icon: User },
  { path: '/admin/invitations', title: '邀约管理', desc: '查看和撤销邀约', icon: Message },
  { path: '/admin/company', title: '企业资料', desc: '维护企业信息', icon: OfficeBuilding },
]

const adminLinks = [
  { path: '/admin/users', title: '账户管理', desc: '封禁、角色与重置密码', icon: UserFilled },
  { path: '/admin/companies', title: '企业审核', desc: '审核招聘方企业', icon: OfficeBuilding },
  { path: '/admin/audit', title: '审计日志', desc: '登录 / 操作 / 敏感访问', icon: Document },
]

const quickLinks = computed(() => (userStore.isAdmin ? adminLinks : recruiterLinks))

async function load() {
  loading.value = true
  error.value = false
  try {
    data.value = await getAdminDashboard()
  } catch {
    error.value = true
    data.value = null
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;

.stats-grid {
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  gap: 14px;
}

.stat-card {
  display: flex;
  flex-direction: column;
  padding: 18px;
}

.stat-label {
  color: $text-secondary;
  font-size: 12px;
}

.stat-value {
  margin: 10px 0 6px;
  color: $text-primary;
  font-size: 34px;
  font-weight: 650;
  letter-spacing: -0.04em;
}

.stat-foot {
  color: $text-placeholder;
  font-size: 10px;
  line-height: 1.5;
}

.quick-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 14px;
  margin-top: 18px;
}

.quick-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px 18px;
  transition: transform 0.15s ease, box-shadow 0.15s ease;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 10px 24px rgba(15, 23, 42, 0.08);
  }
}

.quick-icon {
  display: grid;
  place-items: center;
  flex: none;
  width: 40px;
  height: 40px;
  color: $primary;
  font-size: 19px;
  background: $primary-light;
  border-radius: 11px;
}

.quick-copy {
  display: flex;
  min-width: 0;
  flex-direction: column;

  strong {
    font-size: 13px;
  }

  small {
    margin-top: 3px;
    color: $text-secondary;
    font-size: 11px;
  }
}

.quick-arrow {
  margin-left: auto;
  color: $text-placeholder;
}

.hint-card {
  margin-top: 18px;
  padding: 18px 20px;

  h3 {
    font-size: 14px;
  }

  p {
    margin-top: 7px;
    color: $text-secondary;
    font-size: 12px;
    line-height: 1.7;
  }
}

.skeleton {
  height: 110px;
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
  padding: 60px;
  color: $text-secondary;
}
</style>