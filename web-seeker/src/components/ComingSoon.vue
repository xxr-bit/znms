<template>
  <div class="page">
    <PageHeader :title="title" :subtitle="subtitle" />
    <section class="coming-card card">
      <span class="coming-icon">
        <el-icon :size="34"><Tools /></el-icon>
      </span>
      <h2>{{ title }}正在开发中</h2>
      <p>页面结构、接口调用与交互规则已按 02 / 03 文档设计，将在下一批提交中实现。</p>
      <el-button type="primary" @click="$router.push('/app/dashboard')">返回工作台</el-button>
    </section>
  </div>
</template>

<script setup>
import { Tools } from '@element-plus/icons-vue'
import PageHeader from '@/components/PageHeader.vue'

defineProps({
  title: { type: String, required: true },
  subtitle: { type: String, default: '' },
})
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;

.coming-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 80px 32px;
  text-align: center;

  h2 {
    margin-top: 18px;
    font-size: 20px;
  }

  p {
    max-width: 440px;
    margin: 10px 0 24px;
    color: $text-secondary;
    font-size: 13px;
    line-height: 1.8;
  }
}

.coming-icon {
  display: grid;
  place-items: center;
  width: 72px;
  height: 72px;
  color: $primary;
  background: $primary-light;
  border-radius: 22px;
}
</style>