# 校园失物招领系统 Campus Lost & Found

校园失物招领系统是一个面向校园场景的失物与招领信息发布、认领、审核管理全流程平台。系统采用前后端分离架构，后端基于 Spring Boot + MyBatis + MySQL 8.0，前端基于 Vue 3 + Vue Router + Pinia + Axios，支持管理员对认领申请进行审核、系统自动过期处理等核心功能。

---

## 目录结构

```
e:\WebLab\bighomework\
├── mybackend/                  # 后端 Spring Boot 项目
│   ├── src/main/java/com/example/mybackend/
│   │   ├── controller/        # 控制器层
│   │   ├── service/            # 服务接口
│   │   ├── service/impl/      # 服务实现
│   │   ├── mapper/             # MyBatis Mapper 接口
│   │   ├── entity/             # 实体类
│   │   ├── common/             # 通用类（Result、PageParam 等）
│   │   ├── config/             # 配置类
│   │   ├── exception/          # 异常处理
│   │   └── util/               # 工具类（JWT 等）
│   ├── src/main/resources/
│   │   ├── mapper/             # MyBatis XML 映射文件（手写 SQL）
│   │   └── application.properties
│   └── pom.xml
│
└── myfront/                    # 前端 Vue 3 项目
    └── src/
        ├── api/                # API 接口封装（auth、item、claim、category、notice）
        ├── components/          # 公共组件（AppShell）
        ├── router/             # 路由配置及守卫
        ├── stores/             # Pinia 状态管理（user store）
        ├── types/              # TypeScript 类型定义
        ├── utils/              # 工具函数（request、message）
        ├── views/              # 页面视图
        └── App.vue
```

---

## 系统需求

### 用户角色

系统定义两类用户角色，通过 `sys_user.role` 字段区分：

| 角色值 | 身份 | 说明 |
|--------|------|------|
| `0` | 普通用户 | 可浏览物品、发布信息、提交认领申请、查看个人通知 |
| `1` | 管理员 | 可审核认领申请、管理物品分类、处理逾期物品 |

### 业务流程

```
┌─────────────────────────────────────────────────────────────┐
│                        普通用户                             │
│  浏览大厅 ──▶ 发布物品 ──▶ 他人认领 ──▶ 收到通知 ──▶ 完成交接   │
│  浏览大厅 ──▶ 认领他人物品 ──▶ 等待审核 ──▶ 收到通知            │
└─────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────┐
│                        管理员                                │
│  后台审核 ──▶ 通过/驳回认领申请 ──▶ 系统自动发送通知           │
│  后台管理 ──▶ 新增/编辑/删除物品分类                          │
│  后台查看 ──▶ 逾期未认领物品（>30天）                         │
└─────────────────────────────────────────────────────────────┘
```

### 功能模块

| 模块 | 功能 | 路径 |
|------|------|------|
| 认证 | 登录、注册 | `/api/auth/*` |
| 物品管理 | 浏览、发布、修改、删除、筛选、详情 | `/api/items/*` |
| 认领管理 | 提交申请、我的认领、认领审核（通过/驳回） | `/api/claims/*` |
| 通知管理 | 通知列表、标记已读 | `/api/notices/*` |
| 分类管理 | 分类列表、新增、编辑、删除（管理员） | `/api/categories/*` |

---

## 数据库设计

### 环境配置

```properties
# application.properties
spring.datasource.url=jdbc:mysql://127.0.0.1:3306/campus_lost_found?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai
spring.datasource.username=root
spring.datasource.password=123456
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

server.port=9090
```

> 数据库名：`campus_lost_found`，需提前创建。系统启动时由 `DataInitializer` 自动初始化表结构和演示数据。

### 数据表

#### sys_user（用户表）

| 字段 | 类型 | 说明 |
|------|------|------|
| `id` | BIGINT PK AUTO_INCREMENT | 用户ID |
| `username` | VARCHAR(50) UNIQUE | 用户名（登录账号） |
| `real_name` | VARCHAR(50) | 真实姓名 |
| `password` | VARCHAR(255) | 密码（MD5 + 盐值加密） |
| `phone` | VARCHAR(20) | 联系电话 |
| `role` | INT | 角色：0=普通用户，1=管理员 |
| `create_time` | DATETIME | 创建时间 |
| `update_time` | DATETIME | 更新时间 |

