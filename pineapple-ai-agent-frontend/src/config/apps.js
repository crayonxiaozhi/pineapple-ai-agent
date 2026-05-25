import nbaAvatar from '../assets/avatars/nba-ai.svg'
import manusAvatar from '../assets/avatars/manus-ai.svg'

export const APP_CONFIG = {
  nba: {
    theme: 'nba',
    title: 'AI NBA 问答',
    subtitle: '资深 NBA 专家，支持多轮对话',
    aiAvatar: nbaAvatar,
    aiName: 'NBA 专家',
  },
  manus: {
    theme: 'manus',
    title: 'AI 超级智能体',
    subtitle: 'PineappleManus · 自主规划与工具调用',
    aiAvatar: manusAvatar,
    aiName: 'Manus',
  },
}

export const HOME_APPS = [
  {
    id: 'nba',
    path: '/nba',
    title: 'AI NBA 问答',
    description: '资深 NBA 专家，解答球员、球队、赛事与规则相关问题，支持多轮对话记忆。',
    icon: '🏀',
    theme: 'nba',
    accent: '#1d6fd8',
  },
  {
    id: 'manus',
    path: '/manus',
    title: 'AI 超级智能体',
    description: 'PineappleManus 全能助手，可自主规划并调用工具完成复杂任务。',
    icon: '🤖',
    theme: 'manus',
    accent: '#6b4ce6',
  },
]
