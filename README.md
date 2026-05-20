# 高校社团活动管理系统

基于 SpringBoot + Vue.js 的高校社团活动管理系统，毕业设计项目。

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端 | Java 17 + SpringBoot 2.7.5 + MyBatis-Plus 3.5.2 |
| 前端 | Vue 2.7 + Vue Router + Axios + Element UI 2.15.9 |
| 数据库 | MySQL 8.0 |
| 构建工具 | Maven / npm |

## 项目结构

```
club-activity-system/
├── backend/                    # SpringBoot后端
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/club/
│       │   ├── ClubApplication.java      # 启动类
│       │   ├── common/                   # 通用类(Result等)
│       │   ├── config/                   # 配置类(CORS、MyBatis-Plus)
│       │   ├── controller/               # 11个控制器
│       │   ├── service/                  # 13个Service接口
│       │   ├── service/impl/             # 13个Service实现
│       │   ├── mapper/                   # 13个Mapper接口
│       │   └── entity/                   # 16个实体类
│       └── resources/
│           ├── application.yml           # 后端配置
│           └── mapper/                   # MyBatis XML
├── frontend/                   # Vue前端
│   ├── package.json
│   └── src/
│       ├── api/request.js                # Axios封装
│       ├── router/index.js               # 路由配置
│       └── views/                        # 页面组件(20+)
├── database/
│   └── club_activity_db.sql              # 建表+初始数据
└── docs/
    ├── thesis.docx                       # 毕业论文
    └── diagrams/                         # 32个构造图(DrawIO)
```

## 快速开始

### 1. 数据库初始化

```bash
# 登录MySQL
mysql -u root -p

# 执行建表脚本
source database/club_activity_db.sql
```

或直接在MySQL客户端中执行 `database/club_activity_db.sql` 文件。

### 2. 启动后端

```bash
cd backend

# 修改配置(如需要)
# 编辑 src/main/resources/application.yml
# 修改数据库连接信息

# 启动
mvn spring-boot:run
# 或打包后运行
mvn clean package
java -jar target/club-activity-backend.jar
```

后端默认运行在 `http://localhost:8080`

### 3. 启动前端

```bash
cd frontend

# 安装依赖
npm install

# 启动开发服务器
npm run serve
```

前端默认运行在 `http://localhost:8081`

### 4. 访问系统

浏览器打开 `http://localhost:8081`，使用以下测试账号登录：

| 角色 | 账号 | 密码 |
|------|------|------|
| 社团成员 | STU001 | 123456 |
| 社团管理员 | CA001 | 123456 |
| 指导老师 | ADV001 | 123456 |
| 系统管理员 | ADMIN | admin |

## 测试账号详情

```sql
-- 社团成员
STU001 / 123456  张三
STU002 / 123456  李四

-- 社团管理员
CA001 / 123456  (学术科技类社团管理员)

-- 指导老师
ADV001 / 123456  张教授 (计算机学院)
ADV002 / 123456  李教授 (文学院)

-- 系统管理员
ADMIN / admin
```

## 功能模块

| 模块 | 描述 | 使用角色 |
|------|------|----------|
| 登录管理 | 用户登录/退出 | 全部 |
| 社团成员管理 | 指导老师分配成员到社团 | 指导老师 |
| 活动申请管理 | 成员提交申请，管理员审批 | 成员、管理员 |
| 场地审批管理 | 两级审核(指导老师→管理员) | 成员、指导老师、管理员 |
| 活动报名管理 | 成员报名，管理员审核 | 成员、管理员 |
| 活动考勤管理 | 记录考勤，查看记录 | 管理员、成员、指导老师 |
| 活动经费管理 | 经费记录与查询 | 管理员 |
| 公告管理 | 发布和查看公告 | 管理员、系统管理员 |
| 用户管理 | 增删改查用户 | 系统管理员 |
| 社团类型管理 | 管理社团分类 | 系统管理员 |
| 社团信息管理 | 管理社团基本信息 | 系统管理员 |

## 数据库表

系统共14张表：`club_member`、`club_admin`、`advisor`、`admin`、`club_type`、`club_info`、`member_assignment`、`activity_application`、`activity_result`、`venue_approval`、`activity_registration`、`attendance_record`、`activity_budget`、`announcement`

## 开发说明

### 后端开发

- 使用 IntelliJ IDEA 打开 `backend/` 目录
- JDK 版本要求 17+
- Maven 自动下载依赖
- 修改代码后自动热重载（devtools未启用，需重启）

### 前端开发

- 使用 VS Code 打开 `frontend/` 目录
- 推荐安装 Vetur / Volar 插件
- `npm run serve` 启动热重载开发服务器

### 接口测试

使用 Postman 导入接口文档（见论文附录C），或参考以下示例：

```bash
# 登录
curl -X POST http://localhost:8080/login \
  -H "Content-Type: application/json" \
  -d '{"username":"STU001","password":"123456","role":"member"}'

# 查询指导老师列表
curl http://localhost:8080/user/advisors
```

## 注意事项

- 后端和前端需要**同时运行**才能正常使用
- 首次使用前必须先执行 SQL 脚本创建数据库和表
- 前后端跨端口，后端已配置 CORS 允许跨域
- 登录状态依赖 Session，确保浏览器允许 Cookie
