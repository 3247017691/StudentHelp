<template>
  <div class="page-shell">
    <NavBar />
    <div class="page-container">
      <div class="section-header">
        <h2>学习统计</h2>
        <el-button :loading="loading" @click="loadStats">刷新</el-button>
      </div>
      <div class="grid-two">
        <div class="chart-box">
          <el-skeleton v-if="loading" :rows="8" animated />
          <div v-show="!loading && !noDaily" ref="dailyRef" style="width: 100%; height: 100%"></div>
          <el-empty v-if="!loading && noDaily" description="暂无学习记录" />
        </div>
        <div class="chart-box">
          <el-skeleton v-if="loading" :rows="8" animated />
          <div v-show="!loading && !noSubject" ref="subjectRef" style="width: 100%; height: 100%"></div>
          <el-empty v-if="!loading && noSubject" description="暂无错题数据" />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import * as echarts from 'echarts'
import { nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import NavBar from '@/components/NavBar.vue'
import { getDailyStat, getSubjectStat } from '@/api/stat'

const dailyRef = ref(null)
const subjectRef = ref(null)
const loading = ref(false)
const noDaily = ref(false)
const noSubject = ref(false)
let dailyChart = null
let subjectChart = null

const initChart = (domRef, existing) => {
  if (existing) return existing
  if (!domRef.value) return null
  return echarts.init(domRef.value)
}

const buildDailyOption = (dates, durations) => ({
  title: { text: '最近7天学习时长' },
  tooltip: { trigger: 'axis' },
  xAxis: { type: 'category', data: dates },
  yAxis: { type: 'value', name: '分钟' },
  series: [{ type: 'line', smooth: true, data: durations, areaStyle: {} }]
})

const buildSubjectOption = (data) => ({
  title: { text: '错题科目分布' },
  tooltip: { trigger: 'item' },
  series: [{ type: 'pie', radius: '65%', data }]
})

const loadStats = async () => {
  loading.value = true
  noDaily.value = false
  noSubject.value = false
  try {
    const [dailyRes, subjectRes] = await Promise.all([getDailyStat(), getSubjectStat()])
    await nextTick()

    const hasDaily = dailyRes.data.durations?.some(d => d > 0)
    if (hasDaily) {
      dailyChart = initChart(dailyRef, dailyChart)
      dailyChart?.setOption(buildDailyOption(dailyRes.data.dates, dailyRes.data.durations))
    } else {
      noDaily.value = true
    }

    const hasSubject = subjectRes.data?.length > 0
    if (hasSubject) {
      subjectChart = initChart(subjectRef, subjectChart)
      subjectChart?.setOption(buildSubjectOption(subjectRes.data))
    } else {
      noSubject.value = true
    }
  } catch {
  } finally {
    loading.value = false
  }
}

let resizeTimer = null
const handleResize = () => {
  clearTimeout(resizeTimer)
  resizeTimer = setTimeout(() => {
    dailyChart?.resize()
    subjectChart?.resize()
  }, 200)
}

onMounted(() => {
  loadStats()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  dailyChart?.dispose()
  subjectChart?.dispose()
})
</script>