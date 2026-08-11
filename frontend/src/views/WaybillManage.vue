<template>
  <div>
    <el-row :gutter="20">
      <el-col :span="16">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>运单管理</span>
              <el-button type="primary" @click="showCreateDialog">新建运单</el-button>
            </div>
          </template>

          <el-form inline class="search-form">
            <el-form-item label="状态">
              <el-select v-model="searchStatus" placeholder="全部" clearable @change="loadList">
                <el-option label="待取件" value="待取件" />
                <el-option label="已取件" value="已取件" />
                <el-option label="运输中" value="运输中" />
                <el-option label="已送达" value="已送达" />
                <el-option label="已签收" value="已签收" />
                <el-option label="已取消" value="已取消" />
                <el-option label="异常" value="异常" />
              </el-select>
            </el-form-item>
          </el-form>

          <el-table :data="list" border stripe v-loading="loading">
            <el-table-column prop="waybillNo" label="运单号" width="200" />
            <el-table-column prop="senderName" label="寄件人" width="90" />
            <el-table-column prop="receiverName" label="收件人" width="90" />
            <el-table-column prop="cargoName" label="货物名称" width="110" />
            <el-table-column prop="fee" label="费用" width="80">
              <template #default="{ row }">¥{{ row.fee }}</template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="statusTagType(row.status)">{{ row.status }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="创建时间" width="170" />
            <el-table-column label="操作" fixed="right" width="170">
              <template #default="{ row }">
                <el-button size="small" type="primary" @click="handleTrack(row.waybillNo)">追踪</el-button>
                <el-button size="small" @click="handleUpdateStatus(row)">状态</el-button>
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
          <template #header><span>运单追踪</span></template>
          <el-input v-model="trackNo" placeholder="输入运单号查询" @keyup.enter="handleTrack(trackNo)">
            <template #append>
              <el-button @click="handleTrack(trackNo)">查询</el-button>
            </template>
          </el-input>

          <div v-if="trackResult" class="track-result">
            <el-descriptions :column="1" border>
              <el-descriptions-item label="运单号">{{ trackResult.waybillNo }}</el-descriptions-item>
              <el-descriptions-item label="寄件人">{{ trackResult.senderName }} ({{ trackResult.senderPhone }})</el-descriptions-item>
              <el-descriptions-item label="收件人">{{ trackResult.receiverName }} ({{ trackResult.receiverPhone }})</el-descriptions-item>
              <el-descriptions-item label="货物">{{ trackResult.cargoName }}</el-descriptions-item>
              <el-descriptions-item label="重量">{{ trackResult.cargoWeight }} kg</el-descriptions-item>
              <el-descriptions-item label="当前状态">
                <el-tag :type="statusTagType(trackResult.status)">{{ trackResult.status }}</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="费用">¥{{ trackResult.fee }}</el-descriptions-item>
            </el-descriptions>

            <el-timeline class="track-timeline">
              <el-timeline-item
                v-for="(node, idx) in timelineNodes"
                :key="idx"
                :color="node.active ? '#409EFF' : '#c0c4cc'"
                :timestamp="node.time"
              >
                <span :class="{ 'active-node': node.active }">{{ node.label }}</span>
              </el-timeline-item>
            </el-timeline>
          </div>

          <el-empty v-else description="输入运单号查看追踪信息" :image-size="60" />
        </el-card>
      </el-col>
    </el-row>

    <el-dialog v-model="createVisible" title="新建运单" width="600px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="110px">
        <el-divider content-position="left">寄件人信息</el-divider>
        <el-form-item label="寄件人姓名" prop="senderName">
          <el-input v-model="form.senderName" />
        </el-form-item>
        <el-form-item label="寄件人电话" prop="senderPhone">
          <el-input v-model="form.senderPhone" />
        </el-form-item>
        <el-form-item label="寄件人地址" prop="senderAddr">
          <el-input v-model="form.senderAddr" />
        </el-form-item>
        <el-divider content-position="left">收件人信息</el-divider>
        <el-form-item label="收件人姓名" prop="receiverName">
          <el-input v-model="form.receiverName" />
        </el-form-item>
        <el-form-item label="收件人电话" prop="receiverPhone">
          <el-input v-model="form.receiverPhone" />
        </el-form-item>
        <el-form-item label="收件人地址" prop="receiverAddr">
          <el-input v-model="form.receiverAddr" />
        </el-form-item>
        <el-divider content-position="left">货物信息</el-divider>
        <el-form-item label="货物名称" prop="cargoName">
          <el-input v-model="form.cargoName" />
        </el-form-item>
        <el-form-item label="货物重量(kg)" prop="cargoWeight">
          <el-input-number v-model="form.cargoWeight" :min="0.1" :precision="2" />
        </el-form-item>
        <el-form-item label="货物体积(m³)" prop="cargoVolume">
          <el-input-number v-model="form.cargoVolume" :min="0.01" :precision="3" />
        </el-form-item>
        <el-divider />
        <el-descriptions :column="1" border v-if="form.cargoWeight > 0" size="small">
          <el-descriptions-item label="预估费用">
            <strong style="color: #E6A23C">¥{{ estimatedFee }}</strong>
            <span style="font-size: 12px; color: #999; margin-left: 8px">
              (基础10元 + max({{ form.cargoWeight }}kg×5=¥{{ (form.cargoWeight * 5).toFixed(2) }},
              {{ form.cargoVolume }}m³×2=¥{{ (form.cargoVolume * 2).toFixed(2) }}))
            </span>
          </el-descriptions-item>
        </el-descriptions>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" @click="handleCreate">创建</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="statusVisible" title="更新运单状态" width="450px">
      <el-form label-width="80px">
        <el-form-item label="运单号">{{ curNo }}</el-form-item>
        <el-form-item label="当前状态">
          <el-tag :type="statusTagType(curStatus)">{{ curStatus }}</el-tag>
        </el-form-item>
        <el-form-item label="新状态">
          <el-select v-model="newStatus" placeholder="请选择下一状态">
            <el-option
              v-for="s in nextStatuses"
              :key="s"
              :label="s"
              :value="s"
            />
          </el-select>
          <div v-if="nextStatuses.length === 0" style="color: #999; margin-top: 6px; font-size: 12px;">
            当前状态为终态，无法流转
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="statusVisible = false">取消</el-button>
        <el-button type="primary" @click="handleStatusUpdate" :disabled="nextStatuses.length === 0">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getWaybillList, createWaybill, updateWaybillStatus, trackWaybill } from '../api/waybill'
