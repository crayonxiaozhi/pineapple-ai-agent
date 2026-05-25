<script setup>
import { nextTick, onMounted, ref, watch } from 'vue'
import SiteFooter from './SiteFooter.vue'

const props = defineProps({
  title: { type: String, required: true },
  subtitle: { type: String, default: '' },
  chatId: { type: String, default: '' },
  sendMessage: { type: Function, required: true },
  theme: {
    type: String,
    required: true,
    validator: (v) => ['nba', 'manus'].includes(v),
  },
  aiAvatar: { type: String, required: true },
  aiName: { type: String, default: 'AI' },
  streamMode: {
    type: String,
    default: 'single',
    validator: (v) => ['single', 'step'].includes(v),
  },
})

const messages = ref([])
const inputText = ref('')
const loading = ref(false)
const listRef = ref(null)
let abortController = null

function scrollToBottom() {
  nextTick(() => {
    if (listRef.value) {
      listRef.value.scrollTop = listRef.value.scrollHeight
    }
  })
}

watch(messages, scrollToBottom, { deep: true })

async function handleSend() {
  const text = inputText.value.trim()
  if (!text || loading.value) return

  messages.value.push({ role: 'user', content: text })
  inputText.value = ''

  loading.value = true
  abortController = new AbortController()

  const isStepMode = props.streamMode === 'step'
  let aiIndex = -1

  if (!isStepMode) {
    messages.value.push({ role: 'assistant', content: '', streaming: true })
    aiIndex = messages.value.length - 1
  }

  try {
    await props.sendMessage(text, {
      onChunk: (chunk) => {
        if (!chunk) return
        if (isStepMode) {
          messages.value.push({
            role: 'assistant',
            content: chunk,
            streaming: false,
          })
        } else {
          messages.value[aiIndex].content += chunk
        }
      },
      signal: abortController.signal,
    })
  } catch (err) {
    if (err?.message && !abortController?.signal.aborted) {
      const errorText = `[错误] ${err.message}`
      if (isStepMode) {
        messages.value.push({ role: 'assistant', content: errorText, streaming: false })
      } else {
        messages.value[aiIndex].content += `\n\n${errorText}`
      }
    }
  } finally {
    if (!isStepMode && messages.value[aiIndex]) {
      messages.value[aiIndex].streaming = false
    }
    loading.value = false
    abortController = null
  }
}

function handleKeydown(e) {
  if (e.key === 'Enter' && !e.shiftKey) {
    e.preventDefault()
    handleSend()
  }
}

function handleStop() {
  abortController?.abort()
  loading.value = false
}

onMounted(scrollToBottom)
</script>

<template>
  <div class="page-shell chat-room" :class="`theme-${theme}`">
    <header class="chat-header">
      <div class="chat-header-inner">
        <RouterLink to="/" class="back-link">
          <span class="back-icon">←</span>
          <span>返回首页</span>
        </RouterLink>
        <div class="header-brand">
          <img :src="aiAvatar" :alt="aiName" class="header-avatar" />
          <div class="header-text">
            <h1>{{ title }}</h1>
            <p v-if="subtitle" class="subtitle">{{ subtitle }}</p>
            <p v-if="chatId" class="chat-id">会话 {{ chatId.slice(0, 8) }}…</p>
          </div>
        </div>
      </div>
    </header>

    <main ref="listRef" class="message-list">
      <div class="message-list-inner">
        <div v-if="messages.length === 0" class="empty-hint">
          <img :src="aiAvatar" :alt="aiName" class="empty-avatar" />
          <p>向 {{ aiName }} 提问吧</p>
          <span>Enter 发送 · Shift+Enter 换行</span>
        </div>

        <div
          v-for="(msg, index) in messages"
          :key="index"
          class="message-row"
          :class="msg.role === 'user' ? 'row-user' : 'row-assistant'"
        >
          <div v-if="msg.role === 'assistant'" class="avatar avatar-ai">
            <img :src="aiAvatar" :alt="aiName" />
          </div>
          <div v-else class="avatar avatar-user">
            <span>我</span>
          </div>

          <div class="bubble">
            <pre class="bubble-text">{{ msg.content }}</pre>
            <span
              v-if="msg.streaming && msg.role === 'assistant'"
              class="cursor"
            />
          </div>
        </div>
      </div>
    </main>

    <footer class="input-bar">
      <div class="input-bar-inner">
        <textarea
          v-model="inputText"
          class="input-area"
          placeholder="输入消息…"
          rows="1"
          :disabled="loading"
          @keydown="handleKeydown"
        />
        <div class="actions">
          <button
            v-if="loading"
            type="button"
            class="btn btn-stop"
            @click="handleStop"
          >
            停止
          </button>
          <button
            type="button"
            class="btn btn-send"
            :disabled="loading || !inputText.trim()"
            @click="handleSend"
          >
            {{ loading ? '生成中' : '发送' }}
          </button>
        </div>
      </div>
    </footer>

    <SiteFooter variant="compact" />
  </div>
