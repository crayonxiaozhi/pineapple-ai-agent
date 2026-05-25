<script setup>
import { onMounted, ref } from 'vue'
import { HOME_APPS } from '../config/apps'
import SiteFooter from '../components/SiteFooter.vue'

const typedText = ref('')
const fullTagline = '> DEPLOYING INTELLIGENCE... ACCESS GRANTED_'
const stats = [
  { label: 'MODULES', value: '02' },
  { label: 'PROTOCOL', value: 'SSE' },
  { label: 'STATUS', value: 'ONLINE' },
  { label: 'LATENCY', value: '<50ms' },
]

onMounted(() => {
  let i = 0
  const timer = setInterval(() => {
    if (i <= fullTagline.length) {
      typedText.value = fullTagline.slice(0, i)
      i++
    } else {
      clearInterval(timer)
    }
  }, 32)
})
</script>

<template>
  <div class="home-geek">
    <div class="bg-grid" aria-hidden="true" />
    <div class="bg-glow bg-glow-1" aria-hidden="true" />
    <div class="bg-glow bg-glow-2" aria-hidden="true" />
    <div class="scanline" aria-hidden="true" />

    <header class="hero">
      <div class="status-bar">
        <span class="pulse-dot" />
        <span>SYSTEM ONLINE</span>
        <span class="divider">|</span>
        <span>PINEAPPLE_AI v1.0</span>
      </div>

      <div class="logo-block">
        <div class="logo-ring">
          <span class="logo-char">🍍</span>
        </div>
        <div class="logo-tag">GEEK EDITION</div>
      </div>

      <h1 class="glitch-title" data-text="菠萝 AI">
        <span class="title-main">菠萝 AI</span>
      </h1>

      <p class="hero-sub">
        <span class="neon">应用中心</span>
        <span class="dim"> // </span>
        <span>UNLEASH THE AGENTS</span>
      </p>

      <p class="terminal-line" aria-live="polite">
        <span class="prompt">{{ typedText }}</span>
        <span class="caret" />
      </p>

      <div class="stats-row">
        <div v-for="s in stats" :key="s.label" class="stat-chip">
          <span class="stat-label">{{ s.label }}</span>
          <span class="stat-value">{{ s.value }}</span>
        </div>
      </div>
    </header>

    <section class="app-section" aria-label="AI 应用列表">
      <h2 class="section-label">
        <span class="bracket">[</span>
        SELECT_MODULE
        <span class="bracket">]</span>
      </h2>

      <div class="app-grid">
        <RouterLink
          v-for="(app, idx) in HOME_APPS"
          :key="app.id"
          :to="app.path"
          class="app-card"
          :class="`card-${app.theme}`"
          :style="{ '--neon': app.accent, '--delay': `${idx * 0.1}s` }"
        >
          <div class="card-corner tl" />
          <div class="card-corner br" />
          <div class="card-header">
            <span class="app-index">0{{ idx + 1 }}</span>
            <span class="app-icon">{{ app.icon }}</span>
          </div>
          <h3>{{ app.title }}</h3>
          <p>{{ app.description }}</p>
          <div class="card-footer">
            <span class="launch-cmd">$ ./launch_{{ app.id }}</span>
            <span class="arrow">▸</span>
          </div>
        </RouterLink>
      </div>
    </section>

    <SiteFooter variant="geek" />
  </div>
</template>

<style scoped>
.home-geek {
  --neon-green: #00ff88;
  --neon-cyan: #00d4ff;
  --neon-pink: #ff3366;
  --neon-yellow: #ffe600;
  --bg-deep: #050508;
  --bg-card: rgba(8, 12, 20, 0.85);

  min-height: 100vh;
  min-height: 100dvh;
  background: var(--bg-deep);
  color: #e0e6ed;
  font-family: 'JetBrains Mono', ui-monospace, monospace;
  position: relative;
  overflow-x: hidden;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: var(--space-lg) var(--space-md) 0;
}

/* 背景网格 */
.bg-grid {
  position: fixed;
  inset: 0;
  background-image:
    linear-gradient(rgba(0, 255, 136, 0.03) 1px, transparent 1px),
    linear-gradient(90deg, rgba(0, 255, 136, 0.03) 1px, transparent 1px);
  background-size: 48px 48px;
  mask-image: radial-gradient(ellipse 80% 70% at 50% 30%, black 20%, transparent 75%);
  pointer-events: none;
  z-index: 0;
}

.bg-glow {
  position: fixed;
  border-radius: 50%;
  filter: blur(100px);
  pointer-events: none;
  z-index: 0;
}

.bg-glow-1 {
  width: 400px;
  height: 400px;
  top: -10%;
  right: -5%;
  background: rgba(0, 255, 136, 0.12);
  animation: float 8s ease-in-out infinite;
}

