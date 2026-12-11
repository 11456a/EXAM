<template>
  <div>
    <el-row :gutter="12" style="margin-bottom:12px">
      <el-col :span="5"><el-select v-model="query.type" placeholder="题型" clearable style="width:100%">
        <el-option label="单选" value="SINGLE"/><el-option label="多选" value="MULTI"/>
        <el-option label="判断" value="JUDGE"/><el-option label="主观题" value="SUBJECTIVE"/>
      </el-select></el-col>
      <el-col :span="5"><el-select v-model="query.categoryId" placeholder="分类" clearable style="width:100%">
        <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id"/>
      </el-select></el-col>
      <el-col :span="6"><el-input v-model="query.keyword" placeholder="题干关键字"/></el-col>
      <el-col :span="8">
        <el-button type="primary" @click="load">查询</el-button>
        <el-button @click="openDialog()">新增</el-button>
        <el-button @click="openCategory">分类维护</el-button>
        <el-upload :show-file-list="false" :http-request="doImport" accept=".csv" style="display:inline-block;margin-left:8px">
          <el-button type="success">导入CSV</el-button>
        </el-upload>
        <el-button @click="downloadTemplate" style="margin-left:8px">下载模板</el-button>
      </el-col>
    </el-row>

    <el-table :data="list" border v-loading="loading">
      <el-table-column prop="id" label="ID" width="80"/>
      <el-table-column prop="type" label="题型" width="100" :formatter="fType"/>
      <el-table-column prop="stem" label="题干" show-overflow-tooltip/>
      <el-table-column label="分值" width="130">
        <template #default="{row}">
          <span>{{ row.score }}</span>
          <el-button v-if="canEditScore" link type="warning" size="small" style="margin-left:4px" @click="openScore(row)">改分</el-button>
        </template>
      </el-table-column>
      <el-table-column prop="difficulty" label="难度" width="80"/>
      <el-table-column label="操作" width="200">
        <template #default="{row}">
          <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
          <el-button link type="danger" @click="remove(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination style="margin-top:12px;justify-content:flex-end" layout="total,prev,pager,next"
      :total="total" v-model:current-page="query.current" :page-size="query.size" @current-change="load"/>

    <el-dialog v-model="dialog" :title="form.id?'编辑题目':'新增题目'" width="560px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="题型"><el-select v-model="form.type" style="width:100%">
          <el-option label="单选" value="SINGLE"/><el-option label="多选" value="MULTI"/>
          <el-option label="判断" value="JUDGE"/><el-option label="主观题" value="SUBJECTIVE"/>
        </el-select></el-form-item>
        <el-form-item label="分类"><el-select v-model="form.categoryId" style="width:100%">
          <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id"/>
        </el-select></el-form-item>
        <el-form-item label="题干"><el-input v-model="form.stem" type="textarea" :rows="2"/></el-form-item>
        <el-form-item label="选项"><el-input v-model="optionsText" placeholder="多个选项用 | 分隔"/></el-form-item>
        <el-form-item label="答案"><el-input v-model="form.answer"/></el-form-item>
        <el-form-item label="分值"><el-input-number v-model="form.score" :min="0" :precision="2" :step="0.5"/></el-form-item>
        <el-form-item label="解析"><el-input v-model="form.analysis" type="textarea" :rows="2"/></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialog=false">取消</el-button><el-button type="primary" @click="save">确定</el-button></template>
    </el-dialog>

    <el-dialog v-model="scoreDialog" title="修改题目分值" width="360px">
      <div style="margin-bottom:8px;color:#606266;font-size:13px">{{ scoreTarget?.stem }}</div>
      <el-form label-width="70px">
        <el-form-item label="新分值"><el-input-number v-model="newScore" :min="0" :precision="2" :step="0.5" style="width:180px"/></el-form-item>
      </el-form>
      <template #footer><el-button @click="scoreDialog=false">取消</el-button><el-button type="primary" @click="saveScore">确定修改</el-button></template>
    </el-dialog>

    <el-dialog v-model="catDialog" title="分类维护" width="420px">
      <el-list>
        <div v-for="c in categories" :key="c.id" class="cat-row">
          <span>{{ c.name }}</span><el-button link type="danger" @click="delCategory(c.id)">删除</el-button>
        </div>
      </el-list>
      <div style="display:flex;gap:8px;margin-top:12px">
        <el-input v-model="newCategory" placeholder="新分类名称"/>
        <el-button type="primary" @click="addCategory">添加</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { questionApi } from '../api'
