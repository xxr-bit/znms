<template>
  <div class="page settings-page">
    <PageHeader
      title="设置"
      subtitle="管理个人档案、隐私与账号安全"
    />

    <section class="account-card card">
      <span class="account-avatar">{{ userStore.avatarChar }}</span>
      <div class="account-copy">
        <strong>{{ userStore.user?.username || '—' }}</strong>
        <span>{{ userStore.user?.email || '—' }}</span>
      </div>
      <el-tag size="small" effect="light" type="primary">求职者</el-tag>
    </section>

    <div class="settings-grid">
      <section class="profile-card card">
        <div class="section-head">
          <div>
            <h2>个人档案</h2>
            <p>用于岗位匹配与面试出题的参考信息</p>
          </div>
        </div>

        <el-skeleton v-if="profileLoading" :rows="7" animated />

        <div v-else-if="profileError" class="load-error">
          <el-icon :size="28"><WarningFilled /></el-icon>
          <p>个人档案加载失败</p>
          <el-button type="primary" plain @click="loadProfile">重试</el-button>
        </div>

        <el-form
          v-else
          ref="profileFormRef"
          :model="profile"
          :rules="profileRules"
          label-position="top"
        >
          <div class="form-grid">
            <el-form-item label="目标岗位" prop="targetPosition">
              <el-input
                v-model="profile.targetPosition"
                maxlength="100"
                placeholder="如：Java 后端开发"
              />
            </el-form-item>

            <el-form-item label="工作年限" prop="yearsExp">
              <el-input-number
                v-model="profile.yearsExp"
                :min="0"
                :max="50"
                :precision="1"
                :step="0.5"
                controls-position="right"
                style="width: 100%"
              />
            </el-form-item>

            <el-form-item label="学历" prop="educationLevel">
              <el-select
                v-model="profile.educationLevel"
                placeholder="请选择学历"
                clearable
                style="width: 100%"
              >
                <el-option
                  v-for="level in EDUCATION_LEVELS"
                  :key="level"
                  :label="level"
                  :value="level"
                />
              </el-select>
            </el-form-item>

            <el-form-item label="意向城市" prop="city">
              <el-input
                v-model="profile.city"
                maxlength="50"
                placeholder="如：济南"
              />
            </el-form-item>

            <el-form-item label="技术方向" prop="techDirection" class="span-2">
              <el-input
                v-model="profile.techDirection"
                maxlength="50"
                placeholder="如：后端开发 / 前端开发 / 数据分析"
              />
            </el-form-item>
          </div>

          <el-form-item label="自我介绍" prop="selfIntro">
            <el-input
              v-model="profile.selfIntro"
              type="textarea"
              :rows="4"
              maxlength="500"
              show-word-limit
              placeholder="简单介绍你的技术方向、项目经历与求职意向"
            />
          </el-form-item>

          <div class="form-actions">
            <el-button type="primary" :loading="profileSaving" @click="saveProfile">
              保存档案
            </el-button>
          </div>
        </el-form>
      </section>

      <div class="side-column">
        <section class="privacy-card card">
          <div class="section-head">
            <div>
              <h2>隐私设置</h2>
              <p>控制招聘方能看到什么</p>
            </div>
          </div>

          <el-skeleton v-if="privacyLoading" :rows="4" animated />

          <div v-else-if="privacyError" class="load-error">
            <el-icon :size="28"><WarningFilled /></el-icon>
            <p>隐私设置加载失败</p>
            <el-button type="primary" plain @click="loadPrivacy">重试</el-button>
          </div>

          <template v-else>
            <div class="setting-row">
              <div class="setting-copy">
                <strong>简历公开</strong>
                <p>开启后简历进入人才库，招聘方可检索；关闭后立即从人才库消失。</p>
              </div>
              <el-switch
                v-model="privacy.resumePublic"
                :loading="privacySaving"
                :disabled="privacySaving"
                @change="handleResumePublicChange"
              />
            </div>

            <div class="setting-row">
              <div class="setting-copy">
                <strong>允许查看联系方式</strong>
                <p>关闭时任何情况下联系方式都打码；只有接受邀约且开启时，招聘方才可见明文。</p>
              </div>
              <el-switch
                v-model="privacy.allowContactView"
                :loading="privacySaving"
                :disabled="privacySaving"
                @change="handleContactChange"
              />
            </div>

            <p class="setting-hint">
              开关切换后立即生效。报告是否对招聘方可见，不由此处开关控制，只在报告页逐份授权。
            </p>
          </template>
        </section>

        <section class="security-card card">
          <div class="section-head">
            <div>
              <h2>账号安全</h2>
              <p>修改密码后需要重新登录</p>
            </div>
          </div>

          <el-form
            ref="passwordFormRef"
            :model="password"
            :rules="passwordRules"
            label-position="top"
          >
            <el-form-item label="原密码" prop="oldPassword">
              <el-input
                v-model="password.oldPassword"
                type="password"
                show-password
                placeholder="请输入原密码"
              />
            </el-form-item>

            <el-form-item label="新密码" prop="newPassword">
              <el-input
                v-model="password.newPassword"
                type="password"
                show-password
                placeholder="8–32 位，同时包含字母和数字"
              />
            </el-form-item>

            <el-form-item label="确认新密码" prop="confirmPassword">
              <el-input
                v-model="password.confirmPassword"
                type="password"
                show-password
                placeholder="请再次输入新密码"
              />
            </el-form-item>

            <el-alert
              v-if="passwordError"
              :title="passwordError"
              type="error"
              :closable="false"
              show-icon
              class="password-alert"
            />

            <el-button
              type="primary"
              class="full-btn"
              :loading="passwordSaving"
              @click="changePassword"
            >
              修改密码
            </el-button>
          </el-form>

          <el-divider />

          <div class="logout-row">
            <div class="setting-copy">
              <strong>退出登录</strong>
              <p>退出后需要重新输入账号密码。</p>
            </div>
            <el-button type="danger" plain @click="handleLogout">退出登录</el-button>
          </div>
        </section>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { WarningFilled } from '@element-plus/icons-vue'
