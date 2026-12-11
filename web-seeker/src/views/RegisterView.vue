<template>
  <div class="auth-page">
    <aside class="auth-aside">
      <router-link to="/" class="auth-brand">
        <span class="brand-mark">智</span>
        <span>智面</span>
      </router-link>
      <div class="aside-copy">
        <span class="aside-kicker">START YOUR PRACTICE</span>
        <h1>先练后投，<br />带着成绩去求职。</h1>
        <p>注册后即可上传简历、体验 AI 模拟面试。你的简历与报告默认不公开，是否授权由你决定。</p>
        <ul>
          <li><el-icon><CircleCheck /></el-icon> 免费注册，立即开始</li>
          <li><el-icon><CircleCheck /></el-icon> 简历解析与完整度评分</li>
          <li><el-icon><CircleCheck /></el-icon> 技术面 / HR 面 / 综合面</li>
        </ul>
      </div>
      <p class="aside-foot">智面 · 面向高校求职者的求职平台</p>
    </aside>

    <main class="auth-main">
      <div class="auth-card">
        <div class="auth-head">
          <span class="auth-kicker">CREATE ACCOUNT</span>
          <h2>创建账号</h2>
          <p>注册后自动登录，开始你的第一次练习</p>
        </div>

        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-position="top"
          size="large"
          @submit.prevent="handleSubmit"
        >
          <el-form-item label="用户名" prop="username">
            <el-input
              v-model="form.username"
              placeholder="4–20 位字母、数字或下划线"
              autocomplete="username"
              :prefix-icon="User"
            />
          </el-form-item>

          <el-form-item label="邮箱" prop="email">
            <el-input
              v-model="form.email"
              placeholder="用于登录与接收通知"
              autocomplete="email"
              :prefix-icon="Message"
            />
          </el-form-item>

          <el-form-item label="密码" prop="password">
            <el-input
              v-model="form.password"
              type="password"
              show-password
              placeholder="8–32 位，同时包含字母和数字"
              autocomplete="new-password"
              :prefix-icon="Lock"
            />
          </el-form-item>

          <el-form-item label="确认密码" prop="confirmPassword">
            <el-input
              v-model="form.confirmPassword"
              type="password"
              show-password
              placeholder="请再次输入密码"
              autocomplete="new-password"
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
            注册并登录
          </el-button>
        </el-form>

        <p class="auth-switch">
          已有账号？
          <router-link to="/login">去登录</router-link>
        </p>

        <router-link to="/" class="back-home">
          <el-icon><ArrowLeft /></el-icon> 返回首页
        </router-link>
      </div>
    </main>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, CircleCheck, Lock, Message, User } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const formRef = ref(null)
const loading = ref(false)
const errorMessage = ref('')

const form = reactive({
  username: '',
  email: '',
  password: '',
  confirmPassword: '',
})

function validateConfirm(rule, value, callback) {
  if (!value) {
    callback(new Error('请再次输入密码'))
  } else if (value !== form.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules = {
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
  confirmPassword: [{ required: true, validator: validateConfirm, trigger: 'blur' }],
}

async function handleSubmit() {
  if (loading.value) return
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  errorMessage.value = ''
  try {
    await userStore.register({
      username: form.username,
      email: form.email,
      password: form.password,
    })
    ElMessage.success('注册成功，已自动登录')
    await router.replace('/app/dashboard')
  } catch (error) {
    errorMessage.value = error.message || '注册失败，请稍后重试'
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
  max-width: 460px;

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
  margin-bottom: 26px;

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

.auth-switch {
  margin-top: 22px;
  color: $text-secondary;
  font-size: 13px;
  text-align: center;

  a {
    color: $primary;
    font-weight: 600;

    &:hover {
      text-decoration: underline;
    }
  }
}

.back-home {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  margin-top: 26px;
  color: $text-placeholder;
  font-size: 12px;

  &:hover {
    color: $text-regular;
  }
}
</style>