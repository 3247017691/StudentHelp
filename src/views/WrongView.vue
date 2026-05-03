<template>
  <div class="page-shell">
    <NavBar />
    <div class="page-container">
      <div class="section-header">
        <h2>错题本</h2>
        <el-button type="primary" @click="openCreate">新增错题</el-button>
      </div>

      <el-card shadow="never" style="margin-bottom: 18px">
        <el-form inline>
          <el-form-item label="科目">
            <el-input v-model="filters.subject" placeholder="输入科目筛选" />
          </el-form-item>
          <el-button type="primary" :loading="loading" @click="loadWrongs">查询</el-button>
          <el-button @click="resetFilters">重置</el-button>
        </el-form>
      </el-card>

      <div v-if="wrongs.length" class="grid-two">
        <WrongCard v-for="item in wrongs" :key="item.wrongId" :wrong="item"
          @edit="openEdit" @delete="handleDelete" />
      </div>
      <el-empty v-else-if="!loading" description="暂无错题记录，点击上方按钮添加" />

      <div v-if="total > size" style="display: flex; justify-content: flex-end; margin-top: 20px">
        <el-pagination layout="total, prev, pager, next, sizes"
          :total="total" :current-page="page" :page-size="size" :page-sizes="[10, 20, 50]"
          @current-change="onPageChange" @size-change="onSizeChange" />
      </div>
    </div>

    <WrongFormDialog v-model:visible="dialogVisible" :model-value="currentWrong" :is-edit="isEdit" @submit="handleSubmit" />
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import NavBar from '@/components/NavBar.vue'
import WrongCard from '@/components/WrongCard.vue'
import WrongFormDialog from '@/components/WrongFormDialog.vue'
import { addWrong, deleteWrong, getWrongDetail, getWrongList, updateWrong } from '@/api/wrong'

const wrongs = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(10)
const loading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const currentWrong = ref({})

const filters = reactive({ subject: '' })

const loadWrongs = async () => {
  loading.value = true
  try {
    const res = await getWrongList({
      page: page.value,
      size: size.value,
      subject: filters.subject || undefined
    })
    wrongs.value = res.data.records
    total.value = res.data.total
  } catch {
  } finally {
    loading.value = false
  }
}

const handleSubmit = async (form) => {
  try {
    isEdit.value
      ? await updateWrong(currentWrong.value.wrongId, form)
      : await addWrong(form)
    ElMessage.success(isEdit.value ? '错题更新成功' : '错题添加成功')
    dialogVisible.value = false
    page.value = 1
    await loadWrongs()
  } catch {
  }
}

const openCreate = () => {
  isEdit.value = false
  currentWrong.value = { subject: '', questionText: '', wrongAnswer: '', correctAnswer: '', errorReason: '', tags: '' }
  dialogVisible.value = true
}

const openEdit = async (item) => {
  try {
    const res = await getWrongDetail(item.wrongId)
    currentWrong.value = res.data
    isEdit.value = true
    dialogVisible.value = true
  } catch {
  }
}

const handleDelete = async (item) => {
  try {
    await ElMessageBox.confirm('确定删除该错题吗？', '删除确认', { type: 'warning' })
    await deleteWrong(item.wrongId)
    ElMessage.success('删除成功')
    if (wrongs.value.length === 1 && page.value > 1) page.value--
    await loadWrongs()
  } catch {
  }
}

const onPageChange = (p) => { page.value = p; loadWrongs() }
const onSizeChange = (s) => { size.value = s; page.value = 1; loadWrongs() }

const resetFilters = () => {
  filters.subject = ''
  page.value = 1
  loadWrongs()
}

onMounted(loadWrongs)
</script>