</template>

<style scoped>
.chat-room {
  display: flex;
  flex-direction: column;
  height: 100vh;
  height: 100dvh;
}

.chat-header {
  flex-shrink: 0;
  background: var(--color-surface-glass);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border-bottom: 1px solid var(--color-border);
  box-shadow: 0 2px 12px var(--color-shadow);
}

.chat-header-inner {
  max-width: var(--content-max-width);
  margin: 0 auto;
  padding: var(--space-md) var(--space-md) var(--space-md);
  width: 100%;
}

.back-link {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: var(--color-header-accent, var(--page-accent));
  text-decoration: none;
  margin-bottom: var(--space-sm);
  font-weight: 500;
  transition: opacity 0.2s;
}

.back-link:hover {
  opacity: 0.75;
}

.back-icon {
  font-size: 16px;
}

.header-brand {
  display: flex;
  align-items: center;
  gap: var(--space-md);
}

.header-avatar {
  width: 48px;
  height: 48px;
  border-radius: var(--radius-md);
  box-shadow: 0 2px 8px var(--color-shadow);
  flex-shrink: 0;
}

.header-text h1 {
  margin: 0;
  font-size: clamp(17px, 4vw, 20px);
  font-weight: 700;
  color: var(--color-text);
}

.subtitle {
  margin: 2px 0 0;
  font-size: 13px;
  color: var(--color-text-secondary);
}

.chat-id {
  margin: 4px 0 0;
  font-size: 11px;
  color: var(--color-text-muted);
  font-family: ui-monospace, monospace;
}

.message-list {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
  padding: var(--space-md);
  -webkit-overflow-scrolling: touch;
}

.message-list-inner {
  max-width: var(--content-max-width);
  margin: 0 auto;
  width: 100%;
}

.empty-hint {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  padding: 48px var(--space-md);
  color: var(--color-text-muted);
}

.empty-avatar {
  width: 72px;
  height: 72px;
  border-radius: var(--radius-lg);
  margin-bottom: var(--space-md);
  opacity: 0.9;
}

.empty-hint p {
  margin: 0 0 6px;
  font-size: 16px;
  color: var(--color-text-secondary);
  font-weight: 500;
}

.empty-hint span {
  font-size: 13px;
}

.message-row {
  display: flex;
  gap: 10px;
  margin-bottom: var(--space-md);
  align-items: flex-start;
}

.row-user {
  flex-direction: row-reverse;
}

.row-assistant {
  flex-direction: row;
}

.avatar {
  flex-shrink: 0;
  width: 40px;
  height: 40px;
  border-radius: var(--radius-md);
  overflow: hidden;
}

.avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-user {
  background: var(--color-user-bg);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 13px;
  font-weight: 600;
}

.bubble {
  max-width: min(85%, 640px);
  padding: 12px 16px;
  border-radius: var(--radius-lg);
  box-shadow: 0 2px 8px var(--color-shadow);
}

