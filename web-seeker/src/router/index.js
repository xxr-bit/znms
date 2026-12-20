import { createRouter, createWebHistory } from 'vue-router'
import { getToken } from '@/utils/token'

const LandingView = () => import('@/views/LandingView.vue')
const LoginView = () => import('@/views/LoginView.vue')
const RegisterView = () => import('@/views/RegisterView.vue')
const AppLayout = () => import('@/layouts/AppLayout.vue')
const DashboardView = () => import('@/views/DashboardView.vue')
const ResumesView = () => import('@/views/ResumesView.vue')
const ResumeEditView = () => import('@/views/ResumeEditView.vue')
const JobsView = () => import('@/views/JobsView.vue')
const JobDetailView = () => import('@/views/JobDetailView.vue')
const MatchView = () => import('@/views/MatchView.vue')
const InterviewNewView = () => import('@/views/InterviewNewView.vue')
const InterviewChatView = () => import('@/views/InterviewChatView.vue')
const ReportView = () => import('@/views/ReportView.vue')
const RecordsView = () => import('@/views/RecordsView.vue')
const SettingsView = () => import('@/views/SettingsView.vue')

const routes = [
  {
    path: '/',
    name: 'landing',
    component: LandingView,
    meta: { title: '智面 · AI 模拟面试与求职平台' },
  },
  {
    path: '/login',
    name: 'login',
    component: LoginView,
    meta: { title: '登录', guestOnly: true },
  },
  {
    path: '/register',
    name: 'register',
    component: RegisterView,
    meta: { title: '注册', guestOnly: true },
  },
  {
    path: '/app',
    component: AppLayout,
    meta: { requiresAuth: true },
    children: [
      { path: '', redirect: { name: 'dashboard' } },
      {
        path: 'dashboard',
        name: 'dashboard',
        component: DashboardView,
        meta: { title: '工作台' },
      },
      {
        path: 'resumes',
        name: 'resumes',
        component: ResumesView,
        meta: { title: '简历中心' },
      },
      {
        path: 'resumes/:id',
        name: 'resume-edit',
        component: ResumeEditView,
        meta: { title: '简历编辑' },
      },
      {
        path: 'jobs',
        name: 'jobs',
        component: JobsView,
        meta: { title: '职位广场' },
      },
      {
        path: 'jobs/:id',
        name: 'job-detail',
        component: JobDetailView,
        meta: { title: '职位详情' },
      },
      {
        path: 'match',
        name: 'match',
        component: MatchView,
        meta: { title: '匹配分析' },
      },
      {
        path: 'interviews/new',
        name: 'interview-new',
        component: InterviewNewView,
        meta: { title: '面试配置' },
      },
      {
        path: 'interviews/:id',
        name: 'interview-chat',
        component: InterviewChatView,
        meta: { title: '模拟面试' },
      },
      {
        path: 'reports/:id',
        name: 'report',
        component: ReportView,
        meta: { title: '评估报告' },
      },
      {
        path: 'records',
        name: 'records',
        component: RecordsView,
        meta: { title: '记录中心' },
      },
      {
        path: 'settings',
        name: 'settings',
        component: SettingsView,
        meta: { title: '设置' },
      },
    ],
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/',
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 }),
})

router.beforeEach((to) => {
  const token = getToken()

  if (to.meta.requiresAuth && !token) {
    return { name: 'login', query: { redirect: to.fullPath } }
  }

  if (to.meta.guestOnly && token) {
    return { name: 'dashboard' }
  }

  if (to.name === 'landing' && token) {
    return { name: 'dashboard' }
  }

  return true
})

router.afterEach((to) => {
  document.title = to.meta.title ? `${to.meta.title} · 智面` : '智面'
})

export default router