#### item_category（物品分类表）

| 字段 | 类型 | 说明 |
|------|------|------|
| `id` | BIGINT PK AUTO_INCREMENT | 分类ID |
| `category_name` | VARCHAR(100) | 分类名称 |
| `sort_order` | INT | 排序权重 |
| `create_time` | DATETIME | 创建时间 |

系统预置 6 个分类：电子产品、证件卡片、书籍资料、日常生活、贵重物品、其他。

#### lost_found_item（失物招领物品表）

| 字段 | 类型 | 说明 |
|------|------|------|
| `id` | BIGINT PK AUTO_INCREMENT | 物品ID |
| `user_id` | BIGINT FK | 发布人ID |
| `category_id` | BIGINT FK | 分类ID |
| `title` | VARCHAR(200) | 物品标题 |
| `description` | TEXT | 物品描述 |
| `location` | VARCHAR(255) | 拾取/丢失地点 |
| `image_path` | VARCHAR(500) | 图片路径（预留） |
| `type` | INT | 0=寻物，1=招领 |
| `status` | INT | 0=待认领，1=已认领，2=已过期 |
| `publish_time` | DATETIME | 发布时间 |

#### claim_record（认领记录表）

| 字段 | 类型 | 说明 |
|------|------|------|
| `id` | BIGINT PK AUTO_INCREMENT | 记录ID |
| `item_id` | BIGINT FK | 物品ID |
| `claimant_id` | BIGINT FK | 认领人ID |
| `proof` | TEXT | 认领证明材料 |
| `status` | INT | 0=待审核，1=已通过，2=已驳回 |
| `apply_time` | DATETIME | 申请时间 |
| `audit_time` | DATETIME | 审核时间 |

#### sys_notice（系统通知表）

| 字段 | 类型 | 说明 |
|------|------|------|
| `id` | BIGINT PK AUTO_INCREMENT | 通知ID |
| `receiver_id` | BIGINT FK | 接收人ID |
| `title` | VARCHAR(200) | 通知标题 |
| `content` | TEXT | 通知内容 |
| `is_read` | INT | 0=未读，1=已读 |
| `claim_record_id` | BIGINT | 关联的认领记录ID（可选） |
| `create_time` | DATETIME | 创建时间 |

### ER 关系图

```
sys_user ───┬─── 1:N ──── lost_found_item ──── 1:N ──── claim_record
            │                                      │
            │                                      └─── N:1 ──── sys_user（claimant）
            │
            ├─── 1:N ──── claim_record（publisher）
            │
            └─── 1:N ──── sys_notice

item_category ──── 1:N ──── lost_found_item
```

---

## 接口设计

### 统一响应格式

所有接口统一返回 `Result<T>` 包装：

```json
{
  "code": 200,
  "message": "success",
  "data": { ... },
  "timestamp": 1718900000000
}
```

| code | 说明 |
|------|------|
| 200 | 成功 |
| 400 | 请求参数不合法 |
| 401 | 未登录或登录已过期 |
| 403 | 权限不足 |
| 404 | 资源不存在 |
| 500 | 业务处理失败 / 系统异常 |

分页查询统一返回 `PageResult<T>`：

```json
{
  "list": [...],
  "total": 42,
  "pageNum": 1,
  "pageSize": 10,
  "pages": 5
}
```

### 认证接口

#### POST /api/auth/login

登录，接口无需鉴权。

**请求：**
```json
{ "username": "admin", "password": "123456" }
```

**响应：**
```json
{
  "code": 200,
  "data": {
    "token": "eyJhbGciOiJIUzM4NCJ9...",
    "user": { "id": 1, "username": "admin", "realName": "系统管理员", "role": 1 }
  }
}
```

#### POST /api/auth/register

注册，接口无需鉴权。

**请求：**
```json
{ "username": "zhangsan", "realName": "张三", "password": "123456", "phone": "13800138000" }
```

### 物品接口

#### GET /api/items

分页查询物品列表，**无需鉴权**（允许游客匿名浏览）。

**Query 参数：**

| 参数 | 类型 | 说明 |
|------|------|------|
| `title` | String | 标题关键字（模糊） |
| `type` | Integer | 0=寻物，1=招领 |
| `status` | Integer | 0=待认领，1=已认领，2=已过期 |
| `categoryId` | Long | 分类ID |
| `location` | String | 地点关键字（模糊） |
| `pageNum` | Integer | 页码（默认1） |
| `pageSize` | Integer | 每页条数（默认10，最大50） |

