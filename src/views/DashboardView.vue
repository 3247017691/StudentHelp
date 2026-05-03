<template>
  <div class="page-shell">
    <NavBar />
    <div class="page-container">
      <div class="grid-two">
        <el-card shadow="hover">
          <template #header>
            <div class="section-header">
              <span>欢迎回来</span>
            </div>
          </template>
          <h2>{{ userStore.userInfo?.nickname ?? userStore.userInfo?.username }}</h2>
          <p>
            从这里快速查看今日学习状态、推荐资料和待完成事项。
          </p>
        </el-card>
        <el-card shadow="hover">
          <template #header>
            <div class="section-header">
              <span>系统概览</span>
            </div>
          </template>
          <p>学习计划、错题本、推荐模块和统计页面均已接入。</p>
          <el-space wrap>
            <el-tag type="primary">JWT 登录</el-tag>
            <el-tag type="success">计划管理</el-tag>
            <el-tag type="warning">错题管理</el-tag>
            <el-tag>统计图表</el-tag>
          </el-space>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup>
import NavBar from '@/components/NavBar.vue'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
</script>