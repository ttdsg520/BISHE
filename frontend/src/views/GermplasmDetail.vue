<template>
  <div v-loading="loading">
    <el-page-header @back="$router.push('/germplasm')" content="种质详情" />
    <h2 style="margin:16px 0">{{ g.name }} <small style="color:#888">{{ g.code }}</small></h2>

    <el-tabs v-model="tab">
      <el-tab-pane label="基本信息" name="b">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="拉丁名">{{ g.latinName }}</el-descriptions-item>
          <el-descriptions-item label="派系">{{ g.section }}</el-descriptions-item>
          <el-descriptions-item label="来源地">{{ g.origin }}</el-descriptions-item>
          <el-descriptions-item label="保存地点">{{ g.location }}</el-descriptions-item>
          <el-descriptions-item label="父本ID">{{ g.fatherId }}</el-descriptions-item>
          <el-descriptions-item label="母本ID">{{ g.motherId }}</el-descriptions-item>
          <el-descriptions-item label="杂交组合" :span="2">{{ g.hybridCombination }}</el-descriptions-item>
          <el-descriptions-item label="描述" :span="2">{{ g.description }}</el-descriptions-item>
        </el-descriptions>

        <div style="margin-top:16px">
          <span>标签：</span>
          <el-tag v-for="t in tags" :key="t.id" style="margin-right:8px">{{ t.name }} ({{ t.dimension }})</el-tag>
          <el-select v-model="selectedTagIds" multiple filterable placeholder="选择标签" style="min-width:280px">
            <el-option v-for="t in allTags" :key="t.id" :label="t.name + ' [' + t.dimension + ']'" :value="t.id" />
          </el-select>
          <el-button style="margin-left:8px" @click="saveTags">保存标签</el-button>
        </div>
      </el-tab-pane>

      <el-tab-pane label="性状与生长曲线" name="t">
        <el-button type="primary" @click="openTrait">添加性状记录</el-button>
        <el-table :data="traits" size="small" style="margin-top:12px">
          <el-table-column prop="observationYear" label="年份" width="90" />
          <el-table-column prop="traitType" label="类型" width="120" />
          <el-table-column prop="traitValue" label="值" />
          <el-table-column prop="traitUnit" label="单位" width="80" />
          <el-table-column label="操作" width="100">
            <template #default="{ row }">
              <el-button link type="danger" @click="delTrait(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <div ref="chartRef" style="height:360px;margin-top:16px" />
      </el-tab-pane>

      <el-tab-pane label="谱系树" name="p">
        <div ref="treeRef" style="height:420px" />
        <el-divider />
        <p>祖先追溯（CTE）：共 {{ ancestors.length }} 条</p>
        <el-tag v-for="a in ancestors" :key="a.id" style="margin:4px">{{ a.name }}</el-tag>
      </el-tab-pane>

      <el-tab-pane label="关联推荐" name="r">
        <el-alert title="算法：S(Ri,Rj)=Σ wk×match，match 为各维度 Jaccard；亲本关系单独计分" type="info" show-icon style="margin-bottom:12px" />
        <el-table :data="recs">
          <el-table-column prop="name" label="名称" />
          <el-table-column prop="code" label="编号" width="140" />
          <el-table-column label="相似度">
            <template #default="{ row }">
              <el-progress :percentage="Math.round(row.score * 100)" :stroke-width="16" />
            </template>
          </el-table-column>
          <el-table-column prop="reason" label="推荐理由" />
          <el-table-column label="操作" width="100">
            <template #default="{ row }">
              <el-button link type="primary" @click="$router.push('/germplasm/' + row.id)">查看</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="traitDlg" title="性状记录" width="480px">
      <el-form :model="traitForm" label-width="100px">
        <el-form-item label="年份"><el-input-number v-model="traitForm.observationYear" :min="1990" :max="2100" /></el-form-item>
        <el-form-item label="类型">
          <el-select v-model="traitForm.traitType">
            <el-option label="树高 HEIGHT" value="HEIGHT" />
            <el-option label="胸径 DBH" value="DBH" />
            <el-option label="冠幅 CROWN" value="CROWN" />
            <el-option label="材积 VOLUME" value="VOLUME" />
          </el-select>
        </el-form-item>
        <el-form-item label="数值"><el-input v-model="traitForm.traitValue" /></el-form-item>
        <el-form-item label="单位"><el-input v-model="traitForm.traitUnit" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="traitDlg = false">取消</el-button>
        <el-button type="primary" @click="saveTrait">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import * as api from '../api/germplasm'
