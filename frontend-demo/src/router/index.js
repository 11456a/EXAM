import { createRouter, createWebHashHistory } from 'vue-router'
import Layout from '../layout/index.vue'

const routes = [
  { path: '/login', component: () => import('../views/Login.vue') },
  {
    path: '/',
    component: Layout,
    redirect: '/questions',
    children: [
      { path: 'questions', name: 'questions', component: () => import('../views/QuestionManage.vue'), meta: { title: '题目管理', roles: ['ADMIN', 'TEACHER'] } },
      { path: 'papers', name: 'papers', component: () => import('../views/PaperManage.vue'), meta: { title: '试卷管理', roles: ['ADMIN', 'TEACHER'] } },
      { path: 'exams', name: 'exams', component: () => import('../views/Exam.vue'), meta: { title: '在线考试', roles: ['STUDENT', 'TEACHER', 'ADMIN'] } },
      { path: 'wrong-book', name: 'wrongBook', component: () => import('../views/WrongBook.vue'), meta: { title: '错题本', roles: ['STUDENT', 'TEACHER', 'ADMIN'] } },
      { path: 'records', name: 'records', component: () => import('../views/RecordStat.vue'), meta: { title: '成绩统计', roles: ['ADMIN', 'TEACHER'] } },
      { path: 'users', name: 'users', component: () => import('../views/UserManage.vue'), meta: { title: '用户管理', roles: ['ADMIN'] } }
    ]
  }
]

const router = createRouter({ history: createWebHashHistory(), routes })

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.path !== '/login' && !token) return next('/login')
  if (to.meta.roles) {
    const role = localStorage.getItem('role')
    if (!to.meta.roles.includes(role)) return next('/exams')
  }
  next()
})

export default router
