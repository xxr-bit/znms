<template>
  <div class="auth-page">
    <aside class="auth-aside">
      <div class="auth-brand">
        <span class="brand-mark">智</span>
        <span>智面 · 管理端</span>
      </div>
      <div class="aside-copy">
        <span class="aside-kicker">RECRUITER & ADMIN CONSOLE</span>
        <h1>招聘方与平台超管的<br />统一工作台。</h1>
        <p>发布职位、筛选人才、发起邀约；超管审核企业、管理账户并查看审计日志。</p>
        <ul>
          <li><el-icon><CircleCheck /></el-icon> 人才库规则匹配，快速定位候选人</li>
          <li><el-icon><CircleCheck /></el-icon> 邀约状态与有效期一目了然</li>
          <li><el-icon><CircleCheck /></el-icon> 敏感访问与操作全程留痕</li>
        </ul>
      </div>
      <p class="aside-foot">智面 · 面向高校求职者的双边求职平台</p>
    </aside>

    <main class="auth-main">
      <div class="auth-card">
        <div class="auth-head">
          <span class="auth-kicker">ADMIN LOGIN</span>
          <h2>登录管理端</h2>
          <p>招聘方或平台超管账号</p>
        </div>

        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-position="top"
          size="large"
          @submit.prevent="handleSubmit"
        >
          <el-form-item label="账号" prop="account">
            <el-input
              v-model="form.account"
              placeholder="用户名或邮箱"
              autocomplete="username"
              :prefix-icon="User"
            />
          </el-form-item>

          <el-form-item label="密码" prop="password">
            <el-input
              v-model="form.password"
              type="password"
              show-password
              placeholder="请输入密码"
              autocomplete="current-password"
              :prefix-icon="Lock"
              @keyup.enter="handleSubmit"
            />
          </el-form-item>

          <el-alert
            v-if="errorMessage"
            :title="errorMessage"
            type="error"
            :closable="false"
            show-icon
            class="auth-alert"
          />

          <el-button
            type="primary"
            size="large"
            class="auth-submit"
            :loading="loading"
            @click="handleSubmit"
          >
            登录
          </el-button>
        </el-form>

        <p class="auth-tip">求职者请前往求职者端登录。</p>
        <p class="register-link">
          没有企业账号？
          <el-button link type="primary" @click="registerVisible = true">企业注册</el-button>
        </p>
      </div>
    </main>

    <el-dialog
      v-model="registerVisible"
      title="企业注册"
      width="660px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="registerFormRef"
        :model="registerForm"
        :rules="registerRules"
        label-position="top"
      >
        <div class="register-grid">
          <el-form-item label="企业名称" prop="companyName" class="span-2">
            <el-input v-model="registerForm.companyName" maxlength="100" placeholder="企业名称" />
          </el-form-item>
          <el-form-item label="行业" prop="industry">
            <el-input v-model="registerForm.industry" maxlength="50" placeholder="如：互联网" />
          </el-form-item>
          <el-form-item label="城市" prop="city">
            <el-input v-model="registerForm.city" maxlength="50" placeholder="如：济南" />
          </el-form-item>
          <el-form-item label="联系人" prop="realName">
            <el-input v-model="registerForm.realName" maxlength="50" placeholder="联系人姓名" />
          </el-form-item>
          <el-form-item label="手机" prop="phone">
            <el-input v-model="registerForm.phone" maxlength="20" placeholder="可选" />
          </el-form-item>
          <el-form-item label="登录用户名" prop="username">
            <el-input v-model="registerForm.username" maxlength="20" placeholder="4–20 位字母、数字或下划线" />
          </el-form-item>
          <el-form-item label="邮箱" prop="email">
            <el-input v-model="registerForm.email" maxlength="120" placeholder="name@example.com" />
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input v-model="registerForm.password" type="password" show-password placeholder="8–32 位，含字母和数字" />
          </el-form-item>
          <el-form-item label="确认密码" prop="confirmPassword">
            <el-input v-model="registerForm.confirmPassword" type="password" show-password placeholder="请再次输入密码" />
          </el-form-item>
          <el-form-item label="企业简介" prop="companyDescription" class="span-2">
            <el-input
              v-model="registerForm.companyDescription"
              type="textarea"
              :rows="3"
              maxlength="1000"
              show-word-limit
              placeholder="可选，介绍企业业务与团队"
            />
          </el-form-item>
        </div>
        <el-alert
          v-if="registerError"
          :title="registerError"
          type="error"
          :closable="false"
          show-icon
        />
      </el-form>

      <template #footer>
        <el-button @click="registerVisible = false">取消</el-button>
        <el-button type="primary" :loading="registerLoading" @click="handleRegister">
          提交注册
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { CircleCheck, Lock, User } from '@element-plus/icons-vue'
import { registerRecruiter } from '@/api/auth'
import { useAdminUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useAdminUserStore()

const formRef = ref(null)
const loading = ref(false)
const errorMessage = ref('')

const form = reactive({
  account: '',
  password: '',
})

const rules = {
  account: [{ required: true, message: '请输入用户名或邮箱', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
}

const registerVisible = ref(false)
const registerLoading = ref(false)
const registerError = ref('')
const registerFormRef = ref(null)

const registerForm = reactive({
  companyName: '',
  industry: '',
  city: '',
  realName: '',
  phone: '',
  username: '',
  email: '',
  password: '',
  confirmPassword: '',
  companyDescription: '',
})

function validateRegisterConfirm(rule, value, callback) {
  if (!value) {
    callback(new Error('请再次输入密码'))
  } else if (value !== registerForm.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const registerRules = {
  companyName: [
    { required: true, message: '请输入企业名称', trigger: 'blur' },
    { max: 100, message: '企业名称最多 100 字', trigger: 'blur' },
  ],
  realName: [
    { required: true, message: '请输入联系人姓名', trigger: 'blur' },
    { max: 50, message: '联系人姓名最多 50 字', trigger: 'blur' },
  ],
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    {
      pattern: /^[A-Za-z0-9_]{4,20}$/,
      message: '用户名需 4–20 位字母、数字或下划线',
      trigger: 'blur',
    },
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' },
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    {
      pattern: /^(?=.*[A-Za-z])(?=.*\d)[\x21-\x7E]{8,32}$/,
      message: '密码需 8–32 位，且同时包含字母和数字',
      trigger: 'blur',
    },
  ],
  confirmPassword: [{ required: true, validator: validateRegisterConfirm, trigger: 'blur' }],
}

async function handleRegister() {
  const valid = await registerFormRef.value?.validate().catch(() => false)
  if (!valid) return

  registerLoading.value = true
  registerError.value = ''
  try {
    const data = await registerRecruiter({
      companyName: registerForm.companyName.trim(),
      industry: registerForm.industry.trim() || undefined,
      city: registerForm.city.trim() || undefined,
      realName: registerForm.realName.trim(),
      phone: registerForm.phone.trim() || undefined,
      username: registerForm.username.trim(),
      email: registerForm.email.trim(),
      password: registerForm.password,
      companyDescription: registerForm.companyDescription.trim() || undefined,
    })
    userStore.applyAuth(data)
    registerVisible.value = false
    ElMessage.success('注册成功，等待平台审核')
    await router.replace('/admin/company')
  } catch (error) {
    registerError.value = error.message || '注册失败，请稍后重试'
  } finally {
    registerLoading.value = false
  }
}

async function handleSubmit() {
  if (loading.value) return
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  errorMessage.value = ''
  try {
    const data = await userStore.login({ ...form })

    if (data.user?.role === 'SEEKER') {
      userStore.clear()
      errorMessage.value = '该账号为求职者账号，请前往求职者端登录'
      return
    }

    ElMessage.success('登录成功')
    const redirect =
      typeof route.query.redirect === 'string' ? route.query.redirect : ''

    if (data.user?.role === 'RECRUITER' && data.user?.status === 'PENDING') {
      await router.replace('/admin/company')
      return
    }

    await router.replace(redirect || '/admin/dashboard')
  } catch (error) {
    errorMessage.value = error.message || '登录失败，请稍后重试'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;

.auth-page {
  display: grid;
  grid-template-columns: 0.92fr 1.08fr;
  min-height: 100vh;
  background: #fbfcff;
}

.auth-aside {
  display: flex;
  min-height: 100vh;
  flex-direction: column;
  justify-content: space-between;
  padding: 40px 54px;
  color: #fff;
  background:
    radial-gradient(circle at 80% 12%, rgba(255, 255, 255, 0.18), transparent 30%),
    linear-gradient(150deg, #4338ca 0%, #4f46e5 45%, #7c3aed 100%);
}

.auth-brand {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  align-self: flex-start;
  font-size: 20px;
  font-weight: 700;
}

.brand-mark {
  display: grid;
  place-items: center;
  width: 38px;
  height: 38px;
  border-radius: 11px;
  color: $primary;
  background: #fff;
}

.aside-copy {
  max-width: 480px;

  h1 {
    margin-top: 18px;
    font-size: 40px;
    font-weight: 650;
    line-height: 1.3;
    letter-spacing: -0.03em;
  }

  p {
    margin-top: 20px;
    color: rgba(255, 255, 255, 0.78);
    font-size: 14px;
    line-height: 1.9;
  }

  ul {
    margin: 28px 0 0;
    padding: 0;
    list-style: none;
  }

  li {
    display: flex;
    align-items: center;
    gap: 9px;
    margin-top: 13px;
    color: rgba(255, 255, 255, 0.88);
    font-size: 13px;
  }
}

.aside-kicker {
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 0.18em;
  opacity: 0.7;
}

.aside-foot {
  color: rgba(255, 255, 255, 0.5);
  font-size: 11px;
}

.auth-main {
  display: grid;
  place-items: center;
  padding: 40px;
}

.auth-card {
  width: 100%;
  max-width: 420px;
}

.auth-head {
  margin-bottom: 28px;

  h2 {
    margin-top: 8px;
    font-size: 30px;
    letter-spacing: -0.03em;
  }

  p {
    margin-top: 8px;
    color: $text-secondary;
    font-size: 14px;
  }
}

.auth-kicker {
  color: $primary;
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 0.16em;
}

.auth-alert {
  margin-bottom: 16px;
}

.auth-submit {
  width: 100%;
  height: 46px;
  margin-top: 6px;
  font-size: 15px;
}

.auth-tip {
  margin-top: 22px;
  color: $text-placeholder;
  font-size: 12px;
  text-align: center;
}

.register-link {
  margin-top: 6px;
  color: $text-secondary;
  font-size: 12px;
  text-align: center;
}

.register-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 0 18px;
}

.span-2 {
  grid-column: span 2;
}
</style>