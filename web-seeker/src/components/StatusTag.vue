<template>
  <el-tag :type="tagType" size="small" effect="light" round>{{ label }}</el-tag>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  value: { type: [String, Number], default: '' },
  map: { type: Object, default: () => ({}) },
})

const item = computed(() => props.map?.[props.value] || { label: props.value || '—', type: 'info' })
const label = computed(() => item.value.label)
const tagType = computed(() => item.value.type || 'info')
</script>