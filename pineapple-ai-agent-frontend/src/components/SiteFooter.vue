<script setup>
import { computed } from 'vue'
import { SITE_FOOTER } from '../config/site'

const props = defineProps({
  variant: {
    type: String,
    default: 'default',
    validator: (v) => ['default', 'compact', 'geek'].includes(v),
  },
})

const year = new Date().getFullYear()
const yearRange = computed(() => {
  const start = SITE_FOOTER.startYear
  return start < year ? `${start}-${year}` : `${year}`
})

const showColumns = computed(() => props.variant !== 'compact')
</script>

<template>
  <footer class="site-footer" :class="`footer-${variant}`">
    <!-- 多栏信息区（仿面试鸭首页页脚） -->
    <div v-if="showColumns" class="footer-columns-wrap">
      <div class="footer-columns">
        <div class="footer-col">
          <h4 class="col-title">{{ SITE_FOOTER.brand }}</h4>
          <ul class="col-links">
            <li v-for="link in SITE_FOOTER.navLinks" :key="link.title">
              <a
                :href="link.href"
                :target="link.external ? '_blank' : undefined"
                :rel="link.external ? 'noopener noreferrer' : undefined"
              >
                {{ link.title }}
              </a>
            </li>
          </ul>
        </div>

        <div class="footer-col">
          <h4 class="col-title">友情链接</h4>
          <ul class="col-links">
            <li v-for="link in SITE_FOOTER.friendLinks" :key="link.title">
              <a
                :href="link.href"
                target="_blank"
                rel="noopener noreferrer"
              >
                {{ link.title }}
              </a>
            </li>
          </ul>
        </div>

        <div class="footer-col">
          <h4 class="col-title">联系我们</h4>
          <ul class="col-links col-links-plain">
            <li>{{ SITE_FOOTER.contact.label }}：{{ SITE_FOOTER.contact.value }}</li>
            <li v-if="SITE_FOOTER.contact.email">
              邮箱：{{ SITE_FOOTER.contact.email }}
            </li>
          </ul>
        </div>

        <div class="footer-col footer-col-brand">
          <h4 class="col-title">关注我们</h4>
          <p class="brand-card-desc">{{ SITE_FOOTER.brandDesc }}</p>
          <div class="brand-badge">
            <span class="brand-emoji">🍍</span>
            <span>{{ SITE_FOOTER.brand }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 底栏：链接 + 版权（仿 Ant Design Pro GlobalFooter） -->
    <div class="footer-bottom">
      <div class="footer-bottom-inner">
        <nav v-if="SITE_FOOTER.bottomLinks.length" class="footer-links">
          <a
            v-for="link in SITE_FOOTER.bottomLinks"
            :key="link.title"
            :href="link.href"
            :target="link.external ? '_blank' : undefined"
            :rel="link.external ? 'noopener noreferrer' : undefined"
          >
            {{ link.title }}
          </a>
        </nav>

        <div class="copyright">
          <span>
            Copyright
            <span class="copy-icon" aria-hidden="true">©</span>
            {{ yearRange }}
            {{ SITE_FOOTER.company }}
          </span>
          <span v-if="SITE_FOOTER.icp" class="icp">
            <a :href="SITE_FOOTER.icpUrl" target="_blank" rel="noopener noreferrer">
              {{ SITE_FOOTER.icp }}
            </a>
          </span>
        </div>
      </div>
    </div>
  </footer>
</template>

<style scoped>
.site-footer {
  width: 100%;
  margin-top: auto;
}

/* ========== 多栏区 ========== */
.footer-columns-wrap {
  border-top: 1px solid var(--footer-border, rgba(0, 0, 0, 0.06));
}

.footer-columns {
  max-width: 1200px;
  margin: 0 auto;
  padding: 40px 24px 32px;
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 28px 24px;
}

.footer-col {
  min-width: 0;
}

.col-title {
  margin: 0 0 16px;
  font-size: 14px;
  font-weight: 600;
  color: var(--footer-title, rgba(0, 0, 0, 0.88));
  line-height: 1.5;
}

.col-links {
  list-style: none;
  margin: 0;
  padding: 0;
}

.col-links li {
  margin-bottom: 10px;
  font-size: 14px;
  line-height: 1.5;
}

.col-links a {
  color: var(--footer-link, rgba(0, 0, 0, 0.65));
  text-decoration: none;
  transition: color 0.3s;
}

.col-links a:hover {
  color: var(--footer-link-hover, #1677ff);
}

.col-links-plain li {
  color: var(--footer-link, rgba(0, 0, 0, 0.65));
}

.brand-card-desc {
  margin: 0 0 12px;
  font-size: 13px;
  color: var(--footer-link, rgba(0, 0, 0, 0.45));
  line-height: 1.6;
}

.brand-badge {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 8px 14px;
  border-radius: 8px;
  background: var(--footer-badge-bg, rgba(0, 0, 0, 0.04));
  font-size: 13px;
  font-weight: 500;
  color: var(--footer-title, rgba(0, 0, 0, 0.88));
}

.brand-emoji {
  font-size: 20px;
  line-height: 1;
}

/* ========== 底栏 GlobalFooter 风格 ========== */
.footer-bottom {
  border-top: 1px solid var(--footer-border, rgba(0, 0, 0, 0.06));
  background: var(--footer-bottom-bg, transparent);
}

.footer-bottom-inner {
  max-width: 1200px;
  margin: 0 auto;
  padding: 16px 24px calc(16px + var(--safe-bottom));
  text-align: center;
}

.footer-links {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  align-items: center;
  gap: 8px 40px;
  margin-bottom: 8px;
}

.footer-links a {
  color: var(--footer-link, rgba(0, 0, 0, 0.45));
  font-size: 14px;
  text-decoration: none;
  transition: color 0.3s;
}

.footer-links a:hover {
  color: var(--footer-link-hover, rgba(0, 0, 0, 0.85));
}

.copyright {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  color: var(--footer-link, rgba(0, 0, 0, 0.45));
  font-size: 14px;
  line-height: 1.6;
}

.copy-icon {
  margin: 0 2px;
}

.icp a {
  color: inherit;
  text-decoration: none;
}

.icp a:hover {
  color: var(--footer-link-hover, #1677ff);
}

/* ========== 默认（聊天页等浅色） ========== */
.footer-default {
  --footer-border: rgba(0, 0, 0, 0.06);
  --footer-title: rgba(0, 0, 0, 0.88);
  --footer-link: rgba(0, 0, 0, 0.45);
  --footer-link-hover: #1677ff;
  --footer-badge-bg: rgba(0, 0, 0, 0.04);
  --footer-bottom-bg: #fafafa;
}

/* ========== 紧凑（仅底栏） ========== */
.footer-compact .footer-bottom {
  border-top: 1px solid var(--color-border, rgba(0, 0, 0, 0.06));
}

.footer-compact .footer-bottom-inner {
  padding: 12px 16px calc(8px + var(--safe-bottom));
}

.footer-compact .footer-links {
  gap: 8px 24px;
  margin-bottom: 6px;
}

.footer-compact .copyright {
  font-size: 12px;
}

.footer-compact {
  --footer-border: rgba(0, 0, 0, 0.06);
  --footer-link: rgba(0, 0, 0, 0.45);
  --footer-link-hover: #1677ff;
  --footer-bottom-bg: #fafafa;
}

/* ========== 极客主页深色 ========== */
.footer-geek {
  --footer-border: rgba(0, 255, 136, 0.12);
  --footer-title: rgba(255, 255, 255, 0.9);
  --footer-link: rgba(255, 255, 255, 0.45);
  --footer-link-hover: #00ff88;
  --footer-badge-bg: rgba(0, 255, 136, 0.08);
  --footer-bottom-bg: rgba(0, 0, 0, 0.35);
}

.footer-geek .footer-columns-wrap {
  background: rgba(0, 0, 0, 0.25);
}

.footer-geek .col-links a:hover,
.footer-geek .footer-links a:hover {
  color: #00ff88;
}

.footer-geek .brand-badge {
  border: 1px solid rgba(0, 255, 136, 0.2);
}

@media (min-width: 768px) {
  .footer-columns {
    grid-template-columns: repeat(4, 1fr);
    gap: 32px;
    padding: 48px 32px 40px;
  }
}

@media (min-width: 1024px) {
  .footer-columns {
    padding-left: 48px;
    padding-right: 48px;
  }
}

@media (max-width: 480px) {
  .footer-links {
    gap: 8px 20px;
  }

  .footer-columns {
    padding: 32px 16px 24px;
  }

  .footer-bottom-inner {
    padding-left: 16px;
    padding-right: 16px;
  }
}
</style>
