<template>
  <div>
    <h3>规则与权重配置（管理员）</h3>
    <el-table :data="list" v-loading="loading">
      <el-table-column prop="configKey" label="键" width="200" />
      <el-table-column prop="configValue" label="值">
        <template #default="{ row }">
          <el-input v-model="row.configValue" @change="save(row)" />
        </template>
      </el-table-column>
      <el-table-column prop="description" label="说明" />
    </el-table>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { listRules, saveRule } from '../api/rules'

const list = ref([])
const loading = ref(false)

async function load() {
  loading.value = true
  try {
    const res = await listRules()
    list.value = res.data || []
  } finally {
    loading.value = false
  }
}

async function save(row) {
  await saveRule(row)
  ElMessage.success('已保存')
  load()
}

onMounted(load)
</script>
