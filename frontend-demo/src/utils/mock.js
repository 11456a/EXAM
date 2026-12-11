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
  { id: 15, type: 'SINGLE', categoryId: 2, stem: '下列哪个集合类允许存放 null 键？', optionsJson: JSON.stringify(['HashMap', 'Hashtable', 'TreeMap', 'ConcurrentHashMap']), answer: 'A', analysis: 'HashMap 允许一个 null 键。', score: 2, difficulty: 3 },
  // ---- 以下为补充的各类型题目 ----
  { id: 16, type: 'SINGLE', categoryId: 4, stem: '在计算机网络中，负责路径选择和数据包转发的设备是？', optionsJson: JSON.stringify(['交换机', '路由器', '集线器', '网卡']), answer: 'B', analysis: '路由器工作在网络层，负责路径选择与数据包转发。', score: 2, difficulty: 1 },
  { id: 17, type: 'SINGLE', categoryId: 2, stem: '下列哪一项不是面向对象的三大基本特征？', optionsJson: JSON.stringify(['封装', '继承', '多态', '递归']), answer: 'D', analysis: '面向对象三大特征是封装、继承、多态；递归属于算法概念。', score: 2, difficulty: 2 },
  { id: 18, type: 'SINGLE', categoryId: 3, stem: '关系数据库中，用于保证实体完整性的约束是？', optionsJson: JSON.stringify(['主键约束', '外键约束', '检查约束', '默认值约束']), answer: 'A', analysis: '主键约束保证实体完整性，外键约束保证参照完整性。', score: 2, difficulty: 2 },
  { id: 19, type: 'MULTI', categoryId: 1, stem: '以下属于计算机硬件的有？', optionsJson: JSON.stringify(['CPU', '内存', '操作系统', '硬盘']), answer: 'ABD', analysis: '操作系统属于系统软件，其余三项为硬件。', score: 3, difficulty: 1 },
  { id: 20, type: 'MULTI', categoryId: 2, stem: '以下属于 Java 引用类型的有？', optionsJson: JSON.stringify(['类', '接口', '数组', 'int']), answer: 'ABC', analysis: 'int 是基本数据类型，类、接口、数组均为引用类型。', score: 3, difficulty: 2 },
  { id: 21, type: 'MULTI', categoryId: 3, stem: '以下属于关系型数据库的有？', optionsJson: JSON.stringify(['MySQL', 'PostgreSQL', 'Oracle', 'Redis']), answer: 'ABC', analysis: 'Redis 是键值型非关系数据库，其余为关系型数据库。', score: 3, difficulty: 1 },
  { id: 22, type: 'MULTI', categoryId: 5, stem: '以下属于软件开发生命周期阶段的有？', optionsJson: JSON.stringify(['需求分析', '系统设计', '编码实现', '硬件采购']), answer: 'ABC', analysis: '硬件采购不属于软件开发生命周期的标准阶段。', score: 3, difficulty: 1 },
  { id: 23, type: 'JUDGE', categoryId: 1, stem: '栈是一种先进先出（FIFO）的数据结构。', optionsJson: JSON.stringify(['正确', '错误']), answer: 'B', analysis: '栈是后进先出（LIFO），队列才是先进先出。', score: 2, difficulty: 1 },
  { id: 24, type: 'JUDGE', categoryId: 2, stem: '在 Java 中，String 对象一旦创建，其内容不可改变。', optionsJson: JSON.stringify(['正确', '错误']), answer: 'A', analysis: 'String 是不可变对象，对字符串的修改会生成新对象。', score: 2, difficulty: 2 },
  { id: 25, type: 'JUDGE', categoryId: 3, stem: '数据库事务具有原子性、一致性、隔离性、持久性四个特性。', optionsJson: JSON.stringify(['正确', '错误']), answer: 'A', analysis: '即 ACID 四大特性。', score: 2, difficulty: 1 },
  { id: 26, type: 'JUDGE', categoryId: 4, stem: 'TCP 是面向连接的可靠传输协议。', optionsJson: JSON.stringify(['正确', '错误']), answer: 'A', analysis: 'TCP 面向连接且提供可靠传输，UDP 为无连接不可靠传输。', score: 2, difficulty: 1 },
  { id: 27, type: 'SUBJECTIVE', categoryId: 3, stem: '简述数据库索引的作用及其代价。', optionsJson: JSON.stringify([]), answer: '提高查询速度|占用额外存储空间|降低写入性能', analysis: '索引类似书的目录，可加速查询，但会占用额外空间并拖慢写入。', score: 5, difficulty: 2 },
  { id: 28, type: 'SUBJECTIVE', categoryId: 5, stem: '简述单元测试在软件开发中的作用。', optionsJson: JSON.stringify([]), answer: '验证代码正确性|及早发现缺陷|便于回归测试', analysis: '单元测试针对最小功能单元验证正确性，能在早期发现缺陷，并支撑回归测试。', score: 5, difficulty: 2 },
  { id: 29, type: 'SUBJECTIVE', categoryId: 4, stem: '简述 HTTP 协议中 GET 与 POST 请求的主要区别。', optionsJson: JSON.stringify([]), answer: 'GET参数在URL|POST参数在请求体|GET用于查询|POST用于提交', analysis: 'GET 参数附在 URL 后且多用于查询，POST 参数放在请求体中且多用于提交数据。', score: 5, difficulty: 2 },
  { id: 30, type: 'SUBJECTIVE', categoryId: 2, stem: '简述面向对象中封装的意义。', optionsJson: JSON.stringify([]), answer: '隐藏内部实现|提供统一接口|提高安全性', analysis: '封装隐藏对象内部细节，仅对外暴露统一接口，从而降低耦合、提高安全性。', score: 5, difficulty: 2 },
  { id: 31, type: 'SINGLE', categoryId: 1, stem: '在操作系统中，负责管理内存资源的模块是？', optionsJson: JSON.stringify(["内存管理", "进程调度", "文件系统", "设备管理"]), answer: 'A', analysis: '内存管理模块负责内存的分配与回收。', score: 2, difficulty: 2 },
  { id: 32, type: 'SINGLE', categoryId: 2, stem: 'Java 中用于创建对象的关键字是？', optionsJson: JSON.stringify(["new", "create", "make", "instance"]), answer: 'A', analysis: 'new 关键字用于实例化对象并调用构造方法。', score: 2, difficulty: 1 },
  { id: 33, type: 'SINGLE', categoryId: 3, stem: 'SQL 中对查询结果进行排序的子句是？', optionsJson: JSON.stringify(["GROUP BY", "ORDER BY", "WHERE", "HAVING"]), answer: 'B', analysis: 'ORDER BY 用于对结果集排序，默认为升序。', score: 2, difficulty: 1 },
  { id: 34, type: 'MULTI', categoryId: 1, stem: '以下属于计算机输入设备的有？', optionsJson: JSON.stringify(["键盘", "鼠标", "显示器", "扫描仪"]), answer: 'ABD', analysis: '显示器是输出设备，其余为输入设备。', score: 3, difficulty: 1 },
  { id: 35, type: 'MULTI', categoryId: 2, stem: '以下哪些是 Java 中的访问修饰符？', optionsJson: JSON.stringify(["public", "private", "protected", "friend"]), answer: 'ABC', analysis: 'Java 访问修饰符有 public/protected/private/default，无 friend。', score: 3, difficulty: 2 },
  { id: 36, type: 'MULTI', categoryId: 5, stem: '以下属于软件测试阶段的有？', optionsJson: JSON.stringify(["单元测试", "集成测试", "系统测试", "需求分析"]), answer: 'ABC', analysis: '需求分析不属于测试阶段，测试阶段含单元/集成/系统/验收测试。', score: 3, difficulty: 2 },
  { id: 37, type: 'JUDGE', categoryId: 1, stem: '二进制数 1010 对应的十进制数是 10。', optionsJson: JSON.stringify(["正确", "错误"]), answer: 'A', analysis: '1×8+0×4+1×2+0×1=10。', score: 2, difficulty: 1 },
  { id: 38, type: 'JUDGE', categoryId: 3, stem: '在 SQL 中，WHERE 子句用于过滤分组后的结果。', optionsJson: JSON.stringify(["正确", "错误"]), answer: 'B', analysis: 'WHERE 过滤分组前的行，HAVING 过滤分组后的结果。', score: 2, difficulty: 2 },
  { id: 39, type: 'JUDGE', categoryId: 4, stem: 'HTTP 协议默认使用的端口号是 80。', optionsJson: JSON.stringify(["正确", "错误"]), answer: 'A', analysis: 'HTTP 默认端口 80，HTTPS 默认端口 443。', score: 2, difficulty: 1 },
  { id: 40, type: 'SUBJECTIVE', categoryId: 5, stem: '简述瀑布模型的主要阶段及其特点。', optionsJson: JSON.stringify([]), answer: '需求分析|系统设计|编码实现|测试维护', analysis: '瀑布模型阶段线性顺序推进，各阶段有明确的里程碑与文档产出。', score: 5, difficulty: 2 },
  { id: 41, type: 'SUBJECTIVE', categoryId: 2, stem: '简述 Java 中异常处理的 try-catch-finally 机制。', optionsJson: JSON.stringify([]), answer: 'try捕获异常|catch处理异常|finally必执行', analysis: 'try 块放置可能异常的代码，catch 捕获并处理，finally 无论是否异常都会执行。', score: 5, difficulty: 2 },
  { id: 42, type: 'SUBJECTIVE', categoryId: 3, stem: '简述数据库范式的目的及第一范式的要求。', optionsJson: JSON.stringify([]), answer: '减少数据冗余|避免插入删除异常|属性不可再分', analysis: '范式用于减少冗余、避免异常；第一范式要求每个属性都是不可再分的原子值。', score: 5, difficulty: 2 },
]
let nextQuestionId = 43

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

