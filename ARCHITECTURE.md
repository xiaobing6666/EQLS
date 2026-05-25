# 系统架构分析报告

> 基于大数据技术的教育质量评估与改进系统 (EDUQualityLiftSystemWithBigData)
>
> 分析日期：2026-05-21

---

## 一、系统总体架构

```
┌─────────────────────────────────────────────────────────────┐
│                     前端 (Vue 3 + Vite)                      │
│           Port 3000 · Element Plus · ECharts · Pinia         │
│                                                              │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────────┐    │
│  │  Admin   │ │ Teacher  │ │ Student  │ │  Supervisor  │    │
│  │  7 views │ │ 7 views  │ │ 7 views  │ │   4 views    │    │
│  └──────────┘ └──────────┘ └──────────┘ └──────────────┘    │
│                      Axios + JWT Interceptor                  │
└──────────────────────┬──────────────────────────────────────┘
                       │ /api/* (Vite Proxy)
                       ▼
┌─────────────────────────────────────────────────────────────┐
│                后端 (Spring Boot 2.7.18)                      │
│                    Port 8081 · Java 8                         │
│                                                              │
│  ┌─────────────────────────────────────────────────────┐     │
│  │              Spring Security Filter Chain             │     │
│  │   CorsFilter → JwtAuthFilter → Authorization         │     │
│  └──────────────────────┬──────────────────────────────┘     │
│                         ▼                                     │
│  ┌─────────────────────────────────────────────────────┐     │
│  │              Controller 层 (11 个控制器)              │     │
│  │  Auth · Dashboard · User · Course · Grade ·          │     │
│  │  Attendance · Evaluation · Warning ·                 │     │
│  │  Improvement · Questionnaire · Class                 │     │
│  └──────────┬───────────────────────┬──────────────────┘     │
│             │                       │                         │
│             ▼                       ▼                         │
│  ┌─────────────────┐   ┌──────────────────────────┐          │
│  │ EvaluationCompute│   │   Mapper 层 (12 个接口)   │          │
│  │  (唯一 Service)   │──▶│  MyBatis-Plus BaseMapper │          │
│  │  多维评估 + 预警   │   │  + @Select 注解 SQL      │          │
│  └─────────────────┘   └──────────┬───────────────┘          │
│                                    │                          │
└────────────────────────────────────┼──────────────────────────┘
                                     ▼
┌─────────────────────────────────────────────────────────────┐
│                    MySQL 8 · 13 张表                          │
│              edu_quality_system · utf8mb4                     │
└─────────────────────────────────────────────────────────────┘
```

**架构风格**：单体单模块（Monolithic Single-Module），前后端分离，无微服务、无消息队列、无缓存层、无定时任务。

---

## 二、技术栈全景

| 层 | 技术 | 版本 |
|---|---|---|
| **前端框架** | Vue 3 (Composition API) | 3.5.32 |
| **构建工具** | Vite | 8.0.10 |
| **UI 组件** | Element Plus | 2.14.0 |
| **图表** | ECharts | 6.0.0 |
| **状态管理** | Pinia | 3.0.4 |
| **路由** | Vue Router | 5.0.6 |
| **HTTP 客户端** | Axios | 1.16.0 |
| **后端框架** | Spring Boot | 2.7.18 |
| **安全** | Spring Security + JWT (jjwt) | 0.9.1 |
| **ORM** | MyBatis-Plus | 3.5.5 |
| **数据库** | MySQL | 8.0.33 |
| **Java** | OpenJDK | 1.8 |
| **构建** | Maven | — |

---

## 三、目录结构

