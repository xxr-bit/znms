<template>
  <div class="page">
    <PageHeader title="简历中心" subtitle="上传、解析并维护你的简历，最多 10 份">
      <el-tooltip
        content="最多 10 份简历"
        :disabled="resumes.length < 10"
        placement="top"
      >
        <span>
          <el-button
            type="primary"
            :disabled="uploadDisabled"
            :loading="uploading"
            @click="triggerUpload"
          >
            <el-icon><UploadFilled /></el-icon>
            上传简历
          </el-button>
        </span>
      </el-tooltip>
    </PageHeader>

    <input
      ref="fileInput"
      type="file"
      accept=".pdf,.docx,application/pdf,application/vnd.openxmlformats-officedocument.wordprocessingml.document"
      hidden
      @change="onFileChange"
    />

    <section v-if="uploading" class="upload-card card">
      <div class="upload-head">
        <span class="upload-icon"><el-icon><UploadFilled /></el-icon></span>
        <div>
          <strong>正在上传简历</strong>
          <p>上传成功后会自动开始解析，请稍候。</p>
        </div>
        <span class="upload-percent">{{ uploadProgress }}%</span>
      </div>
      <el-progress :percentage="uploadProgress" :stroke-width="6" :show-text="false" />
    </section>

    <div v-if="loading" class="resume-grid">
      <div v-for="n in 4" :key="n" class="resume-card skeleton-card card"></div>
    </div>

    <section v-else-if="loadError" class="error-card card">
      <el-icon :size="34"><WarningFilled /></el-icon>
      <h3>加载失败，请检查网络</h3>
      <el-button type="primary" @click="load">重试</el-button>
    </section>

    <section v-else-if="!resumes.length" class="empty-wrap card">
      <EmptyState
        title="还没有简历"
        description="支持 PDF / DOCX，单份不超过 10MB。上传后 AI 会自动解析成结构化信息。"
        action-text="上传简历"
        :icon="DocumentAdd"
        @action="triggerUpload"
      />
    </section>

    <div v-else class="resume-grid">
      <article v-for="item in resumes" :key="item.id" class="resume-card card">
        <header class="resume-head">
          <span class="file-icon" :class="item.fileType">
            <el-icon><Document /></el-icon>
          </span>
          <div class="resume-title">
            <h3>{{ item.title }}</h3>
            <p>{{ item.fileName }} · {{ formatFileSize(item.fileSize) }}</p>
          </div>
          <span v-if="item.isDefault" class="default-pill">默认</span>
          <StatusTag :value="item.parseStatus" :map="PARSE_STATUS" />
        </header>

        <div class="completeness">
          <div class="completeness-head">
            <span>完整度</span>
            <strong>
              {{ item.completenessScore ?? '—' }}
              <small v-if="item.completenessLabel">· {{ item.completenessLabel }}</small>
            </strong>
          </div>
          <el-progress
            :percentage="item.completenessScore || 0"
            :stroke-width="6"
            :show-text="false"
            color="#4f46e5"
          />
        </div>

        <div v-if="item.parseStatus === 'PARSING'" class="status-hint parsing">
          <el-icon class="is-loading"><Loading /></el-icon>
          解析中，请稍候…
        </div>
        <div v-else-if="item.parseStatus === 'PENDING'" class="status-hint">
          排队中，即将开始解析
        </div>
        <div v-else-if="item.parseStatus === 'FAILED'" class="status-hint failed">
          {{ item.parseError || '解析失败，可手动填写或重试解析' }}
        </div>
        <div v-else class="status-hint success">
          更新于 {{ fromNow(item.updatedAt) }}
        </div>

        <footer class="resume-actions">
          <el-button
            text
            type="primary"
            :disabled="item.parseStatus === 'PARSING'"
            @click="edit(item)"
          >
            编辑
          </el-button>
          <el-button
            v-if="item.parseStatus === 'SUCCESS'"
            text
            :disabled="item.isDefault"
            @click="makeDefault(item)"
          >
            {{ item.isDefault ? '默认简历' : '设为默认' }}
          </el-button>
          <el-button
            v-if="item.parseStatus === 'FAILED'"
            text
            type="warning"
            @click="retry(item)"
          >
            重试解析
          </el-button>
          <el-button
            text
            type="danger"
            :disabled="item.parseStatus === 'PARSING'"
            @click="remove(item)"
          >
            删除
          </el-button>
        </footer>
      </article>
    </div>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Document,
  DocumentAdd,
  Loading,
  UploadFilled,
  WarningFilled,
} from '@element-plus/icons-vue'
import {
  deleteResume,
  getResumeStatus,
  listResumes,
  retryParse,
  setDefaultResume,
  uploadResume,
} from '@/api/resume'
import { PARSE_STATUS } from '@/utils/enums'
import { completenessLabel, formatFileSize, fromNow } from '@/utils/format'
import EmptyState from '@/components/EmptyState.vue'
import PageHeader from '@/components/PageHeader.vue'
import StatusTag from '@/components/StatusTag.vue'

