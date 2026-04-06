import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../stores/user'

const routes = [
  { path: '/login', name: 'login', component: () => import('../views/Login.vue'), meta: { public: true } },
  { path: '/register', name: 'register', component: () => import('../views/Register.vue'), meta: { public: true } },
  {
    path: '/',
    component: () => import('../views/Layout.vue'),
    meta: { requiresAuth: true },
    children: [
      { path: '', name: 'home', component: () => import('../views/Home.vue'), meta: { title: '首页概览' } },
      { path: 'germplasm', name: 'germplasm', component: () => import('../views/GermplasmList.vue'), meta: { title: '种质资源' } },
      { path: 'germplasm/:id', name: 'germplasm-detail', component: () => import('../views/GermplasmDetail.vue'), meta: { title: '种质详情' } },
      { path: 'tags', name: 'tags', component: () => import('../views/TagManager.vue'), meta: { title: '标签管理' } },
      { path: 'search', name: 'search', component: () => import('../views/SearchPage.vue'), meta: { title: '智能检索' } },
      { path: 'admin/rules', name: 'rules', component: () => import('../views/RuleConfig.vue'), meta: { title: '规则配置' } }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const store = useUserStore()
  if (to.meta.public) {
    return next()
  }
  if (to.meta.requiresAuth && !store.token) {
    return next({ name: 'login', query: { redirect: to.fullPath } })
  }
  next()
})

export default router
