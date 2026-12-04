<template>
  <div>
    <el-button type="primary" style="margin-bottom:12px" @click="dialog=true">新增用户</el-button>
    <el-table :data="users" border>
      <el-table-column prop="id" label="ID" width="80"/>
      <el-table-column prop="username" label="账号"/>
      <el-table-column prop="realName" label="姓名"/>
      <el-table-column prop="role" label="角色" :formatter="r=>({ADMIN:'管理员',TEACHER:'教师',STUDENT:'学生'}[r.role]||r.role)"/>
      <el-table-column prop="status" label="状态" :formatter="r=>r.status===1?'启用':'停用'"/>
      <el-table-column label="操作" width="120">
        <template #default="{row}">
          <el-button link :type="row.status===1?'danger':'success'" @click="toggle(row)">{{ row.status===1?'停用':'启用' }}</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-dialog v-model="dialog" title="新增用户" width="460px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="账号"><el-input v-model="form.username"/></el-form-item>
        <el-form-item label="姓名"><el-input v-model="form.realName"/></el-form-item>
        <el-form-item label="初始密码"><el-input v-model="form.passwordHash" placeholder="留空默认 123456"/></el-form-item>
        <el-form-item label="角色"><el-select v-model="form.role" style="width:100%">
          <el-option label="管理员" value="ADMIN"/><el-option label="教师" value="TEACHER"/><el-option label="学生" value="STUDENT"/>
        </el-select></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialog=false">取消</el-button><el-button type="primary" @click="add">确定</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { userApi } from '../api'

const users = ref([]), dialog = ref(false)
const form = reactive({ username:'', realName:'', passwordHash:'', role:'STUDENT' })
async function load(){ users.value = await userApi.list() }
async function toggle(row){
  await userApi.status(row.id, row.status===1?0:1)
  ElMessage.success('已更新'); load()
}
async function add(){
  try { await userApi.add(form); dialog.value=false; ElMessage.success('已新增'); load() }
  catch(e){}
}
onMounted(load)
</script>
