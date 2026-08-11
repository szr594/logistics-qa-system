<template>
  <div class="home-page">
    <div class="home-hero">
      <h1 class="hero-title">物流智能问答页面展示</h1>
      <p class="hero-subtitle">用于辅助物流从业者快速咨询、运单追踪与异常处理，提升物流运营效率</p>
    </div>

    <div class="feature-cards">
      <div class="feature-card">
        <div class="card-header">
          <div>
            <h3 class="card-title">智能咨询</h3>
            <p class="card-subtitle">物流 AI 助手</p>
          </div>
          <div class="card-icon chat-icon">
            <el-icon :size="28"><ChatDotRound /></el-icon>
          </div>
        </div>

        <div class="card-body">
          <div class="chat-preview">
            <div class="chat-bubble bot">
              <el-icon><ChatDotRound /></el-icon>
              <span>请输入您想咨询的问题</span>
            </div>
            <div class="chat-bubble user">
              <span>查询运费标准</span>
            </div>
            <div class="chat-bubble bot blue">
              <el-icon><ChatDotRound /></el-icon>
              <span>运费按实际重量与体积重量较大值计算，首重 10 元...</span>
            </div>
          </div>
        </div>

        <div class="card-actions">
          <el-input
            v-model="quickQuestion"
            placeholder="请输入您想咨询的问题"
            class="quick-input"
            @keyup.enter="goToChat"
          />
        </div>

        <el-button type="primary" class="action-btn blue-btn" @click="goToChat">
          <el-icon class="btn-icon"><ChatDotRound /></el-icon>
          智能咨询
        </el-button>
      </div>

      <div class="feature-card">
        <div class="card-header">
          <div>
            <h3 class="card-title">运单追踪</h3>
            <p class="card-subtitle">实时掌握物流动态</p>
          </div>
          <div class="card-icon track-icon">
            <el-icon :size="28"><Van /></el-icon>
          </div>
        </div>

        <div class="card-body">
          <div class="route-line">
            <div class="route-node" v-for="(node, idx) in routeNodes" :key="idx">
              <div class="node-dot" :class="{ active: idx <= activeNode }"></div>
              <span class="node-label">{{ node.label }}</span>
              <span class="node-time">{{ node.time }}</span>
            </div>
            <div class="route-path"></div>
          </div>

          <div class="mini-chart-section">
            <div class="section-label">
              <span class="dot teal"></span>
              推荐解决方案
            </div>
            <div class="line-chart">
              <svg viewBox="0 0 280 80" preserveAspectRatio="none">
                <defs>
                  <linearGradient id="lineGradient" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="0%" stop-color="#10b981" stop-opacity="0.3" />
                    <stop offset="100%" stop-color="#10b981" stop-opacity="0" />
                  </linearGradient>
                </defs>
                <path d="M0,60 C40,55 60,30 90,35 S140,65 170,45 S230,25 280,30" fill="none" stroke="#10b981" stroke-width="2.5" />
                <path d="M0,60 C40,55 60,30 90,35 S140,65 170,45 S230,25 280,30 L280,80 L0,80 Z" fill="url(#lineGradient)" />
                <circle cx="90" cy="35" r="4" fill="#10b981" />
                <circle cx="170" cy="45" r="4" fill="#10b981" />
                <circle cx="230" cy="25" r="4" fill="#10b981" />
              </svg>
            </div>
          </div>
        </div>

        <div class="card-actions">
          <el-input
            v-model="trackNo"
            placeholder="请输入运单号"
            class="quick-input"
            @keyup.enter="goToTrack"
          />
        </div>

        <el-button type="success" class="action-btn teal-btn" @click="goToTrack">
          <el-icon class="btn-icon"><Search /></el-icon>
          查询运单
        </el-button>
      </div>

      <div class="feature-card">
        <div class="card-header">
          <div>
            <h3 class="card-title">异常处理</h3>
            <p class="card-subtitle">智能预警与提醒</p>
          </div>
          <div class="card-icon alert-icon">
            <el-icon :size="28"><Warning /></el-icon>
          </div>
        </div>

        <div class="card-body">
          <div class="alert-list">
            <div class="alert-title">
              <span class="dot orange"></span>
              异常预警
            </div>
            <div class="alert-item" v-for="(alert, idx) in alerts" :key="idx">
              <div class="alert-info">
                <el-icon><Bell /></el-icon>
                <span>{{ alert.title }}</span>
              </div>
              <span class="alert-time">{{ alert.time }}</span>
            </div>
          </div>

          <div class="mini-chart-section">
            <div class="section-label">
              <span class="dot green"></span>
              冷链运输状态正常
            </div>
            <div class="bar-chart">
              <div class="bar" v-for="(h, idx) in barData" :key="idx" :style="{ height: h + '%' }" :class="{ active: idx >= 3 }"></div>
            </div>
          </div>
        </div>

        <el-button type="warning" class="action-btn orange-btn" @click="goToWaybill">
          <el-icon class="btn-icon"><Warning /></el-icon>
          异常预警
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ChatDotRound, Van, Warning, Search, Bell } from '@element-plus/icons-vue'

