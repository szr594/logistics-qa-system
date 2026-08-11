<template>
  <div>
    <el-card>
      <template #header>
        <div class="card-header">
          <span>货物管理</span>
          <el-button type="primary" @click="showCreateDialog">新增货物</el-button>
        </div>
      </template>

      <el-table :data="list" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="cargoName" label="货物名称" width="150" />
        <el-table-column prop="cargoType" label="货物类型" width="120" />
        <el-table-column prop="weight" label="重量(kg)" width="100" />
        <el-table-column prop="volume" label="体积(m³)" width="100" />
        <el-table-column prop="unit" label="单位" width="80" />
        <el-table-column prop="description" label="描述" />
        <el-table-column label="操作" fixed="right" width="150">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="page"
        v-model:page-size="size"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="loadList"
        class="pagination"
      />
    </el-card>

    <el-dialog v-model="visible" :title="isEdit ? '编辑货物' : '新增货物'" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="货物名称" prop="cargoName">
          <el-input v-model="form.cargoName" />
        </el-form-item>
        <el-form-item label="货物类型" prop="cargoType">
          <el-input v-model="form.cargoType" />
        </el-form-item>
        <el-form-item label="重量(kg)" prop="weight">
          <el-input-number v-model="form.weight" :min="0.1" :precision="2" />
        </el-form-item>
        <el-form-item label="体积(m³)" prop="volume">
          <el-input-number v-model="form.volume" :min="0.01" :precision="3" />
        </el-form-item>
        <el-form-item label="单位" prop="unit">
          <el-input v-model="form.unit" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import request from '../api/request'
import { ElMessage, ElMessageBox } from 'element-plus'

const list = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)
const visible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

const form = reactive({
  id: null, cargoName: '', cargoType: '', weight: 1, volume: 0.1, unit: '', description: '',
})

const rules = {
  cargoName: [{ required: true, message: '请输入货物名称', trigger: 'blur' }],
  cargoType: [{ required: true, message: '请输入货物类型', trigger: 'blur' }],
}

async function loadList() {
  const res = await request.get('/cargo/list', { params: { page: page.value, size: size.value } })
  list.value = res.data.records
  total.value = res.data.total
}

function showCreateDialog() {
  isEdit.value = false
  Object.assign(form, { id: null, cargoName: '', cargoType: '', weight: 1, volume: 0.1, unit: '', description: '' })
  visible.value = true
}

function handleEdit(row) {
  isEdit.value = true
  Object.assign(form, row)
  visible.value = true
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  if (isEdit.value) {
    await request.put('/cargo/update', form)
    ElMessage.success('更新成功')
  } else {
    await request.post('/cargo/create', form)
    ElMessage.success('新增成功')
  }
  visible.value = false
  loadList()
}

async function handleDelete(id) {
  await ElMessageBox.confirm('确认删除该货物？', '提示', { type: 'warning' })
  await request.delete(`/cargo/${id}`)
  ElMessage.success('删除成功')
  loadList()
}

onMounted(() => { loadList() })
</script>

<style scoped>
.card-header { display: flex; justify-content: space-between; align-items: center; }
.pagination { margin-top: 15px; }
</style>
