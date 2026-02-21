# 菜谱网站系统设计文档

## 1. 系统架构

```mermaid
flowchart TD
    subgraph 用户端
        A[Vue3 用户前端] --> |HTTP/REST| B[Nginx 8081]
    end
    
    subgraph 管理端
        C[Vue3 管理后台] --> |HTTP/REST| D[Nginx 8082]
    end
    
    subgraph 后端服务
        B --> E[Spring Boot API]
        D --> E
        E --> F[MySQL 8.0]
        E --> G[Redis Cache]
    end
    
    subgraph 安全层
        E --> H[JWT认证]
        E --> I[权限控制]
    end
```

## 2. ER 图

```mermaid
erDiagram
    USER ||--o{ RECIPE : creates
    USER ||--o{ FAVORITE : has
    USER ||--o{ COMMENT : writes
    USER ||--o{ FOLLOW : follows
    
    RECIPE ||--o{ RECIPE_STEP : contains
    RECIPE ||--o{ RECIPE_INGREDIENT : has
    RECIPE ||--o{ FAVORITE : collected
    RECIPE ||--o{ COMMENT : receives
    RECIPE }o--|| CATEGORY : belongs
    
    USER {
        bigint id PK
        varchar username
        varchar password
        varchar nickname
        varchar avatar
        varchar email
        varchar phone
        tinyint role
        tinyint status
        datetime created_at
    }
    
    CATEGORY {
        bigint id PK
        varchar name
        varchar icon
        int sort_order
        tinyint status
    }
    
    RECIPE {
        bigint id PK
        bigint user_id FK
        bigint category_id FK
        varchar title
        varchar cover_image
        text description
        varchar difficulty
        int cook_time
        int view_count
        int favorite_count
        tinyint status
        datetime created_at
    }
    
    RECIPE_STEP {
        bigint id PK
        bigint recipe_id FK
        int step_number
        text description
        varchar image
    }
    
    RECIPE_INGREDIENT {
        bigint id PK
        bigint recipe_id FK
        varchar name
        varchar amount
    }
    
    FAVORITE {
        bigint id PK
        bigint user_id FK
        bigint recipe_id FK
        datetime created_at
    }
    
    COMMENT {
        bigint id PK
        bigint user_id FK
        bigint recipe_id FK
        text content
        varchar image
        datetime created_at
    }
    
    FOLLOW {
        bigint id PK
        bigint follower_id FK
        bigint following_id FK
        datetime created_at
    }
    
    OPERATION_LOG {
        bigint id PK
        bigint user_id FK
        varchar module
        varchar action
        text params
        varchar ip
        datetime created_at
    }
```

## 3. 接口清单

### 3.1 认证模块 (AuthController)
| 方法 | 路径 | 描述 |
|------|------|------|
| POST | /api/auth/register | 用户注册 |
| POST | /api/auth/login | 用户登录 |
| POST | /api/auth/admin/login | 管理员登录 |
| GET | /api/auth/info | 获取当前用户信息 |

### 3.2 用户模块 (UserController)
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /api/user/profile/{id} | 获取用户主页 |
| PUT | /api/user/profile | 更新个人资料 |
| POST | /api/user/follow/{id} | 关注用户 |
| DELETE | /api/user/follow/{id} | 取消关注 |
| GET | /api/user/followers | 获取粉丝列表 |
| GET | /api/user/following | 获取关注列表 |

### 3.3 菜谱模块 (RecipeController)
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /api/recipe/list | 菜谱列表(分页) |
| GET | /api/recipe/{id} | 菜谱详情 |
| POST | /api/recipe | 创建菜谱 |
| PUT | /api/recipe/{id} | 更新菜谱 |
| DELETE | /api/recipe/{id} | 删除菜谱 |
| GET | /api/recipe/search | 搜索菜谱 |
| GET | /api/recipe/hot | 热门菜谱 |
| GET | /api/recipe/user/{userId} | 用户的菜谱 |

### 3.4 分类模块 (CategoryController)
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /api/category/list | 分类列表 |
| GET | /api/category/{id}/recipes | 分类下的菜谱 |

### 3.5 收藏模块 (FavoriteController)
| 方法 | 路径 | 描述 |
|------|------|------|
| POST | /api/favorite/{recipeId} | 收藏菜谱 |
| DELETE | /api/favorite/{recipeId} | 取消收藏 |
| GET | /api/favorite/list | 我的收藏 |

### 3.6 评论模块 (CommentController)
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /api/comment/recipe/{recipeId} | 菜谱评论列表 |
| POST | /api/comment | 发表评论 |
| DELETE | /api/comment/{id} | 删除评论 |

### 3.7 管理后台接口 (AdminController)
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /api/admin/user/list | 用户管理列表 |
| PUT | /api/admin/user/{id}/status | 更新用户状态 |
| GET | /api/admin/recipe/list | 菜谱管理列表 |
| PUT | /api/admin/recipe/{id}/status | 审核菜谱 |
| GET | /api/admin/category/list | 分类管理 |
| POST | /api/admin/category | 添加分类 |
| PUT | /api/admin/category/{id} | 更新分类 |
| DELETE | /api/admin/category/{id} | 删除分类 |
| GET | /api/admin/log/list | 操作日志 |
| GET | /api/admin/stats | 统计数据 |

## 4. UI/UX 规范

### 4.1 色彩系统
- 主色调: #FF6B35 (温暖橙色，代表美食热情)
- 辅助色: #2E7D32 (绿色，代表健康食材)
- 背景色: #FFF8F0 (米白色，温馨感)
- 卡片背景: #FFFFFF
- 文字主色: #333333
- 文字次色: #666666
- 边框色: #E8E8E8

### 4.2 字体规范
- 标题字体: 18px, font-weight: 600
- 正文字体: 14px, font-weight: 400
- 辅助文字: 12px, font-weight: 400
- 行高: 1.6

### 4.3 间距规范
- 页面边距: 24px
- 卡片间距: 16px
- 元素内边距: 12px/16px
- 按钮内边距: 8px 16px

### 4.4 圆角规范
- 卡片圆角: 8px
- 按钮圆角: 4px
- 头像圆角: 50%
- 输入框圆角: 4px

### 4.5 阴影规范
- 卡片阴影: 0 2px 8px rgba(0,0,0,0.08)
- 悬浮阴影: 0 4px 16px rgba(0,0,0,0.12)
