# 在线考试系统（Online Exam System）

计算机系统综合开发实训项目。以"在线考试系统"为载体，完成需求分析、方案设计、编码实现、测试验收到部署交付的全过程。

## 技术栈

| 层次 | 技术 |
|---|---|
| 后端 | Java 17 · Spring Boot 3.x · MyBatis-Plus |
| 数据库 | MySQL 8 |
| 缓存 | Redis |
| 文件存储 | MinIO |
| 接口文档 | Knife4j (OpenAPI 3) |
| 前端 | Vue 3 · Element Plus · Vite |

## 功能模块

- 题目管理：分类维护、题目增删改查、批量导入（1000 条 ≤30 秒，重复题干拦截）
- 试卷管理：手工组卷、按比例随机抽题、总分校验（抽题不重复，总分偏差 0）
- 考试与作答：开始考试、限时提交、超时处理（同一考生不可重复开考，提交事务完整）
- 自动判卷：客观题自动判分、主观题按规则评分（BigDecimal 无浮点误差）
- 记录统计：按考试聚合、分页查询、导出（1000 条响应 ≤1 秒，SQL 常数级）
- 用户与权限：登录、角色区分、接口鉴权（越权返回 403，令牌可失效）

## 目录结构

```
online-exam-system/
├── backend/    # Spring Boot 后端
├── frontend/   # Vue 3 前端
└── docs/       # 接口与部署说明
```

## 本地运行

1. 初始化数据库：`mysql -u root -p < backend/src/main/resources/db/init.sql`
2. 启动 MySQL 8 / Redis / MinIO
3. 通过环境变量配置凭据（参考 backend/src/main/resources/application.yml 中的 `${...}` 占位符），**禁止将密钥写入代码或仓库**
4. 后端：`cd backend && mvn spring-boot:run`
5. 接口文档：http://localhost:8080/doc.html
6. 前端：`cd frontend && npm install && npm run dev`

## 测试账号（虚拟数据，非真实学生信息）

| 账号 | 密码 | 角色 |
|---|---|---|
| admin | 123456 | 管理员 |
| teacher | 123456 | 教师 |
| student01 | 123456 | 学生 |
