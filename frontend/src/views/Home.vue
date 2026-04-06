<template>
  <div class="home">
    <el-row :gutter="20" align="middle" class="hero">
      <el-col :xs="24" :md="16">
        <h2 class="title">系统概览</h2>
        <p class="lead">
          面向<strong>杨树种质资源</strong>的信息化管理：支持无性系<strong>谱系追溯</strong>、<strong>多时期性状</strong>录入与生长曲线、
          基于标签加权的<strong>关联推荐</strong>（<span class="formula">S = Σ w<sub>k</sub> × match</span>）及查询<strong>语义联想</strong>。
        </p>
      </el-col>
      <el-col :xs="24" :md="8" class="hero-side">
        <div class="stat-card">
          <div class="stat-label">技术栈</div>
          <div class="stat-value">Spring Boot 3</div>
          <div class="stat-sub">Vue 3 · MyBatis · Redis</div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="cards">
      <el-col :xs="24" :sm="12" :lg="8">
        <el-card shadow="hover" class="feature-card">
          <template #header>
            <span class="card-title">种质与数据</span>
          </template>
          <ul class="list">
            <li>编号、派系、来源地、亲本 ID</li>
            <li>Excel 批量导入 / 导出</li>
            <li>多条件分页检索</li>
          </ul>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :lg="8">
        <el-card shadow="hover" class="feature-card">
          <template #header>
            <span class="card-title">性状与谱系</span>
          </template>
          <ul class="list">
            <li>树高、胸径等指标按年份记录</li>
            <li>ECharts 生长曲线</li>
            <li>子代树与祖先 CTE 追溯</li>
          </ul>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :lg="8">
        <el-card shadow="hover" class="feature-card">
          <template #header>
            <span class="card-title">智能模块（论文重点）</span>
          </template>
          <ul class="list">
            <li>多维标签 + 相似度推荐</li>
            <li>TF-IDF 与共现的查询联想</li>
            <li>规则表可调权重 α、β、w<sub>k</sub></li>
          </ul>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<style scoped>
.home {
  padding-bottom: 24px;
}
.hero {
  margin-bottom: 8px;
}
.title {
  margin: 0 0 12px;
  font-size: 1.5rem;
  color: var(--poplar-primary-dark);
}
.lead {
  margin: 0;
  line-height: 1.75;
  color: var(--poplar-text);
  font-size: 15px;
}
.lead strong {
  color: var(--poplar-primary);
}
.formula {
  font-family: ui-serif, Georgia, serif;
  color: var(--poplar-primary-dark);
}
.hero-side {
  display: flex;
  justify-content: center;
}
.stat-card {
  background: linear-gradient(135deg, #2e7d32, #43a047);
  color: #fff;
  border-radius: 16px;
  padding: 24px 28px;
  min-width: 200px;
  box-shadow: var(--poplar-shadow);
}
.stat-label {
  font-size: 12px;
  opacity: 0.9;
}
.stat-value {
  font-size: 1.5rem;
  font-weight: 700;
  margin: 8px 0 4px;
}
.stat-sub {
  font-size: 12px;
  opacity: 0.85;
}
.cards {
  margin-top: 8px;
}
.feature-card {
  height: 100%;
  margin-bottom: 20px;
}
.card-title {
  font-weight: 600;
  color: var(--poplar-primary-dark);
}
.list {
  margin: 0;
  padding-left: 18px;
  color: var(--poplar-muted);
  line-height: 1.9;
  font-size: 14px;
}
</style>
