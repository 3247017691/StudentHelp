<template>
  <el-dialog v-model="visibleProxy" :title="isEdit ? '编辑错题' : '新增错题'" width="620px">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="88px">
      <el-form-item label="科目" prop="subject">
        <el-input v-model="form.subject" />
      </el-form-item>
      <el-form-item label="题目" prop="questionText">
        <el-input v-model="form.questionText" type="textarea" :rows="3" />
      </el-form-item>
      <el-form-item label="错误答案" prop="wrongAnswer">
        <el-input v-model="form.wrongAnswer" type="textarea" :rows="2" />
      </el-form-item>
      <el-form-item label="正确答案" prop="correctAnswer">
        <el-input v-model="form.correctAnswer" type="textarea" :rows="2" />
      </el-form-item>
      <el-form-item label="错误原因">
        <el-input v-model="form.errorReason" type="textarea" :rows="2" />
      </el-form-item>
      <el-form-item label="标签">
        <el-input v-model="form.tags" placeholder="多个标签用逗号分隔" />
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

const visibleProxy = computed({
  get: () => props.visible,
  set: (v) => emit('update:visible', v)
})

const emptyForm = () => ({
  subject: '', questionText: '', wrongAnswer: '',
  correctAnswer: '', errorReason: '', tags: ''
})

const form = reactive(emptyForm())

const rules = {
  subject: [{ required: true, message: '请输入科目', trigger: 'blur' }],
  questionText: [{ required: true, message: '请输入题目内容', trigger: 'blur' }],
  wrongAnswer: [{ required: true, message: '请输入错误答案', trigger: 'blur' }],
  correctAnswer: [{ required: true, message: '请输入正确答案', trigger: 'blur' }]
}

const handleSubmit = async () => {
  await formRef.value.validate()
  emit('submit', { ...form })
}

watch(() => props.visible, (visible) => {
  if (visible) {
    Object.assign(form, emptyForm(), {
      subject: props.modelValue?.subject ?? '',
      questionText: props.modelValue?.questionText ?? '',
      wrongAnswer: props.modelValue?.wrongAnswer ?? '',
      correctAnswer: props.modelValue?.correctAnswer ?? '',
      errorReason: props.modelValue?.errorReason ?? '',
      tags: props.modelValue?.tags ?? ''
    })
  } else {
    formRef.value?.resetFields()
  }
})
</script>