import request from './axios'
import { streamSse } from '../utils/sse'

/**
 * SSE 流式调用 AI NBA 问答应用
 */
export function chatWithNbaAppSse(message, chatId, callbacks, signal) {
  const url = `${request.defaults.baseURL}/ai/nba_app/chat/sse`
  return streamSse(url, { message, chatId }, callbacks, signal)
}

/**
 * SSE 流式调用 Manus 超级智能体
 */
export function chatWithManusSse(message, callbacks, signal) {
  const url = `${request.defaults.baseURL}/ai/manus/chat`
  return streamSse(url, { message }, callbacks, signal)
}
