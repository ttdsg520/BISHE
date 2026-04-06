<template>
  <div class="wrap">
    <div class="bg-pattern" aria-hidden="true" />
    <div class="panel">
      <div class="panel-head">
        <span class="logo">📝</span>
        <h1>新用户注册</h1>
        <p class="sub">注册后默认角色为普通用户，管理员账号由系统初始化</p>
      </div>
      <el-card class="card" shadow="never">
        <el-form :model="form" label-position="top" @submit.prevent="onSubmit">
          <el-form-item label="用户名">
            <el-input v-model="form.username" size="large" autocomplete="username" placeholder="登录名" />
          </el-form-item>
          <el-form-item label="密码">
            <el-input v-model="form.password" type="password" size="large" autocomplete="new-password" show-password placeholder="密码" />
          </el-form-item>
          <el-form-item label="邮箱（可选）">
            <el-input v-model="form.email" size="large" type="email" placeholder="name@example.com" />
          </el-form-item>
          <el-button type="primary" size="large" native-type="submit" :loading="loading" class="btn-go">注 册</el-button>
        </el-form>
        <p class="hint"><router-link class="link" to="/login">已有账号？返回登录</router-link></p>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { register } from '../api/auth'

const router = useRouter()
const loading = ref(false)
const form = ref({ username: '', password: '', email: '' })

async function onSubmit() {
  loading.value = true
  try {
    await register(form.value)
    ElMessage.success('注册成功，请登录')
    router.push({ name: 'login' })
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
  background: linear-gradient(145deg, #e8f5e9 0%, #f1f8e9 50%, #fff 100%);
  padding: 24px;
}
.bg-pattern {
  position: absolute;
  inset: 0;
  opacity: 0.3;
  background-image: radial-gradient(circle at 70% 20%, rgba(46, 125, 50, 0.12) 0%, transparent 40%);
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
  font-size: 2.5rem;
  display: block;
  margin-bottom: 8px;
}
.panel-head h1 {
  margin: 0;
  font-size: 1.25rem;
  color: var(--poplar-primary-dark);
}
.sub {
  margin: 8px 0 0;
  font-size: 13px;
  color: var(--poplar-muted);
}
.card {
  border-radius: 16px;
  border: 1px solid rgba(46, 125, 50, 0.15);
  box-shadow: 0 12px 40px rgba(27, 94, 32, 0.1) !important;
}
.btn-go {
  width: 100%;
  margin-top: 8px;
  font-weight: 600;
  letter-spacing: 0.15em;
}
.hint {
  margin-top: 18px;
  text-align: center;
}
.link {
  color: var(--poplar-primary);
  font-weight: 500;
  text-decoration: none;
}
.link:hover {
  text-decoration: underline;
}
</style>
