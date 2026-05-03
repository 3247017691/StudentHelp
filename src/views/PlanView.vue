<template>
  <div class="page-shell">
    <NavBar />
    <div class="page-container">
      <div class="section-header">
        <h2>学习计划</h2>
        <el-button type="primary" @click="openCreate">新增计划</el-button>
      </div>

      <el-card shadow="never" style="margin-bottom: 18px">
        <el-form inline>
          <el-form-item label="日期">
            <el-date-picker v-model="filters.planDate" type="date" value-format="YYYY-MM-DD" />
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="filters.status" clearable style="width: 180px">
              <el-option label="未开始" :value="0" />
              <el-option label="进行中" :value="1" />
              <el-option label="已完成" :value="2" />
            </el-select>
          </el-form-item>
          <el-button type="primary" :loading="loading" @click="loadPlans">查询</el-button>
          <el-button @click="resetFilters">重置</el-button>
        </el-form>
      </el-card>

      <div v-if="plans.length" class="grid-two">
        <PlanCard v-for="plan in plans" :key="plan.planId" :plan="plan"
          @edit="openEdit" @check="openCheck" @delete="handleDelete" />
      </div>
      <el-empty v-else-if="!loading" description="暂无学习计划，点击上方按钮创建" />

      <PlanFormDialog v-model:visible="dialogVisible" :model-value="currentPlan" :is-edit="isEdit" @submit="handleSubmit" />

      <el-dialog v-model="checkVisible" title="计划打卡" width="420px">
        <el-form label-width="88px">
          <el-form-item label="学习分钟">
            <el-input-number v-model="checkMinutes" :min="1" :max="600" style="width: 100%" />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="checkVisible = false">取消</el-button>
          <el-button type="success" :loading="submitting" :disabled="submitting" @click="submitCheck">确认打卡</el-button>
        </template>
      </el-dialog>
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import NavBar from '@/components/NavBar.vue'
import PlanCard from '@/components/PlanCard.vue'
import PlanFormDialog from '@/components/PlanFormDialog.vue'
import { addPlan, checkPlan, deletePlan, getPlanList, updatePlan } from '@/api/plan'

const plans = ref([])
const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const checkVisible = ref(false)
const isEdit = ref(false)
const currentPlan = ref({})
const selectedPlanId = ref(null)
const checkMinutes = ref(30)

const filters = reactive({ planDate: '', status: null })

const buildParams = () => {
  const params = {}
  if (filters.planDate) params.planDate = filters.planDate
  if (filters.status != null) params.status = filters.status
  return params
}

const loadPlans = async () => {
  loading.value = true
  try {
    const res = await getPlanList(buildParams())
    plans.value = res.data
  } catch {
  } finally {
    loading.value = false
  }
}

const openCreate = () => {
  isEdit.value = false
  currentPlan.value = { title: '', subject: '', targetMinutes: 60, planDate: '' }
  dialogVisible.value = true
}

const openEdit = (plan) => {
  isEdit.value = true
  currentPlan.value = { ...plan }
  dialogVisible.value = true
}

const handleSubmit = async (form) => {
  submitting.value = true
  try {
    isEdit.value
      ? await updatePlan(currentPlan.value.planId, form)
      : await addPlan(form)
    ElMessage.success(isEdit.value ? '计划更新成功' : '计划创建成功')
    dialogVisible.value = false
    await loadPlans()
  } catch {
  } finally {
    submitting.value = false
  }
}

const openCheck = (plan) => {
  selectedPlanId.value = plan.planId
  checkMinutes.value = 30
  checkVisible.value = true
}

const submitCheck = async () => {
  submitting.value = true
  try {
    await checkPlan(selectedPlanId.value, { minutes: checkMinutes.value })
    ElMessage.success('打卡成功')
    checkVisible.value = false
    await loadPlans()
  } catch {
  } finally {
    submitting.value = false
  }
}

const handleDelete = async (plan) => {
  try {
    await ElMessageBox.confirm(`确定删除计划"${plan.title}"吗？`, '删除确认', { type: 'warning' })
    await deletePlan(plan.planId)
    ElMessage.success('删除成功')
    await loadPlans()
  } catch {
  }
}

const resetFilters = () => {
  Object.assign(filters, { planDate: '', status: null })
  loadPlans()
}

onMounted(loadPlans)
</script>