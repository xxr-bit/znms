<template>
  <div class="page-header">
    <div>
      <h1 class="page-title">{{ title }}</h1>
      <p v-if="subtitle" class="page-subtitle">{{ subtitle }}</p>
    </div>
    <div class="page-actions">
      <slot />
    </div>
  </div>
</template>

<script setup>
defineProps({
  title: { type: String, required: true },
  subtitle: { type: String, default: '' },
})
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;

.page-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 24px;
  margin-bottom: 22px;
}

.page-title {
  color: $text-primary;
  font-size: 24px;
  font-weight: 650;
  letter-spacing: -0.02em;
}

.page-subtitle {
  margin-top: 6px;
  color: $text-secondary;
  font-size: 13px;
}

.page-actions {
  display: flex;
  flex-shrink: 0;
  align-items: center;
  gap: 10px;
}
</style>