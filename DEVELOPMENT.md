# 高校社团活动管理系统 - 开发文档

## 1. 环境准备

### 1.1 必需软件

| 软件 | 版本 | 用途 | 下载地址 |
|------|------|------|---------|
| JDK | 17+ | Java运行环境 | https://adoptium.net |
| Maven | 3.8+ | 后端依赖管理 | https://maven.apache.org |
| Node.js | 16+ | 前端运行环境 | https://nodejs.org |
| MySQL | 8.0+ | 数据库 | https://dev.mysql.com |
| IntelliJ IDEA | 2023+ | Java开发(推荐) | https://jetbrains.com |
| VS Code | 最新版 | 前端开发(推荐) | https://code.visualstudio.com |

### 1.2 环境验证

```bash
# 验证Java
java -version
# 输出应包含: java version "17.x.x"

# 验证Maven
mvn -version
# 输出应包含: Apache Maven 3.8.x

# 验证Node.js
node -v
# 输出应为: v16.x.x 或更高

# 验证npm
npm -v
# 输出应为: 8.x.x 或更高

# 验证MySQL
mysql --version
# 输出应包含: mysql Ver 8.0.x
```

## 2. 数据库配置

### 2.1 创建数据库

方法一：命令行
```bash
mysql -u root -p < database/club_activity_db.sql
```

方法二：MySQL客户端
```sql
CREATE DATABASE club_activity DEFAULT CHARACTER SET utf8mb4;
USE club_activity;
-- 然后执行SQL脚本中的建表语句
```

### 2.2 验证数据库

```sql
USE club_activity;
SHOW TABLES;
-- 应显示14张表

SELECT COUNT(*) FROM club_type;
-- 应返回4(4种社团类型)

SELECT * FROM club_member;
-- 应返回测试成员数据
```

### 2.3 修改数据库连接

编辑 `backend/src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/club_activity?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: root        # 改为你的MySQL用户名
    password: root        # 改为你的MySQL密码
    driver-class-name: com.mysql.cj.jdbc.Driver
```

## 3. 后端开发

### 3.1 导入项目

1. 打开 IntelliJ IDEA
2. File → Open → 选择 `backend/` 目录
3. 等待 Maven 自动下载依赖（首次约需几分钟）
4. 如未自动下载，右键 pom.xml → Maven → Reload Project

### 3.2 启动后端

方式一：IDEA 中直接运行
- 找到 `ClubApplication.java`
- 右键 → Run 'ClubApplication'

方式二：命令行
```bash
cd backend
mvn spring-boot:run
```

### 3.3 验证后端启动

启动成功后，控制台最后几行应显示：
```
Started ClubApplication in X.XXX seconds
```

浏览器访问 `http://localhost:8080`，应能看到错误页面（因为没有前端页面），说明后端已启动。

### 3.4 测试接口

```bash
# 使用curl测试登录接口
curl -X POST http://localhost:8080/login \
  -H "Content-Type: application/json" \
  -d '{"username":"STU001","password":"123456","role":"member"}'

# 预期响应:
# {"code":1,"msg":"操作成功","data":{...}}
```

### 3.5 后端代码结构

```
com.club/
├── ClubApplication.java          # @SpringBootApplication入口
├── common/
│   └── Result.java               # 统一响应封装类
├── config/
│   ├── CorsConfig.java           # 跨域配置
│   └── MybatisPlusConfig.java    # MyBatis-Plus分页配置
├── controller/                   # 11个控制器
│   ├── LoginController.java      # POST /login, POST /logout
│   ├── ActivityController.java   # 活动申请相关
│   ├── VenueApprovalController.java  # 场地审批(两级审核)
│   ├── RegistrationController.java   # 活动报名
│   ├── AttendanceController.java     # 考勤管理
│   ├── ClubMgmtController.java       # 社团成员管理
│   ├── BudgetController.java         # 活动经费
│   ├── AnnouncementController.java   # 公告管理
│   ├── UserController.java           # 用户管理
│   ├── ClubTypeController.java       # 社团类型
│   └── ClubInfoController.java       # 社团信息
├── service/                      # 13个Service接口
├── service/impl/                 # 13个ServiceImpl实现
├── mapper/                       # 13个Mapper接口(继承BaseMapper)
└── entity/                       # 16个实体类(@TableName映射)
```

### 3.6 添加新接口

以添加一个查询接口为例：

1. **Entity**（如已存在则跳过）：确保 `entity/Xxx.java` 存在
2. **Mapper**：创建 `mapper/XxxMapper.java`
```java
@Mapper
public interface XxxMapper extends BaseMapper<Xxx> {}
```
3. **Service**：创建 `service/XxxService.java`
```java
public interface XxxService {
    List<Xxx> list();
}
```
4. **ServiceImpl**：创建 `service/impl/XxxServiceImpl.java`
```java
@Service
public class XxxServiceImpl implements XxxService {
    @Autowired private XxxMapper mapper;
    @Override
    public List<Xxx> list() { return mapper.selectList(null); }
}
```
5. **Controller**：创建或修改 `controller/XxxController.java`
```java
@RestController
@RequestMapping("/xxx")
public class XxxController {
    @Autowired private XxxService service;
    @GetMapping("/list")
    public Result list() { return Result.success(service.list()); }
}
```