const router = useRouter()
const quickQuestion = ref('')
const trackNo = ref('')
const routeNodes = [
  { label: '已揽件', time: '08:20' },
  { label: '运输中', time: '10:45' },
  { label: '派送中', time: '14:30' },
  { label: '已签收', time: '--:--' },
]
const activeNode = 2

const alerts = [
  { title: '签收提醒：订单 WB20260811001 已送达', time: '2026-08-11 13:20' },
  { title: '延迟预警：受天气影响部分线路延误', time: '2026-08-11 11:05' },
]

const barData = [35, 55, 40, 70, 50, 65, 45, 75, 60, 80]

function goToChat() {
  router.push({
    path: '/chat',
    query: quickQuestion.value ? { q: quickQuestion.value } : {},
  })
}

function goToTrack() {
  const no = trackNo.value.trim()
  if (!no) {
    ElMessage.warning('请输入运单号')
    return
  }
  router.push({ path: '/waybill', query: { trackNo: no } })
}

function goToWaybill() {
  router.push('/waybill')
}
</script>

<style scoped>
.home-page {
  min-height: 100%;
  padding: 40px 20px;
  background: linear-gradient(180deg, #f8fbff 0%, #f0f4f8 100%);
}

.home-hero {
  text-align: center;
  margin-bottom: 40px;
}

.hero-title {
  font-size: 32px;
  font-weight: 700;
  color: #1a1a2e;
  margin: 0 0 12px 0;
  letter-spacing: 1px;
}

.hero-subtitle {
  font-size: 14px;
  color: #8c8c9a;
  margin: 0;
}

.feature-cards {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
  max-width: 1200px;
  margin: 0 auto;
}

.feature-card {
  background: #fff;
  border-radius: 20px;
  padding: 28px;
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.04);
  display: flex;
  flex-direction: column;
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.feature-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 16px 48px rgba(0, 0, 0, 0.08);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 24px;
}

.card-title {
  font-size: 18px;
  font-weight: 600;
  color: #1f2937;
  margin: 0 0 6px 0;
}

.card-subtitle {
  font-size: 13px;
  color: #9ca3af;
  margin: 0;
}

