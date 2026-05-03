<template>
  <div class="page-shell">
    <NavBar />
    <div class="page-container">
      <div class="section-header">
        <h2>AI 学习分析</h2>
        <el-button type="primary" :loading="loading" :disabled="loading" @click="handleAnalyze">开始分析</el-button>
      </div>

      <el-alert
        title="这个模块更适合做学习复盘、薄弱点分析和阶段建议，不适合普通闲聊。"
        type="warning" :closable="false" show-icon style="margin-bottom: 16px"
      />

      <div class="grid-two ai-layout">
        <el-card shadow="hover">
          <template #header>
            <div class="section-header" style="margin-bottom: 0"><span>AI 接口配置</span></div>
          </template>

          <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
            <el-form-item label="Base URL" prop="baseUrl">
              <el-input v-model="form.baseUrl" placeholder="例如 https://api.openai.com/v1" />
            </el-form-item>
            <el-form-item label="API Key" prop="apiKey">
              <el-input v-model="form.apiKey" type="password" show-password placeholder="输入你的 API Key" />
            </el-form-item>
            <el-form-item label="模型名称" prop="model">
              <el-input v-model="form.model" placeholder="例如 gpt-4o-mini / deepseek-chat" />
            </el-form-item>
            <el-form-item label="补充要求">
              <el-input v-model="form.extraPrompt" type="textarea" :rows="6" maxlength="2000" show-word-limit
                placeholder="例如：请重点分析我最近为什么总是完不成数学计划，并给我一个未来 7 天的修正建议" />
            </el-form-item>
          </el-form>

          <el-alert
            title="系统会读取当前登录用户的学习计划、错题、统计数据和推荐结果，并发送到你配置的 AI 接口。API Key 仅保存在当前浏览器会话中，关闭浏览器后自动清除。"
            type="info" :closable="false" show-icon
          />

          <div class="prompt-examples">
            <div class="example-title">推荐补充要求</div>
            <el-space wrap>
              <el-button text @click="form.extraPrompt = '请重点分析我的拖延问题，并给出未来 7 天可执行的学习安排。'">拖延分析</el-button>
              <el-button text @click="form.extraPrompt = '请重点分析数学和编程的薄弱点，并告诉我先补哪一部分。'">薄弱点排序</el-button>
              <el-button text @click="form.extraPrompt = '请根据计划完成率和错题分布，给我一份考前冲刺建议。'">考前冲刺</el-button>
            </el-space>
          </div>
        </el-card>

        <el-card shadow="hover">
          <template #header>
            <div class="section-header" style="margin-bottom: 0">
              <span>分析结果</span>
              <el-tag v-if="result.model">{{ result.model }}</el-tag>
            </div>
          </template>

          <el-empty v-if="!result.content && !loading" description="填写 AI 配置后开始分析" />
          <el-skeleton v-if="loading" :rows="12" animated />
          <div v-if="result.content && !loading" class="analysis-content">
            <div class="result-tip">以下内容由 AI 根据当前账号的计划、错题、统计和推荐数据生成。</div>
            <pre>{{ result.content }}</pre>
          </div>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import NavBar from '@/components/NavBar.vue'
import { analyzeLearning } from '@/api/ai'

const formRef = ref()
const loading = ref(false)
const result = reactive({ model: '', content: '' })

const loadFromSession = (key) => {
  try { return sessionStorage.getItem(`ai.${key}`) } catch { return '' }
}
const saveToSession = (key, value) => {
  try { sessionStorage.setItem(`ai.${key}`, value) } catch {}
}

const form = reactive({
  baseUrl: loadFromSession('baseUrl'),
  apiKey: loadFromSession('apiKey'),
  model: loadFromSession('model'),
  extraPrompt: ''
})

const rules = {
  baseUrl: [{ required: true, message: '请输入 Base URL', trigger: 'blur' }],
  apiKey: [{ required: true, message: '请输入 API Key', trigger: 'blur' }],
  model: [{ required: true, message: '请输入模型名称', trigger: 'blur' }]
}

const handleAnalyze = async () => {
  await formRef.value.validate()
  loading.value = true
  Object.assign(result, { model: '', content: '' })
  try {
    saveToSession('baseUrl', form.baseUrl)
    saveToSession('apiKey', form.apiKey)
    saveToSession('model', form.model)
    const res = await analyzeLearning(form)
    Object.assign(result, res.data)
    ElMessage.success('分析完成')
  } catch {
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.ai-layout { align-items: start }
.prompt-examples { margin-top: 16px; padding-top: 16px; border-top: 1px solid #e5e7eb }
.example-title { margin-bottom: 10px; color: #475569; font-size: 13px }
.analysis-content { min-height: 420px }
.result-tip { margin-bottom: 14px; padding: 10px 12px; border-radius: 10px; background: #eff6ff; color: #1d4ed8; font-size: 13px }
.analysis-content pre { margin: 0; white-space: pre-wrap; word-break: break-word; line-height: 1.8; font-family: inherit }
</style>