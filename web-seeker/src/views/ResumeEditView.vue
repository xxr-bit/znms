<template>
  <div class="page">
    <div class="edit-top card">
      <div class="edit-top-left">
        <el-button text class="back-btn" @click="goBack">
          <el-icon><ArrowLeft /></el-icon>
          返回简历中心
        </el-button>
        <div class="title-line">
          <el-input
            v-model="form.title"
            maxlength="50"
            show-word-limit
            :disabled="readonly"
            placeholder="简历名称"
            class="title-input"
          />
          <StatusTag v-if="resume" :value="resume.parseStatus" :map="PARSE_STATUS" />
        </div>
        <p class="edit-meta">
          {{ resume?.fileName || '—' }} · 更新于 {{ fromNow(resume?.updatedAt) }}
        </p>
      </div>

      <div class="edit-top-right">
        <div class="completeness-box">
          <span>完整度</span>
          <strong>{{ resume?.completenessScore ?? '—' }}</strong>
          <small>{{ resume?.completenessLabel || '' }}</small>
        </div>
        <el-button type="primary" :loading="saving" :disabled="readonly" @click="save">
          保存
        </el-button>
      </div>
    </div>

    <el-alert
      v-if="parseStatus === 'PARSING'"
      title="解析中，请稍候"
      description="简历正在自动解析，解析完成前不可编辑。"
      type="warning"
      :closable="false"
      show-icon
      class="edit-alert"
    />
    <el-alert
      v-if="parseStatus === 'FAILED'"
      title="自动解析失败，请手动填写"
      description="保存后将按人工完成处理，解析状态会变为已解析。"
      type="error"
      :closable="false"
      show-icon
      class="edit-alert"
    />

    <div v-if="loading" class="loading-stack">
      <div class="skeleton-card card"></div>
      <div class="skeleton-card card tall"></div>
    </div>

    <section v-else-if="loadError" class="error-card card">
      <el-icon :size="34"><WarningFilled /></el-icon>
      <h3>简历不存在或加载失败</h3>
      <el-button type="primary" @click="goBack">返回简历中心</el-button>
    </section>

    <template v-else>
      <el-tabs v-model="activeTab" class="edit-tabs">
        <el-tab-pane label="基本信息" name="basic">
          <div class="form-card card" :class="{ 'readonly-fields': readonly }">
            <div class="form-grid">
              <el-form-item label="姓名">
                <el-input v-model="form.basic.fullName" maxlength="50" placeholder="如：张三" />
              </el-form-item>
              <el-form-item label="手机">
                <el-input v-model="form.basic.phone" maxlength="20" placeholder="如：13800001234" />
              </el-form-item>
              <el-form-item label="邮箱">
                <el-input v-model="form.basic.email" maxlength="120" placeholder="name@example.com" />
              </el-form-item>
              <el-form-item label="城市">
                <el-input v-model="form.basic.city" maxlength="50" placeholder="如：济南" />
              </el-form-item>
              <el-form-item label="工作年限">
                <el-input-number
                  v-model="form.basic.yearsExp"
                  :min="0"
                  :max="50"
                  :precision="1"
                  :step="0.5"
                  controls-position="right"
                  style="width: 100%"
                />
              </el-form-item>
              <el-form-item label="学历">
                <el-select
                  v-model="form.basic.educationLevel"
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
              <el-form-item label="求职意向" class="span-2">
                <el-input
                  v-model="form.basic.jobIntention"
                  maxlength="100"
                  placeholder="如：Java 后端开发"
                />
              </el-form-item>
            </div>
            <el-form-item label="自我介绍">
              <el-input
                v-model="form.basic.selfEvaluation"
                type="textarea"
                :rows="4"
                maxlength="1000"
                show-word-limit
                placeholder="简单介绍你的技术方向、项目经历与优势"
              />
            </el-form-item>
          </div>
        </el-tab-pane>

        <el-tab-pane label="教育经历" name="educations">
          <div class="list-toolbar">
            <span>教育经历 {{ form.educations.length }} 条</span>
            <el-button type="primary" plain :disabled="readonly" @click="addEducation">
              <el-icon><Plus /></el-icon> 添加教育经历
            </el-button>
          </div>

          <div v-if="!form.educations.length" class="list-empty card">
            还没有教育经历，点击「添加教育经历」补全。
          </div>

          <div
            v-for="(item, index) in form.educations"
            :key="item._key"
            class="item-card card"
            :class="{ 'readonly-fields': readonly }"
          >
            <div class="item-head">
              <span>教育经历 {{ index + 1 }}</span>
              <el-button text type="danger" :disabled="readonly" @click="removeItem('educations', index)">
                删除
              </el-button>
            </div>
            <div class="form-grid">
              <el-form-item label="学校">
                <el-input v-model="item.school" maxlength="100" placeholder="学校名称" />
              </el-form-item>
              <el-form-item label="专业">
                <el-input v-model="item.major" maxlength="100" placeholder="专业名称" />
              </el-form-item>
              <el-form-item label="学历">
                <el-input v-model="item.degree" maxlength="20" placeholder="如：本科" />
              </el-form-item>
              <el-form-item label="时间">
                <div class="date-range">
                  <el-date-picker
                    v-model="item.startDate"
                    type="month"
                    value-format="YYYY-MM"
                    placeholder="开始"
                  />
                  <span>—</span>
                  <el-date-picker
                    v-model="item.endDate"
                    type="month"
                    value-format="YYYY-MM"
                    placeholder="结束"
                  />
                </div>
              </el-form-item>
            </div>
            <el-form-item label="描述">
              <el-input
                v-model="item.description"
                type="textarea"
                :rows="3"
                maxlength="500"
                show-word-limit
                placeholder="主修课程、奖项、排名等"
              />
            </el-form-item>
          </div>
        </el-tab-pane>

        <el-tab-pane label="实习 / 工作" name="experiences">
          <div class="list-toolbar">
            <span>实习 / 工作经历 {{ form.experiences.length }} 条</span>
            <el-button type="primary" plain :disabled="readonly" @click="addExperience">
              <el-icon><Plus /></el-icon> 添加经历
            </el-button>
          </div>

          <div v-if="!form.experiences.length" class="list-empty card">
            还没有实习 / 工作经历，点击「添加经历」补全。
          </div>

          <div
            v-for="(item, index) in form.experiences"
            :key="item._key"
            class="item-card card"
            :class="{ 'readonly-fields': readonly }"
          >
            <div class="item-head">
              <span>经历 {{ index + 1 }}</span>
              <el-button text type="danger" :disabled="readonly" @click="removeItem('experiences', index)">
                删除
              </el-button>
            </div>
            <div class="form-grid">
              <el-form-item label="公司">
                <el-input v-model="item.company" maxlength="100" placeholder="公司名称" />
              </el-form-item>
              <el-form-item label="职位">
                <el-input v-model="item.position" maxlength="100" placeholder="岗位名称" />
              </el-form-item>
              <el-form-item label="时间" class="span-2">
                <div class="date-range">
                  <el-date-picker
                    v-model="item.startDate"
                    type="month"
                    value-format="YYYY-MM"
                    placeholder="开始"
                  />
                  <span>—</span>
                  <el-date-picker
                    v-model="item.endDate"
                    type="month"
                    value-format="YYYY-MM"
                    placeholder="结束"
                  />
                </div>
              </el-form-item>
            </div>
            <el-form-item label="工作内容">
              <el-input
                v-model="item.description"
                type="textarea"
                :rows="3"
                maxlength="1000"
                show-word-limit
                placeholder="负责的模块、使用的技术、解决的问题"
              />
            </el-form-item>
            <el-form-item label="成果">
              <el-input
                v-model="item.achievements"
                type="textarea"
                :rows="2"
                maxlength="500"
                show-word-limit
                placeholder="尽量用数字量化，如：接口耗时降低 40%"
              />
            </el-form-item>
          </div>
        </el-tab-pane>

        <el-tab-pane label="项目经历" name="projects">
          <div class="list-toolbar">
            <span>项目经历 {{ form.projects.length }} 条</span>
            <el-button type="primary" plain :disabled="readonly" @click="addProject">
              <el-icon><Plus /></el-icon> 添加项目
            </el-button>
          </div>

          <div v-if="!form.projects.length" class="list-empty card">
            还没有项目经历，点击「添加项目」补全。
          </div>

          <div
            v-for="(item, index) in form.projects"
            :key="item._key"
            class="item-card card"
            :class="{ 'readonly-fields': readonly }"
          >
            <div class="item-head">
              <span>项目 {{ index + 1 }}</span>
              <el-button text type="danger" :disabled="readonly" @click="removeItem('projects', index)">
                删除
              </el-button>
            </div>
            <div class="form-grid">
              <el-form-item label="项目名称">
                <el-input v-model="item.projectName" maxlength="100" placeholder="项目名称" />
              </el-form-item>
              <el-form-item label="担任角色">
                <el-input v-model="item.roleName" maxlength="50" placeholder="如：后端负责人" />
              </el-form-item>
              <el-form-item label="时间">
                <div class="date-range">
                  <el-date-picker
                    v-model="item.startDate"
                    type="month"
                    value-format="YYYY-MM"
                    placeholder="开始"
                  />
                  <span>—</span>
                  <el-date-picker
                    v-model="item.endDate"
                    type="month"
                    value-format="YYYY-MM"
                    placeholder="结束"
                  />
                </div>
              </el-form-item>
              <el-form-item label="技术栈">
                <el-input
                  v-model="item.techStack"
                  maxlength="200"
                  placeholder="如：Spring Boot, MySQL, Redis"
                />
              </el-form-item>
            </div>
            <el-form-item label="项目描述">
              <el-input
                v-model="item.description"
                type="textarea"
                :rows="3"
                maxlength="1000"
                show-word-limit
                placeholder="项目背景、你的职责、核心实现"
              />
            </el-form-item>
            <el-form-item label="项目成果">
              <el-input
                v-model="item.achievements"
                type="textarea"
                :rows="2"
                maxlength="500"
                show-word-limit
                placeholder="尽量用数字量化，如：支撑 1 万日活"
              />
            </el-form-item>
          </div>
        </el-tab-pane>

        <el-tab-pane label="技能" name="skills">
          <div class="list-toolbar">
            <span>技能 {{ form.skills.length }} 项</span>
            <el-button type="primary" plain :disabled="readonly" @click="addSkill">
              <el-icon><Plus /></el-icon> 添加技能
            </el-button>
          </div>

          <div v-if="!form.skills.length" class="list-empty card">
            还没有技能，点击「添加技能」补全。
          </div>

          <div
            v-for="(item, index) in form.skills"
            :key="item._key"
            class="skill-row card"
            :class="{ 'readonly-fields': readonly }"
          >
            <el-input v-model="item.skillName" maxlength="50" placeholder="如：Java" />
            <el-select v-model="item.level" placeholder="掌握程度" style="width: 130px">
              <el-option
                v-for="level in SKILL_LEVELS"
                :key="level"
                :label="level"
                :value="level"
              />
            </el-select>
            <el-button text type="danger" :disabled="readonly" @click="removeItem('skills', index)">
              删除
            </el-button>
          </div>
        </el-tab-pane>
      </el-tabs>

      <div class="edit-footer">
        <el-button @click="goBack">返回</el-button>
        <el-button type="primary" :loading="saving" :disabled="readonly" @click="save">
          保存简历
        </el-button>
      </div>
    </template>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Plus, WarningFilled } from '@element-plus/icons-vue'
