import { createRouter, createWebHistory } from 'vue-router'
import Home from '../views/Home.vue'
import Regulations from '../views/Regulations.vue'
import Parsing from '../views/Parsing.vue'
import Rules from '../views/Rules.vue'
import Compliance from '../views/Compliance.vue'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: Home
  },
  {
    path: '/regulations',
    name: 'Regulations',
    component: Regulations
  },
  {
    path: '/parsing',
    name: 'Parsing',
    component: Parsing
  },
  {
    path: '/rules',
    name: 'Rules',
    component: Rules
  },
  {
    path: '/compliance',
    name: 'Compliance',
    component: Compliance
  },
  // 产品数据分析路由（暂时跳转到首页，后续开发）
  {
    path: '/product/dividend',
    name: 'ProductDividend',
    component: () => import('../views/ProductDividend.vue')
  },
  {
    path: '/product/universal',
    name: 'ProductUniversal',
    component: () => import('../views/ProductUniversal.vue')
  },
  {
    path: '/product/investment',
    name: 'ProductInvestment',
    component: () => import('../views/ProductInvestment.vue')
  },
  {
    path: '/product/clause-generate',
    name: 'ProductClauseGenerate',
    component: () => import('../views/ProductClauseGenerate.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router


