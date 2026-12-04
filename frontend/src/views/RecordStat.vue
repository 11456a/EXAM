<template>
  <div>
    <h3>按考试聚合统计</h3>
    <el-table :data="summary" border style="margin-bottom:24px">
      <el-table-column prop="paperId" label="试卷ID" width="100"/>
      <el-table-column prop="count" label="参考人数" width="110"/>
      <el-table-column prop="avgScore" label="平均分"/>
      <el-table-column prop="maxScore" label="最高分"/>
      <el-table-column prop="minScore" label="最低分"/>
    </el-table>
    <h3>考试记录（分页查询）</h3>
    <el-table :data="list" border v-loading="loading">
      <el-table-column prop="recordId" label="记录ID" width="90"/>
      <el-table-column prop="paperId" label="试卷ID" width="90"/>
      <el-table-column prop="realName" label="考生"/>
      <el-table-column prop="totalScore" label="总分" width="90"/>
      <el-table-column prop="status" label="状态" width="100" :formatter="r=>({ONGOING:'进行中',SUBMITTED:'已提交',OVERDUE:'超时提交'}[r.status]||r.status)"/>
      <el-table-column prop="submitTime" label="提交时间" width="180"/>
    </el-table>
    <el-pagination style="margin-top:12px;justify-content:flex-end" layout="total,prev,pager,next"
      :total="total" v-model:current-page="current" :page-size="10" @current-change="load"/>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { recordApi } from '../api'

const list = ref([]), summary = ref([]), total = ref(0), current = ref(1), loading = ref(false)
async function load(){
  loading.value = true
  try {
    const d = await recordApi.page({ current:current.value, size:10 })
    list.value = d.records; total.value = d.total
  } finally { loading.value = false }
}
onMounted(async()=>{ load(); summary.value = await recordApi.summary(null) })
</script>