import { getResume, updateResume } from '@/api/resume'
import { EDUCATION_LEVELS, PARSE_STATUS, SKILL_LEVELS } from '@/utils/enums'
import { fromNow } from '@/utils/format'
import StatusTag from '@/components/StatusTag.vue'

const route = useRoute()
const router = useRouter()

const resumeId = route.params.id
const resume = ref(null)
const loading = ref(true)
const loadError = ref(false)
const saving = ref(false)
const activeTab = ref('basic')
const parseStatus = computed(() => resume.value?.parseStatus || '')
const readonly = computed(() => parseStatus.value === 'PARSING')

const form = reactive({
  title: '',
  basic: {
    fullName: '',
    phone: '',
    email: '',
    city: '',
    yearsExp: null,
    educationLevel: '',
    jobIntention: '',
    selfEvaluation: '',
  },
  educations: [],
  experiences: [],
  projects: [],
  skills: [],
})

let keySeed = 0
function nextKey() {
  keySeed += 1
  return `row-${keySeed}`
}

function withKey(item) {
  return { ...item, _key: nextKey() }
}

function applyResume(data) {
  resume.value = data
  form.title = data.title || ''
  form.basic = {
    fullName: data.basic?.fullName || '',
    phone: data.basic?.phone || '',
    email: data.basic?.email || '',
    city: data.basic?.city || '',
    yearsExp: data.basic?.yearsExp != null ? Number(data.basic.yearsExp) : null,
    educationLevel: data.basic?.educationLevel || '',
    jobIntention: data.basic?.jobIntention || '',
    selfEvaluation: data.basic?.selfEvaluation || '',
  }
  form.educations = (data.educations || []).map(withKey)
  form.experiences = (data.experiences || []).map(withKey)
  form.projects = (data.projects || []).map(withKey)
  form.skills = (data.skills || []).map(withKey)
}

