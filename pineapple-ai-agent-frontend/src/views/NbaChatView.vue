<script setup>
import { onMounted, ref } from 'vue'
import ChatRoom from '../components/ChatRoom.vue'
import { chatWithNbaAppSse } from '../api/ai'
import { createChatId } from '../utils/chatId'
import { APP_CONFIG } from '../config/apps'

const config = APP_CONFIG.nba
const chatId = ref('')

onMounted(() => {
  chatId.value = createChatId()
})

function sendMessage(message, { onChunk, signal }) {
  return new Promise((resolve, reject) => {
    chatWithNbaAppSse(
      message,
      chatId.value,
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
    v-if="chatId"
    :title="config.title"
    :subtitle="config.subtitle"
    :chat-id="chatId"
    theme="nba"
    :ai-avatar="config.aiAvatar"
    :ai-name="config.aiName"
    stream-mode="single"
    :send-message="sendMessage"
  />
</template>