let records = [
  { recordId: 1001, paperId: 1, realName: '李同学', totalScore: 88, status: 'SUBMITTED', submitTime: '2026-12-03 16:20:11' },
  { recordId: 1002, paperId: 1, realName: '王同学', totalScore: 76, status: 'SUBMITTED', submitTime: '2026-12-03 16:25:40' },
  { recordId: 1003, paperId: 2, realName: '李同学', totalScore: 92, status: 'SUBMITTED', submitTime: '2026-12-03 17:02:15' },
  { recordId: 1004, paperId: 1, realName: '赵同学', totalScore: 0, status: 'OVERDUE', submitTime: '2026-12-03 18:00:00' }
]
let nextRecordId = 1005
let currentRealName = '李同学'
const recordMeta = {} // 运行时考试 recordId -> { paperId, realName }，交卷后据此写入成绩记录

// 按试卷动态聚合：参考人数含全部记录，平均分/最高分/最低分只统计已提交的有效成绩
const calcSummary = () => {
  const map = {}
  records.forEach(r => {
    if (!map[r.paperId]) map[r.paperId] = { paperId: r.paperId, count: 0, scores: [] }
    map[r.paperId].count++
    if (r.status === 'SUBMITTED' && typeof r.totalScore === 'number') map[r.paperId].scores.push(r.totalScore)
  })
  return Object.keys(map).sort((a, b) => a - b).map(k => {
    const g = map[k], s = g.scores
    return {
      paperId: Number(k), count: g.count,
      avgScore: s.length ? Math.round(s.reduce((a, b) => a + b, 0) / s.length * 100) / 100 : 0,
      maxScore: s.length ? Math.max(...s) : 0,
      minScore: s.length ? Math.min(...s) : 0
    }
  })
}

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
// 演示模式当前登录角色（登录时写入，用于模拟后端 @PreAuthorize 权限控制）
let currentRole = 'ADMIN'
export async function mockResponse(method, url, params, body) {
  const m = method.toLowerCase()
  const u = url.replace(/^\/api/, '')

  // 认证
  if (m === 'post' && u === '/auth/login') {
    const b = parseBody(body)
    if (!b.username || !b.password) return { code: 400, message: '请输入账号和密码', data: null }
    const user = users.find(x => x.username === b.username) || { username: b.username, realName: '演示用户', role: 'ADMIN' }
    currentRole = user.role
    currentRealName = user.realName || '演示考生'
    return ok({ token: 'demo-token-' + Date.now(), username: user.username, role: user.role, realName: user.realName })
  }
  if (m === 'post' && u === '/auth/logout') return ok(true)
  if (m === 'get' && u === '/auth/me') return ok({ username: 'demo', realName: '演示用户', role: currentRole })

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
  if (m === 'put' && /^\/admin\/questions\/\d+\/score$/.test(u)) {
    if (!['ADMIN','TEACHER'].includes(currentRole)) return { code: 403, message: '403 无权限修改分值', data: null }
    const id = Number(u.split('/')[3]); const sc = Number(params?.score)
    if (!Number.isFinite(sc) || sc < 0) return { code: 400, message: '分值必须 >= 0', data: null }
    const q = questions.find(x => x.id === id)
    if (!q) return { code: 404, message: '题目不存在', data: null }
    q.score = sc
    return ok(true)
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
  if (m.startsWith('delete') && /^\/admin\/papers\/\d+$/.test(u)) {
    if (currentRole !== 'ADMIN') return { code: 403, message: '403 仅管理员可删除试卷', data: null }
    const id = Number(u.split('/').pop())
    const idx = papers.findIndex(p => p.id === id)
    if (idx < 0) return { code: 404, message: '试卷不存在', data: null }
    papers.splice(idx, 1)
    return ok(true)
  }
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
    const recId = nextRecordId++
    recordMeta[recId] = { paperId: pid, realName: currentRealName }
    return ok({
      recordId: recId,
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
    // 交卷后写入考试记录，成绩统计页据此实时聚合
    const recId = b.recordId || nextRecordId++
    const meta = recordMeta[recId] || {}
    const pid = meta.paperId || Number(b.paperId) || 1
    records.unshift({
      recordId: recId, paperId: pid,
      realName: meta.realName || currentRealName || '演示考生',
      totalScore: objective + subjective, status: 'SUBMITTED', submitTime
    })
    delete recordMeta[recId]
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
  if (m === 'get' && u === '/admin/records/summary') return ok(calcSummary())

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