async function load() {
  loading.value = true
  loadError.value = false
  try {
    applyResume(await getResume(resumeId))
  } catch {
    loadError.value = true
  } finally {
    loading.value = false
  }
}

function addEducation() {
  form.educations.push(
    withKey({
      school: '',
      major: '',
      degree: '',
      startDate: '',
      endDate: '',
      description: '',
    }),
  )
}

function addExperience() {
  form.experiences.push(
    withKey({
      company: '',
      position: '',
      startDate: '',
      endDate: '',
      description: '',
      achievements: '',
    }),
  )
}

function addProject() {
  form.projects.push(
    withKey({
      projectName: '',
      roleName: '',
      startDate: '',
      endDate: '',
      description: '',
      techStack: '',
      achievements: '',
    }),
  )
}

function addSkill() {
  form.skills.push(withKey({ skillName: '', level: '熟悉' }))
}

function removeItem(listName, index) {
  form[listName].splice(index, 1)
}

function clean(value) {
  const text = typeof value === 'string' ? value.trim() : value
  return text === '' || text === undefined ? null : text
}

function buildPayload() {
  return {
    title: form.title.trim(),
    basic: {
      fullName: clean(form.basic.fullName),
      phone: clean(form.basic.phone),
      email: clean(form.basic.email),
      city: clean(form.basic.city),
      yearsExp: form.basic.yearsExp === '' ? null : form.basic.yearsExp,
      educationLevel: clean(form.basic.educationLevel),
      jobIntention: clean(form.basic.jobIntention),
      selfEvaluation: clean(form.basic.selfEvaluation),
    },
    educations: form.educations.map((item, index) => ({
      ...(item.id ? { id: item.id } : {}),
      school: clean(item.school),
      major: clean(item.major),
      degree: clean(item.degree),
      startDate: clean(item.startDate),
      endDate: clean(item.endDate),
      description: clean(item.description),
      sortOrder: index,
    })),
    experiences: form.experiences.map((item, index) => ({
      ...(item.id ? { id: item.id } : {}),
      company: clean(item.company),
      position: clean(item.position),
      startDate: clean(item.startDate),
      endDate: clean(item.endDate),
      description: clean(item.description),
      achievements: clean(item.achievements),
      sortOrder: index,
    })),
    projects: form.projects.map((item, index) => ({
      ...(item.id ? { id: item.id } : {}),
      projectName: clean(item.projectName),
      roleName: clean(item.roleName),
      startDate: clean(item.startDate),
      endDate: clean(item.endDate),
      description: clean(item.description),
      techStack: clean(item.techStack),
      achievements: clean(item.achievements),
      sortOrder: index,
    })),
    skills: form.skills.map((item, index) => ({
      ...(item.id ? { id: item.id } : {}),
      skillName: clean(item.skillName),
      level: clean(item.level),
      sortOrder: index,
    })),
  }
}

