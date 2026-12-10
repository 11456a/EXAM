<template>
  <el-container style="height: 100vh">
    <el-aside width="210px" style="background:#001529">
      <div class="logo">在线考试系统</div>
      <el-menu :default-active="$route.path" router background-color="#001529" text-color="#fff" active-text-color="#409eff">
        <el-menu-item v-for="m in menus" :key="m.path" :index="m.path">
          <span>{{ m.title }}</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header style="display:flex;align-items:center;justify-content:flex-end;gap:16px;border-bottom:1px solid #eee">
        <span>{{ roleLabel }}：{{ username }}</span>
        <el-button size="small" @click="logout">退出</el-button>
      </el-header>
      <el-main><router-view /></el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { authApi } from '../api'

const router = useRouter()
const role = localStorage.getItem('role') || ''
const username = localStorage.getItem('username') || ''
const allMenus = [
  { path: '/questions', title: '题目管理', roles: ['ADMIN','TEACHER'] },
  { path: '/papers', title: '试卷管理', roles: ['ADMIN','TEACHER'] },
  { path: '/exams', title: '在线考试', roles: ['STUDENT','TEACHER','ADMIN'] },
  { path: '/wrong-book', title: '错题本', roles: ['STUDENT','TEACHER','ADMIN'] },
  { path: '/records', title: '成绩统计', roles: ['ADMIN','TEACHER'] },
  { path: '/users', title: '用户管理', roles: ['ADMIN'] }
]
const menus = computed(() => allMenus.filter(m => m.roles.includes(role)))
const roleLabel = computed(() => ({ ADMIN:'管理员', TEACHER:'教师', STUDENT:'学生' }[role] || ''))

async function logout() {
  try { await authApi.logout() } catch (e) { /* ignore */ }
  localStorage.clear()
  router.push('/login')
}
</script>

<style scoped>
.logo { height:60px; line-height:60px; text-align:center; color:#fff; font-size:18px; font-weight:bold; }
</style>
