<template>
  <div class="chat-container">
    <el-card class="chat-card">
      <template #header>
        <div class="card-header">
          <span>智能问答助手</span>
          <div class="header-controls">
            <el-select v-model="promptMode" size="small" style="width: 160px; margin-right: 12px">
              <el-option label="RAG 检索增强" value="rag" />
              <el-option label="Zero-shot 直接问答" value="zero_shot" />
              <el-option label="Few-shot 示例问答" value="few_shot" />
              <el-option label="CoT 思维链推理" value="cot" />
            </el-select>
            <el-button @click="clearMessages">清空对话</el-button>
          </div>
        </div>
      </template>

      <div class="message-list" ref="messageListRef">
        <div v-for="(msg, index) in messages" :key="index"
             :class="['message-item', msg.role === 'user' ? 'message-user' : 'message-ai']">
          <div class="message-avatar">
            <el-avatar v-if="msg.role === 'user'" size="small">我</el-avatar>
            <el-avatar v-else size="small" style="background-color: #409EFF">AI</el-avatar>
          </div>
          <div class="message-content">
            <div class="message-text">{{ msg.content }}</div>
          </div>
        </div>
        <div v-if="loading" class="message-item message-ai">
          <div class="message-avatar">
            <el-avatar size="small" style="background-color: #409EFF">AI</el-avatar>
          </div>
          <div class="message-content">
            <div class="message-text">
              <span v-if="streamingText">{{ streamingText }}</span>
              <span v-else class="loading-text">正在思考中...</span>
              <span class="cursor-blink" v-if="streamingText">|</span>
            </div>
          </div>
        </div>
      </div>

      <div class="input-area">
        <el-input
          v-model="inputText"
          placeholder="请输入物流相关问题..."
          @keyup.enter="handleSend"
          :disabled="loading"
          size="large"
          class="chat-input"
        />
        <el-button type="primary" :loading="loading" @click="handleSend" size="large">
          {{ loading ? '回答中...' : '发送' }}
        </el-button>
      </div>

      <div class="suggestions">
        <el-tag v-for="(q, i) in suggestions" :key="i" @click="handleSuggestion(q)"
                class="suggestion-tag" type="info" effect="plain">
          {{ q }}
        </el-tag>
      </div>

      <div class="mode-hint">
        当前模式：<el-tag size="small" type="warning">{{ modeLabel }}</el-tag>
        <span class="hint-text">{{ modeHint }}</span>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, nextTick, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { askQuestionStream } from '../api/chat'
import { useUserStore } from '../store/user'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const route = useRoute()
const sessionId = ref('session_' + Date.now())

const messages = ref([])
const inputText = ref('')
const loading = ref(false)
const streamingText = ref('')
const messageListRef = ref(null)
const promptMode = ref('rag')

const suggestions = ['物流费用怎么计算？', '快递一般多久能到？', '货物损坏怎么索赔？', '冷链物流需要注意什么？', '如何选择合适的运输方式？']

const modeLabel = computed(() => {
  const map = { rag: 'RAG 检索增强', zero_shot: 'Zero-shot', few_shot: 'Few-shot', cot: 'CoT 思维链' }
  return map[promptMode.value] || promptMode.value
})

const modeHint = computed(() => {
  const map = {
    rag: '— 基于知识库检索，回答更准确',
    zero_shot: '— 直接回答，速度快',
    few_shot: '— 参考示例回答，格式统一',
    cot: '— 逐步推理，适合复杂问题',
  }
  return map[promptMode.value] || ''
})

function scrollToBottom() {
  nextTick(() => {
    if (messageListRef.value) {
      messageListRef.value.scrollTop = messageListRef.value.scrollHeight
    }
  })
}

async function handleSend() {
  const text = inputText.value.trim()
  if (!text) { ElMessage.warning('请输入问题'); return }
  if (loading.value) return

  messages.value.push({ role: 'user', content: text })
  inputText.value = ''
  loading.value = true
  streamingText.value = ''
  scrollToBottom()

  try {
    const response = await askQuestionStream({
      question: text,
      sessionId: sessionId.value,
      userId: userStore.userInfo?.id,
      promptMode: promptMode.value,
    })

    if (!response.ok) throw new Error('AI 服务请求失败')

    const reader = response.body.getReader()
    const decoder = new TextDecoder()
    let full = ''
    let buf = ''

    while (true) {
      const { done, value } = await reader.read()
      if (done) break
      buf += decoder.decode(value, { stream: true })
      const lines = buf.split('\n')
      buf = lines.pop() || ''
      for (const line of lines) {
        if (!line.startsWith('data: ')) continue
        const chunk = line.slice(6)
        if (chunk === '[DONE]') break
        full += chunk
        streamingText.value = full
        scrollToBottom()
      }
    }

    messages.value.push({ role: 'ai', content: full || '抱歉，未能生成回答。' })
    streamingText.value = ''
  } catch (e) {
    console.error('SSE error:', e)
    messages.value.push({ role: 'ai', content: '抱歉，AI服务暂时不可用，请稍后再试。' })
  } finally {
    loading.value = false
    scrollToBottom()
  }
}

function handleSuggestion(q) {
  inputText.value = q
  handleSend()
}

function clearMessages() {
  messages.value = []
  streamingText.value = ''
  sessionId.value = 'session_' + Date.now()
}

onMounted(() => {
  messages.value.push({ role: 'ai', content: '你好！我是物流智能问答助手，可以回答物流费用、运输时效、索赔流程、冷链规范等问题。请选择回答模式后开始提问。' })

  const q = route.query.q
  if (q && typeof q === 'string') {
    inputText.value = q
    handleSend()
  }
})
</script>

<style scoped>
.chat-container { height: calc(100vh - 120px); }
.chat-card { height: 100%; display: flex; flex-direction: column; }
.chat-card :deep(.el-card__body) { flex: 1; display: flex; flex-direction: column; padding: 16px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.header-controls { display: flex; align-items: center; }
.message-list {
  flex: 1;
  overflow-y: auto;
  padding: 10px;
  background-color: #f5f5f5;
  border-radius: 4px;
  margin-bottom: 12px;
}
.message-item { display: flex; margin-bottom: 15px; }
.message-user { justify-content: flex-end; }
.message-ai { justify-content: flex-start; }
.message-avatar { margin: 0 10px; flex-shrink: 0; }
.message-content { max-width: 70%; }
.message-text {
  padding: 10px 15px;
  border-radius: 8px;
  line-height: 1.6;
  white-space: pre-wrap;
  word-break: break-word;
}
.message-user .message-text { background-color: #409EFF; color: #fff; }
.message-ai .message-text { background-color: #fff; color: #333; border: 1px solid #e4e4e4; }
.loading-text { color: #999; }
.cursor-blink { animation: blink 1s infinite; color: #409EFF; }
@keyframes blink { 0%, 50% { opacity: 1; } 51%, 100% { opacity: 0; } }
.input-area { display: flex; gap: 10px; }
.chat-input { flex: 1; }
.suggestions { margin-top: 10px; display: flex; gap: 8px; flex-wrap: wrap; }
.suggestion-tag { cursor: pointer; }
.mode-hint { margin-top: 8px; font-size: 12px; color: #999; }
.hint-text { margin-left: 6px; }
</style>