async function save() {
  if (saving.value || readonly.value) return
  if (!form.title.trim()) {
    ElMessage.warning('简历名称不能为空')
    return
  }
  if (form.title.trim().length > 50) {
    ElMessage.warning('简历名称最多 50 字')
    return
  }

  saving.value = true
  try {
    const data = await updateResume(resumeId, buildPayload())
    applyResume(data)
    ElMessage.success('保存成功')
  } catch {
    // 错误提示由请求层统一处理
  } finally {
    saving.value = false
  }
}

function goBack() {
  router.push('/app/resumes')
}

onMounted(() => {
  load()
})
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;

.edit-top {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 24px;
  padding: 20px 22px;
  margin-bottom: 16px;
}

.back-btn {
  padding-left: 0;
  color: $text-secondary;
}

.title-line {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 8px;
}

.title-input {
  width: 360px;

  :deep(.el-input__wrapper) {
    box-shadow: none;
    padding-left: 0;

    &:hover,
    &.is-focus {
      box-shadow: none;
    }
  }

  :deep(.el-input__inner) {
    font-size: 22px;
    font-weight: 650;
  }
}

.edit-meta {
  margin-top: 8px;
  color: $text-secondary;
  font-size: 12px;
}

.edit-top-right {
  display: flex;
  align-items: center;
  gap: 18px;
}

