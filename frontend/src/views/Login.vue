<template>
  <div class="wrap">
    <div class="bg-pattern" aria-hidden="true" />
    <div class="panel">
      <div class="panel-head">
        <span class="logo">🌲</span>
        <h1>杨树种质资源信息管理系统</h1>
        <p class="sub">Poplar Germplasm · 种质登记 · 谱系追溯 · 智能推荐</p>
      </div>
      <el-card class="card" shadow="never">
        <el-form :model="form" label-position="top" @submit.prevent="onSubmit">
          <el-form-item label="用户名">
            <el-input v-model="form.username" size="large" autocomplete="username" placeholder="请输入用户名" />
          </el-form-item>
          <el-form-item label="密码">
            <el-input
              v-model="form.password"
              type="password"
              size="large"
              autocomplete="current-password"
              placeholder="请输入密码"
              show-password
            />
          </el-form-item>
          <el-button type="primary" size="large" native-type="submit" :loading="loading" class="btn-go">
            登 录
          </el-button>
        </el-form>
        <div class="hint">
          <span>演示账号：<strong>admin</strong> / <strong>admin123</strong></span>
          <router-link class="link" to="/register">注册新用户</router-link>
        </div>
      </el-card>
      <p class="foot-note">北京林业大学相关毕业设计演示系统 · 数据请勿用于生产</p>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login } from '../api/auth'
import { useUserStore } from '../stores/user'

const router = useRouter()
const route = useRoute()
const store = useUserStore()
const loading = ref(false)
const form = ref({ username: '', password: '' })

async function onSubmit() {
  loading.value = true
  try {
    const res = await login(form.value)
    store.login(res.data)
    ElMessage.success('登录成功')
    const redirect = route.query.redirect || '/'
    router.push(redirect)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.wrap {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  background: linear-gradient(145deg, #e8f5e9 0%, #f1f8e9 40%, #fff 100%);
  padding: 24px;
}
.bg-pattern {
  position: absolute;
  inset: 0;
  opacity: 0.35;
  background-image: radial-gradient(circle at 20% 30%, rgba(46, 125, 50, 0.15) 0%, transparent 45%),
    radial-gradient(circle at 80% 70%, rgba(56, 142, 60, 0.12) 0%, transparent 40%);
  pointer-events: none;
}
.panel {
  position: relative;
  z-index: 1;
  width: 100%;
  max-width: 440px;
}
.panel-head {
  text-align: center;
  margin-bottom: 20px;
}
.logo {
  font-size: 3rem;
  line-height: 1;
  display: block;
  margin-bottom: 8px;
}
.panel-head h1 {
  margin: 0;
  font-size: 1.35rem;
  font-weight: 700;
  color: var(--poplar-primary-dark);
  letter-spacing: 0.06em;
}
.sub {
  margin: 8px 0 0;
  font-size: 13px;
  color: var(--poplar-muted);
}
.card {
  border-radius: 16px;
  border: 1px solid rgba(46, 125, 50, 0.15);
  box-shadow: 0 12px 40px rgba(27, 94, 32, 0.12) !important;
}
.btn-go {
  width: 100%;
  margin-top: 8px;
  font-weight: 600;
  letter-spacing: 0.2em;
}
.hint {
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px dashed rgba(46, 125, 50, 0.2);
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  font-size: 13px;
  color: var(--poplar-muted);
}
.hint strong {
  color: var(--poplar-primary);
}
.link {
  color: var(--poplar-primary);
  font-weight: 500;
  text-decoration: none;
}
.link:hover {
  text-decoration: underline;
}
.foot-note {
  text-align: center;
  font-size: 11px;
  color: #94a3b8;
  margin-top: 20px;
}
</style>
