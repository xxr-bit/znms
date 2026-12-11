<template>
  <div class="page company-page">
    <PageHeader title="企业资料" subtitle="维护企业基本信息与审核状态" />

    <div v-if="loading" class="card loading-card">
      <el-skeleton :rows="6" animated />
    </div>

    <section v-else-if="error" class="card error-card">
      <el-icon :size="32"><WarningFilled /></el-icon>
      <h3>企业资料加载失败</h3>
      <el-button type="primary" @click="load">重试</el-button>
    </section>

    <template v-else-if="company">
      <section class="audit-card card">
        <div>
          <span class="audit-label">审核状态</span>
          <StatusTag :value="company.auditStatus" :map="AUDIT_STATUS" />
        </div>
        <p v-if="company.auditStatus === 'REJECTED'" class="reject-reason">
          驳回原因：{{ company.auditRemark || '—' }}
        </p>
        <p v-else-if="company.auditStatus === 'PENDING'" class="pending-tip">
          企业正在审核中，当前仅可修改企业名称。
        </p>
        <p v-else class="approved-tip">
          企业已通过审核，可发布职位、查看人才库并发起邀约。
        </p>
      </section>

      <section class="card form-card">
        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-position="top"
        >
          <div class="form-grid">
            <el-form-item label="企业名称" prop="name">
              <el-input v-model="form.name" maxlength="100" placeholder="企业名称" />
            </el-form-item>
            <el-form-item label="行业" prop="industry">
              <el-input
                v-model="form.industry"
                maxlength="50"
                :disabled="restricted"
                placeholder="如：互联网 / 大数据"
              />
            </el-form-item>
            <el-form-item label="规模" prop="scale">
              <el-input
                v-model="form.scale"
                maxlength="50"
                :disabled="restricted"
                placeholder="如：100-499人"
              />
            </el-form-item>
            <el-form-item label="城市" prop="city">
              <el-input
                v-model="form.city"
                maxlength="50"
                :disabled="restricted"
                placeholder="如：济南"
              />
            </el-form-item>
          </div>

          <el-form-item label="企业简介" prop="description">
            <el-input
              v-model="form.description"
              type="textarea"
              :rows="6"
              maxlength="1000"
              show-word-limit
              :disabled="restricted"
              placeholder="介绍企业业务、团队与技术方向"
            />
          </el-form-item>

          <el-alert
            v-if="saveError"
            :title="saveError"
            type="error"
            :closable="false"
            show-icon
            class="save-alert"
          />

          <div class="form-actions">
            <el-button type="primary" :loading="saving" @click="save">保存</el-button>
          </div>
        </el-form>
      </section>
    </template>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { WarningFilled } from '@element-plus/icons-vue'
import { getAdminCompany, updateAdminCompany } from '@/api/company'
import { AUDIT_STATUS } from '@/utils/enums'
import PageHeader from '@/components/PageHeader.vue'
import StatusTag from '@/components/StatusTag.vue'

const loading = ref(true)
const error = ref(false)
const saving = ref(false)
const saveError = ref('')
const company = ref(null)
const formRef = ref(null)

const form = reactive({
  name: '',
  industry: '',
  scale: '',
  city: '',
  description: '',
})

const restricted = computed(
  () => company.value && company.value.auditStatus !== 'APPROVED',
)

const rules = {
  name: [
    { required: true, message: '请输入企业名称', trigger: 'blur' },
    { max: 100, message: '企业名称最多 100 字', trigger: 'blur' },
  ],
  description: [{ max: 1000, message: '企业简介最多 1000 字', trigger: 'blur' }],
}

function apply(data) {
  company.value = data
  form.name = data?.name || ''
  form.industry = data?.industry || ''
  form.scale = data?.scale || ''
  form.city = data?.city || ''
  form.description = data?.description || ''
}

async function load() {
  loading.value = true
  error.value = false
  try {
    apply(await getAdminCompany())
  } catch {
    error.value = true
  } finally {
    loading.value = false
  }
}

async function save() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  saving.value = true
  saveError.value = ''
  try {
    const payload = restricted.value
      ? { name: form.name.trim() }
      : {
          name: form.name.trim(),
          industry: form.industry.trim(),
          scale: form.scale.trim(),
          city: form.city.trim(),
          description: form.description.trim(),
        }
    apply(await updateAdminCompany(payload))
    ElMessage.success('企业资料已保存')
  } catch (err) {
    if (err.code === 1014) {
      saveError.value = '企业未通过审核，仅允许修改企业名称'
    } else {
      saveError.value = err.message || '保存失败，请稍后重试'
    }
  } finally {
    saving.value = false
  }
}

onMounted(load)
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;

.company-page {
  max-width: 960px;
}

.loading-card {
  padding: 26px;
}

.error-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  padding: 56px;
  color: $text-secondary;
}

.audit-card {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 18px 22px;
  margin-bottom: 16px;
}

.audit-label {
  margin-right: 10px;
  color: $text-secondary;
  font-size: 12px;
}

.reject-reason {
  color: $danger;
  font-size: 12px;
}

.pending-tip {
  color: $warning;
  font-size: 12px;
}

.approved-tip {
  color: $success;
  font-size: 12px;
}

.form-card {
  padding: 24px;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 0 18px;
}

.save-alert {
  margin-bottom: 14px;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 4px;
}
</style>