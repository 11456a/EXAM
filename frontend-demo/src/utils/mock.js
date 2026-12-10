// 在线考试系统 - 演示模式模拟数据
// 所有接口均返回与真实后端一致的 Result 包装结构：{ code, message, data }
const ok = data => ({ code: 200, message: 'ok', data })

const nowText = () => new Date().toLocaleString('zh-CN', { hour12: false })

// ---------------- 基础数据 ----------------
const categories = [
  { id: 1, name: '计算机基础' },
  { id: 2, name: 'Java 编程' },
  { id: 3, name: '数据库' },
  { id: 4, name: '计算机网络' },
  { id: 5, name: '软件工程' }
]

let questions = [
  { id: 1, type: 'SINGLE', categoryId: 1, stem: '计算机中负责解释和执行指令的部件是？', optionsJson: JSON.stringify(['运算器', '控制器', '中央处理器(CPU)', '存储器']), answer: 'C', analysis: 'CPU 由运算器和控制器组成，负责解释和执行指令。', score: 2, difficulty: 1 },
  { id: 2, type: 'SINGLE', categoryId: 2, stem: 'Java 中下列哪个关键字用于定义常量？', optionsJson: JSON.stringify(['static', 'final', 'const', 'volatile']), answer: 'B', analysis: 'final 修饰的变量一旦赋值不可更改。', score: 2, difficulty: 1 },
  { id: 3, type: 'MULTI', categoryId: 2, stem: '以下哪些是 Java 的基本数据类型？', optionsJson: JSON.stringify(['int', 'String', 'boolean', 'double']), answer: 'ACD', analysis: 'String 是引用类型，其余为基本类型。', score: 3, difficulty: 2 },
  { id: 4, type: 'JUDGE', categoryId: 3, stem: '关系数据库中，主键允许为空值。', optionsJson: JSON.stringify(['正确', '错误']), answer: 'B', analysis: '主键必须唯一且非空。', score: 2, difficulty: 1 },
  { id: 5, type: 'SINGLE', categoryId: 3, stem: 'SQL 中用于查询数据的语句是？', optionsJson: JSON.stringify(['INSERT', 'UPDATE', 'SELECT', 'DELETE']), answer: 'C', analysis: 'SELECT 用于数据查询。', score: 2, difficulty: 1 },
  { id: 6, type: 'SINGLE', categoryId: 4, stem: 'TCP 协议工作在 OSI 模型的哪一层？', optionsJson: JSON.stringify(['网络层', '传输层', '会话层', '应用层']), answer: 'B', analysis: 'TCP 是传输层协议。', score: 2, difficulty: 2 },
  { id: 7, type: 'MULTI', categoryId: 4, stem: '以下属于网络层协议的有？', optionsJson: JSON.stringify(['IP', 'ICMP', 'HTTP', 'ARP']), answer: 'ABD', analysis: 'HTTP 属于应用层协议。', score: 3, difficulty: 2 },
  { id: 8, type: 'JUDGE', categoryId: 5, stem: '软件的生命周期包括需求分析、设计、编码、测试和维护。', optionsJson: JSON.stringify(['正确', '错误']), answer: 'A', analysis: '这是软件生命周期的基本阶段划分。', score: 2, difficulty: 1 },
  { id: 9, type: 'SINGLE', categoryId: 2, stem: 'Spring Boot 默认的内置 Web 服务器是？', optionsJson: JSON.stringify(['Tomcat', 'Jetty', 'Undertow', 'Netty']), answer: 'A', analysis: 'spring-boot-starter-web 默认集成 Tomcat。', score: 2, difficulty: 2 },
  { id: 10, type: 'SUBJECTIVE', categoryId: 5, stem: '简述面向对象编程的三大基本特性。', optionsJson: JSON.stringify([]), answer: '封装、继承、多态', analysis: '封装隐藏内部细节，继承实现代码复用，多态支持同一接口不同实现。', score: 10, difficulty: 3 },
  { id: 11, type: 'SINGLE', categoryId: 1, stem: '1 字节(Byte)等于多少位(bit)？', optionsJson: JSON.stringify(['4', '8', '16', '32']), answer: 'B', analysis: '1 Byte = 8 bit。', score: 2, difficulty: 1 },
  { id: 12, type: 'SINGLE', categoryId: 3, stem: 'MySQL 中用于创建索引的语句是？', optionsJson: JSON.stringify(['CREATE INDEX', 'MAKE INDEX', 'NEW INDEX', 'ADD KEY']), answer: 'A', analysis: 'CREATE INDEX 用于创建索引。', score: 2, difficulty: 2 },
  { id: 13, type: 'MULTI', categoryId: 1, stem: '以下属于操作系统的有？', optionsJson: JSON.stringify(['Windows', 'Linux', 'MySQL', 'macOS']), answer: 'ABD', analysis: 'MySQL 是数据库管理系统。', score: 3, difficulty: 1 },
  { id: 14, type: 'JUDGE', categoryId: 4, stem: 'IP 地址 127.0.0.1 表示本机回环地址。', optionsJson: JSON.stringify(['正确', '错误']), answer: 'A', analysis: '127.0.0.1 是本地回环地址。', score: 2, difficulty: 1 },
  { id: 15, type: 'SINGLE', categoryId: 2, stem: '下列哪个集合类允许存放 null 键？', optionsJson: JSON.stringify(['HashMap', 'Hashtable', 'TreeMap', 'ConcurrentHashMap']), answer: 'A', analysis: 'HashMap 允许一个 null 键。', score: 2, difficulty: 3 }
]
let nextQuestionId = 16

