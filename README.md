# 宠物领养系统

一个基于Spring Boot + Vue.js + MySQL的宠物领养管理系统，适合作为大学生毕业设计项目。

## 项目简介

本系统为流浪动物和宠物领养提供一个便民的在线平台，包含用户注册登录、宠物信息展示、领养申请、管理员审核等功能。

## 技术栈

### 后端
- **框架**: Spring Boot 2.7.14
- **数据库**: MySQL 8.0
- **ORM**: MyBatis Plus 3.5.3
- **认证**: 简单用户验证（明文密码）
- **构建工具**: Maven

### 前端
- **框架**: Vue.js 3.2
- **UI组件**: Element Plus 2.2
- **路由**: Vue Router 4.1
- **状态管理**: Pinia 2.0
- **HTTP客户端**: Axios 1.3
- **构建工具**: Vue CLI 5.0

## 功能特性

### 用户功能
- ✅ 用户注册和登录
- ✅ 浏览宠物信息
- ✅ 宠物搜索和筛选
- ✅ 查看宠物详情
- ❌ 提交领养申请（待实现）
- ❌ 个人信息管理（待实现）

### 管理员功能
- ❌ 管理员登录（待实现）
- ❌ 宠物信息管理（待实现）
- ❌ 领养申请审核（待实现）
- ❌ 用户管理（待实现）

## 数据库设计

### 主要表结构
- `users` - 用户表
- `pets` - 宠物信息表
- `adoption_applications` - 领养申请表
- `admin_users` - 管理员表

## 安装和运行

### 环境要求
- Java 8+
- Node.js 14+
- MySQL 8.0
- Maven 3.6+

### 后端启动

1. 确保MySQL服务运行，创建数据库：
```sql
-- 运行 database/pet_adoption.sql 文件
mysql -u root -p123456 < database/pet_adoption.sql
```

2. 进入后端目录并启动：
```bash
cd backend
mvn spring-boot:run
```

后端服务将在 http://localhost:8080 启动

### 前端启动

1. 安装依赖：
```bash
cd frontend
npm install
```

2. 启动开发服务器：
```bash
npm run serve
```

前端应用将在 http://localhost:8081 启动

## 项目结构

```
pet-adoption-system/
├── backend/                 # Spring Boot后端
│   ├── src/main/java/
│   │   └── com/petadoption/
│   │       ├── controller/  # 控制器层
│   │       ├── entity/      # 实体类
│   │       ├── mapper/      # 数据访问层
│   │       ├── service/     # 业务逻辑层
│   │       └── common/      # 公共类
│   ├── src/main/resources/
│   │   ├── application.yml  # 配置文件
│   │   └── mapper/         # MyBatis映射文件
│   └── pom.xml             # Maven配置
├── frontend/               # Vue.js前端
│   ├── public/            # 静态文件
│   ├── src/
│   │   ├── components/    # 组件
│   │   ├── views/         # 页面
│   │   ├── router/        # 路由配置
│   │   └── main.js        # 入口文件
│   └── package.json       # npm配置
├── database/              # 数据库脚本
│   └── pet_adoption.sql   # 建表和测试数据
└── README.md              # 项目说明
```

## API接口

### 用户相关
- `POST /api/users/register` - 用户注册
- `POST /api/users/login` - 用户登录
- `GET /api/users/{id}` - 获取用户信息
- `PUT /api/users/{id}` - 更新用户信息

### 宠物相关
- `GET /api/pets/list` - 获取宠物列表（支持分页和筛选）
- `GET /api/pets/{id}` - 获取宠物详情
- `POST /api/pets` - 发布宠物信息
- `PUT /api/pets/{id}` - 更新宠物信息
- `DELETE /api/pets/{id}` - 删除宠物信息

## 默认账户

**注意：本系统使用明文密码存储，适合学习和开发环境使用**

### 管理员账户
- 用户名: `admin`
- 密码: `123456`

### 测试用户
- 用户名: `user1` / `user2`
- 密码: `123456`

## 开发计划

- [x] 数据库设计和建表
- [x] 后端基础框架搭建
- [x] 前端基础框架搭建
- [x] 用户注册登录功能
- [x] 宠物信息展示功能
- [ ] 领养申请功能
- [ ] 管理员后台功能
- [ ] 文件上传功能
- [ ] 数据统计和报表
- [ ] 系统优化和测试

## 贡献指南

1. Fork 项目
2. 创建功能分支
3. 提交更改
4. 推送到分支
5. 创建 Pull Request

## 许可证

本项目仅供学习和教育目的使用。

## 联系方式

如有问题，请联系：
- 邮箱: example@email.com
- QQ群: 123456789