#### GET /api/items/{id}

物品详情，通过联表查询返回发布人信息和认领数量。

#### POST /api/items

发布物品，需登录。自动设置发布人和初始状态为"待认领"。

#### PUT /api/items/{id}

修改物品，需登录。业务规则：
- 仅发布人或管理员可修改
- 已认领（status=1）的物品不允许修改

#### DELETE /api/items/{id}

删除物品，需登录。业务规则同上。

#### GET /api/items/expired

查询发布超过指定天数仍未被认领的物品列表（默认30天），供管理员后台查看。

#### GET /api/items/recommend

获取推荐物品（当前实现为待认领物品列表），需登录。

### 认领接口

#### POST /api/claims

提交认领申请，需登录。

**请求：**
```json
{ "itemId": 1, "proof": "这是我的学生证照片" }
```

业务规则：
- 物品状态必须为"待认领"
- 不能认领自己发布的物品
- 同一物品不能重复提交认领申请

#### GET /api/claims/my

分页查询当前用户的认领记录列表，需登录。

#### GET /api/claims/pending

分页查询所有待审核认领申请，仅管理员可用，返回申请人、物品、证明材料等信息。

#### GET /api/claims/item/{itemId}

分页查询指定物品的所有认领申请记录。

#### PUT /api/claims/{id}/approve

管理员**通过**认领申请：
1. 将认领记录状态改为"已通过"
2. 将物品状态改为"已认领"
3. 给认领人发送通过通知（含发布者联系方式）
4. 给物品发布者发送"物品已被认领"通知

#### PUT /api/claims/{id}/reject

管理员**驳回**认领申请：
1. 将认领记录状态改为"已驳回"
2. 给认领人发送驳回通知（可附带驳回原因）

### 通知接口

#### GET /api/notices/me

分页查询当前用户的通知列表，需登录。返回通知标题、内容、已读状态、关联认领记录信息。

#### PUT /api/notices/{id}/read

将指定通知标记为已读。

### 分类接口

#### GET /api/categories

获取所有分类列表，**无需鉴权**（允许匿名访问）。

#### POST /api/categories

新增分类，**仅管理员**。

#### PUT /api/categories/{id}

编辑分类，**仅管理员**。

#### DELETE /api/categories/{id}

删除分类，**仅管理员**。

---

## 核心业务逻辑

### JWT 认证流程

```
用户登录 ──▶ 后端验证用户名密码 ──▶ JwtUtil.generateToken() 生成 JWT
       ──▶ 前端存储 token 至 localStorage ──▶ 后续请求通过 Authorization: Bearer {token} 携带
       ──▶ SecurityInterceptorConfig 拦截所有 /api/** 请求
              ├── 提取 token，验证是否过期
              ├── 从 token 中解析 userId/username/role
              └── 注入 HttpServletRequest attributes，供 Controller 获取
```

**JWT 配置（application.properties）：**

```properties
jwt.secret=campusLostFoundSecretKey2026ChangeMeBeforeProductionUseWithLongerRandomString
jwt.expire-minutes=720    # 12小时
jwt.header=Authorization
jwt.token-prefix=Bearer
```

### 认领审核业务

认领审核是系统的核心业务，涉及多表联动：

```
审核通过（approve）：
┌────────────────────────────┐
│  1. 更新 claim_record.status = 1    │
│  2. 更新 lost_found_item.status = 1 │  ← 物品标记为已认领
│  3. 插入通知（认领人）← 包含发布者联系方式  │
│  4. 插入通知（发布者）← 告知有人认领     │
└────────────────────────────┘

审核驳回（reject）：
┌────────────────────────────┐
│  1. 更新 claim_record.status = 2    │
│  2. 插入通知（认领人）← 可带驳回原因     │
└────────────────────────────┘
```

### 定时任务：物品过期处理

每天凌晨 2 点（`@Scheduled(cron = "0 0 2 * * ?")`），`ItemExpiryJob` 扫描所有发布超过 30 天且状态仍为"待认领"的物品，自动将状态标记为"已过期"，从大厅列表中移除。

### 数据初始化

`DataInitializer` 在应用启动时检查数据库状态，仅在数据为空时初始化：