```
EDUQualityLiftSystemWithBigData/
├── backend/
│   ├── pom.xml
│   └── src/main/java/com/edu/system/
│       ├── EduApplication.java          # 启动入口
│       ├── config/
│       │   ├── SecurityConfig.java      # Spring Security 配置
│       │   └── CorsConfig.java          # CORS 配置
│       ├── filter/
│       │   └── JwtAuthFilter.java       # JWT 认证过滤器
│       ├── controller/ (11 个)           # API 层
│       ├── service/
│       │   └── EvaluationCompute.java   # 唯一 Service（核心算法）
│       ├── mapper/ (12 个)              # 数据访问层
│       ├── entity/ (11 个)              # 实体类
│       └── utils/
│           ├── JwtUtil.java            # JWT 工具
│           └── R.java                  # 统一响应封装
├── frontend/
│   ├── src/
│   │   ├── main.js                     # 前端入口
│   │   ├── api/                        # API 调用层
│   │   ├── router/                     # 路由 + 鉴权守卫
│   │   ├── stores/                     # Pinia 状态
│   │   ├── layout/                     # 布局组件
│   │   ├── views/                      # 页面（admin/teacher/student/supervisor）
│   │   └── components/                 # 公共组件
│   └── vite.config.js
├── sql/
│   ├── init.sql                        # 建库建表 + 种子数据
│   ├── patch_20260510.sql              # 数据补丁
│   └── patch_20260516.sql              # 结构 + 数据补丁
├── start.bat / stop.bat                # Windows 启停脚本
├── document/                           # 论文开题/中期材料
└── thesis/                             # 论文正文 + 截图脚本
```

---

## 四、启动入口

- **后端入口**：`com.edu.system.EduApplication`（`@SpringBootApplication` + `@MapperScan`）
- **前端入口**：`frontend/src/main.js`（Vue 3 + Pinia + Router + Element Plus 初始化）
- **启动方式**：`start.bat` 同时启动后端 JAR（8081）和前端 Vite DevServer（3000）

---

## 五、核心模块

### 5.1 后端模块

| 模块 | 文件数 | 职责 |
|---|---|---|
| **Controller** | 11 | HTTP 端点，参数校验，调用 Mapper/Service，返回 `R<T>` |
| **Service** | 1 | `EvaluationCompute` — 多维评估计算 + 预警触发 |
| **Mapper** | 12 | 数据访问，继承 MyBatis-Plus `BaseMapper`，自定义 `@Select` 查询 |
| **Entity** | 11 | 数据模型，Lombok `@Data` + MyBatis-Plus `@TableName` |
| **Config** | 2 | Security 过滤链 + CORS |
| **Filter** | 1 | JWT 令牌解析与 SecurityContext 注入 |
| **Utils** | 2 | JWT 签发/验证 + 统一响应封装 |

### 5.2 前端模块

