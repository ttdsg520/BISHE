<template>
  <div>
    <el-form :inline="true">
      <el-form-item label="标签名"><el-input v-model="form.name" /></el-form-item>
      <el-form-item label="维度">
        <el-select v-model="form.dimension" placeholder="选择维度">
          <el-option label="分类 TAXONOMY" value="TAXONOMY" />
          <el-option label="地理 GEO" value="GEO" />
          <el-option label="性状 TRAIT" value="TRAIT" />
          <el-option label="亲本关系 RELATION" value="RELATION" />
        </el-select>
      </el-form-item>
      <el-button type="primary" @click="create" v-if="store.role === 'ADMIN'">新增</el-button>
    </el-form>
    <el-table :data="list" v-loading="loading">
      <el-table-column prop="name" label="名称" />
      <el-table-column prop="dimension" label="维度" width="140" />
      <el-table-column label="操作" width="120" v-if="store.role === 'ADMIN'">
        <template #default="{ row }">
          <el-button link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as api from '../api/tag'
import { useUserStore } from '../stores/user'

const store = useUserStore()
const list = ref([])
const loading = ref(false)
const form = ref({ name: '', dimension: 'TAXONOMY' })

async function load() {
  loading.value = true
  try {
    const res = await api.listTags()
    list.value = res.data || []
  } finally {
    loading.value = false
  }
}

async function create() {
  await api.createTag(form.value)
  ElMessage.success('已添加')
  load()
}

async function remove(row) {
  await ElMessageBox.confirm('确认删除？')
  await api.deleteTag(row.id)
  ElMessage.success('已删除')
  load()
}

onMounted(load)
</script>
