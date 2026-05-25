/** 站点页脚配置（样式参考 mianshiya.com / Ant Design Pro GlobalFooter） */
export const SITE_FOOTER = {
  brand: '菠萝 AI',
  brandDesc: '极客向 AI 能力聚合平台',
  company: 'Pineapple AI Agent',
  startYear: 2024,

  navLinks: [
    { title: '关于我们', href: '/' },
    { title: '用户协议', href: 'https://github.com/liyupi/mianshiya', external: true },
    { title: '隐私政策', href: 'https://github.com/liyupi/mianshiya', external: true },
  ],

  friendLinks: [
    { title: 'Spring AI', href: 'https://spring.io/projects/spring-ai', external: true },
    { title: 'Vue.js', href: 'https://vuejs.org', external: true },
  ],

  contact: {
    label: '项目维护',
    value: 'Pineapple AI Team',
    email: '',
  },

  bottomLinks: [
    { title: '产品反馈', href: 'https://github.com/liyupi/mianshiya/issues', external: true },
    { title: '免责声明', href: 'https://github.com/liyupi/mianshiya', external: true },
  ],

  /** 备案号（上线后填写；留空则不展示） */
  icp: '',
  icpUrl: 'https://beian.miit.gov.cn/',
}