## 4. 前端开发

### 4.1 安装依赖

```bash
cd frontend
npm install
```

### 4.2 启动开发服务器

```bash
npm run serve
```

启动后访问 `http://localhost:8081`

### 4.3 前端代码结构

```
frontend/src/
├── api/
│   └── request.js                # Axios封装，配置baseURL和拦截器
├── router/
│   └── index.js                  # Vue Router路由配置
├── views/
│   ├── Login.vue                 # 登录页面
│   ├── Home.vue                  # 主页框架(侧边栏+内容区)
│   ├── attendance/
│   │   ├── AttendanceView.vue    # 成员查看考勤
│   │   └── AttendanceRecord.vue  # 管理员记录考勤
│   ├── clubMgmt/
│   │   └── ClubMemberManage.vue  # 社团成员管理
│   ├── registration/
│   │   └── ActivityRegistrationManage.vue  # 活动报名管理
│   ├── system/
│   │   └── AdvisorManage.vue     # 指导老师管理
│   └── ...                       # 其他功能页面
└── main.js                       # 入口文件
```

### 4.4 添加新页面

1. 在 `src/views/` 下创建 `.vue` 文件
2. 在 `src/router/index.js` 中添加路由
3. 在 `src/views/Home.vue` 中添加菜单项

示例 - 添加"活动反馈"页面：

**views/activity/ActivityFeedback.vue**
```vue
<template>
  <div>
    <el-card>
      <div slot="header"><span>活动反馈</span></div>
      <el-table :data="tableData" stripe>
        <el-table-column prop="feedbackId" label="反馈编号"/>
        <el-table-column prop="content" label="反馈内容"/>
      </el-table>
    </el-card>
  </div>
</template>
<script>
import request from '@/api/request'
export default {
  data() { return { tableData: [] } },
  mounted() { this.fetchData() },
  methods: {
    async fetchData() {
      const res = await request.get('/feedback/list')
      this.tableData = res.data || []
    }
  }
}
</script>
```

**router/index.js** 中添加：
```js
{ path: '/member/feedback', component: () => import('@/views/activity/ActivityFeedback.vue') }
```

**Home.vue** 中社团成员菜单模板内添加：
```html
<el-menu-item index="/member/feedback">活动反馈</el-menu-item>
```

## 5. 常见问题

### 5.1 后端启动失败

| 错误 | 原因 | 解决 |
|------|------|------|
| `Port 8080 was already in use` | 端口被占用 | 修改application.yml中的server.port，或关闭占用进程 |
| `Communications link failure` | 数据库连接失败 | 检查MySQL是否启动，用户名密码是否正确 |
| `Table 'xxx' doesn't exist` | 数据库未初始化 | 执行 database/club_activity_db.sql |
| `Cannot resolve symbol xxx` | Maven依赖未下载 | 右键pom.xml → Maven → Reload Project |

### 5.2 前端启动失败

| 错误 | 原因 | 解决 |
|------|------|------|
| `Cannot find module 'xxx'` | 依赖未安装 | 执行 `npm install` |
| `Port 8081 was already in use` | 端口被占用 | 修改 vue.config.js 中的 port |
| 页面空白 | 后端未启动 | 先启动后端服务 |
| 登录失败 | 后端CORS未配置或Session问题 | 检查CorsConfig.java是否正确 |

### 5.3 登录后页面空白

- 按 F12 打开浏览器控制台，查看 Network 和 Console 标签
- 确认后端 `http://localhost:8080` 可访问
- 确认 `frontend/src/api/request.js` 中 baseURL 为 `http://localhost:8080`
- 清除浏览器缓存和 localStorage 后重试

## 6. 构建与部署

### 6.1 后端打包

```bash
cd backend
mvn clean package -DskipTests
# 生成 target/club-activity-backend.jar
```

### 6.2 前端打包

```bash
cd frontend
npm run build
# 生成 dist/ 目录
```

### 6.3 部署

后端部署：
```bash
java -jar target/club-activity-backend.jar
```

前端部署：
将 `dist/` 目录下的文件部署到 Nginx 或 Tomcat。

Nginx 配置示例：
```nginx
server {
    listen 80;
    server_name your-domain.com;

    location / {
        root /path/to/dist;
        index index.html;
        try_files $uri $uri/ /index.html;
    }

    location /api/ {
        proxy_pass http://localhost:8080/;
    }
}
```

## 7. Git 版本控制

```bash
# 初始化仓库
git init
git add .
git commit -m "init: 高校社团活动管理系统"

# .gitignore 建议包含:
# node_modules/
# target/
# *.iml
# .idea/
# dist/
# *.log
```
