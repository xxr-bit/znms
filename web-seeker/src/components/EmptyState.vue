<template>
  <div class="empty-state">
    <div class="empty-icon">
      <el-icon :size="40"><component :is="icon" /></el-icon>
    </div>
    <p class="empty-title">{{ title }}</p>
    <p v-if="description" class="empty-desc">{{ description }}</p>
    <el-button v-if="actionText" type="primary" @click="$emit('action')">
      {{ actionText }}
    </el-button>
  </div>
</template>

<script setup>
import { Document } from '@element-plus/icons-vue'

defineProps({
  icon: { type: [String, Object], default: () => Document },
  title: { type: String, default: '暂无内容' },
  description: { type: String, default: '' },
  actionText: { type: String, default: '' },
})

defineEmits(['action'])
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 56px 24px;
  text-align: center;
}

.empty-icon {
  display: grid;
  place-items: center;
  width: 76px;
  height: 76px;
  margin-bottom: 18px;
  color: $primary;
  background: $primary-light;
  border-radius: 24px;
}

.empty-title {
  color: $text-primary;
  font-size: 16px;
  font-weight: 600;
}

.empty-desc {
  margin: 8px 0 20px;
  color: $text-secondary;
  font-size: 13px;
}
</style>