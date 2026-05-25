# 菠萝 AI Agent 前端

基于 Vue 3 + Vite + Vue Router + Axios 的 AI 应用前端，对接 Spring Boot 后端（`http://localhost:8123/api`）。

## 功能

| 路由 | 说明 |
|------|------|
| `/` | 应用中心主页，切换不同 AI 应用 |
| `/nba` | AI NBA 问答（SSE：`/ai/nba_app/chat/sse`），进入页面自动生成 `chatId` |
| `/manus` | AI 超级智能体（SSE：`/ai/manus/chat`） |

## 开发

```powershell
# 安装依赖
npm install

# 启动开发服务（默认 http://localhost:5173）
npm run dev
```

开发环境通过 Vite 代理将 `/api` 转发到 `http://localhost:8123`，请先启动后端服务。

## 构建

```powershell
npm run build
npm run preview
```

## 环境变量

| 文件 | 变量 | 说明 |
|------|------|------|
| `.env.development` | `VITE_API_BASE_URL=http://localhost:8123/api` | 直连后端，避免 SSE 被代理缓冲 |
| `.env.production` | `VITE_API_BASE_URL=http://localhost:8123/api` | 生产直连后端 |

## 技术说明

- **Axios**：统一配置 `baseURL` 与超时
- **SSE**：流式接口使用 `fetch` + 自定义解析（浏览器端 Axios 不便处理 SSE 流）
- **聊天 UI**：用户消息靠右，AI 消息靠左，支持流式打字效果与停止生成