.row-user .bubble {
  background: var(--color-user-bg);
  color: var(--color-user-text);
  border-bottom-right-radius: var(--radius-sm);
}

.row-assistant .bubble {
  background: var(--color-ai-bubble, #fff);
  border-bottom-left-radius: var(--radius-sm);
  border: 1px solid var(--color-border);
}

.bubble-text {
  margin: 0;
  white-space: pre-wrap;
  word-break: break-word;
  font-family: inherit;
  font-size: 15px;
  line-height: 1.65;
}

.row-assistant .bubble-text {
  text-align: left;
  color: var(--color-text);
}

.row-user .bubble-text {
  text-align: left;
  color: var(--color-user-text);
}

.cursor {
  display: inline-block;
  width: 2px;
  height: 1em;
  background: var(--color-cursor, var(--page-accent));
  margin-left: 2px;
  vertical-align: text-bottom;
  animation: blink 1s step-end infinite;
}

@keyframes blink {
  50% {
    opacity: 0;
  }
}

.input-bar {
  flex-shrink: 0;
  background: var(--color-surface-glass);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border-top: 1px solid var(--color-border);
  padding: var(--space-md);
  padding-bottom: calc(var(--space-md) + var(--safe-bottom));
}

.input-bar-inner {
  max-width: var(--content-max-width);
  margin: 0 auto;
  display: flex;
  gap: var(--space-sm);
  align-items: flex-end;
  width: 100%;
}

.input-area {
  flex: 1;
  min-height: 44px;
  max-height: 120px;
  resize: none;
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  padding: 10px 14px;
  font-size: 15px;
  font-family: inherit;
  line-height: 1.5;
  outline: none;
  background: var(--color-surface);
  transition: border-color 0.2s, box-shadow 0.2s;
}

.input-area:focus {
  border-color: var(--page-accent);
  box-shadow: 0 0 0 3px var(--page-accent-soft);
}

.input-area:disabled {
  background: #f5f5f8;
  cursor: not-allowed;
  opacity: 0.8;
}

.actions {
  display: flex;
  flex-shrink: 0;
  gap: var(--space-sm);
}

.btn {
  min-height: 44px;
  padding: 0 20px;
  border: none;
  border-radius: var(--radius-md);
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  white-space: nowrap;
  transition: transform 0.15s, opacity 0.2s, background 0.2s;
}

.btn:active:not(:disabled) {
  transform: scale(0.97);
}

.btn:disabled {
  opacity: 0.45;
  cursor: not-allowed;
}

.btn-send {
  background: var(--page-accent);
  color: #fff;
}

.btn-send:hover:not(:disabled) {
  filter: brightness(1.08);
}

.btn-stop {
  background: #ff4d4f;
  color: #fff;
}

.btn-stop:hover {
  background: #ff7875;
}

/* 平板 */
@media (min-width: 768px) {
  .chat-header-inner,
  .message-list,
  .input-bar {
    padding-left: var(--space-lg);
    padding-right: var(--space-lg);
  }

  .avatar {
    width: 44px;
    height: 44px;
  }

  .bubble {
    max-width: min(78%, 680px);
  }
}

/* PC */
@media (min-width: 1024px) {
  .message-list {
    padding: var(--space-lg);
  }

  .bubble {
    padding: 14px 18px;
  }

  .bubble-text {
    font-size: 15px;
  }
}

/* 手机窄屏 */
@media (max-width: 480px) {
  .header-avatar {
    width: 40px;
    height: 40px;
  }

  .header-brand {
    gap: var(--space-sm);
  }

  .bubble {
    max-width: calc(100% - 52px);
  }

  .input-bar-inner {
    flex-wrap: wrap;
  }

  .actions {
    width: 100%;
    justify-content: flex-end;
  }

  .btn {
    flex: 1;
    max-width: 140px;
  }
}
</style>