let papers = [
  { id: 1, name: '计算机综合知识测试卷', totalScore: 100, durationMinutes: 60, status: 1, createdAt: '2026-12-02 10:30:00' },
  { id: 2, name: 'Java 基础能力测评', totalScore: 100, durationMinutes: 90, status: 1, createdAt: '2026-12-03 14:20:00' }
]
let nextPaperId = 3

let users = [
  { id: 1, username: 'admin', realName: '系统管理员', role: 'ADMIN', status: 1 },
  { id: 2, username: 'teacher', realName: '张老师', role: 'TEACHER', status: 1 },
  { id: 3, username: 'student01', realName: '李同学', role: 'STUDENT', status: 1 },
  { id: 4, username: 'student02', realName: '王同学', role: 'STUDENT', status: 1 },
  { id: 5, username: 'student03', realName: '赵同学', role: 'STUDENT', status: 0 }
]
let nextUserId = 6

const records = [
  { recordId: 1001, paperId: 1, realName: '李同学', totalScore: 88, status: 'SUBMITTED', submitTime: '2026-12-03 16:20:11' },
  { recordId: 1002, paperId: 1, realName: '王同学', totalScore: 76, status: 'SUBMITTED', submitTime: '2026-12-03 16:25:40' },
  { recordId: 1003, paperId: 2, realName: '李同学', totalScore: 92, status: 'SUBMITTED', submitTime: '2026-12-03 17:02:15' },
  { recordId: 1004, paperId: 1, realName: '赵同学', totalScore: 0, status: 'OVERDUE', submitTime: '2026-12-03 18:00:00' }
]

const summary = [
  { paperId: 1, count: 3, avgScore: 82, maxScore: 88, minScore: 76 },
  { paperId: 2, count: 1, avgScore: 92, maxScore: 92, minScore: 92 }
]

// ---------------- 错题本数据 ----------------
// 预置几道错题覆盖四种题型，交卷后新错题会自动累积进来
const typeNames = { SINGLE: '单选题', MULTI: '多选题', JUDGE: '判断题', SUBJECTIVE: '主观题' }
const wrongBook = []
const seedWrong = (qid, userAnswer, wrongCount, lastWrongTime, paperName) => {
  const q = questions.find(x => x.id === qid)
  if (!q) return
  wrongBook.push({
    questionId: q.id, type: q.type, typeName: typeNames[q.type], stem: q.stem,
    categoryName: categories.find(c => c.id === q.categoryId)?.name || '',
    options: JSON.parse(q.optionsJson || '[]'),
    userAnswer, correctAnswer: q.answer, analysis: q.analysis,
    score: 0, fullScore: q.score, wrongCount, lastWrongTime, paperName
  })
}
seedWrong(2, 'C', 2, '2026-12-03 16:20:11', '计算机综合知识测试卷')
seedWrong(3, 'AB', 1, '2026-12-03 16:20:11', '计算机综合知识测试卷')
seedWrong(4, 'A', 1, '2026-12-03 16:20:11', '计算机综合知识测试卷')
seedWrong(5, 'A', 1, '2026-12-03 16:20:11', '计算机综合知识测试卷')
seedWrong(10, '封装、继承', 1, '2026-12-03 17:02:15', 'Java 基础能力测评')

const addWrong = d => {
  if (d.correct) return
  const exist = wrongBook.find(x => x.questionId === d.questionId)
  if (exist) {
    exist.wrongCount++
    exist.lastWrongTime = d.lastWrongTime
    exist.userAnswer = d.userAnswer
    exist.paperName = d.paperName
  } else {
    wrongBook.unshift({ ...d, score: 0, wrongCount: 1 })
  }
}
const wrongTypeStats = () => [
  ['SINGLE', '单选题'], ['MULTI', '多选题'], ['JUDGE', '判断题'], ['SUBJECTIVE', '主观题']
].map(([type, typeName]) => ({ type, typeName, count: wrongBook.filter(x => x.type === type).length }))

