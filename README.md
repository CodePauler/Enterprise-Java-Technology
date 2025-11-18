# 商品展示系统

一个简单的前后端分离的商品展示网站，使用Spring Boot + Vue3实现。

## 技术栈

### 后端
- Spring Boot 3.1.5
- MyBatis 3.0.2
- MySQL 8.0
- JDK 17
- Maven

### 前端
- Vue 3
- Vue Router 4
- Axios
- Vite

## 功能特性

- ✅ 用户注册
- ✅ 用户登录
- ✅ 登录校验（Session）
- ✅ 商品列表展示
- ✅ 退出登录

## 项目结构

```
LoginCheck/
├── backend/                    # 后端Spring Boot项目
│   ├── src/
│   │   └── main/
│   │       ├── java/com/example/
│   │       │   ├── Application.java
│   │       │   ├── controller/
│   │       │   │   ├── UserController.java
│   │       │   │   └── ProductController.java
│   │       │   ├── service/
│   │       │   │   ├── UserService.java
│   │       │   │   └── ProductService.java
│   │       │   ├── mapper/
│   │       │   │   ├── UserMapper.java
│   │       │   │   └── ProductMapper.java
│   │       │   ├── entity/
│   │       │   │   ├── User.java
│   │       │   │   └── Product.java
│   │       │   └── common/
│   │       │       └── Result.java
│   │       └── resources/
│   │           └── application.yml
│   └── pom.xml
├── frontend/                   # 前端Vue项目
│   ├── src/
│   │   ├── views/
│   │   │   ├── Login.vue
│   │   │   ├── Register.vue
│   │   │   └── Home.vue
│   │   ├── router/
│   │   │   └── index.js
│   │   ├── App.vue
│   │   └── main.js
│   ├── index.html
│   ├── vite.config.js
│   └── package.json
└── database/
    └── init.sql                # 数据库初始化脚本
```

## 数据库设计

### 用户表 (user)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 用户ID（主键，自增） |
| username | VARCHAR(50) | 用户名（唯一） |
| password | VARCHAR(100) | 密码 |

### 商品表 (product)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 商品ID（主键，自增） |
| name | VARCHAR(100) | 商品名称 |
| image_url | VARCHAR(500) | 图片地址 |
| create_time | DATETIME | 创建时间 |

## 安装运行

### 1. 准备环境
- JDK 17
- Maven 3.6+
- Node.js 16+
- MySQL 8.0

### 2. 创建数据库
```bash
# 登录MySQL
mysql -u root -p

# 执行初始化脚本
source database/init.sql
```

或者直接复制 `database/init.sql` 中的SQL语句到MySQL客户端执行。

### 3. 配置数据库连接
修改 `backend/src/main/resources/application.yml` 中的数据库配置：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/product_db?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: 你的密码
```

### 4. 启动后端
```bash
cd backend
mvn clean install
mvn spring-boot:run
```

后端将在 http://localhost:8080 启动

### 5. 启动前端
```bash
cd frontend
npm install
npm run dev
```

前端将在 http://localhost:5173 启动

### 6. 访问系统
打开浏览器访问：http://localhost:5173

## API接口

### 用户相关
- `POST /api/user/register` - 用户注册
- `POST /api/user/login` - 用户登录
- `POST /api/user/logout` - 退出登录
- `GET /api/user/check` - 检查登录状态

### 商品相关
- `GET /api/product/list` - 获取商品列表（需要登录）

## 使用说明

1. 首次访问会自动跳转到登录页面
2. 点击"去注册"进行用户注册
3. 注册成功后会自动跳转到登录页面
4. 登录成功后进入商品展示主页
5. 主页显示所有商品列表
6. 点击"退出登录"按钮退出系统

## 注意事项

- 密码为明文存储，仅用于演示，生产环境请使用加密
- Session存储在内存中，服务重启后需要重新登录
- 跨域已配置，前端端口为5173
- 图片使用占位图，可替换为实际图片URL

## 开发说明

### 后端MVC分层
- **Controller层**：处理HTTP请求，返回响应
- **Service层**：业务逻辑处理
- **Mapper层**：数据库操作（MyBatis）

### 前端路由守卫
使用Vue Router的beforeEach守卫检查登录状态，未登录用户访问受保护页面会自动跳转到登录页。

### Session管理
- 登录成功后将用户信息存入Session
- 访问受保护接口时检查Session
- 退出登录时清除Session

## 测试账号

数据库初始化后没有默认用户，请先注册账号。

系统已初始化5个测试商品：
- iPhone 15 Pro
- MacBook Pro
- iPad Air
- AirPods Pro
- Apple Watch