import { getProfile, updateProfile } from '@/api/profile'
import { getPrivacy, updatePrivacy } from '@/api/privacy'
import { changePassword as changePasswordApi } from '@/api/auth'
import { useUserStore } from '@/stores/user'
import { useNotificationStore } from '@/stores/notification'
import { EDUCATION_LEVELS } from '@/utils/enums'
import PageHeader from '@/components/PageHeader.vue'

const router = useRouter()
const userStore = useUserStore()
const notificationStore = useNotificationStore()

const profileFormRef = ref(null)
const passwordFormRef = ref(null)

const profile = reactive({
  targetPosition: '',
  yearsExp: null,
  educationLevel: '',
  city: '',
  techDirection: '',
  selfIntro: '',
})

const privacy = reactive({
  resumePublic: false,
  allowContactView: false,
})

const password = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: '',
})

const profileLoading = ref(true)
const profileError = ref(false)
const profileSaving = ref(false)

const privacyLoading = ref(true)
const privacyError = ref(false)
const privacySaving = ref(false)

const passwordSaving = ref(false)
const passwordError = ref('')

const profileRules = {
  targetPosition: [{ max: 100, message: '目标岗位最多 100 字', trigger: 'blur' }],
  city: [{ max: 50, message: '意向城市最多 50 字', trigger: 'blur' }],
  techDirection: [{ max: 50, message: '技术方向最多 50 字', trigger: 'blur' }],
  selfIntro: [{ max: 500, message: '自我介绍最多 500 字', trigger: 'blur' }],
}

function validateConfirm(rule, value, callback) {
  if (!value) {
    callback(new Error('请再次输入新密码'))
  } else if (value !== password.newPassword) {
    callback(new Error('两次输入的新密码不一致'))
  } else {
    callback()
  }
}

const passwordRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    {
      pattern: /^(?=.*[A-Za-z])(?=.*\d)[\x21-\x7E]{8,32}$/,
      message: '新密码需 8–32 位，且同时包含字母和数字',
      trigger: 'blur',
    },
  ],
  confirmPassword: [{ required: true, validator: validateConfirm, trigger: 'blur' }],
}

function clean(value) {
  const text = typeof value === 'string' ? value.trim() : value
  return text === '' || text === undefined ? null : text
}

function applyProfile(data) {
  profile.targetPosition = data?.targetPosition || ''
  profile.yearsExp = data?.yearsExp != null ? Number(data.yearsExp) : null
  profile.educationLevel = data?.educationLevel || ''
  profile.city = data?.city || ''
  profile.techDirection = data?.techDirection || ''
  profile.selfIntro = data?.selfIntro || ''
}

function applyPrivacy(data) {
  privacy.resumePublic = Boolean(data?.resumePublic)
  privacy.allowContactView = Boolean(data?.allowContactView)
}

async function loadProfile() {
  profileLoading.value = true
  profileError.value = false
  try {
    applyProfile(await getProfile())
  } catch {
    profileError.value = true
  } finally {
    profileLoading.value = false
  }
}

async function loadPrivacy() {
  privacyLoading.value = true
  privacyError.value = false
  try {
    applyPrivacy(await getPrivacy())
  } catch {
    privacyError.value = true
  } finally {
    privacyLoading.value = false
  }
}

