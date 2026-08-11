<template>
  <div>
    <el-row :gutter="20">
      <el-col :span="16">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>知识库管理</span>
              <el-button type="primary" @click="showCreateDialog">新增知识</el-button>
            </div>
          </template>

          <el-form inline class="search-form">
            <el-form-item>
              <el-input v-model="keyword" placeholder="搜索知识标题或内容" clearable>
                <template #append>
                  <el-button @click="handleSearch">搜索</el-button>
                </template>
              </el-input>
            </el-form-item>
            <el-form-item label="分类">
              <el-select v-model="category" placeholder="全部分类" clearable @change="loadList">
                <el-option label="费用计算" value="费用计算" />
                <el-option label="运输时效" value="运输时效" />
                <el-option label="索赔流程" value="索赔流程" />
                <el-option label="冷链物流" value="冷链物流" />
                <el-option label="运输方式" value="运输方式" />
              </el-select>
            </el-form-item>
          </el-form>

          <el-table :data="list" border stripe v-loading="loading">
            <el-table-column prop="id" label="ID" width="70" />
            <el-table-column prop="title" label="标题" min-width="180" show-overflow-tooltip />
            <el-table-column prop="category" label="分类" width="110">
              <template #default="{ row }">
                <el-tag size="small" v-if="row.category">{{ row.category }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="content" label="内容" min-width="300" show-overflow-tooltip />
            <el-table-column prop="updateTime" label="更新时间" width="170" />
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
      </el-col>

      <el-col :span="8">
        <el-card>
          <template #header><span>向量库搜索</span></template>
          <el-input v-model="vQuery" placeholder="输入关键词搜索知识库">
            <template #append>
              <el-button @click="handleVectorSearch" :loading="vSearching">搜索</el-button>
            </template>
          </el-input>

          <div v-if="results.length > 0" class="search-results">
            <el-card v-for="(result, index) in results" :key="index" shadow="hover" class="result-card">
              <div class="result-content">{{ result.content }}</div>
              <div class="result-meta">
                <el-tag size="small" type="info">来源: {{ result.metadata?.source || '未知' }}</el-tag>
                <el-tag size="small" type="success">相似度: {{ (result.score * 100).toFixed(1) }}%</el-tag>
              </div>
            </el-card>
          </div>
          <el-empty v-else-if="vQuery && !vSearching" description="未找到相关内容" :image-size="60" />
        </el-card>

        <el-card style="margin-top: 16px">
          <template #header><span>上传知识文档</span></template>
          <el-upload
            ref="uploadRef"
            :auto-upload="false"
            :limit="1"
            accept=".txt,.md"
            :on-change="handleFileChange"
          >
            <el-button type="primary">选择文件</el-button>
            <template #tip>
              <div class="el-upload__tip">支持 txt、md 格式，上传后自动向量化</div>
            </template>
          </el-upload>
          <el-button type="success" @click="handleUpload" :loading="uploading" style="margin-top: 10px" :disabled="!file">
            上传到向量库
          </el-button>
        </el-card>
      </el-col>
    </el-row>

    <el-dialog v-model="visible" :title="isEdit ? '编辑知识' : '新增知识'" width="600px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="知识标题" />
        </el-form-item>
        <el-form-item label="分类" prop="category">
          <el-select v-model="form.category" placeholder="选择分类">
            <el-option label="费用计算" value="费用计算" />
            <el-option label="运输时效" value="运输时效" />
            <el-option label="索赔流程" value="索赔流程" />
            <el-option label="冷链物流" value="冷链物流" />
            <el-option label="运输方式" value="运输方式" />
          </el-select>
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="8" placeholder="知识内容" />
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
const loading = ref(false)
const page = ref(1)
const size = ref(10)
const total = ref(0)
const keyword = ref('')
const category = ref('')
const visible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const uploading = ref(false)
const uploadRef = ref(null)
const file = ref(null)
const vQuery = ref('')
const vSearching = ref(false)
const results = ref([])

const form = reactive({ id: null, title: '', category: '', content: '' })

const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入内容', trigger: 'blur' }],
}

async function loadList() {
  loading.value = true
  try {
    const params = { page: page.value, size: size.value }
    if (category.value) params.category = category.value
    const res = await request.get('/knowledge/list', { params })
    list.value = res.data.records
    total.value = res.data.total
  } catch (e) {
    ElMessage.error('加载知识列表失败')
  } finally {
    loading.value = false
  }
}

async function handleSearch() {
  if (!keyword.value) {
    loadList()
    return
  }
  loading.value = true
  try {
    const res = await request.get('/knowledge/search', { params: { keyword: keyword.value } })
    list.value = res.data
    total.value = res.data.length
  } catch (e) {
    ElMessage.error('搜索失败')
  } finally {
    loading.value = false
  }
}

function showCreateDialog() {
  isEdit.value = false
  Object.assign(form, { id: null, title: '', category: '', content: '' })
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
  try {
    if (isEdit.value) {
      await request.put('/knowledge/update', form)
      ElMessage.success('更新成功')
    } else {
      await request.post('/knowledge/create', form)
      ElMessage.success('新增成功')
    }
    visible.value = false
    loadList()
  } catch (e) {
    ElMessage.error('操作失败')
  }
}

async function handleDelete(id) {
  await ElMessageBox.confirm('确认删除该知识条目？', '提示', { type: 'warning' })
  await request.delete(`/knowledge/${id}`)
  ElMessage.success('删除成功')
  loadList()
}

async function handleVectorSearch() {
  if (!vQuery.value) { ElMessage.warning('请输入搜索关键词'); return }
  vSearching.value = true
  try {
    const res = await fetch(
      `/api/knowledge/search?query=${encodeURIComponent(vQuery.value)}&top_k=5`,
      { headers: { 'Authorization': `Bearer ${localStorage.getItem('token')}` } }
    )
    const data = await res.json()
    results.value = data.results || []
  } catch (e) {
    ElMessage.error('向量搜索失败')
  } finally {
    vSearching.value = false
  }
}

function handleFileChange(f) { file.value = f }

async function handleUpload() {
  if (!file.value) { ElMessage.warning('请选择文件'); return }
  uploading.value = true
  try {
    const fd = new FormData()
    fd.append('file', file.value.raw)
    const res = await fetch('/api/knowledge/upload', {
      method: 'POST',
      headers: { 'Authorization': `Bearer ${localStorage.getItem('token')}` },
      body: fd,
    })
    const data = await res.json()
    ElMessage.success(`文档上传成功，切割为 ${data.chunks} 个文本块`)
    uploadRef.value?.clearFiles()
    file.value = null
  } catch (e) {
    ElMessage.error('上传失败')
  } finally {
    uploading.value = false
  }
}

onMounted(() => { loadList() })
</script>

<style scoped>
.card-header { display: flex; justify-content: space-between; align-items: center; }
.search-form { margin-bottom: 15px; }
.pagination { margin-top: 15px; }
.search-results { margin-top: 15px; max-height: 400px; overflow-y: auto; }
.result-card { margin-bottom: 10px; }
.result-content { line-height: 1.6; color: #333; font-size: 13px; }
.result-meta { margin-top: 8px; display: flex; gap: 8px; }
</style>
