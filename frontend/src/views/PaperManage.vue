<template>
  <div>
    <el-button type="primary" style="margin-bottom:12px" @click="dialog=true">按比例随机组卷</el-button>
    <el-table :data="papers" border>
      <el-table-column prop="id" label="ID" width="80"/>
      <el-table-column prop="name" label="试卷名称"/>
      <el-table-column prop="totalScore" label="设定总分" width="110"/>
      <el-table-column prop="durationMinutes" label="时长(分钟)" width="110"/>
      <el-table-column prop="status" label="状态" width="90" :formatter="r=>r.status===1?'已发布':'草稿'"/>
      <el-table-column prop="createdAt" label="创建时间" width="180"/>
      <el-table-column label="操作" width="180">
        <template #default="{row}"><el-button link type="primary" @click="$router.push('/exams')">去考试</el-button><el-button v-if="isAdmin" link type="danger" @click="remove(row.id)">删除</el-button></template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialog" title="按比例随机组卷" width="680px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="试卷名称"><el-input v-model="form.name"/></el-form-item>
        <el-form-item label="设定总分"><el-input-number v-model="form.totalScore" :min="1" :precision="2"/></el-form-item>
        <el-form-item label="考试时长"><el-input-number v-model="form.durationMinutes" :min="1"/> 分钟</el-form-item>
        <el-form-item label="抽题规则">
          <div v-for="(r,i) in form.rules" :key="i" class="rule-row">
            <el-select v-model="r.type" placeholder="题型" style="width:110px">
              <el-option label="单选" value="SINGLE"/><el-option label="多选" value="MULTI"/>
              <el-option label="判断" value="JUDGE"/><el-option label="主观题" value="SUBJECTIVE"/>
            </el-select>
            <el-input-number v-model="r.count" :min="1" placeholder="数量" style="width:120px"/>
            <el-input-number v-model="r.score" :min="0" :precision="2" placeholder="每题分值" style="width:140px"/>
            <el-button type="danger" link @click="form.rules.splice(i,1)">删除</el-button>
          </div>
          <el-button @click="form.rules.push({type:'SINGLE',count:1,score:1})">添加规则</el-button>
        </el-form-item>
        <el-form-item label="规则合计">
          <span>{{ ruleSum }} / 设定 {{ form.totalScore }}</span>
          <el-tag v-if="ruleSum===form.totalScore" type="success" style="margin-left:8px">校验通过</el-tag>
          <el-tag v-else type="danger" style="margin-left:8px">偏差不为0</el-tag>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog=false">取消</el-button>
        <el-button type="primary" :disabled="ruleSum!==form.totalScore" @click="generate">生成试卷</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { paperApi } from '../api'

const papers = ref([]), dialog = ref(false)
const isAdmin = localStorage.getItem('role') === 'ADMIN'
const form = reactive({ name:'', totalScore:100, durationMinutes:60, rules:[{type:'SINGLE',count:10,score:2},{type:'MULTI',count:10,score:3},{type:'JUDGE',count:10,score:2},{type:'SUBJECTIVE',count:5,score:10}] })
const ruleSum = computed(()=> form.rules.reduce((s,r)=> s + (r.count||0)*(r.score||0), 0))
async function load(){ papers.value = await paperApi.list() }
async function remove(id) {
  await ElMessageBox.confirm('确认删除该试卷？删除后不可恢复。', '提示', { type: 'warning' }).catch(()=>{})
  try { await paperApi.remove(id); ElMessage.success('试卷已删除'); load() } catch(e){}
}
async function generate(){
  try { const id = await paperApi.generate(form); ElMessage.success(`组卷成功，试卷ID=${id}`); dialog.value=false; load() }
  catch(e){}
}
onMounted(load)
</script>

<style scoped>.rule-row{display:flex;gap:8px;margin-bottom:8px;align-items:center}</style>
