<template>
  <div class="page-shell">
    <NavBar />
    <div class="page-container">
      <div class="section-header">
        <h2>个性化推荐</h2>
        <el-button :loading="loading" @click="load">刷新</el-button>
      </div>

      <el-skeleton v-if="loading" :rows="6" animated />

      <div v-if="!loading && list.length" class="grid-two">
        <el-card v-for="item in list" :key="item.id" shadow="hover">
          <template #header>
            <div class="section-header" style="margin-bottom: 0">
              <span>{{ item.title }}</span>
              <el-tag>{{ item.subject }}</el-tag>
            </div>
          </template>
          <p>{{ item.content }}</p>
          <p>标签：{{ item.tags }}</p>
          <p>难度：{{ item.difficulty }}</p>
          <el-link v-if="isValidUrl(item.url)" :href="item.url" target="_blank" rel="noopener noreferrer" type="primary">
            查看资料
          </el-link>
        </el-card>
      </div>

      <el-empty v-if="!loading && !list.length" description="暂无推荐内容，请先添加带标签的错题" />
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import NavBar from '@/components/NavBar.vue'
import { getRecommendList } from '@/api/recommend'

const list = ref([])
const loading = ref(false)

const isValidUrl = (url) => {
  if (!url) return false
  try {
    const { protocol } = new URL(url)
    return protocol === 'http:' || protocol === 'https:'
  } catch { return false }
}

const load = async () => {
  loading.value = true
  try {
    const res = await getRecommendList()
    list.value = res.data
  } catch {
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>