.bg-glow-2 {
  width: 350px;
  height: 350px;
  bottom: 10%;
  left: -8%;
  background: rgba(0, 212, 255, 0.1);
  animation: float 10s ease-in-out infinite reverse;
}

.scanline {
  position: fixed;
  inset: 0;
  background: repeating-linear-gradient(
    0deg,
    transparent,
    transparent 2px,
    rgba(0, 0, 0, 0.03) 2px,
    rgba(0, 0, 0, 0.03) 4px
  );
  pointer-events: none;
  z-index: 1;
}

@keyframes float {
  0%,
  100% {
    transform: translate(0, 0);
  }
  50% {
    transform: translate(20px, -20px);
  }
}

.hero {
  position: relative;
  z-index: 2;
  text-align: center;
  width: 100%;
  max-width: 720px;
  margin-bottom: var(--space-xl);
}

.status-bar {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  font-size: 11px;
  letter-spacing: 0.12em;
  color: var(--neon-green);
  opacity: 0.8;
  margin-bottom: var(--space-lg);
  padding: 6px 16px;
  border: 1px solid rgba(0, 255, 136, 0.2);
  border-radius: 4px;
  background: rgba(0, 255, 136, 0.05);
}

.pulse-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: var(--neon-green);
  box-shadow: 0 0 8px var(--neon-green);
  animation: pulse 1.5s ease-in-out infinite;
}

@keyframes pulse {
  0%,
  100% {
    opacity: 1;
    transform: scale(1);
  }
  50% {
    opacity: 0.4;
    transform: scale(0.85);
  }
}

.divider {
  opacity: 0.3;
}

.logo-block {
  position: relative;
  display: inline-block;
  margin-bottom: var(--space-md);
}

.logo-ring {
  width: 88px;
  height: 88px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 2px solid var(--neon-green);
  border-radius: 50%;
  box-shadow:
    0 0 20px rgba(0, 255, 136, 0.3),
    inset 0 0 20px rgba(0, 255, 136, 0.05);
  animation: ring-spin 12s linear infinite;
  background: rgba(0, 255, 136, 0.03);
}

.logo-ring::before {
  content: '';
  position: absolute;
  inset: -4px;
  border-radius: 50%;
  border: 1px dashed rgba(0, 212, 255, 0.3);
  animation: ring-spin 20s linear infinite reverse;
}

@keyframes ring-spin {
  to {
    transform: rotate(360deg);
  }
}

.logo-char {
  font-size: 40px;
  animation: ring-spin 12s linear infinite reverse;
}

.logo-tag {
  position: absolute;
  bottom: -8px;
  left: 50%;
  transform: translateX(-50%);
  font-size: 9px;
  font-weight: 700;
  letter-spacing: 0.2em;
  color: var(--neon-cyan);
  background: var(--bg-deep);
  padding: 2px 8px;
  white-space: nowrap;
}

.glitch-title {
  margin: 0 0 var(--space-sm);
  position: relative;
}