| 模块 | 文件数 | 职责 |
|---|---|---|
| **api/** | 2 | Axios 实例（JWT 拦截器）+ 全部 API 定义 |
| **router/** | 1 | 4 角色路由组 + 导航守卫（token/role 校验） |
| **stores/** | 1 | Pinia 用户状态（token, role 持久化到 localStorage） |
| **layout/** | 1 | 侧边栏 + 顶栏布局，根据角色动态渲染菜单 |
| **views/** | 25 | 4 角色 × 功能页面（Dashboard/学生管理/成绩/考勤/评估/预警/改进） |

---

## 六、模块职责

### 角色权限矩阵

| 功能 | admin | teacher | student | supervisor |
|---|---|---|---|---|
| 用户管理 CRUD | ✅ | — | — | — |
| 课程管理 | ✅ | 查看自己的 | 选课 | — |
| 成绩录入 | — | ✅ | 查看自己的 | — |
| 考勤录入 | — | ✅ | 查看自己的 | — |
| 评估计算 | ✅ 触发全局 | — | — | — |
| 问卷填写 | — | — | ✅ | — |
| 预警管理 | ✅ 查看+处理 | 查看相关学生 | 查看自己 | ✅ 查看+处理 |
| 改进建议 | ✅ CRUD | ✅ CRUD | ✅ CRUD | ✅ CRUD |
| Dashboard | 全局总览 | 自己相关 | 自己相关 | 全局质量 |

---

## 七、配置系统

唯一的配置文件 `backend/src/main/resources/application.yml`：

| 配置项 | 值 | 备注 |
|---|---|---|
| `server.port` | 8081 | 后端端口 |
| `spring.datasource` | MySQL localhost:3306 | 硬编码 root/123456 |
| `mybatis-plus.mapper-locations` | `classpath:mapper/*.xml` | **实际无 XML 文件**，配置冗余 |
| `mybatis-plus.configuration.log-impl` | StdOutImpl | SQL 日志输出到控制台 |
| `jwt.secret` | `edu_quality_system_secret_key_2026` | 硬编码在配置中 |
| `jwt.expiration` | 86400000 (24h) | — |
| `logging.level.com.edu` | debug | — |

**无多环境 profile**（无 `application-dev.yml` / `application-prod.yml`）。

---

## 八、API 层

全部 REST 端点，共 11 个控制器约 45 个端点：

| 前缀 | 控制器 | 主要端点 |
|---|---|---|
| `/api/auth` | AuthController | `POST /login`, `POST /register`, `GET /info` |
| `/api/dashboard` | DashboardController | `GET /overview`, `GET /teacher/{id}`, `GET /student/{id}`, `GET /supervisor` |
| `/api/users` | UserController | `GET /students`, `GET /teachers`, `POST /student`, `POST /teacher`, `DELETE /{id}` |
| `/api/classes` | ClassController | `GET /` |
| `/api/courses` | CourseController | `GET /`, `POST /`, `PUT /{id}`, `DELETE /{id}`, `POST /enroll` |
| `/api/grades` | GradeController | `GET /student/{id}`, `GET /course/{id}`, `POST /`, `PUT /{id}` |
| `/api/attendance` | AttendanceController | `GET /student/{id}`, `GET /course/{id}`, `POST /` |
| `/api/evaluation` | EvaluationController | `GET /students`, `GET /teachers`, `POST /compute/all` |
| `/api/warnings` | WarningController | `GET /`, `GET /stats`, `PUT /{id}/handle` |
| `/api/improvement` | ImprovementController | `GET /`, `POST /`, `PUT /{id}/status`, `DELETE /{id}` |
| `/api/questionnaire` | QuestionnaireController | `GET /course/{id}`, `POST /answer`, `GET /check` |

**统一响应格式**：`{ code: 200, msg: "...", data: ... }`（由 `R<T>` 封装）

---

## 九、Service 层 — 核心评估引擎

整个系统只有 **1 个 Service 类**：`EvaluationCompute.java`

### 学生评估（6 维度）

```
学业成绩 = AVG(所有课程 total_score)
出勤情况 = 总出勤率
参与度   = 出勤 × 0.6 + 学业 × 0.4
作业质量 = AVG(平时分)
学习态度 = (学业 + 出勤) / 2
综合评分 = 学业×0.5 + 出勤×0.2 + 参与度×0.1 + 作业×0.1 + 态度×0.1
```

### 教师评估（6 维度）

```
教学质量 = AVG(所教课程学生成绩)
学生满意度 = 问卷 overall_score 均值
教学方法 = 问卷 interaction_score 均值
课堂管理 = 所教课程出勤率
教学内容 = 问卷 content/teaching 均值
综合评分 = 5 项简单平均
```

### 课程评估（6 维度）

```
学生成绩 = 课程平均分
满意度   = 问卷 overall 均值
教学效果 = 问卷 teaching 均值
内容难度 = 100 - (100 - content_score) × 0.5
实践性   = 问卷 interaction 均值
综合评分 = 5 项简单平均
```

### 预警触发

- 综合评分 < 70 → 创建/更新综合预警
  - < 55 → 严重（level 3）
  - < 62 → 中度（level 2）
  - < 70 → 轻微（level 1）
- 综合评分 >= 70 → 自动消除已有预警

---

## 十、数据层

### 10.1 数据库 ER 关系

```
sys_user ──1:1──▶ edu_student (user_id)
    │                    │
    │              class_id ──▶ edu_class
    │
    ├──1:1──▶ edu_teacher (user_id)
    │
    └──1:N──▶ edu_course (teacher_id)
                   │
              ┌────┼────────────┐
              ▼    ▼            ▼
         edu_grade  edu_attendance  edu_questionnaire
         (student+  (student+       │
          course)    course)    edu_questionnaire_answer
              │                       │
              ▼                       ▼
     edu_evaluation_score ◀── (聚合计算来源)
              │
              ▼
     edu_warning_record (student_id)
     edu_improvement (target_type + target_id)
```

### 10.2 表清单（13 张）

| 表名 | 用途 | 关键约束 |
|---|---|---|
| `sys_user` | 用户账户 | username UNIQUE |
| `edu_student` | 学生扩展 | user_id UNIQUE, student_no UNIQUE |
| `edu_teacher` | 教师扩展 | user_id UNIQUE, teacher_no UNIQUE |
| `edu_class` | 班级 | — |
| `edu_course` | 课程 | course_code UNIQUE |
| `edu_course_class` | 课程-班级关联 | **无 Entity、无 Mapper，代码中未使用** |
| `edu_grade` | 成绩 | (student_id, course_id, semester) UNIQUE |
| `edu_attendance` | 考勤 | — |
| `edu_questionnaire` | 问卷 | — |
| `edu_questionnaire_answer` | 问卷回答 | (questionnaire_id, student_id) UNIQUE |
| `edu_evaluation_score` | 评估分数 | (target_type, target_id, dimension, semester) UNIQUE |
| `edu_warning_record` | 预警记录 | — |
| `edu_improvement` | 改进建议 | — |

---

## 十一、中间件 / 安全层

### 认证链

```
Request → CorsFilter → JwtAuthFilter → SecurityConfig 授权
                        │
                        ├─ 提取 Authorization: Bearer <token>
                        ├─ JwtUtil.validateToken()
                        ├─ 提取 userId / username / role
                        └─ 设置 SecurityContext (ROLE_xxx)
```

- **无 @ControllerAdvice 全局异常处理**
- **无方法级权限控制**（无 `@PreAuthorize`、无角色校验注解）
- **无接口限流**
- **安全配置仅按路径放行**：`/api/auth/**` → permitAll，其余 `/api/**` → authenticated

---

## 十二、异步系统 / 缓存 / 定时任务

**全部不存在。**

- 无 `@Async`、`@EnableAsync`
- 无 `@Scheduled`、`@EnableScheduling`
- 无 Redis、无 `@Cacheable`、无 `@EnableCaching`
- 无 RabbitMQ / Kafka / JMS

评估计算是**同步阻塞**的，在 Controller 请求线程中直接执行。

---

## 十三、外部依赖

| 依赖 | 用途 | 是否必需 |
|---|---|---|
| MySQL 8 | 唯一数据存储 | 是 |
| 无其他中间件 | — | — |

系统没有 Redis、MQ、Elasticsearch、对象存储等任何外部中间件依赖。启动只需要 MySQL。

---

## 十四、核心调用链

### 14.1 登录流程

```
POST /api/auth/login
  → SysUserMapper.selectByUsername()
  → PasswordEncoder.matches()
  → JwtUtil.generateToken(userId, username, role)
  → R.ok({token, userId, username, realName, role})
```

### 14.2 成绩录入（最复杂的写入链路）

```
POST /api/grades
  → GradeController.applyScore()     // 计算 totalScore = usual*0.4 + exam*0.6, 分配等级
  → gradeMapper.insert()
  → afterGradeSave()
      ├─ 成绩预警：score < 60 → 创建/更新预警; score >= 60 → 自动消除
      └─ evaluationCompute.computeStudent(studentId)   // 触发学生评估重算
      └─ evaluationCompute.computeCourse(courseId)     // 触发课程评估重算
      └─ evaluationCompute.computeTeacher(teacherId)   // 触发教师评估重算
           └─ 每个 compute 调用 6 次 upsertScore()     // 6 次 SELECT + INSERT/UPDATE
           └─ computeStudent 内含 triggerComprehensiveWarning()  // 可能再写预警表
```

**一次成绩写入 → 最多 ~20 次数据库操作，全部同步串行。**

### 14.3 问卷提交

```
POST /api/questionnaire/answer
  → EduQuestionnaireMapper.findActiveByCourse()   // 查找/创建问卷
  → EduQuestionnaireMapper.countAnswer()           // 防重复提交
  → EduQuestionnaireMapper.insert(answer)
  → evaluationCompute.computeCourse(courseId)      // 重算课程评估
  → evaluationCompute.computeTeacher(teacherId)    // 重算教师评估
```

### 14.4 Dashboard 加载（读取链路最重）

```
GET /api/dashboard/overview
  → studentMapper.selectStudentList()
  → teacherMapper.selectTeacherList()
  → courseMapper.selectCourseList()
  → warningMapper.selectWarningStats()
  → gradeMapper.selectOverallStats()
  → gradeMapper.selectCourseAvgRanking()
  → evaluationMapper.selectStudentRanking()
  → 7 次查询，全部同步串行
```

---

## 十五、模块关系图

```
┌─────────────────────────────────────────────────────┐
│                    Controller 层                      │
│                                                      │
│  Auth ──▶ SysUserMapper, JwtUtil                     │
│  Dashboard ──▶ 7 个 Mapper（聚合查询）                │
│  User ──▶ SysUserMapper, StudentMapper, TeacherMapper│
│           PasswordEncoder, EvaluationCompute         │
│  Course ──▶ CourseMapper, GradeMapper, AttendanceMapper│
│             EvaluationCompute                        │
│  Grade ──▶ GradeMapper, WarningMapper, CourseMapper  │
│            EvaluationCompute  ◀── 核心依赖            │
│  Attendance ──▶ AttendanceMapper, WarningMapper      │
│  Evaluation ──▶ EvaluationMapper, EvaluationCompute  │
│  Warning ──▶ WarningMapper                           │
│  Improvement ──▶ ImprovementMapper                   │
│  Questionnaire ──▶ QuestionnaireMapper, EvaluationCompute│
│  Class ──▶ ClassMapper                               │
└─────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────┐
│              EvaluationCompute (Service)              │
│                                                      │
│  依赖: EduEvaluationMapper, EduGradeMapper,          │
│        EduAttendanceMapper, EduCourseMapper,         │
│        EduStudentMapper, EduTeacherMapper,           │
│        EduWarningMapper, QuestionnaireMapper         │
│                                                      │
│  computeStudent() → upsertScore × 6 + triggerWarning│
│  computeTeacher() → upsertScore × 6                  │
│  computeCourse()  → upsertScore × 6                  │
│  computeAll()     → 全量遍历重算                      │
└─────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────┐
│                    Mapper 层                          │
│                                                      │
│  全部继承 BaseMapper<T>（MyBatis-Plus 提供 CRUD）     │
│  自定义查询使用 @Select 注解（无 XML）                 │
│  EduImprovementMapper 是唯一使用动态 SQL 的           │
└─────────────────────────────────────────────────────┘
```

---

## 十六、风险分析

### 16.1 高风险区域

| 风险 | 位置 | 严重程度 | 说明 |
|---|---|---|---|
| **无角色鉴权** | 所有 Controller | **严重** | 只验证"是否登录"，不验证"是否有权操作"。任何登录用户可调用任何 API |
| **JWT Secret 硬编码** | application.yml | **严重** | 明文写入配置，泄露即可伪造任意用户 token |
| **无全局异常处理** | 全局 | **高** | 无 `@ControllerAdvice`，未捕获异常会暴露堆栈信息 |
| **评估计算性能** | EvaluationCompute.computeAll() | **高** | 全量遍历，N 个实体 × 6 维度 = 6N 次 DB 操作，数据量大时请求超时 |
| **SQL 日志开启** | application.yml | **中** | `log-impl: StdOutImpl` 在生产环境会严重影响性能 |
| **密码明文默认值** | 多处 | **中** | 注册/重置密码默认 `123456`，无强制修改机制 |
| **catch(Exception ignored)** | GradeController 等 | **中** | 评估计算失败被静默吞掉，无日志无告警 |

### 16.2 中风险区域

| 风险 | 位置 | 说明 |
|---|---|---|
| **学期硬编码** | EvaluationCompute:20 | `SEMESTER = "2025-2026-2"` 硬编码，换学期必须改代码 |
| **CORS 全放开** | CorsConfig | `allowedOrigins("*")` 允许任意来源访问 |
| **无输入校验** | 多数 Controller | 无 `@Valid`、无参数校验注解 |
| **edu_course_class 孤表** | SQL 有表但无代码使用 | 关联表定义了但代码中完全没有使用 |
| **mapper-locations 冗余** | application.yml | 配置了 XML 路径但实际无 XML 文件 |
| **无分页** | 所有列表查询 | 查询全部数据无 LIMIT，数据量增长后性能退化 |

### 16.3 技术债务

| 项目 | 说明 |
|---|---|
| Service 层缺失 | Controller 直接调 Mapper，业务逻辑散落在 Controller 中 |
| 无 DTO/VO 层 | Entity 直接作为请求/响应体 |
| 无单元测试 | 整个项目没有任何测试文件 |
| 无 API 文档 | 无 Swagger/SpringDoc |
| 无部署方案 | 仅 `start.bat`，无 Docker、无 CI/CD |

---

## 十七、高复杂度区域

| 区域 | 复杂度来源 |
|---|---|
| `EvaluationCompute.java` | 核心算法所在，5 维 × 3 类实体的评估计算 + 预警联动 |
| `GradeController.afterGradeSave()` | 成绩保存后触发预警判断 + 三类评估重算，调用链深、DB 操作密集 |
| `DashboardController` | 4 种角色的 Dashboard 各自聚合大量查询，逻辑重复但分散 |
| `EduGradeMapper` / `EduAttendanceMapper` | 自定义 SQL 最多（各 7-9 个），包含复杂 JOIN 和聚合 |

---

## 十八、阅读路线

按"理解系统全貌"的顺序：

| 顺序 | 文件 | 理由 |
|---|---|---|
| 1 | `backend/src/main/resources/application.yml` | 全局配置，了解技术栈和约束 |
| 2 | `backend/.../EduApplication.java` | 启动入口 |
| 3 | `backend/.../config/SecurityConfig.java` | 理解安全模型 |
| 4 | `backend/.../filter/JwtAuthFilter.java` | 认证机制 |
| 5 | `backend/.../controller/AuthController.java` | 登录/注册流程 |
| 6 | `backend/.../service/EvaluationCompute.java` | **核心业务算法**，必须精读 |
| 7 | `backend/.../controller/GradeController.java` | 最典型的写入链路 |
| 8 | `backend/.../controller/DashboardController.java` | 最典型的读取链路 |
| 9 | `sql/init.sql` | 数据模型全貌 |
| 10 | `frontend/src/router/index.js` | 前端路由 + 权限守卫 |

---

## 十九、后续建议

### 提升代码质量（优先级排序）

1. **补充角色鉴权** — 在 SecurityConfig 或 Controller 层增加 `@PreAuthorize` 注解，防止越权操作
2. **提取学期配置** — 将 `SEMESTER` 从硬编码改为配置项或数据库参数
3. **添加全局异常处理** — `@ControllerAdvice` + `@ExceptionHandler` 统一错误响应
4. **评估计算异步化** — `computeAll()` 改为 `@Async` 或消息队列驱动，避免阻塞请求线程
5. **添加分页** — 列表查询使用 MyBatis-Plus 的 `Page<T>`
6. **关闭生产 SQL 日志** — 按 profile 区分日志级别
7. **补充单元测试** — 至少覆盖 EvaluationCompute 的核心算法

### 扩展系统

8. **引入 Redis** — 缓存 Dashboard 聚合数据和评估结果
9. **引入定时任务** — 支持学期末批量评估
10. **添加 API 文档** — 集成 SpringDoc/Swagger
11. **容器化** — Dockerfile + docker-compose（MySQL + Backend + Nginx）