async function saveProfile() {
  const valid = await profileFormRef.value?.validate().catch(() => false)
  if (!valid) return

  profileSaving.value = true
  try {
    applyProfile(
      await updateProfile({
        targetPosition: clean(profile.targetPosition),
        yearsExp: profile.yearsExp ?? null,
        educationLevel: clean(profile.educationLevel),
        city: clean(profile.city),
        techDirection: clean(profile.techDirection),
        selfIntro: clean(profile.selfIntro),
      }),
    )
    ElMessage.success('个人档案已保存')
  } catch {
    // 错误提示由请求层统一处理
  } finally {
    profileSaving.value = false
  }
}

async function handleResumePublicChange(value) {
  if (privacySaving.value) return

  if (!value) {
    try {
      await ElMessageBox.confirm(
        '关闭后招聘方将立即无法看到你。确定关闭「简历公开」吗？',
        '关闭简历公开',
        {
          type: 'warning',
          confirmButtonText: '关闭',
          cancelButtonText: '取消',
        },
      )
    } catch {
      privacy.resumePublic = true
      return
    }
  }

  privacySaving.value = true
  try {
    applyPrivacy(await updatePrivacy({ resumePublic: value }))
    ElMessage.success(value ? '已开启简历公开' : '已关闭简历公开')
  } catch {
    privacy.resumePublic = !value
  } finally {
    privacySaving.value = false
  }
}

async function handleContactChange(value) {
  if (privacySaving.value) return

  privacySaving.value = true
  try {
    applyPrivacy(await updatePrivacy({ allowContactView: value }))
    ElMessage.success(value ? '已允许查看联系方式' : '已关闭联系方式展示')
  } catch {
    privacy.allowContactView = !value
  } finally {
    privacySaving.value = false
  }
}

async function changePassword() {
  passwordError.value = ''
  const valid = await passwordFormRef.value?.validate().catch(() => false)
  if (!valid) return

  passwordSaving.value = true
  try {
    await changePasswordApi({
      oldPassword: password.oldPassword,
      newPassword: password.newPassword,
    })
    ElMessage.success('密码已修改，请重新登录')
    userStore.clear()
    notificationStore.reset()
    await router.replace('/login')
  } catch (err) {
    passwordError.value =
      err.code === 5000
        ? '修改密码接口尚未上线，请稍后再试'
        : err.message || '修改密码失败，请稍后重试'
  } finally {
    passwordSaving.value = false
  }
}

async function handleLogout() {
  try {
    await ElMessageBox.confirm('确定退出登录吗？', '退出登录', {
      type: 'warning',
      confirmButtonText: '退出',
      cancelButtonText: '取消',
    })
  } catch {
    return
  }

  await userStore.logout()
  notificationStore.reset()
  ElMessage.success('已退出登录')
  router.replace('/login')
}

onMounted(() => {
  loadProfile()
  loadPrivacy()
})
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;

.settings-page {
  max-width: 1100px;
}

.account-card {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 20px 24px;
  margin-bottom: 18px;
}

.account-avatar {
  display: grid;
  place-items: center;
  width: 48px;
  height: 48px;
  color: #fff;
  font-size: 18px;
  font-weight: 600;
  background: linear-gradient(135deg, $primary, #8b5cf6);
  border-radius: 50%;
}

.account-copy {
  display: flex;
  min-width: 0;
  flex: 1;
  flex-direction: column;

  strong {
    color: $text-primary;
    font-size: 16px;
  }

  span {
    margin-top: 4px;
    color: $text-secondary;
    font-size: 12px;
  }
}

.settings-grid {
  display: grid;
  grid-template-columns: 1.3fr 0.7fr;
  gap: 18px;
  align-items: start;
}

.profile-card,
.privacy-card,
.security-card {
  padding: 22px 24px;
}

.side-column {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.section-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 18px;

  h2 {
    font-size: 17px;
  }

  p {
    margin-top: 4px;
    color: $text-secondary;
    font-size: 12px;
  }
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 0 18px;
}

.span-2 {
  grid-column: span 2;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 4px;
}

.load-error {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  padding: 36px 20px;
  color: $text-secondary;
  font-size: 13px;
}

.setting-row {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 20px;
  padding: 14px 0;
  border-bottom: 1px solid $border-light;

  &:last-of-type {
    border-bottom: none;
  }
}

.setting-copy {
  min-width: 0;

  strong {
    display: block;
    color: $text-primary;
    font-size: 13px;
    font-weight: 600;
  }

  p {
    margin-top: 4px;
    color: $text-secondary;
    font-size: 11px;
    line-height: 1.65;
  }
}

.setting-hint {
  margin: 10px 0 0;
  color: $text-placeholder;
  font-size: 11px;
  line-height: 1.6;
}

.full-btn {
  width: 100%;
}

.password-alert {
  margin-bottom: 12px;
}

.logout-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}
</style>