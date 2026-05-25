/**
 * 增量 SSE 解析器：每收到一段网络数据就尝试解析并回调
 */
export function createSseParser(onChunk) {
  let buffer = ''

  function parseEventBlock(block) {
    const lines = block.split('\n')
    const dataLines = []
    for (const line of lines) {
      if (line.startsWith('data:')) {
        dataLines.push(line.slice(5).replace(/^\s/, ''))
      }
    }
    if (dataLines.length > 0) {
      return dataLines.join('\n')
    }
    const trimmed = block.trim()
    if (trimmed && !trimmed.includes(':')) {
      return trimmed
    }
    return null
  }

  function feed(text) {
    if (!text) return
    buffer += text.replace(/\r\n/g, '\n')

    let sepIndex
    while ((sepIndex = buffer.indexOf('\n\n')) !== -1) {
      const block = buffer.slice(0, sepIndex)
      buffer = buffer.slice(sepIndex + 2)
      const data = parseEventBlock(block)
      if (data !== null && data !== '') {
        onChunk(data)
      }
    }
  }

  function flush() {
    if (!buffer.trim()) return
    const data = parseEventBlock(buffer)
    buffer = ''
    if (data !== null && data !== '') {
      onChunk(data)
    }
  }

  return { feed, flush }
}

/**
 * 通过 fetch 读取 SSE 流（GET），每个 data 事件触发 onChunk
 */
export async function streamSse(url, params, { onChunk, onDone, onError }, signal) {
  const query = new URLSearchParams(params).toString()
  const fullUrl = `${url}?${query}`

  const parser = createSseParser((data) => onChunk?.(data))

  try {
    const response = await fetch(fullUrl, {
      method: 'GET',
      headers: {
        Accept: 'text/event-stream',
        'Cache-Control': 'no-cache',
      },
      signal,
      cache: 'no-store',
    })

    if (!response.ok) {
      throw new Error(`请求失败: HTTP ${response.status}`)
    }

    const reader = response.body?.getReader()
    if (!reader) {
      throw new Error('浏览器不支持流式读取')
    }

    const decoder = new TextDecoder()

    while (true) {
      const { done, value } = await reader.read()
      if (done) break
      parser.feed(decoder.decode(value, { stream: true }))
    }

    parser.feed(decoder.decode())
    parser.flush()
    onDone?.()
  } catch (err) {
    if (err.name === 'AbortError') return
    onError?.(err)
  }
}