1. **管理员账号**：`admin / 123456`（role=1）
2. **6 个物品分类**：电子产品、证件卡片、书籍资料、日常生活、贵重物品、其他
3. **6 条演示物品数据**：由管理员发布，涵盖不同类型和分类

---

## 系统设计

### MVC 分层架构

```
┌─────────────────────────────────────────────────┐
│                   Controller 层                  │  ← 接收请求、参数校验、调用 Service
│  AuthController / LostFoundItemController        │
│  ClaimRecordController / SysNoticeController     │
│  ItemCategoryController                          │
└─────────────────────┬───────────────────────────┘
                      │
┌─────────────────────▼───────────────────────────┐
│                   Service 层                     │  ← 业务逻辑、事务控制、权限判断
│  SysUserService / LostFoundItemService           │
│  ClaimRecordService / SysNoticeService           │
│  ItemCategoryService                             │
└─────────────────────┬───────────────────────────┘
                      │
┌─────────────────────▼───────────────────────────┐
│                  Mapper 层                       │  ← 数据访问，全部手写 XML SQL
│  SysUserMapper / LostFoundItemMapper             │
│  ClaimRecordMapper / SysNoticeMapper             │
│  ItemCategoryMapper                              │
└─────────────────────────────────────────────────┘
```

### MyBatis XML 手写 SQL

所有 Mapper 均使用 **MyBatis XML** 手写 SQL，不使用 MyBatis-Plus，不使用注解 SQL。

**联表查询示例**（`LostFoundItemMapper.xml` selectById）：

```xml
<select id="selectById" resultType="com.example.mybackend.entity.LostFoundItem">
    select lf.id, lf.user_id, lf.category_id, lf.title,
           lf.description, lf.location, lf.image_path,
           lf.type, lf.status, lf.publish_time,
           c.category_name,
           u.real_name as publisherName,
           u.phone as publisherPhone,
           (select count(1) from claim_record cr where cr.item_id = lf.id) as claimCount
    from lost_found_item lf
             left join item_category c on c.id = lf.category_id
             left join sys_user u on u.id = lf.user_id
    where lf.id = #{id}
    limit 1
</select>
```

**动态条件查询**（`ClaimRecordMapper.xml` selectPage）：

```xml
<select id="selectPage" resultType="com.example.mybackend.entity.ClaimRecord">
    select cr.id, cr.item_id, cr.claimant_id, cr.proof, cr.status,
           cr.apply_time, cr.audit_time,
           li.title as itemTitle,
           cu.real_name as claimantName,
           pu.real_name as publisherName,
           pu.phone as publisherPhone
    from claim_record cr
             left join lost_found_item li on li.id = cr.item_id
             left join sys_user cu on cu.id = cr.claimant_id
             left join sys_user pu on pu.id = li.user_id
    <where>
        <if test="record.itemId != null">and cr.item_id = #{record.itemId}</if>
        <if test="record.claimantId != null">and cr.claimant_id = #{record.claimantId}</if>
        <if test="record.status != null">and cr.status = #{record.status}</if>
    </where>
    order by cr.apply_time desc
    limit #{page.offset}, #{page.pageSize}
</select>
```

### 全局异常处理

`GlobalExceptionHandler` 统一捕获并处理所有异常：

| 异常类型 | 处理方式 |
|----------|----------|
| `BusinessException` | 业务异常，返回 code + message |
| `MethodArgumentNotValidException` | 参数校验失败，合并所有字段错误信息 |
| `TooManyResultsException` | MyBatis 结果过多 |
| `BindingException` | MyBatis 绑定异常 |
| `Exception` | 其他系统异常 |

### 跨域配置

`WebConfig` 通过 CORS Filter 配置跨域：

```java
config.setAllowedOrigins(List.of("*"));       // 允许所有来源（开发环境）
config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
config.setAllowedHeaders(List.of("*"));
```

### API 文档

集成 Knife4j（`knife4j-openapi3-ui`），启动后访问 `http://localhost:9090/doc.html` 可查看交互式 API 文档。

---

## 前端架构

### 技术栈

| 技术 | 版本 | 用途 |
|------|------|------|
| Vue 3 | 3.5.32 | 渐进式前端框架 |
| Vue Router | 5.0.4 | 前端路由管理 |
| Pinia | 3.0.4 | 状态管理（user store） |
| Axios | 1.9.0 | HTTP 请求库 |
| TypeScript | ~6.0 | 类型安全 |
| Vite | 8.0.8 | 构建工具 |

