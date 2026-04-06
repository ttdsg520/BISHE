<template>
  <el-container class="layout">
    <el-aside width="240px" class="aside">
      <div class="brand">
        <span class="brand-icon">🌲</span>
        <div class="brand-text">
          <strong>杨树种质资源</strong>
          <small>信息管理系统</small>
        </div>
      </div>
      <el-menu
        router
        class="side-menu"
        background-color="transparent"
        text-color="rgba(255,255,255,0.88)"
        active-text-color="#fff"
        :default-active="$route.path"
      >
        <el-menu-item index="/">
          <span class="mi">首页概览</span>
        </el-menu-item>
        <el-menu-item index="/germplasm">
          <span class="mi">种质资源</span>
        </el-menu-item>
        <el-menu-item index="/search">
          <span class="mi">智能检索</span>
        </el-menu-item>
        <el-menu-item index="/tags">
          <span class="mi">标签管理</span>
        </el-menu-item>
        <el-menu-item v-if="store.role === 'ADMIN'" index="/admin/rules">
          <span class="mi">规则配置</span>
        </el-menu-item>
      </el-menu>
      <div class="aside-foot">Populus · 林木种质信息化</div>
    </el-aside>
    <el-container class="main-wrap">
      <el-header class="header">
        <el-breadcrumb separator="/">
          <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
          <el-breadcrumb-item v-if="$route.meta.title">{{ $route.meta.title }}</el-breadcrumb-item>
        </el-breadcrumb>
        <div class="header-actions">
          <el-tag type="success" effect="light" round>{{ store.role === 'ADMIN' ? '管理员' : '用户' }}</el-tag>
          <span class="uname">{{ store.username }}</span>
          <el-button type="danger" plain size="small" round @click="logout">退出</el-button>
        </div>
      </el-header>
      <el-main class="main">
        <div class="main-inner">
          <router-view />
        </div>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'

const store = useUserStore()
const router = useRouter()

function logout() {
  store.logout()
  router.push({ name: 'login' })
}
</script>

<style scoped>
.layout {
  height: 100vh;
  background: var(--poplar-bg);
}
.aside {
  background: var(--poplar-sidebar);
  box-shadow: 4px 0 24px rgba(27, 94, 32, 0.25);
  display: flex;
  flex-direction: column;
}
.brand {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 24px 20px;
  color: #fff;
  border-bottom: 1px solid rgba(255, 255, 255, 0.12);
}
.brand-icon {
  font-size: 2rem;
  line-height: 1;
}
.brand-text {
  display: flex;
  flex-direction: column;
  gap: 2px;
}
.brand-text strong {
  font-size: 1.05rem;
  letter-spacing: 0.02em;
}
.brand-text small {
  opacity: 0.85;
  font-size: 0.72rem;
}
.side-menu {
  flex: 1;
  border-right: none !important;
  padding: 12px 0;
}
.side-menu .el-menu-item {
  margin: 2px 10px;
  border-radius: 10px;
}
.side-menu .el-menu-item:hover {
  background: rgba(255, 255, 255, 0.1) !important;
}
.mi {
  letter-spacing: 0.05em;
}
.aside-foot {
  padding: 16px;
  font-size: 11px;
  color: rgba(255, 255, 255, 0.55);
  text-align: center;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}
.main-wrap {
  flex-direction: column;
  min-width: 0;
}
.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: var(--poplar-surface);
  border-bottom: 1px solid rgba(46, 125, 50, 0.1);
  box-shadow: 0 1px 0 rgba(0, 0, 0, 0.03);
  height: 56px !important;
}
.header-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}
.uname {
  color: var(--poplar-muted);
  font-size: 14px;
}
.main {
  padding: 20px;
  overflow: auto;
}
.main-inner {
  max-width: 1400px;
  margin: 0 auto;
}
</style>