.card-icon {
  width: 52px;
  height: 52px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.chat-icon {
  background: linear-gradient(135deg, #3b82f6 0%, #60a5fa 100%);
  color: #fff;
}

.track-icon {
  background: linear-gradient(135deg, #10b981 0%, #34d399 100%);
  color: #fff;
}

.alert-icon {
  background: linear-gradient(135deg, #f59e0b 0%, #fbbf24 100%);
  color: #fff;
}

.card-body {
  flex: 1;
}

.chat-preview {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 20px;
}

.chat-bubble {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 12px 16px;
  border-radius: 16px;
  font-size: 13px;
  color: #4b5563;
  background: #f3f4f6;
  max-width: 90%;
  line-height: 1.5;
}

.chat-bubble.user {
  align-self: flex-end;
  background: #eff6ff;
  color: #2563eb;
}

.chat-bubble.blue {
  background: #eff6ff;
  color: #1e40af;
}

.route-line {
  position: relative;
  display: flex;
  justify-content: space-between;
  margin-bottom: 28px;
  padding-top: 10px;
}

.route-path {
  position: absolute;
  top: 20px;
  left: 12%;
  right: 12%;
  height: 3px;
  background: #e5e7eb;
  border-radius: 2px;
  z-index: 0;
}

.route-node {
  position: relative;
  z-index: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
}

.node-dot {
  width: 14px;
  height: 14px;
  border-radius: 50%;
  background: #e5e7eb;
  border: 3px solid #fff;
  box-shadow: 0 0 0 1px #e5e7eb;
}

.node-dot.active {
  background: #10b981;
  box-shadow: 0 0 0 1px #10b981;
}

.node-label {
  font-size: 12px;
  color: #4b5563;
  font-weight: 500;
}

.node-time {
  font-size: 11px;
  color: #9ca3af;
}

.mini-chart-section {
  margin-bottom: 20px;
}

.section-label {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  font-weight: 600;
  color: #374151;
  margin-bottom: 12px;
}

.dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.dot.teal { background: #10b981; }
.dot.orange { background: #f59e0b; }
.dot.green { background: #22c55e; }

.line-chart {
  height: 90px;
  background: #f9fafb;
  border-radius: 12px;
  padding: 10px;
}

.line-chart svg {
  width: 100%;
  height: 100%;
}

.alert-list {
  margin-bottom: 20px;
}

.alert-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  font-weight: 600;
  color: #374151;
  margin-bottom: 12px;
}

.alert-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 12px;
  background: #fffbeb;
  border-radius: 10px;
  margin-bottom: 8px;
  font-size: 12px;
}

.alert-info {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #92400e;
}

.alert-time {
  color: #b45309;
  white-space: nowrap;
}

.bar-chart {
  height: 90px;
  background: #f9fafb;
  border-radius: 12px;
  padding: 10px 14px;
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 8px;
}

.bar {
  flex: 1;
  background: #e5e7eb;
  border-radius: 4px 4px 0 0;
  min-height: 8px;
  transition: background 0.3s ease;
}

.bar.active {
  background: linear-gradient(180deg, #22c55e 0%, #86efac 100%);
}

.card-actions {
  margin-bottom: 16px;
}

.quick-input :deep(.el-input__wrapper) {
  border-radius: 10px;
  box-shadow: 0 0 0 1px #e5e7eb inset;
}

.quick-input :deep(.el-input__inner) {
  height: 40px;
}

.action-btn {
  width: 100%;
  height: 44px;
  border-radius: 10px;
  font-size: 15px;
  font-weight: 600;
  border: none;
}

.btn-icon {
  margin-right: 6px;
}

.blue-btn {
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
}

.blue-btn:hover {
  background: linear-gradient(135deg, #2563eb 0%, #1d4ed8 100%);
}

.teal-btn {
  background: linear-gradient(135deg, #14b8a6 0%, #0d9488 100%);
}

.teal-btn:hover {
  background: linear-gradient(135deg, #0d9488 0%, #0f766e 100%);
}

.orange-btn {
  background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
}

.orange-btn:hover {
  background: linear-gradient(135deg, #d97706 0%, #b45309 100%);
}

@media (max-width: 1024px) {
  .feature-cards {
    grid-template-columns: 1fr 1fr;
  }
}

@media (max-width: 768px) {
  .feature-cards {
    grid-template-columns: 1fr;
  }
  .hero-title {
    font-size: 24px;
  }
}
</style>
