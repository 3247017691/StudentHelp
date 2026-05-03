<template>
  <div class="auth-wrap">
    <el-card class="auth-card" shadow="never" style="text-align: center">
      <h1 style="font-size: 72px; margin: 0; color: #94a3b8">404</h1>
      <h2>页面不存在</h2>
      <p style="color: #64748b">你访问的页面不存在或已被移除</p>
      <el-button type="primary" @click="$router.push('/dashboard')">返回首页</el-button>
    </el-card>
  </div>
</template>
