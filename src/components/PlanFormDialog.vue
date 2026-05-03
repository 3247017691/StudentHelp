<template>
  <el-dialog v-model="visibleProxy" :title="dialogTitle" width="520px">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="88px">
      <el-form-item label="标题" prop="title">
        <el-input v-model="form.title" maxlength="100" />
      </el-form-item>
      <el-form-item label="科目" prop="subject">
        <el-input v-model="form.subject" />
      </el-form-item>
      <el-form-item label="目标分钟" prop="targetMinutes">
        <el-input-number v-model="form.targetMinutes" :min="1" :max="2000" style="width: 100%" />
      </el-form-item>
      <el-form-item label="计划日期" prop="planDate">
        <el-date-picker v-model="form.planDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="visibleProxy = false">取消</el-button>
      <el-button type="primary" @click="handleSubmit">保存</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed, reactive, ref, watch } from 'vue'

const props = defineProps({
  visible: Boolean,
  modelValue: { type: Object, default: () => ({}) },
  isEdit: Boolean
})
const emit = defineEmits(['update:visible', 'submit'])
const formRef = ref()

const dialogTitle = computed(() => props.isEdit ? '编辑计划' : '新增计划')

const visibleProxy = computed({
  get: () => props.visible,
  set: (v) => emit('update:visible', v)
})

const createDefaults = () => ({
  title: '',
  subject: '',
  targetMinutes: 60,
  planDate: new Date().toISOString().slice(0, 10)
})

const form = reactive(createDefaults())

const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  subject: [{ required: true, message: '请输入科目', trigger: 'blur' }],
  targetMinutes: [{ required: true, message: '请输入目标分钟', trigger: 'change' }],
  planDate: [{ required: true, message: '请选择计划日期', trigger: 'change' }]
}

const handleSubmit = async () => {
  await formRef.value.validate()
  emit('submit', { ...form })
}

watch(() => props.visible, (visible) => {
  if (visible) {
    Object.assign(form, createDefaults(), {
      title: props.modelValue?.title ?? '',
      subject: props.modelValue?.subject ?? '',
      targetMinutes: props.modelValue?.targetMinutes ?? 60,
      planDate: props.modelValue?.planDate ?? createDefaults().planDate
    })
  } else {
    formRef.value?.resetFields()
  }
})
</script>