import { ElMessage } from 'element-plus'

const route = useRoute()
const list = ref([])
const loading = ref(false)
const page = ref(1)
const size = ref(10)
const total = ref(0)
const searchStatus = ref('')
const trackNo = ref('')
const trackResult = ref(null)
const createVisible = ref(false)
const statusVisible = ref(false)
const curNo = ref('')
const curStatus = ref('')
const newStatus = ref('')
const formRef = ref(null)

const STATUS_FLOW = {
  '待取件': ['已取件', '已取消'],
  '已取件': ['运输中', '已取消'],
  '运输中': ['已送达', '异常'],
  '已送达': ['已签收', '异常'],
  '已签收': [],
  '已取消': [],
  '异常': ['运输中', '已取消'],
}

const form = reactive({
  senderName: '', senderPhone: '', senderAddr: '',
  receiverName: '', receiverPhone: '', receiverAddr: '',
  cargoName: '', cargoWeight: 1, cargoVolume: 0.1,
})

const rules = {
  senderName: [{ required: true, message: '请输入寄件人姓名', trigger: 'blur' }],
  senderPhone: [{ required: true, message: '请输入寄件人电话', trigger: 'blur' }],
  senderAddr: [{ required: true, message: '请输入寄件人地址', trigger: 'blur' }],
  receiverName: [{ required: true, message: '请输入收件人姓名', trigger: 'blur' }],
  receiverPhone: [{ required: true, message: '请输入收件人电话', trigger: 'blur' }],
  receiverAddr: [{ required: true, message: '请输入收件人地址', trigger: 'blur' }],
  cargoName: [{ required: true, message: '请输入货物名称', trigger: 'blur' }],
}

const nextStatuses = computed(() => STATUS_FLOW[curStatus.value] || [])

const estimatedFee = computed(() => {
  const w = Number(form.cargoWeight) || 0
  const v = Number(form.cargoVolume) || 0
  return (10 + Math.max(w * 5, v * 2)).toFixed(2)
})

function statusTagType(status) {
  const map = { '待取件': 'info', '已取件': 'warning', '运输中': '', '已送达': 'success', '已签收': 'success', '已取消': 'danger', '异常': 'danger' }
  return map[status] || 'info'
}

const timelineNodes = computed(() => {
  if (!trackResult.value) return []
  const all = ['待取件', '已取件', '运输中', '已送达', '已签收']
  const idx = all.indexOf(trackResult.value.status)
  return all.map((s, i) => ({
    label: s,
    active: i <= idx,
    time: i <= idx ? (i === idx ? '当前' : '已完成') : '等待中',
  }))
})

async function loadList() {
  loading.value = true
  try {
    const res = await getWaybillList(page.value, size.value, searchStatus.value)
    list.value = res.data.records
    total.value = res.data.total
  } catch (e) {
    ElMessage.error('加载运单列表失败')
  } finally {
    loading.value = false
  }
}

function showCreateDialog() { createVisible.value = true }

async function handleCreate() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  try {
    const res = await createWaybill({ ...form })
    ElMessage.success(`运单创建成功！运单号：${res.data.waybillNo}，费用：¥${res.data.fee}`)
    createVisible.value = false
    loadList()
  } catch (e) {
    ElMessage.error('创建失败')
  }
}

async function handleTrack(waybillNo) {
  if (!waybillNo) { ElMessage.warning('请输入运单号'); return }
  try {
    const res = await trackWaybill(waybillNo)
    trackResult.value = res.data
  } catch (e) {
    ElMessage.error('运单不存在')
    trackResult.value = null
  }
}

function handleUpdateStatus(row) {
  curNo.value = row.waybillNo
  curStatus.value = row.status
  newStatus.value = ''
  statusVisible.value = true
}

async function handleStatusUpdate() {
  if (!newStatus.value) { ElMessage.warning('请选择新状态'); return }
  try {
    await updateWaybillStatus(curNo.value, newStatus.value)
    ElMessage.success('状态更新成功')
    statusVisible.value = false
    loadList()
    if (trackResult.value?.waybillNo === curNo.value) {
      handleTrack(curNo.value)
    }
  } catch (e) {
    ElMessage.error(e.response?.data?.message || '状态更新失败')
  }
}

onMounted(() => {
  loadList()
  const no = route.query.trackNo
  if (no && typeof no === 'string') {
    trackNo.value = no
    handleTrack(no)
  }
})
</script>

<style scoped>
.card-header { display: flex; justify-content: space-between; align-items: center; }
.search-form { margin-bottom: 15px; }
.pagination { margin-top: 15px; }
.track-result { margin-top: 15px; }
.track-timeline { margin-top: 20px; }
.active-node { font-weight: bold; color: #409EFF; }
</style>