const router = useRouter()

const fileInput = ref(null)
const resumes = ref([])
const loading = ref(true)
const loadError = ref(false)
const uploading = ref(false)
const uploadProgress = ref(0)

const polling = new Map()
let pollTimer = null

const uploadDisabled = computed(() => uploading.value || resumes.value.length >= 10)

function triggerUpload() {
  if (resumes.value.length >= 10) {
    ElMessage.warning('最多 10 份简历')
    return
  }
  if (uploading.value) return
  fileInput.value?.click()
}

function validateFile(file) {
  const name = file.name.toLowerCase()
  if (!name.endsWith('.pdf') && !name.endsWith('.docx')) {
    ElMessage.error('仅支持 PDF / DOCX 格式')
    return false
  }
  if (file.size > 10 * 1024 * 1024) {
    ElMessage.error('文件不能超过 10MB')
    return false
  }
  return true
}

async function onFileChange(event) {
  const file = event.target.files?.[0]
  event.target.value = ''
  if (!file || !validateFile(file)) return

  uploading.value = true
  uploadProgress.value = 0
  try {
    const created = await uploadResume(file, {
      onProgress: (value) => {
        uploadProgress.value = value
      },
    })
    ElMessage.success('上传成功，正在解析')
    await load({ silent: true })
    if (created?.id) {
      polling.set(created.id, Date.now())
      startPolling()
    }
  } catch {
    // 错误提示由请求层统一处理
  } finally {
    uploading.value = false
    uploadProgress.value = 0
  }
}

async function load({ silent = false } = {}) {
  if (!silent) {
    loading.value = true
    loadError.value = false
  }
  try {
    const data = await listResumes()
    resumes.value = data || []
    syncPolling()
  } catch {
    if (!silent) loadError.value = true
  } finally {
    if (!silent) loading.value = false
  }
}

function syncPolling() {
  for (const item of resumes.value) {
    if (
      (item.parseStatus === 'PENDING' || item.parseStatus === 'PARSING') &&
      !polling.has(item.id)
    ) {
      polling.set(item.id, Date.now())
    }
  }
  if (polling.size) startPolling()
}

function startPolling() {
  if (pollTimer) return
  pollTimer = window.setInterval(tickPolling, 2000)
}

function stopPolling() {
  if (pollTimer) {
    window.clearInterval(pollTimer)
    pollTimer = null
  }
}

async function tickPolling() {
  if (document.hidden || !polling.size) return

  for (const [id, startedAt] of Array.from(polling.entries())) {
    if (Date.now() - startedAt > 120000) {
      polling.delete(id)
      ElMessage.warning('解析超时，请重试或手动填写')
      continue
    }

    try {
      const status = await getResumeStatus(id)
      const item = resumes.value.find((resume) => resume.id === id)
      if (item) {
        item.parseStatus = status.parseStatus
        item.parseError = status.parseError
        if (status.completenessScore != null) {
          item.completenessScore = status.completenessScore
          item.completenessLabel = completenessLabel(status.completenessScore)
        }
      }

      if (status.parseStatus === 'SUCCESS') {
        polling.delete(id)
        ElMessage.success(`${item?.title || '简历'}解析完成`)
      } else if (status.parseStatus === 'FAILED') {
        polling.delete(id)
        ElMessage.warning(`${item?.title || '简历'}解析失败，可手动填写或重试解析`)
      }
    } catch {
      // 单次查询失败不终止轮询，等待下一次
    }
  }

  if (!polling.size) stopPolling()
}

