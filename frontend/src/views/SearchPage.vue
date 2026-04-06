<template>
  <div>
    <h3>语义联想检索</h3>
    <p class="sub">Score(t) = α·TF-IDF + β·共现（基于查询日志近似）</p>
    <el-autocomplete
      v-model="kw"
      :fetch-suggestions="onSuggest"
      placeholder="输入关键词，如：抗病、黑杨"
      style="width:400px"
      @select="onSelect"
    />
    <el-button type="primary" style="margin-left:8px" @click="goGermplasm">在种质列表中检索</el-button>
    <el-card v-if="suggestions.length" style="margin-top:16px" header="联想词">
      <el-tag v-for="s in suggestions" :key="s.word" style="margin:4px;cursor:pointer" @click="kw=s.word">
        {{ s.word }} ({{ s.score?.toFixed?.(3) }})
      </el-tag>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { suggest } from '../api/search'

const kw = ref('')
const suggestions = ref([])
const router = useRouter()

async function onSuggest(qs, cb) {
  if (!qs) { cb([]); return }
  try {
    const res = await suggest(qs, 10)
    suggestions.value = res.data || []
    cb((res.data || []).map((x) => ({ value: x.word })))
  } catch {
    cb([])
  }
}

function onSelect(item) {
  kw.value = item.value
}

function goGermplasm() {
  router.push({ path: '/germplasm', query: { keyword: kw.value } })
}
</script>

<style scoped>
.sub { color: #666; font-size: 13px; }
</style>