.title-main {
  font-family: 'Orbitron', 'JetBrains Mono', sans-serif;
  font-size: clamp(36px, 10vw, 64px);
  font-weight: 900;
  letter-spacing: 0.08em;
  background: linear-gradient(135deg, #fff 0%, var(--neon-green) 50%, var(--neon-cyan) 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  text-shadow: 0 0 40px rgba(0, 255, 136, 0.3);
  position: relative;
  display: inline-block;
}

.glitch-title::before,
.glitch-title::after {
  content: attr(data-text);
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  font-family: inherit;
  font-size: inherit;
  font-weight: inherit;
  letter-spacing: inherit;
  background: inherit;
  -webkit-background-clip: text;
  background-clip: text;
}

.glitch-title::before {
  animation: glitch-1 3s infinite linear alternate-reverse;
  clip-path: polygon(0 0, 100% 0, 100% 35%, 0 35%);
  opacity: 0.8;
}

.glitch-title::after {
  animation: glitch-2 2.5s infinite linear alternate-reverse;
  clip-path: polygon(0 65%, 100% 65%, 100% 100%, 0 100%);
  opacity: 0.8;
}

@keyframes glitch-1 {
  0% {
    transform: translate(0);
  }
  20% {
    transform: translate(-3px, 2px);
  }
  40% {
    transform: translate(3px, -2px);
  }
  60% {
    transform: translate(-2px, -1px);
  }
  80% {
    transform: translate(2px, 1px);
  }
  100% {
    transform: translate(0);
  }
}

@keyframes glitch-2 {
  0% {
    transform: translate(0);
  }
  25% {
    transform: translate(2px, -2px);
  }
  50% {
    transform: translate(-2px, 2px);
  }
  75% {
    transform: translate(1px, 1px);
  }
  100% {
    transform: translate(0);
  }
}

.hero-sub {
  margin: 0 0 var(--space-md);
  font-size: clamp(12px, 3vw, 14px);
  letter-spacing: 0.15em;
}

.neon {
  color: var(--neon-green);
  text-shadow: 0 0 12px rgba(0, 255, 136, 0.6);
}

.dim {
  color: rgba(255, 255, 255, 0.2);
}

.terminal-line {
  margin: 0 0 var(--space-lg);
  font-size: clamp(11px, 2.8vw, 13px);
  color: var(--neon-cyan);
  min-height: 1.4em;
  text-align: left;
  max-width: 100%;
  overflow-x: auto;
  padding: 10px 14px;
  background: rgba(0, 0, 0, 0.4);
  border-left: 3px solid var(--neon-green);
  border-radius: 0 4px 4px 0;
}

.prompt {
  word-break: break-all;
}

.caret {
  display: inline-block;
  width: 8px;
  height: 1em;
  background: var(--neon-green);
  margin-left: 2px;
  vertical-align: text-bottom;
  animation: blink 0.8s step-end infinite;
}

@keyframes blink {
  50% {
    opacity: 0;
  }
}

.stats-row {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  gap: 8px;
}

.stat-chip {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 8px 14px;
  border: 1px solid rgba(0, 255, 136, 0.15);
  background: rgba(0, 255, 136, 0.04);
  border-radius: 4px;
  min-width: 72px;
}

.stat-label {
  font-size: 9px;
  letter-spacing: 0.1em;
  color: rgba(255, 255, 255, 0.4);
  margin-bottom: 2px;
}

.stat-value {
  font-size: 13px;
  font-weight: 700;
  color: var(--neon-green);
}

.app-section {
  position: relative;
  z-index: 2;
  width: 100%;
  max-width: 920px;
  margin-bottom: var(--space-xl);
}

.section-label {
  font-size: 12px;
  letter-spacing: 0.2em;
  color: rgba(0, 212, 255, 0.7);
  margin: 0 0 var(--space-md);
  text-align: center;
}

.bracket {
  color: var(--neon-pink);
}

.app-grid {
  display: grid;
  grid-template-columns: 1fr;
  gap: var(--space-md);
}

.app-card {
  position: relative;
  display: block;
  padding: var(--space-lg);
  background: var(--bg-card);
  border: 1px solid rgba(0, 255, 136, 0.15);
  text-decoration: none;
  color: inherit;
  transition:
    transform 0.3s,
    border-color 0.3s,
    box-shadow 0.3s;
  animation: card-in 0.6s ease backwards;
  animation-delay: var(--delay);
  overflow: hidden;
}

.app-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 60%;
  height: 100%;
  background: linear-gradient(
    90deg,
    transparent,
    rgba(0, 255, 136, 0.06),
    transparent
  );
  transition: left 0.5s;
}

.app-card:hover::before {
  left: 120%;
}

.app-card:hover {
  transform: translateY(-4px) scale(1.01);
  border-color: var(--neon);
  box-shadow:
    0 0 30px rgba(0, 255, 136, 0.15),
    inset 0 0 30px rgba(0, 255, 136, 0.03);
}

@keyframes card-in {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
}

.card-corner {
  position: absolute;
  width: 12px;
  height: 12px;
  border-color: var(--neon);
  border-style: solid;
  opacity: 0.6;
}

.card-corner.tl {
  top: 8px;
  left: 8px;
  border-width: 2px 0 0 2px;
}

.card-corner.br {
  bottom: 8px;
  right: 8px;
  border-width: 0 2px 2px 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--space-md);
}

.app-index {
  font-size: 11px;
  color: var(--neon-cyan);
  opacity: 0.7;
}

.app-icon {
  font-size: 32px;
}

.app-card h3 {
  margin: 0 0 var(--space-sm);
  font-family: 'Orbitron', sans-serif;
  font-size: clamp(16px, 4vw, 20px);
  font-weight: 700;
  color: #fff;
  letter-spacing: 0.05em;
}

.app-card p {
  margin: 0 0 var(--space-md);
  font-size: 12px;
  line-height: 1.7;
  color: rgba(255, 255, 255, 0.55);
  font-family: 'JetBrains Mono', monospace;
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.launch-cmd {
  font-size: 11px;
  color: var(--neon-green);
  opacity: 0.9;
}

.arrow {
  font-size: 18px;
  color: var(--neon);
  transition: transform 0.2s;
}

.app-card:hover .arrow {
  transform: translateX(6px);
}

.card-nba {
  --neon: #00d4ff;
}

.card-manus {
  --neon: #b388ff;
}

@media (min-width: 640px) {
  .app-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: var(--space-lg);
  }

  .terminal-line {
    text-align: center;
  }
}

@media (min-width: 1024px) {
  .home-geek {
    padding-top: var(--space-xl);
  }

  .hero {
    margin-bottom: 56px;
  }

  .app-card {
    padding: 28px;
  }
}
</style>
