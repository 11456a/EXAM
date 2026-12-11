<template>
  <div v-if="!paper && !result">
    <h3>选择试卷开始考试</h3>
    <el-table :data="papers" border>
      <el-table-column prop="id" label="ID" width="80"/>
      <el-table-column prop="name" label="试卷名称"/>
      <el-table-column prop="totalScore" label="总分" width="90"/>
      <el-table-column prop="durationMinutes" label="时长(分钟)" width="110"/>
      <el-table-column label="操作" width="120">
        <template #default="{row}"><el-button type="primary" link @click="start(row.id)">开始考试</el-button></template>
      </el-table-column>
    </el-table>
    <div style="margin-top:20px">
      <h3>已提交考试</h3>
      <el-table :data="records" border>
        <el-table-column prop="recordId" label="记录ID" width="90"/>
        <el-table-column prop="paperName" label="试卷"/>
        <el-table-column prop="totalScore" label="总分" width="90"/>
        <el-table-column prop="submitTime" label="提交时间" width="180"/>
        <el-table-column label="操作" width="100"><template #default="{row}"><el-button link @click="viewResult(row.recordId)">查看</el-button></template></el-table-column>
      </el-table>
    </div>
  </div>

  <div v-else-if="paper">
    <el-card>
      <template #header>
        <div style="display:flex;justify-content:space-between;align-items:center">
          <span>{{ paper.paperName }}　总分 {{ paper.totalScore }}</span>
          <span>剩余时间：<b style="color:#f56c6c">{{ remainText }}</b></span>
        </div>
      </template>
      <div v-for="(q,i) in paper.questions" :key="q.questionId" class="question">
        <p><b>{{ i+1 }}. [{{ fType(q.type) }}] {{ q.stem }}</b> （{{ q.score }} 分）</p>
        <el-radio-group v-if="q.type==='SINGLE'||q.type==='JUDGE'" v-model="answers[q.questionId]">
          <el-radio v-for="(op,idx) in (q.options||['正确','错误'])" :key="idx" :value="String.fromCharCode(65+idx)">{{ op }}</el-radio>
        </el-radio-group>
        <el-checkbox-group v-else-if="q.type==='MULTI'" v-model="multiAnswers[q.questionId]">
          <el-checkbox v-for="(op,idx) in (q.options||[])" :key="idx" :value="String.fromCharCode(65+idx)">{{ op }}</el-checkbox>
        </el-checkbox-group>
        <el-input v-else v-model="answers[q.questionId]" type="textarea" :rows="2" placeholder="请输入答案"/>
      </div>
      <el-button type="primary" size="large" :loading="submitting" @click="submit">交卷</el-button>
    </el-card>
  </div>

  <div v-else-if="result">
    <el-card>
      <template #header>考试成绩：{{ result.paperName }}　<b style="font-size:20px;color:#f56c6c">{{ result.totalScore }}</b> 分</template>
      <el-descriptions :column="3" border style="margin-bottom:16px">
        <el-descriptions-item label="客观题">{{ result.objectiveScore }}</el-descriptions-item>
        <el-descriptions-item label="主观题">{{ result.subjectiveScore }}</el-descriptions-item>
        <el-descriptions-item label="提交时间">{{ result.submitTime }}</el-descriptions-item>
      </el-descriptions>
      <el-table :data="result.details" border>
        <el-table-column prop="stem" label="题目" show-overflow-tooltip/>
        <el-table-column prop="userAnswer" label="你的答案" width="120"/>
        <el-table-column prop="correctAnswer" label="正确答案" width="120"/>
        <el-table-column prop="score" label="得分" width="80"/>
        <el-table-column label="是否正确" width="90"><template #default="{row}"><el-tag :type="row.correct?'success':'danger'">{{ row.correct?'对':'错' }}</el-tag></template></el-table-column>
      </el-table>
      <el-button style="margin-top:12px" @click="result=null;load()">返回</el-button>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { examApi, paperApi, recordApi } from '../api'

const papers = ref([]), records = ref([]), paper = ref(null), result = ref(null)
const answers = reactive({}), multiAnswers = reactive({})
const submitting = ref(false), now = ref(Date.now())
let timer = null
const remainText = computed(()=>{
  if(!paper.value) return ''
  const ms = new Date(paper.value.endTime).getTime() - now.value
  if(ms<=0) return '已超时'
  const m = Math.floor(ms/60000), s = Math.floor(ms%60000/1000)
  return `${m}分${s}秒`
})
const fType = t => ({ SINGLE:'单选', MULTI:'多选', JUDGE:'判断', SUBJECTIVE:'主观题' }[t]||t)

async function load(){
  papers.value = await paperApi.list()
  const page = await recordApi.page({ current:1, size:20 })
  records.value = page.records
}
async function start(id){
  await ElMessageBox.confirm('开始后不可重复开考，确认开始？','提示',{type:'warning'}).catch(()=>{throw 'cancel'})
  try {
    paper.value = await examApi.start(id)
    Object.keys(answers).forEach(k=>delete answers[k])
    Object.keys(multiAnswers).forEach(k=>delete multiAnswers[k])
    now.value = Date.now()
    timer = setInterval(()=>{ now.value = Date.now() }, 1000)
  } catch(e){}
}
async function submit(){
  const final = { ...answers }
  Object.keys(multiAnswers).forEach(k=>{ final[k] = multiAnswers[k].sort().join('') })
  submitting.value = true
  try {
    result.value = await examApi.submit({ recordId: paper.value.recordId, answers: final })
    clearInterval(timer); paper.value = null
    ElMessage.success('交卷成功')
  } catch(e){} finally { submitting.value = false }
}
async function viewResult(id){ result.value = await examApi.result(id) }
onMounted(load)
onUnmounted(()=>clearInterval(timer))
</script>

<style scoped>.question{margin:16px 0;padding-bottom:12px;border-bottom:1px dashed #eee}</style>