function onVisibilityChange() {
  if (!document.hidden) {
    tickPolling()
  }
}

function edit(item) {
  router.push(`/app/resumes/${item.id}`)
}

async function makeDefault(item) {
  await setDefaultResume(item.id)
  ElMessage.success('已设为默认简历')
  await load({ silent: true })
}

async function retry(item) {
  await retryParse(item.id)
  ElMessage.success('已重新提交解析')
  polling.set(item.id, Date.now())
  startPolling()
  await load({ silent: true })
}

async function remove(item) {
  try {
    await ElMessageBox.confirm(
      `确定删除「${item.title}」吗？删除后不可恢复。`,
      '删除简历',
      { type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消' },
    )
  } catch {
    return
  }

  await deleteResume(item.id)
  polling.delete(item.id)
  ElMessage.success('已删除简历')
  await load({ silent: true })
}

onMounted(() => {
  load()
  document.addEventListener('visibilitychange', onVisibilityChange)
})

onBeforeUnmount(() => {
  document.removeEventListener('visibilitychange', onVisibilityChange)
  stopPolling()
})
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;

.upload-card {
  margin-bottom: 18px;
  padding: 18px 20px;
}

.upload-head {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;

  strong {
    font-size: 14px;
  }

  p {
    margin-top: 3px;
    color: $text-secondary;
    font-size: 12px;
  }
}

.upload-icon {
  display: grid;
  place-items: center;
  width: 40px;
  height: 40px;
  color: $primary;
  font-size: 19px;
  background: $primary-light;
  border-radius: 11px;
}

.upload-percent {
  margin-left: auto;
  color: $primary;
  font-size: 14px;
  font-weight: 600;
}

.resume-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 18px;
}

.resume-card {
  position: relative;
  display: flex;
  flex-direction: column;
  padding: 20px;
}

.resume-head {
  display: flex;
  align-items: flex-start;
  gap: 12px;
}

.file-icon {
  display: grid;
  place-items: center;
  flex: none;
  width: 42px;
  height: 42px;
  color: $primary;
  font-size: 20px;
  background: $primary-light;
  border-radius: 11px;

  &.docx {
    color: #2563eb;
    background: #eff6ff;
  }
}

.resume-title {
  min-width: 0;
  flex: 1;

     h3 {
    overflow: hidden;
    font-size: 15px;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  p {
    margin-top: 4px;
    overflow: hidden;
    color: $text-secondary;
    font-size: 12px;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
}

.default-pill {
  flex: none;
  padding: 2px 8px;
  color: $primary;
  font-size: 10px;
  font-weight: 600;
  background: $primary-light;
  border-radius: 999px;
}

.completeness {
  margin-top: 20px;
}

.completeness-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin-bottom: 8px;
  color: $text-secondary;
  font-size: 12px;

  strong {
    color: $text-primary;
    font-size: 15px;

    small {
      color: $text-secondary;
      font-size: 11px;
      font-weight: 400;
    }
  }
}

.status-hint {
  display: flex;
  align-items: center;
  gap: 6px;
  min-height: 20px;
  margin-top: 14px;
  color: $text-secondary;
  font-size: 12px;

  &.parsing {
    color: $warning;
  }

  &.failed {
    color: $danger;
  }

  &.success {
    color: $text-placeholder;
  }
}

.resume-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 2px;
  margin-top: 14px;
  padding-top: 12px;
  border-top: 1px solid $border-light;
}

.empty-wrap {
  padding: 14px;
}

.skeleton-card {
  height: 230px;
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
  gap: 14px;
  padding: 56px;
  color: $text-secondary;

  h3 {
    color: $text-primary;
    font-size: 16px;
  }
}
</style>