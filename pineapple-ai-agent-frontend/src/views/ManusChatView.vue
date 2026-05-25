<script setup>
import ChatRoom from '../components/ChatRoom.vue'
import { chatWithManusSse } from '../api/ai'
import { APP_CONFIG } from '../config/apps'

const config = APP_CONFIG.manus

function sendMessage(message, { onChunk, signal }) {
  return new Promise((resolve, reject) => {
    chatWithManusSse(
      message,
      {
        onChunk,
        onDone: resolve,
        onError: reject,
      },
      signal,
    )
  })
}
</script>

<template>
  <ChatRoom
    :title="config.title"
    :subtitle="config.subtitle"
    theme="manus"
    :ai-avatar="config.aiAvatar"
    :ai-name="config.aiName"
    stream-mode="step"
    :send-message="sendMessage"
  />
</template>
