<template>
  <el-card shadow="hover">
    <div class="wrong-top">
      <div>
        <h3>{{ wrong.subject }}</h3>
        <div class="wrong-tags">{{ wrong.tags || '未设置标签' }}</div>
      </div>
      <div class="top-actions">
        <el-button size="small" @click="$emit('edit', wrong)">编辑</el-button>
        <el-button type="danger" size="small" @click="$emit('delete', wrong)">删除</el-button>
      </div>
    </div>
    <div class="block"><strong>题目：</strong>{{ wrong.questionText }}</div>
    <div class="block"><strong>错误答案：</strong>{{ wrong.wrongAnswer }}</div>
    <div class="block"><strong>正确答案：</strong>{{ wrong.correctAnswer }}</div>
    <div class="block" v-if="wrong.errorReason"><strong>错误原因：</strong>{{ wrong.errorReason }}</div>
  </el-card>
</template>

<script setup>
defineProps({ wrong: { type: Object, required: true } })
</script>

<style scoped>
.wrong-top {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 12px;
}
.wrong-top h3 { margin: 0 0 6px }
.wrong-tags { color: #64748b }
.top-actions { display: flex; gap: 8px }
.block { margin-top: 10px; color: #334155; line-height: 1.7 }
</style>