.completeness-box {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  line-height: 1.2;

  span {
    color: $text-secondary;
    font-size: 11px;
  }

  strong {
    margin-top: 2px;
    color: $text-primary;
    font-size: 24px;
  }

  small {
    color: $text-secondary;
    font-size: 11px;
  }
}

.edit-alert {
  margin-bottom: 16px;
}

.edit-tabs {
  :deep(.el-tabs__header) {
    margin-bottom: 18px;
  }

  :deep(.el-tabs__item) {
    font-size: 14px;
  }
}

.form-card {
  padding: 24px;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 0 20px;
}

.span-2 {
  grid-column: span 2;
}

.list-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
  color: $text-secondary;
  font-size: 13px;
}

.list-empty {
  padding: 28px;
  color: $text-placeholder;
  font-size: 13px;
  text-align: center;
}

.item-card {
  padding: 20px 22px;
  margin-bottom: 14px;
}

.item-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
  font-size: 13px;
  font-weight: 600;
}

.date-range {
  display: flex;
  align-items: center;
  gap: 8px;
  width: 100%;

  :deep(.el-date-editor) {
    flex: 1;
    min-width: 0;
  }

  span {
    color: $text-placeholder;
  }
}

.skill-row {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  margin-bottom: 10px;
}

.edit-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 22px;
}

.readonly-fields {
  pointer-events: none;
  opacity: 0.62;
}

.loading-stack {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.skeleton-card {
  height: 120px;
  background: linear-gradient(90deg, #f1f5f9 25%, #e2e8f0 37%, #f1f5f9 63%);
  background-size: 400% 100%;
  animation: shimmer 1.4s ease infinite;

  &.tall {
    height: 320px;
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
  padding: 56px;
  color: $text-secondary;

  h3 {
    color: $text-primary;
    font-size: 16px;
  }
}
</style>