<template>
  <div class="page-germplasm">
    <h2 class="page-title">种质资源管理</h2>
    <p class="page-desc">支持关键词/派系/来源地筛选，Excel 导入导出与模板下载。</p>
    <el-form :inline="true" class="toolbar">
      <el-form-item label="关键词">
        <el-autocomplete
          v-model="query.keyword"
          :fetch-suggestions="fetchSuggest"
          placeholder="名称/编号/拉丁名"
          style="width:240px"
          clearable
        />
      </el-form-item>
      <el-form-item label="派系">
        <el-input v-model="query.section" clearable />
      </el-form-item>
      <el-form-item label="来源地">
        <el-input v-model="query.origin" clearable />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="load">查询</el-button>
        <el-button @click="openDialog()">新增</el-button>
        <el-upload :show-file-list="false" accept=".xlsx,.xls" :http-request="doImport">
          <el-button>Excel导入</el-button>
        </el-upload>
        <el-button @click="exportExcel">导出</el-button>
        <el-button link @click="downloadTemplate">模板下载</el-button>
      </el-form-item>
    </el-form>

    <el-table :data="list" border stripe v-loading="loading">
      <el-table-column prop="code" label="编号" width="140" />
      <el-table-column prop="name" label="名称" />
      <el-table-column prop="latinName" label="拉丁名" />
      <el-table-column prop="section" label="派系" width="100" />
      <el-table-column prop="origin" label="来源地" />
      <el-table-column prop="collectDate" label="收集日期" width="120" />
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="$router.push('/germplasm/' + row.id)">详情</el-button>
          <el-button link @click="openDialog(row)">编辑</el-button>
          <el-button link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination
      class="pager"
      background
      layout="prev, pager, next, total"
      :total="total"
      v-model:current-page="page"
      v-model:page-size="size"
      @current-change="load"
    />

    <el-dialog v-model="visible" :title="form.id ? '编辑种质' : '新增种质'" width="640px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="编号" required><el-input v-model="form.code" /></el-form-item>
        <el-form-item label="名称" required><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="拉丁名"><el-input v-model="form.latinName" /></el-form-item>
        <el-form-item label="派系"><el-input v-model="form.section" placeholder="如 黑杨派" /></el-form-item>
        <el-form-item label="分类"><el-input v-model="form.classification" placeholder="种/无性系" /></el-form-item>
        <el-form-item label="无性系/实生"><el-input v-model="form.cloneType" /></el-form-item>
        <el-form-item label="来源地"><el-input v-model="form.origin" /></el-form-item>
        <el-form-item label="保存地点"><el-input v-model="form.location" /></el-form-item>
        <el-form-item label="父本ID"><el-input-number v-model="form.fatherId" :min="0" :controls="false" /></el-form-item>
        <el-form-item label="母本ID"><el-input-number v-model="form.motherId" :min="0" :controls="false" /></el-form-item>
        <el-form-item label="杂交组合"><el-input v-model="form.hybridCombination" /></el-form-item>
        <el-form-item label="描述"><el-input type="textarea" v-model="form.description" rows="3" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as api from '../api/germplasm'
import { suggest } from '../api/search'
import axios from 'axios'

const route = useRoute()
const query = ref({ keyword: '', section: '', origin: '' })
const list = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(10)
const loading = ref(false)
const visible = ref(false)
const form = ref(emptyForm())

function emptyForm() {
  return {
    id: null, code: '', name: '', latinName: '', section: '', classification: '', cloneType: '',
    origin: '', location: '', fatherId: null, motherId: null, hybridCombination: '', description: ''
  }
}

async function load() {
  loading.value = true
  try {
    const res = await api.fetchPage({
      page: page.value,
      size: size.value,
      keyword: query.value.keyword || undefined,
      section: query.value.section || undefined,
      origin: query.value.origin || undefined
    })
    list.value = res.data.list
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

async function fetchSuggest(qs, cb) {
  if (!qs) { cb([]); return }
  try {
    const res = await suggest(qs, 8)
    const items = (res.data || []).map((x) => ({ value: x.word }))
    cb(items)
  } catch {
    cb([])
  }
}

function openDialog(row) {
  form.value = row ? { ...emptyForm(), ...row } : emptyForm()
  visible.value = true
}

async function save() {
  if (form.value.id) {
    await api.update(form.value.id, form.value)
  } else {
    await api.create(form.value)
  }
  ElMessage.success('保存成功')
  visible.value = false
  load()
}

async function remove(row) {
  await ElMessageBox.confirm('确认删除？', '提示')
  await api.remove(row.id)
  ElMessage.success('已删除')
  load()
}

async function doImport({ file }) {
  const res = await api.importExcel(file)
  const r = res.data
  ElMessage.success(`成功 ${r.success}，失败 ${r.failed}`)
  if (r.errors?.length) {
    console.warn(r.errors)
  }
  load()
}

async function exportExcel() {
  const axios = (await import('axios')).default
  const q = new URLSearchParams()
  if (query.value.keyword) q.set('keyword', query.value.keyword)
  if (query.value.section) q.set('section', query.value.section)
  if (query.value.origin) q.set('origin', query.value.origin)
  const res = await axios.get('/api/germplasm/export?' + q.toString(), {
    responseType: 'blob',
    headers: { Authorization: 'Bearer ' + localStorage.getItem('token') }
  })
  const url = URL.createObjectURL(res.data)
  const a = document.createElement('a')
  a.href = url
  a.download = '种质资源导出.xlsx'
  a.click()
  URL.revokeObjectURL(url)
}

async function downloadTemplate() {
  const res = await axios.get('/api/germplasm/template', {
    responseType: 'blob',
    headers: { Authorization: 'Bearer ' + localStorage.getItem('token') }
  })
  const url = URL.createObjectURL(res.data)
  const a = document.createElement('a')
  a.href = url
  a.download = 'template.xlsx'
  a.click()
  URL.revokeObjectURL(url)
}

onMounted(() => {
  if (route.query.keyword) {
    query.value.keyword = String(route.query.keyword)
  }
  load()
})
</script>

<style scoped>
.page-title { margin: 0 0 8px; font-size: 1.25rem; color: var(--poplar-primary-dark); }
.page-desc { margin: 0 0 16px; font-size: 13px; color: var(--poplar-muted); }
.toolbar { margin-bottom: 12px; }
.pager { margin-top: 16px; justify-content: flex-end; }
</style>