import request from '../utils/request'

const list = ref([]), total = ref(0), loading = ref(false), categories = ref([])
const query = reactive({ current:1, size:10, type:null, categoryId:null, keyword:'' })
const dialog = ref(false), catDialog = ref(false), newCategory = ref(''), optionsText = ref('')
const form = reactive({ id:null, type:'SINGLE', categoryId:null, stem:'', options:[], answer:'', analysis:'', score:1 })
const role = localStorage.getItem('role') || ''
const canEditScore = ['ADMIN','TEACHER'].includes(role)
const scoreDialog = ref(false), scoreTarget = ref(null), newScore = ref(0)

const fType = r => ({ SINGLE:'单选', MULTI:'多选', JUDGE:'判断', SUBJECTIVE:'主观题' }[r.type] || r.type)
async function load() {
  loading.value = true
  try { const d = await questionApi.list(query); list.value = d.records; total.value = d.total }
  finally { loading.value = false }
}
async function loadCategories() { categories.value = await questionApi.categories() }
function openDialog(row) {
  Object.assign(form, row ? { ...row } : { id:null, type:'SINGLE', categoryId:null, stem:'', answer:'', analysis:'', score:1 })
  optionsText.value = row?.optionsJson ? JSON.parse(row.optionsJson).join('|') : ''
  dialog.value = true
}
function openScore(row) {
  scoreTarget.value = row
  newScore.value = Number(row.score) || 0
  scoreDialog.value = true
}
async function saveScore() {
  try {
    await questionApi.updateScore(scoreTarget.value.id, newScore.value)
    ElMessage.success('分值已修改'); scoreDialog.value = false; load()
  } catch(e){}
}
async function save() {
  form.options = optionsText.value ? optionsText.value.split('|') : []
  try { await questionApi.save(form); ElMessage.success('保存成功'); dialog.value=false; load() }
  catch(e){ /* 错误已由拦截器提示 */ }
}
async function remove(id) {
  await ElMessageBox.confirm('确认删除该题目？','提示',{type:'warning'}).catch(()=>{})
  await questionApi.remove(id); ElMessage.success('已删除'); load()
}
async function doImport({ file }) {
  try {
    const r = await questionApi.importCsv(file)
    const added = typeof r === 'number' ? r : r.added
    const errors = (r && r.errors) || []
    if (added > 0) ElMessage.success(`成功导入 ${added} 条`)
    if (errors.length) ElMessage.warning(`跳过 ${errors.length} 行：${errors.slice(0,3).join('；')}`)
    if (added === 0 && errors.length === 0) ElMessage.warning('未导入任何题目')
    load()
  } catch(e){}
}
function downloadTemplate() {
  const rows = [
    '题型,分类ID,题干,选项(用|分隔),答案,分值,难度',
    'SINGLE,1,在计算机中负责解释和执行指令的部件是？,运算器|控制器|中央处理器|存储器,C,2,1',
    'MULTI,2,以下哪些是Java基本数据类型？,int|String|boolean|double,ACD,3,2',
    'JUDGE,3,主键允许为空值。,正确|错误,B,2,1'
  ]
  const blob = new Blob(['\uFEFF' + rows.join('\n')], { type: 'text/csv;charset=utf-8' })
  const a = document.createElement('a')
  a.href = URL.createObjectURL(blob)
  a.download = '题目导入模板.csv'
  a.click()
  URL.revokeObjectURL(a.href)
  ElMessage.success('模板已下载，按格式填写后即可导入')
}
async function addCategory() {
  if(!newCategory.value) return
  await questionApi.saveCategory({ name:newCategory.value, parentId:0, sort:0 })
  newCategory.value=''; loadCategories(); ElMessage.success('已添加')
}
async function delCategory(id) {
  await ElMessageBox.confirm('确认删除该分类？','提示',{type:'warning'}).catch(()=>{})
  await request.delete(`/admin/questions/categories/${id}`)
  loadCategories()
}
function openCategory(){ catDialog.value=true }
onMounted(()=>{ load(); loadCategories() })
</script>

<style scoped>.cat-row{display:flex;justify-content:space-between;padding:6px 0;border-bottom:1px solid #eee}</style>
