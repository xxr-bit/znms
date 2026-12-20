<template>
  <div class="auth-page">
    <aside class="auth-aside">
      <router-link to="/" class="auth-brand">
        <span class="brand-mark">智</span>
        <span>智面</span>
      </router-link>
      <div class="aside-copy">
        <span class="aside-kicker">AI INTERVIEW PRACTICE</span>
        <h1>每一次练习，<br />都在为下一次机会做准备。</h1>
        <p>简历诊断、岗位匹配、AI 模拟面试与五维评估报告，一套流程帮你把“不确定”变成“有把握”。</p>
        <ul>
          <li><el-icon><CircleCheck /></el-icon> 按岗位与 JD 出题，多轮追问</li>
          <li><el-icon><CircleCheck /></el-icon> 报告由你逐份授权，隐私可控</li>
          <li><el-icon><CircleCheck /></el-icon> 先练后投，带着成绩去求职</li>
        </ul>
      </div>
      <p class="aside-foot">智面 · 面向高校求职者的求职平台</p>
    </aside>

    <main class="auth-main">
      <div class="auth-card">
        <div class="auth-head">
          <span class="auth-kicker">WELCOME BACK</span>
          <h2>登录智面</h2>
          <p>继续你的简历诊断与模拟面试</p>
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

        <p class="auth-switch">
          没有账号？
          <router-link to="/register">去注册</router-link>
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
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, CircleCheck, Lock, User } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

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

async function handleSubmit() {
  if (loading.value) return
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  errorMessage.value = ''
  try {
    await userStore.login({ ...form })
    ElMessage.success('登录成功')
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : '/app/dashboard'
    await router.replace(redirect)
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
  margin-bottom: 30px;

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