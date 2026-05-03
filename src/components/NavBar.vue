<template>
  <div class="nav-wrap">
    <div class="page-container nav-inner">
      <div class="brand">智能学习辅助系统</div>
      <div class="nav-links">
        <RouterLink v-for="item in navItems" :key="item.path" :to="item.path" class="nav-link">
          {{ item.label }}
        </RouterLink>
      </div>
      <div class="user-actions">
        <span class="user-name">{{ userStore.userInfo?.nickname ?? userStore.userInfo?.username }}</span>
        <el-button type="primary" plain @click="handleLogout">退出</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { RouterLink, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const navItems = [
  { label: '首页', path: '/dashboard' },
  { label: '学习计划', path: '/plans' },
  { label: '错题本', path: '/wrongs' },
  { label: '推荐', path: '/recommend' },
  { label: 'AI分析', path: '/ai-analysis' },
  { label: '统计', path: '/statistics' }
]

const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('确定退出登录吗？', '退出确认', { type: 'warning' })
    userStore.logout()
    router.push('/login')
  } catch {}
}
</script>

<style scoped>
.nav-wrap {
  position: sticky;
  top: 0;
  z-index: 10;
  backdrop-filter: blur(10px);
  background: rgba(255, 255, 255, 0.85);
  border-bottom: 1px solid rgba(148, 163, 184, 0.2);
}

.nav-inner {
  min-height: 72px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.brand {
  font-size: 20px;
  font-weight: 700;
  color: #1d4ed8;
}

.nav-links {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.nav-link {
  padding: 10px 14px;
  border-radius: 999px;
  color: #334155;
}

.nav-link.router-link-active {
  background: #dbeafe;
  color: #1d4ed8;
  font-weight: 600;
}

.user-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-name {
  color: #475569;
  font-weight: 600;
}

@media (max-width: 768px) {
  .nav-inner {
    padding: 12px 0;
    align-items: flex-start;
    flex-direction: column;
  }
}
</style>