### 路由与权限控制

```typescript
// router/index.ts — beforeEach 守卫
if (to.meta.guest && userStore.isLoggedIn) return '/home'    // 已登录用户访问登录页 → 首页
if (to.meta.auth && !userStore.isLoggedIn) return '/login'  // 未登录访问受控页 → 登录
if (to.meta.role === 1 && userStore.userInfo?.role !== 1)   // 非管理员访问后台 → 首页
```

**页面路由：**

| 路径 | 页面 | 鉴权 | 角色 |
|------|------|------|------|
| `/login` | 登录页 | guest | — |
| `/register` | 注册页 | guest | — |
| `/home` | 大厅（物品列表） | auth | 全部 |
| `/items/:id` | 物品详情 | auth | 全部 |
| `/publish` | 发布信息 | auth | 全部 |
| `/my-claims` | 我的认领 | auth | 全部 |
| `/my-notices` | 我的通知 | auth | 全部 |
| `/admin` | 管理后台 | auth | 管理员 |
| `/admin/categories` | 分类管理 | auth | 管理员 |

### Axios 拦截器

**请求拦截器**：从 Pinia userStore 读取 token，注入 `Authorization: Bearer {token}`。

**响应拦截器**：
- code !== 200 → 调用 `showMessage()` 提示错误，401 → 清除 token 并跳转登录页
- 网络错误 → 提示"网络异常，请稍后重试"

### 状态管理（Pinia）

`userStore` 管理用户登录状态：

```typescript
state: { token: localStorage, userInfo: localStorage }
getters: isAdmin（role === 1）, isLoggedIn（Boolean(token)）
actions: login(), register(), clearToken()
```

### 页面概览

| 页面 | 功能 |
|------|------|
| `LoginView.vue` | 登录表单 |
| `RegisterView.vue` | 注册表单 |
| `HomeView.vue` | 大厅：多维筛选（状态/类型/分类）+ 分页物品列表 |
| `ItemDetailView.vue` | 物品详情 + 认领申请表单 |
| `ItemPublishView.vue` | 发布/编辑物品表单 |
| `MyClaimsView.vue` | 我的认领记录列表 |
| `MyNoticesView.vue` | 通知列表 + 标记已读 |
| `AdminDashboardView.vue` | 管理后台：待审核申请 + 逾期物品 + 审核通过/驳回 |
| `AdminCategoriesView.vue` | 分类管理：增删改 |

---

## 项目启动

### 环境要求

- JDK 17+
- Node.js 20+
- MySQL 8.0+
- Maven 3.8+

### 后端启动

```bash
# 1. 创建数据库
mysql -u root -p -e "CREATE DATABASE campus_lost_found;"

# 2. 修改 application.properties 中的数据库密码（如需）

# 3. 启动后端（Spring Boot 自动建表 + 初始化数据）
cd mybackend
mvn spring-boot:run
```

### 前端启动

```bash
cd myfront
npm install
npm run dev
```

前端默认运行在 `http://localhost:5173`，通过 Vite 代理转发请求到后端 `http://localhost:9090`。

### 登录账号

| 账号 | 密码 | 角色 |
|------|------|------|
| `admin` | `123456` | 管理员 |
| 其他用户 | 注册后自行登录 | 普通用户 |

---

## 技术亮点

1. **严格 MVC 分层**：Controller → Service → Mapper，职责清晰，无跨层直接调用
2. **纯手写 MyBatis XML**：所有复杂查询（联表、分页、动态条件）均手写 XML，无 MP 依赖
3. **JWT 无状态认证**：拦截器统一鉴权，支持 token 过期自动跳转登录页
4. **事务一致性**：认领审核使用 `@Transactional`，审核通过/驳回 + 通知发送在同一事务内
5. **定时任务**：每日凌晨自动处理逾期物品，无需人工干预
6. **全局异常统一处理**：所有接口异常均被 `GlobalExceptionHandler` 捕获，返回规范化错误信息
7. **前端 Composition API**：全项目使用 Vue 3 `<script setup>` 语法，Pinia 状态管理，TypeScript 类型保障
8. **路由守卫三层控制**：游客访问控制 + 登录状态控制 + 角色权限控制
