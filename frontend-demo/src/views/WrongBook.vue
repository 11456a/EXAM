<template>
  <div>
    <div class="page-head">
      <div>
        <h2>错题本</h2>
        <div class="sub">按题型归纳做错的题目，支持按题型筛选、查看正确答案与解析</div>
      </div>
      <el-button :loading="loading" @click="load">刷新</el-button>
    </div>

    <el-row :gutter="12" class="stat-row">
      <el-col v-for="s in typeStats" :key="s.type" :span="6">
        <div class="stat-card" :class="{ active: activeType === s.type }" @click="chooseType(s.type)">
          <div class="stat-label">{{ s.typeName }}</div>
          <div class="stat-num">{{ s.count }}</div>
          <div class="stat-unit">道错题</div>
        </div>
      </el-col>
    </el-row>

    <el-card class="filter-card">
      <el-form inline @submit.prevent>
        <el-form-item label="题型">
          <el-select v-model="activeType" placeholder="全部题型" clearable style="width:140px" @change="load">
            <el-option v-for="s in typeStats" :key="s.type" :label="s.typeName" :value="s.type" />
          </el-select>
        </el-form-item>
        <el-form-item label="题干关键字">
          <el-input v-model="keyword" placeholder="输入题干关键字" clearable style="width:220px" @keyup.enter="load" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="load">查询</el-button>
          <el-button @click="reset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card>
      <div class="summary">
        当前筛选下共 <b>{{ list.length }}</b> 道错题，累计做错 <b>{{ totalWrong }}</b> 次
      </div>
      <el-table :data="list" border v-loading="loading" style="width:100%">
        <el-table-column label="题型" width="100">
          <template #default="{ row }">
            <el-tag :type="tagType(row.type)" effect="dark">{{ row.typeName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="题干 / 分类" min-width="280">
          <template #default="{ row }">
            <div>{{ row.stem }}</div>
            <div class="muted">{{ row.categoryName || '未分类' }}</div>
          </template>
        </el-table-column>
        <el-table-column prop="userAnswer" label="你的答案" width="110" />
        <el-table-column prop="correctAnswer" label="正确答案" width="110" />
        <el-table-column label="错误次数" width="100" align="center">
          <template #default="{ row }"><span class="wrong-count">{{ row.wrongCount }}</span></template>
        </el-table-column>
        <el-table-column label="最近做错" width="170">
          <template #default="{ row }">{{ fmt(row.lastWrongTime) }}</template>
        </el-table-column>
        <el-table-column prop="paperName" label="所属试卷" width="180" show-overflow-tooltip />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="openDetail(row)">查看解析</el-button>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty description="暂无错题，继续保持！" />
        </template>
      </el-table>
    </el-card>

    <el-dialog v-model="detailVisible" title="错题详情" width="640px">
      <template v-if="current">
        <el-descriptions :column="2" border style="margin-bottom:16px">
          <el-descriptions-item label="题型">
            <el-tag :type="tagType(current.type)" effect="dark">{{ current.typeName }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="分类">{{ current.categoryName || '未分类' }}</el-descriptions-item>
          <el-descriptions-item label="错误次数">{{ current.wrongCount }} 次</el-descriptions-item>
          <el-descriptions-item label="分值">{{ current.fullScore }} 分</el-descriptions-item>
          <el-descriptions-item label="所属试卷" :span="2">{{ current.paperName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="最近做错" :span="2">{{ fmt(current.lastWrongTime) }}</el-descriptions-item>
        </el-descriptions>

        <div class="detail-block">
          <div class="detail-title">题目</div>
          <div>{{ current.stem }}</div>
        </div>

        <div v-if="current.options && current.options.length" class="detail-block">
          <div class="detail-title">选项<span class="muted">（绿色为正确答案）</span></div>
          <div v-for="(opt, i) in current.options" :key="i"
               class="option-line" :class="{ right: isRight(i) }">
            {{ letters[i] }}. {{ opt }}
          </div>
        </div>

        <div class="detail-block answer-row">
          <div>你的答案：<b class="wrong-text">{{ current.userAnswer || '未作答' }}</b></div>
          <div>正确答案：<b class="right-text">{{ current.correctAnswer }}</b></div>
        </div>

        <div class="detail-block">
          <div class="detail-title">解析</div>
          <div>{{ current.analysis || '暂无解析' }}</div>
        </div>
      </template>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { wrongBookApi } from '../api'

const letters = ['A', 'B', 'C', 'D', 'E', 'F', 'G', 'H']
const list = ref([])
const typeStats = ref([])
const activeType = ref('')
const keyword = ref('')
const loading = ref(false)
const detailVisible = ref(false)
const current = ref(null)

const totalWrong = computed(() => list.value.reduce((s, x) => s + (x.wrongCount || 0), 0))

const tagType = t => ({ SINGLE: 'primary', MULTI: 'warning', JUDGE: 'success', SUBJECTIVE: 'danger' }[t] || 'info')
const fmt = t => t ? String(t).replace('T', ' ').slice(0, 19) : '-'
const isRight = i => (current.value?.correctAnswer || '').toUpperCase().includes(letters[i])

async function load() {
  loading.value = true
  try {
    typeStats.value = await wrongBookApi.types()
    list.value = await wrongBookApi.list({ type: activeType.value || undefined, keyword: keyword.value || undefined })
  } finally {
    loading.value = false
  }
}
function chooseType(t) {
  activeType.value = activeType.value === t ? '' : t
  load()
}
function openDetail(row) {
  current.value = row
  detailVisible.value = true
}
function reset() {
  activeType.value = ''
  keyword.value = ''
  load()
}
onMounted(load)
</script>

<style scoped>
.page-head { display:flex; justify-content:space-between; align-items:center; margin-bottom:16px; }
.page-head h2 { margin:0 0 4px; }
.sub { margin:0; color:#909399; font-size:13px; }
.stat-row { margin-bottom:12px; }
.stat-card { border:1px solid #ebeef5; border-radius:8px; padding:14px 18px; cursor:pointer; background:#fff; transition:all .2s; }
.stat-card:hover { border-color:#409eff; }
.stat-card.active { border-color:#409eff; background:#ecf5ff; box-shadow:0 2px 8px rgba(64,158,255,.18); }
.stat-label { color:#606266; font-size:14px; }
.stat-num { font-size:28px; font-weight:700; color:#303133; line-height:1.4; }
.stat-card.active .stat-num { color:#409eff; }
.stat-unit { color:#909399; font-size:12px; }
.filter-card { margin-bottom:12px; }
.muted { color:#909399; font-size:12px; }
.summary { margin-bottom:12px; color:#606266; font-size:13px; }
.summary b { color:#f56c6c; }
.wrong-count { color:#f56c6c; font-weight:700; }
.detail-block { margin-bottom:14px; line-height:1.7; }
.detail-title { font-weight:600; margin-bottom:6px; }
.option-line { padding:4px 10px; border-radius:4px; }
.option-line.right { background:#f0f9eb; color:#67c23a; font-weight:600; }
.answer-row { display:flex; gap:32px; }
.wrong-text { color:#f56c6c; }
.right-text { color:#67c23a; }
</style>