import * as tagApi from '../api/tag'
import { recommend } from '../api/recommend'
import * as echarts from 'echarts'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const id = () => Number(route.params.id)
const loading = ref(false)
const tab = ref('b')
const g = ref({})
const traits = ref([])
const tags = ref([])
const allTags = ref([])
const selectedTagIds = ref([])
const ancestors = ref([])
const recs = ref([])
const chartRef = ref()
const treeRef = ref()
const traitDlg = ref(false)
const traitForm = ref({ observationYear: 2024, traitType: 'HEIGHT', traitValue: '', traitUnit: 'm' })

async function load() {
  loading.value = true
  try {
    const res = await api.getById(id())
    g.value = res.data || {}
    const tr = await api.fetchTraits(id())
    traits.value = tr.data || []
    const tg = await tagApi.getGermplasmTags(id())
    tags.value = tg.data || []
    selectedTagIds.value = tags.value.map((t) => t.id)
    const al = await tagApi.listTags()
    allTags.value = al.data || []
    const an = await api.fetchAncestors(id())
    ancestors.value = an.data || []
    const rc = await recommend(id(), 8)
    recs.value = rc.data || []
    await renderChart()
    await renderTree()
  } finally {
    loading.value = false
  }
}

async function saveTags() {
  await tagApi.bindTags(id(), selectedTagIds.value)
  ElMessage.success('标签已更新')
  const tg = await tagApi.getGermplasmTags(id())
  tags.value = tg.data || []
}

function openTrait() {
  traitForm.value = { observationYear: new Date().getFullYear(), traitType: 'HEIGHT', traitValue: '', traitUnit: 'm' }
  traitDlg.value = true
}

async function saveTrait() {
  await api.saveTrait(id(), {
    ...traitForm.value,
    traitValue: traitForm.value.traitValue ? Number(traitForm.value.traitValue) : null
  })
  traitDlg.value = false
  ElMessage.success('已保存')
  const tr = await api.fetchTraits(id())
  traits.value = tr.data || []
  renderChart()
}

async function delTrait(row) {
  await ElMessageBox.confirm('删除该记录？')
  await api.deleteTrait(id(), row.id)
  const tr = await api.fetchTraits(id())
  traits.value = tr.data || []
  renderChart()
}

let chart
async function renderChart() {
  await new Promise((r) => setTimeout(r, 50))
  if (!chartRef.value) return
  const curve = await api.fetchCurve(id(), { traitType: 'HEIGHT' })
  const data = curve.data || []
  if (!chart) chart = echarts.init(chartRef.value)
  chart.setOption({
    title: { text: '树高生长曲线 (HEIGHT)' },
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: data.map((d) => d.year) },
    yAxis: { type: 'value', name: 'm' },
    series: [{ type: 'line', data: data.map((d) => d.value), smooth: true }]
  })
}

let treeChart
async function renderTree() {
  await new Promise((r) => setTimeout(r, 50))
  if (!treeRef.value) return
  const res = await api.fetchPedigreeTree(id())
  const treeData = res.data
  if (!treeChart) treeChart = echarts.init(treeRef.value)
  treeChart.setOption({
    tooltip: { trigger: 'item' },
    series: [{
      type: 'tree',
      orient: 'TB',
      layout: 'orthogonal',
      symbol: 'roundRect',
      expandAndCollapse: true,
      label: { position: 'top', verticalAlign: 'middle', fontSize: 12 },
      data: [toEchartsTree(treeData)],
      lineStyle: { color: '#43a047' }
    }]
  })
}

function toEchartsTree(node) {
  if (!node) return { name: '' }
  return {
    name: node.name || node.code,
    children: (node.children || []).map(toEchartsTree)
  }
}

watch(tab, (v) => {
  if (v === 't') renderChart()
  if (v === 'p') renderTree()
})

onMounted(load)
</script>
