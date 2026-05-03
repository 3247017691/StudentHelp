<template>
  <el-card shadow="hover">
    <div class="card-header">
      <div>
        <h3>{{ plan.title }}</h3>
        <div class="meta">{{ plan.subject }} · {{ plan.planDate }}</div>
      </div>
      <el-tag :type="tagType">{{ statusText(plan.status) }}</el-tag>
    </div>
    <el-progress :percentage="formatProgress(plan)" />
    <div class="progress-text">{{ plan.completedMinutes }}/{{ plan.targetMinutes }} 分钟</div>
    <div class="actions">
      <el-button size="small" @click="$emit('edit', plan)">编辑</el-button>
      <el-button size="small" type="success" @click="$emit('check', plan)">打卡</el-button>
      <el-button size="small" type="danger" @click="$emit('delete', plan)">删除</el-button>
    </div>
  </el-card>
</template>

<script setup>
import { computed } from 'vue'
import { formatProgress, statusText, STATUS } from '@/utils/format'

const props = defineProps({ plan: { type: Object, required: true } })

const TAG_MAP = { [STATUS.COMPLETED]: 'success', [STATUS.IN_PROGRESS]: 'warning' }
const tagType = computed(() => TAG_MAP[props.plan.status] ?? 'info')
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 16px;
}
.card-header h3 { margin: 0 0 6px }
.meta { color: #64748b }
.progress-text { margin-top: 10px; color: #475569 }
.actions { display: flex; gap: 10px; margin-top: 18px }
</style>