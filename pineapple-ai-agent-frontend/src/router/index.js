import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '../views/HomeView.vue'
import { ROUTE_SEO, SITE_SEO } from '../config/seo'
import { setPageSeo, setJsonLd } from '../utils/seo'

const routes = [
  {
    path: '/',
    name: 'home',
    component: HomeView,
    meta: { seoKey: 'home' },
  },
  {
    path: '/nba',
    name: 'nba',
    component: () => import('../views/NbaChatView.vue'),
    meta: { seoKey: 'nba' },
  },
  {
    path: '/manus',
    name: 'manus',
    component: () => import('../views/ManusChatView.vue'),
    meta: { seoKey: 'manus' },
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

function applyHomeJsonLd() {
  setJsonLd({
    '@context': 'https://schema.org',
    '@type': 'WebApplication',
    name: SITE_SEO.name,
    description: ROUTE_SEO.home.description,
    applicationCategory: 'BusinessApplication',
    operatingSystem: 'Web',
    offers: { '@type': 'Offer', price: '0', priceCurrency: 'CNY' },
  })
}

router.afterEach((to) => {
  const seo = ROUTE_SEO[to.meta.seoKey] || ROUTE_SEO.home
  setPageSeo({
    title: seo.title,
    description: seo.description,
    keywords: seo.keywords,
    path: to.path,
  })

  if (to.name === 'home') {
    applyHomeJsonLd()
  } else {
    const el = document.getElementById('pineapple-json-ld')
    el?.remove()
  }
})

export default router
