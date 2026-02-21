# 🍳 美食菜谱网站

仿照[下厨房](https://www.xiachufang.com/)制作的菜谱分享平台，包含用户端和管理后台。

## 技术栈

- **后端**: Java 17 + Spring Boot 3 + MyBatis-Plus + MySQL 8
- **前端**: Vue 3 + Vite + Ant Design Vue + Pinia + Axios
- **部署**: Docker + Docker Compose + Nginx

## 快速启动

```bash
# 构建并启动所有服务（首次需要 --build）
docker-compose up --build -d

# 初始化菜谱数据（10道菜谱，封面图片来自 Unsplash）
pip install requests
python backend/seed.py

# 查看日志
docker-compose logs -f

# 停止服务
docker-compose down

# 完全重建（清除数据）
docker-compose down -v && docker-compose up --build -d
```

## 服务地址

| 服务 | 端口 | 地址 |
|------|------|------|
| 用户端 | 8081 | http://localhost:8081 |
| 管理后台 | 8082 | http://localhost:8082 |
| 后端 API | 8080 | http://localhost:8080 |
| MySQL | 3306 | localhost:3306 |

## 测试账号

| 角色 | 用户名 | 密码 | 说明 |
|------|--------|------|------|
| 管理员 | admin | 123456 | 管理后台 + 用户端均可登录 |
| 普通用户 | testuser | 123456 | 仅用户端 |

## 功能特性

### 用户端
- 用户注册 / 登录（JWT 认证）
- 浏览菜谱列表（分页、分类筛选）
- 搜索菜谱、热门菜谱
- 查看菜谱详情（食材清单、烹饪步骤）
- 发布 / 编辑 / 删除菜谱（支持图片上传）
- 收藏 / 取消收藏菜谱
- 发表 / 删除评论
- 关注 / 取消关注用户
- 查看用户主页（菜谱、粉丝、关注数）
- 个人中心（资料编辑、头像上传、我的菜谱管理）

### 管理后台
- 管理员登录（现代化暗色主题 UI）
- 数据统计仪表盘（用户数、菜谱数、分类数、评论数）
- 用户管理（搜索、启用/禁用，管理员不可被禁用）
- 菜谱管理（搜索、状态筛选、上架/下架）
- 分类管理（增删改查）
- 评论管理（搜索、删除）
- 操作日志查看

### 其他
- 图片上传（封面图、步骤图、头像，最大 5MB）
- 静态资源服务（预置图片 + 上传图片）
- 全局操作日志（AOP 切面自动记录）
- 全局异常处理
- CORS 跨域支持

## API 测试

```bash
# 运行全部 77 个接口测试（需先启动服务并执行 seed.py）
pip install requests
python backend/test_api.py
```

覆盖模块：认证、分类、菜谱、评论、收藏、用户、管理后台、文件上传、边界测试。

## 项目结构

```
├── backend/                    # Spring Boot 后端
│   ├── images/                 # 预置菜谱封面图片
│   ├── seed.py                 # 数据初始化脚本
│   ├── test_api.py             # API 接口测试（77个用例）
│   ├── src/main/java/com/recipe/
│   │   ├── annotation/         # @OperLog 操作日志注解
│   │   ├── aspect/             # AOP 切面（日志记录）
│   │   ├── common/             # Result / PageResult / BusinessException
│   │   ├── config/             # Web / MyBatis / 静态资源 / 异常处理
│   │   ├── controller/         # 8 个 Controller
│   │   ├── dto/                # 数据传输对象
│   │   ├── entity/             # 9 个实体类
│   │   ├── interceptor/        # JWT 认证拦截器
│   │   ├── mapper/             # MyBatis Mapper
│   │   ├── service/            # 7 个 Service
│   │   └── util/               # JWT / UserContext 工具
│   └── src/main/resources/
│       ├── application.yml
│       └── schema.sql
├── frontend-user/              # Vue 3 用户端
│   └── src/
│       ├── api/                # Axios API 封装
│       ├── components/         # RecipeCard 组件
│       ├── router/             # 路由配置
│       ├── stores/             # Pinia 状态管理
│       ├── styles/             # 全局样式
│       └── views/              # 11 个页面
├── frontend-admin/             # Vue 3 管理后台
│   └── src/
│       ├── api/
│       ├── router/
│       ├── stores/
│       ├── styles/
│       └── views/              # 8 个页面
├── docker-compose.yml
└── docs/project_design.md
```

## 本地开发

```bash
# 1. 启动 MySQL，执行 schema.sql 初始化

# 2. 后端
cd backend
mvn spring-boot:run

# 3. 用户端
cd frontend-user
npm install && npm run dev

# 4. 管理后台
cd frontend-admin
npm install && npm run dev
```