// ---------------- 工具 ----------------
const parseBody = data => {
  if (!data) return {}
  if (typeof data === 'string') { try { return JSON.parse(data) } catch { return {} } }
  return data
}
const qToExam = q => ({
  questionId: q.id, type: q.type, stem: q.stem,
  options: JSON.parse(q.optionsJson || '[]'), score: q.score, answer: q.answer
})

// ---------------- 接口分发 ----------------
export async function mockResponse(method, url, params, body) {
  const m = method.toLowerCase()
  const u = url.replace(/^\/api/, '')

  // 认证
  if (m === 'post' && u === '/auth/login') {
    const b = parseBody(body)
    if (!b.username || !b.password) return { code: 400, message: '请输入账号和密码', data: null }
    const user = users.find(x => x.username === b.username) || { username: b.username, realName: '演示用户', role: 'ADMIN' }
    return ok({ token: 'demo-token-' + Date.now(), username: user.username, role: user.role, realName: user.realName })
  }
  if (m === 'post' && u === '/auth/logout') return ok(true)
  if (m === 'get' && u === '/auth/me') return ok({ username: 'admin', realName: '系统管理员', role: 'ADMIN' })

  // 题目管理
  if (m === 'get' && u === '/admin/questions') {
    let list = [...questions]
    if (params?.type) list = list.filter(q => q.type === params.type)
    if (params?.categoryId) list = list.filter(q => q.categoryId === params.categoryId)
    if (params?.keyword) list = list.filter(q => q.stem.includes(params.keyword))
    const current = params?.current || 1, size = params?.size || 10
    return ok({ records: list.slice((current - 1) * size, current * size), total: list.length })
  }
  if (m === 'post' && u === '/admin/questions') {
    const b = parseBody(body)
    if (b.id) { const i = questions.findIndex(q => q.id === b.id); if (i >= 0) questions[i] = { ...questions[i], ...b, optionsJson: JSON.stringify(b.options || []) } }
    else questions.unshift({ ...b, id: nextQuestionId++, optionsJson: JSON.stringify(b.options || []) })
    return ok(true)
  }
  if (m.startsWith('delete') && /^\/admin\/questions\/\d+$/.test(u)) {
    const id = Number(u.split('/').pop()); questions = questions.filter(q => q.id !== id); return ok(true)
  }
  if (m === 'post' && u === '/admin/questions/import') {
    // body 为 FormData（axios 自动包装），取出上传的 CSV 文件并解析
    const file = body && body.get ? body.get('file') : null
    if (!file || typeof file.text !== 'function') return { code: 400, message: '未获取到 CSV 文件', data: null }
    let text = await file.text()
    if (text.charCodeAt(0) === 0xFEFF) text = text.slice(1) // 去 BOM
    const lines = text.split(/\r?\n/).filter(l => l.trim())
    if (lines.length < 2) return { code: 400, message: 'CSV 无数据行', data: null }
    // 格式：题型,分类ID,题干,选项(用|分隔),答案,分值,难度
    let added = 0
    const errors = []
    for (let i = 1; i < lines.length; i++) {
      const cols = lines[i].split(',').map(x => x.trim())
      if (cols.length < 6) { errors.push(`第${i + 1}行列数不足`); continue }
      const [type, categoryId, stem, options, answer, score, difficulty] = cols
      if (!stem) { errors.push(`第${i + 1}行题干为空`); continue }
      if (questions.some(q => q.stem === stem)) { errors.push(`第${i + 1}行重复题干被拦截`); continue }
      questions.unshift({
        id: nextQuestionId++, type, categoryId: Number(categoryId) || 1, stem,
        optionsJson: JSON.stringify(options ? options.split('|') : []),
        answer, analysis: '', score: Number(score) || 1, difficulty: Number(difficulty) || 3
      })
      added++
    }
    return ok({ added, errors })
  }
  if (m === 'get' && u === '/admin/questions/categories') return ok(categories)
  if (m === 'post' && u === '/admin/questions/categories') {
    categories.push({ id: categories.length + 1, name: parseBody(body).name || '新分类' }); return ok(true)
  }
  if (m.startsWith('delete') && u.startsWith('/admin/questions/categories/')) return ok(true)

  // 试卷管理
  if (m === 'get' && u === '/admin/papers') return ok(papers)
  if (m === 'post' && u === '/admin/papers/generate') {
    const b = parseBody(body)
    const p = { id: nextPaperId++, name: b.name || '新建试卷', totalScore: b.totalScore, durationMinutes: b.durationMinutes, status: 0, createdAt: nowText() }
    papers.unshift(p); return ok(p.id)
  }

  // 考试与作答
  if (m === 'post' && /^\/exam\/start\/\d+$/.test(u)) {
    const pid = Number(u.split('/').pop())
    const pool = questions.filter(q => q.type !== 'SUBJECTIVE')
    const selected = pool.slice(0, 8)
    return ok({
      recordId: 9000 + Math.floor(Math.random() * 1000),
      paperName: papers.find(p => p.id === pid)?.name || '在线考试',
      totalScore: selected.reduce((s, q) => s + q.score, 0),
      endTime: new Date(Date.now() + 45 * 60 * 1000).toISOString(),
      questions: selected.map(qToExam)
    })
  }
  if (m === 'post' && u === '/exam/submit') {
    const b = parseBody(body)
    const answers = b.answers || {}
    const pool = questions.filter(q => q.type !== 'SUBJECTIVE').slice(0, 8)
    let objective = 0, subjective = 0
    const submitTime = nowText()
    const paperName = papers.find(p => p.id === b.paperId)?.name || '计算机综合知识测试卷'
    const base = q => ({
      questionId: q.id, type: q.type, typeName: typeNames[q.type], stem: q.stem,
      categoryName: categories.find(c => c.id === q.categoryId)?.name || '',
      options: JSON.parse(q.optionsJson || '[]'), analysis: q.analysis, fullScore: q.score
    })
    const details = pool.map(q => {
      const ua = answers[q.id] || '', correct = ua === q.answer
      const s = correct ? q.score : 0; objective += s
      return { ...base(q), userAnswer: ua || '未作答', correctAnswer: q.answer, score: s, correct }
    })
    const subj = questions.find(q => q.type === 'SUBJECTIVE')
    if (subj) {
      const s = answers[subj.id] ? subj.score : 0; subjective = s
      details.push({ ...base(subj), userAnswer: answers[subj.id] || '未作答', correctAnswer: subj.answer, score: s, correct: !!answers[subj.id] })
    }
    // 交卷后错题自动进入错题本
    details.forEach(d => addWrong({ ...d, lastWrongTime: submitTime, paperName }))
    return ok({ paperName, totalScore: objective + subjective, objectiveScore: objective, subjectiveScore: subjective, submitTime, details })
  }
  if (m === 'get' && /^\/exam\/result\/\d+$/.test(u)) {
    return ok({ paperName: '计算机综合知识测试卷', totalScore: 88, objectiveScore: 68, subjectiveScore: 20, submitTime: nowText(), details: [
      { stem: '计算机中负责解释和执行指令的部件是？', userAnswer: 'C', correctAnswer: 'C', score: 2, correct: true },
      { stem: 'Java 中下列哪个关键字用于定义常量？', userAnswer: 'B', correctAnswer: 'B', score: 2, correct: true },
      { stem: 'SQL 中用于查询数据的语句是？', userAnswer: 'A', correctAnswer: 'C', score: 0, correct: false }
    ] })
  }

  // 记录统计
  if (m === 'get' && u === '/admin/records') {
    const current = params?.current || 1, size = params?.size || 10
    return ok({ records: records.slice((current - 1) * size, current * size), total: records.length })
  }
  if (m === 'get' && u === '/admin/records/summary') return ok(summary)

  // 错题本
  if (m === 'get' && u === '/wrong-book/types') return ok(wrongTypeStats())
  if (m === 'get' && u === '/wrong-book') {
    let items = [...wrongBook]
    if (params?.type) items = items.filter(x => x.type === params.type)
    if (params?.keyword) items = items.filter(x => x.stem.includes(params.keyword))
    items.sort((a, b) => b.wrongCount - a.wrongCount
      || String(b.lastWrongTime).localeCompare(String(a.lastWrongTime)))
    return ok(items)
  }

  // 用户管理
  if (m === 'get' && u === '/admin/users') return ok(users)
  if (m === 'post' && u === '/admin/users') {
    const b = parseBody(body); users.push({ id: nextUserId++, username: b.username, realName: b.realName, role: b.role, status: 1 }); return ok(true)
  }
  if (m.startsWith('put') && /^\/admin\/users\/\d+\/status$/.test(u)) {
    const id = Number(u.split('/')[3]), s = params?.status
    const user = users.find(x => x.id === id); if (user) user.status = s
    return ok(true)
  }

  return { code: 404, message: '演示模式未实现的接口: ' + m + ' ' + u, data: null }
}
