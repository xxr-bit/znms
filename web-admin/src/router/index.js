import { createRouter, createWebHistory } from 'vue-router'
import { getStoredUser, getToken } from '@/utils/token'

const AdminLoginView = () => import('@/views/AdminLoginView.vue')
const AdminLayout = () => import('@/layouts/AdminLayout.vue')
const AdminDashboardView = () => import('@/views/AdminDashboardView.vue')
const AdminCompanyView = () => import('@/views/AdminCompanyView.vue')
const AdminJobsView = () => import('@/views/AdminJobsView.vue')
const AdminTalentView = () => import('@/views/AdminTalentView.vue')
const AdminTalentDetailView = () => import('@/views/AdminTalentDetailView.vue')
const AdminInvitationsView = () => import('@/views/AdminInvitationsView.vue')
const AdminUsersView = () => import('@/views/AdminUsersView.vue')
const AdminCompaniesView = () => import('@/views/AdminCompaniesView.vue')
const AdminAuditView = () => import('@/views/AdminAuditView.vue')

const routes = [
  {
    path: '/admin/login',
    name: 'admin-login',
    component: AdminLoginView,
    meta: { title: '管理端登录', guestOnly: true },
  },
  {
    path: '/admin',
    component: AdminLayout,
    meta: { requiresAuth: true },
    children: [
      { path: '', redirect: { name: 'admin-dashboard' } },
      {
        path: 'dashboard',
        name: 'admin-dashboard',
        component: AdminDashboardView,
        meta: { title: '主页', roles: ['RECRUITER', 'ADMIN'] },
      },
      {
        path: 'company',
        name: 'admin-company',
        component: AdminCompanyView,
        meta: { title: '企业资料', roles: ['RECRUITER'] },
      },
      {
        path: 'jobs',
        name: 'admin-jobs',
        component: AdminJobsView,
        meta: { title: '职位管理', roles: ['RECRUITER'] },
      },
      {
        path: 'talent',
        name: 'admin-talent',
        component: AdminTalentView,
        meta: { title: '人才库', roles: ['RECRUITER'] },
      },
      {
        path: 'talent/:seekerId',
        name: 'admin-talent-detail',
        component: AdminTalentDetailView,
        meta: { title: '候选人详情', roles: ['RECRUITER'] },
      },
      {
        path: 'invitations',
        name: 'admin-invitations',
        component: AdminInvitationsView,
        meta: { title: '邀约管理', roles: ['RECRUITER'] },
      },
      {
        path: 'users',
        name: 'admin-users',
        component: AdminUsersView,
        meta: { title: '账户管理', roles: ['ADMIN'] },
      },
      {
        path: 'companies',
        name: 'admin-companies',
        component: AdminCompaniesView,
        meta: { title: '企业审核', roles: ['ADMIN'] },
      },
      {
        path: 'audit',
        name: 'admin-audit',
        component: AdminAuditView,
        meta: { title: '审计日志', roles: ['ADMIN'] },
      },
    ],
  },
  { path: '/', redirect: '/admin/login' },
  { path: '/:pathMatch(.*)*', redirect: '/admin/login' },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 }),
})

router.beforeEach((to) => {
  const token = getToken()

  if (to.meta.requiresAuth && !token) {
    return { name: 'admin-login', query: { redirect: to.fullPath } }
  }

  if (to.meta.guestOnly && token) {
    return { name: 'admin-dashboard' }
  }

  const user = getStoredUser()
  if (to.meta.roles && user && !to.meta.roles.includes(user.role)) {
    return { name: 'admin-dashboard' }
  }

  return true
})

router.afterEach((to) => {
  document.title = to.meta.title ? `${to.meta.title} · 智面管理端` : '智面管理端'
})

export default router