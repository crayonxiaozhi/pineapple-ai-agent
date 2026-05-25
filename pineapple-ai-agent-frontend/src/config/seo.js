const SITE_NAME = '菠萝 AI'
const SITE_URL = import.meta.env.VITE_SITE_URL || 'http://localhost:5173'

export const SITE_SEO = {
  name: SITE_NAME,
  url: SITE_URL,
  author: 'Pineapple AI Team',
  defaultImage: `${SITE_URL}/favicon.svg`,
}

export const ROUTE_SEO = {
  home: {
    title: '菠萝 AI 应用中心',
    description:
      '菠萝 AI 应用中心 — 极客向 AI 能力聚合平台。集成 NBA 智能问答、PineappleManus 超级智能体，支持 SSE 流式对话与多轮记忆。',
    keywords:
      '菠萝AI,Pineapple AI,AI应用中心,NBA问答,超级智能体,Manus,SSE流式对话,Spring AI,Vue3',
  },
  nba: {
    title: 'AI NBA 问答',
    description:
      '资深 NBA 专家 AI，解答球员数据、球队战术、赛事动态与联盟规则。支持多轮对话记忆与 SSE 实时流式回复。',
    keywords: 'NBA问答,AI篮球,NBA专家,篮球AI,流式对话,Spring AI',
  },
  manus: {
    title: 'AI 超级智能体',
    description:
      'PineappleManus 全能 AI 智能体，自主规划任务、调用工具链逐步执行，SSE 分步流式输出，适合复杂自动化场景。',
    keywords: 'AI智能体,Manus,Agent,工具调用,自主规划,PineappleManus,SSE',
  },
}

export function buildPageTitle(pageTitle) {
  return pageTitle ? `${pageTitle} | ${SITE_NAME}` : `${SITE_NAME} — AI 应用中心`
}
