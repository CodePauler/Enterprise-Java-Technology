# 商品展示系统 - 前后端API对接关系

## 1. API接口总览

### 1.1 接口列表

| 接口路径 | HTTP方法 | 功能 | 需要登录 |
|---------|---------|------|---------|
| `/api/user/register` | POST | 用户注册 | 否 |
| `/api/user/login` | POST | 用户登录 | 否 |
| `/api/user/logout` | POST | 退出登录 | 是 |
| `/api/user/check` | GET | 检查登录状态 | 否 |
| `/api/product/list` | GET | 获取商品列表 | 是 |

### 1.2 接口调用关系图

```
┌─────────────────────────────────────────────────────────────┐
│                        前端页面                              │
└─────────────────────────────────────────────────────────────┘
      │           │           │           │           │
      │Register   │Login      │Home       │Home       │router
      │.vue       │.vue       │.vue       │.vue       │/index.js
      │           │           │           │           │
      ▼           ▼           ▼           ▼           ▼
┌─────────┐ ┌─────────┐ ┌─────────┐ ┌─────────┐ ┌─────────┐
│  POST   │ │  POST   │ │  POST   │ │  GET    │ │  GET    │
│ register│ │  login  │ │ logout  │ │ product │ │  check  │
│         │ │         │ │         │ │  /list  │ │         │
└────┬────┘ └────┬────┘ └────┬────┘ └────┬────┘ └────┬────┘
     │           │           │           │           │
     │           │           │           │           │
     └───────────┴───────────┴───────────┴───────────┘
                            │
                 ┌──────────┴──────────┐
                 │   Vite Proxy代理     │
                 │   /api → :8080      │
                 └──────────┬──────────┘
                            │
     ┌──────────────────────┴──────────────────────┐
     │                                              │
     │           Spring Boot后端 :8080              │
     │                                              │
     │  ┌──────────────────────────────────────┐  │
     │  │         @RestController               │  │
     │  │  ┌──────────────┐  ┌───────────────┐ │  │
     │  │  │UserController│  │ProductController│ │  │
     │  │  └──────────────┘  └───────────────┘ │  │
     │  └──────────────────────────────────────┘  │
     │                    ▼                        │
     │  ┌──────────────────────────────────────┐  │
     │  │            @Service                   │  │
     │  │  ┌──────────────┐  ┌───────────────┐ │  │
     │  │  │ UserService  │  │ProductService │ │  │
     │  │  └──────────────┘  └───────────────┘ │  │
     │  └──────────────────────────────────────┘  │
     │                    ▼                        │
     │  ┌──────────────────────────────────────┐  │
     │  │            @Mapper                    │  │
     │  │  ┌──────────────┐  ┌───────────────┐ │  │
     │  │  │  UserMapper  │  │ProductMapper  │ │  │
     │  │  └──────────────┘  └───────────────┘ │  │
     │  └──────────────────────────────────────┘  │
     └───────────────────┬──────────────────────────┘
                         │
                         ▼
              ┌──────────────────┐
              │  MySQL Database  │
              │   product_db     │
              └──────────────────┘
```

## 2. 用户注册API对接

### 2.1 前端请求实现

**Register.vue - handleRegister方法**：
```javascript
async handleRegister() {
  this.errorMsg = ''
  this.successMsg = ''
  
  // 1. 前端验证
  if (this.password !== this.confirmPassword) {
    this.errorMsg = '两次密码输入不一致'
    return
  }
  
  try {
    // 2. 发送POST请求
    const response = await axios.post('/api/user/register', {
      username: this.username,
      password: this.password
    })
    
    // 3. 处理响应
    if (response.data.code === 200) {
      this.successMsg = '注册成功，3秒后跳转到登录页面'
      setTimeout(() => {
        this.$router.push('/login')
      }, 3000)
    } else {
      this.errorMsg = response.data.message
    }
  } catch (error) {
    this.errorMsg = '注册失败，请重试'
  }
}
```

**请求详情**：
```http
POST /api/user/register HTTP/1.1
Host: localhost:5173
Content-Type: application/json

{
  "username": "testuser",
  "password": "123456"
}
```

**Vite代理转发**：
```
前端请求: http://localhost:5173/api/user/register
    ↓ (Vite Proxy)
代理转发: http://localhost:8080/api/user/register
```

### 2.2 后端接口实现

**UserController.java - register方法**：
```java
@PostMapping("/register")
public Result<String> register(@RequestBody User user) {
    // 1. 参数校验
    if (user.getUsername() == null || user.getPassword() == null) {
        return Result.error("用户名和密码不能为空");
    }

    // 2. 调用Service层
    boolean success = userService.register(
        user.getUsername(), 
        user.getPassword()
    );
    
    // 3. 返回结果
    if (success) {
        return Result.success("注册成功");
    } else {
        return Result.error("用户名已存在");
    }
}
```

**响应数据**：
```http
HTTP/1.1 200 OK
Content-Type: application/json

{
  "code": 200,
  "message": "success",
  "data": "注册成功"
}
```

### 2.3 数据流转过程

```
┌──────────────────────────────────────────────────────────────┐
│ 前端 Register.vue                                             │
│                                                               │
│ data: {                                                       │
│   username: 'testuser',                                       │
│   password: '123456',                                         │
│   confirmPassword: '123456'                                   │
│ }                                                             │
└────────────────────────┬─────────────────────────────────────┘
                         │ 用户点击注册按钮
                         ▼
                  handleRegister()
                         │
                         │ 1. 前端验证
                         ├──> password === confirmPassword?
                         │
                         │ 2. 构造请求体
                         ▼
      ┌────────────────────────────────────┐
      │ Request Body (JSON)                │
      │ {                                  │
      │   "username": "testuser",          │
      │   "password": "123456"             │
      │ }                                  │
      └────────────┬───────────────────────┘
                   │ axios.post()
                   ▼
      ┌────────────────────────────────────┐
      │ HTTP POST Request                  │
      │ URL: /api/user/register            │
      │ Headers:                           │
      │   Content-Type: application/json   │
      │ Body: {"username":...,"password":..}│
      └────────────┬───────────────────────┘
                   │ Vite Proxy
                   ▼
      ┌────────────────────────────────────┐
      │ 转发到: http://localhost:8080      │
      │         /api/user/register         │
      └────────────┬───────────────────────┘
                   │
┌──────────────────┴─────────────────────────────────────────┐
│ 后端 UserController                                         │
│                                                             │
│ @PostMapping("/register")                                  │
│ public Result<String> register(@RequestBody User user) {   │
│                                                             │
│   // @RequestBody 自动将JSON转为User对象                    │
│   // user.getUsername() → "testuser"                       │
│   // user.getPassword() → "123456"                         │
│                                                             │
└────────────────────┬───────────────────────────────────────┘
                     │ 调用Service
                     ▼
┌─────────────────────────────────────────────────────────────┐
│ UserService.register("testuser", "123456")                  │
│                                                              │
│ 1. 检查用户名是否存在                                         │
│    User existUser = userMapper.findByUsername("testuser")   │
│    → SQL: SELECT * FROM user WHERE username='testuser'      │
│    → 结果: null (不存在)                                      │
│                                                              │
│ 2. 创建User对象                                               │
│    User user = new User();                                   │
│    user.setUsername("testuser");                             │
│    user.setPassword("123456");                               │
│                                                              │
│ 3. 插入数据库                                                 │
│    userMapper.insert(user)                                   │
│    → SQL: INSERT INTO user(username, password)               │
│            VALUES('testuser', '123456')                      │
│    → 返回: 1 (插入1行)                                        │
│                                                              │
│ 4. 返回true                                                  │
└────────────────────┬────────────────────────────────────────┘
                     │ 返回Controller
                     ▼
┌─────────────────────────────────────────────────────────────┐
│ UserController                                               │
│                                                              │
│ boolean success = true;                                      │
│ return Result.success("注册成功");                           │
│                                                              │
│ → 构造响应对象:                                               │
│   Result {                                                   │
│     code: 200,                                               │
│     message: "success",                                      │
│     data: "注册成功"                                          │
│   }                                                          │
└────────────────────┬────────────────────────────────────────┘
                     │ Spring Boot序列化为JSON
                     ▼
      ┌────────────────────────────────────┐
      │ HTTP Response                      │
      │ Status: 200 OK                     │
      │ Content-Type: application/json     │
      │ Body:                              │
      │ {                                  │
      │   "code": 200,                     │
      │   "message": "success",            │
      │   "data": "注册成功"                │
      │ }                                  │
      └────────────┬───────────────────────┘
                   │
                   ▼
┌──────────────────────────────────────────────────────────────┐
│ 前端 Register.vue                                             │
│                                                               │
│ const response = await axios.post(...)                       │
│                                                               │
│ if (response.data.code === 200) {                            │
│   this.successMsg = '注册成功，3秒后跳转到登录页面'              │
│   setTimeout(() => {                                          │
│     this.$router.push('/login')                              │
│   }, 3000)                                                    │
│ }                                                             │
└───────────────────────────────────────────────────────────────┘
```

## 3. 用户登录API对接

### 3.1 前端请求实现

**Login.vue - handleLogin方法**：
```javascript
async handleLogin() {
  this.errorMsg = ''
  
  try {
    // 发送登录请求（关键：withCredentials）
    const response = await axios.post('/api/user/login', {
      username: this.username,
      password: this.password
    }, {
      withCredentials: true  // ← 允许发送和接收Cookie
    })
    
    if (response.data.code === 200) {
      // 登录成功，跳转到主页
      this.$router.push('/home')
    } else {
      this.errorMsg = response.data.message
    }
  } catch (error) {
    this.errorMsg = '登录失败，请重试'
  }
}
```

**关键配置 - withCredentials**：
```javascript
{
  withCredentials: true
}
```
- **作用**：告诉浏览器在跨域请求时发送和接收Cookie
- **必要性**：Session机制依赖Cookie中的JSESSIONID
- **对应后端配置**：`@CrossOrigin(allowCredentials = "true")`

**请求详情**：
```http
POST /api/user/login HTTP/1.1
Host: localhost:5173
Content-Type: application/json

{
  "username": "admin",
  "password": "123456"
}
```

### 3.2 后端接口实现

**UserController.java - login方法**：
```java
@PostMapping("/login")
public Result<User> login(@RequestBody User user, HttpSession session) {
    // 1. 参数校验
    if (user.getUsername() == null || user.getPassword() == null) {
        return Result.error("用户名和密码不能为空");
    }

    // 2. 调用Service验证登录
    User loginUser = userService.login(
        user.getUsername(), 
        user.getPassword()
    );
    
    // 3. 登录成功处理
    if (loginUser != null) {
        // 3.1 将用户信息存入Session
        session.setAttribute("user", loginUser);
        
        // 3.2 隐藏密码
        loginUser.setPassword(null);
        
        // 3.3 返回用户信息
        return Result.success(loginUser);
    } else {
        return Result.error("用户名或密码错误");
    }
}
```

**响应数据**：
```http
HTTP/1.1 200 OK
Content-Type: application/json
Set-Cookie: JSESSIONID=A1B2C3D4E5F6G7H8; Path=/; HttpOnly

{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "username": "admin",
    "password": null
  }
}
```

**响应头详解**：
```
Set-Cookie: JSESSIONID=A1B2C3D4E5F6G7H8; Path=/; HttpOnly
│           │                            │        │
│           │                            │        └─ 禁止JS访问
│           │                            └─ Cookie作用路径
│           └─ Session ID值
└─ 设置Cookie指令
```

### 3.3 Session创建过程

```
┌──────────────────────────────────────────────────────────────┐
│ 1. 前端发送登录请求                                            │
│    POST /api/user/login                                       │
│    {username: "admin", password: "123456"}                    │
└────────────────────────┬─────────────────────────────────────┘
                         │
                         ▼
┌──────────────────────────────────────────────────────────────┐
│ 2. 后端接收请求                                                │
│    UserController.login(@RequestBody User, HttpSession session)│
│                                                               │
│    注意: HttpSession参数由Spring Boot自动注入                  │
│          如果请求中没有JSESSIONID，会创建新Session              │
└────────────────────────┬─────────────────────────────────────┘
                         │
                         ▼
┌──────────────────────────────────────────────────────────────┐
│ 3. 验证用户名密码                                              │
│    User loginUser = userService.login("admin", "123456")      │
│    → 查询数据库                                                │
│    → 验证密码                                                  │
│    → 返回User对象                                              │
└────────────────────────┬─────────────────────────────────────┘
                         │
                         ▼
┌──────────────────────────────────────────────────────────────┐
│ 4. 登录成功，存储Session                                       │
│    session.setAttribute("user", loginUser);                   │
│                                                               │
│    内存中的Session存储结构:                                     │
│    ┌──────────────────────────────────┐                      │
│    │ JSESSIONID: A1B2C3D4E5F6G7H8     │                      │
│    │ ┌────────────────────────────┐   │                      │
│    │ │ attributes: {              │   │                      │
│    │ │   "user": User {           │   │                      │
│    │ │     id: 1,                 │   │                      │
│    │ │     username: "admin",     │   │                      │
│    │ │     password: "123456"     │   │                      │
│    │ │   }                        │   │                      │
│    │ │ }                          │   │                      │
│    │ └────────────────────────────┘   │                      │
│    └──────────────────────────────────┘                      │
└────────────────────────┬─────────────────────────────────────┘
                         │
                         ▼
┌──────────────────────────────────────────────────────────────┐
│ 5. 构造响应                                                    │
│    Result.success(loginUser)                                 │
│                                                               │
│    响应头:                                                     │
│    Set-Cookie: JSESSIONID=A1B2C3D4E5F6G7H8; Path=/; HttpOnly│
│                                                               │
│    响应体:                                                     │
│    {                                                          │
│      "code": 200,                                             │
│      "message": "success",                                    │
│      "data": {                                                │
│        "id": 1,                                               │
│        "username": "admin",                                   │
│        "password": null                                       │
│      }                                                        │
│    }                                                          │
└────────────────────────┬─────────────────────────────────────┘
                         │
                         ▼
┌──────────────────────────────────────────────────────────────┐
│ 6. 浏览器接收响应                                              │
│    - 解析Set-Cookie头                                         │
│    - 存储Cookie: JSESSIONID=A1B2C3D4E5F6G7H8                 │
│    - 后续请求自动携带此Cookie                                  │
└──────────────────────────────────────────────────────────────┘
```

## 4. 获取商品列表API对接

### 4.1 前端请求实现

**Home.vue - fetchProducts方法**：
```javascript
async fetchProducts() {
  this.loading = true
  try {
    // 请求商品列表（自动携带Cookie）
    const response = await axios.get('/api/product/list', {
      withCredentials: true
    })
    
    if (response.data.code === 200) {
      // 成功获取数据
      this.products = response.data.data
      
      // 获取用户信息显示欢迎语
      const userRes = await axios.get('/api/user/check', {
        withCredentials: true
      })
      if (userRes.data.code === 200) {
        this.username = userRes.data.data.username
      }
    } else {
      alert(response.data.message)
      this.$router.push('/login')
    }
  } catch (error) {
    alert('加载商品失败')
    this.$router.push('/login')
  } finally {
    this.loading = false
  }
}
```

**请求详情**：
```http
GET /api/product/list HTTP/1.1
Host: localhost:5173
Cookie: JSESSIONID=A1B2C3D4E5F6G7H8
```

**关键点**：
- 浏览器自动从Cookie中读取JSESSIONID
- 自动添加到请求头中
- 前端无需手动处理

### 4.2 后端接口实现

**ProductController.java - list方法**：
```java
@GetMapping("/list")
public Result<List<Product>> list(HttpSession session) {
    // 1. 检查是否登录
    User user = (User) session.getAttribute("user");
    if (user == null) {
        return Result.error("请先登录");
    }

    // 2. 已登录，查询商品
    List<Product> products = productService.getAllProducts();
    return Result.success(products);
}
```

**Session验证过程**：
```
1. Spring Boot接收请求
     ↓
2. 从Cookie中获取JSESSIONID=A1B2C3D4E5F6G7H8
     ↓
3. 根据JSESSIONID查找内存中的Session对象
     ↓
4. 将Session对象注入到方法参数
     ↓
5. 从Session中获取用户信息
   session.getAttribute("user")
     ↓
6. 判断用户是否存在
   if (user == null) → 未登录
   if (user != null) → 已登录
```

**响应数据**：
```http
HTTP/1.1 200 OK
Content-Type: application/json

{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "name": "iPhone 15 Pro",
      "imageUrl": "https://via.placeholder.com/300x300?text=iPhone+15+Pro",
      "createTime": "2025-11-18T01:00:00"
    },
    {
      "id": 2,
      "name": "MacBook Pro",
      "imageUrl": "https://via.placeholder.com/300x300?text=MacBook+Pro",
      "createTime": "2025-11-18T01:00:00"
    }
  ]
}
```

### 4.3 完整请求流程

```
┌──────────────────────────────────────────────────────────────┐
│ 前端 Home.vue - created钩子                                   │
│ this.fetchProducts()                                          │
└────────────────────────┬─────────────────────────────────────┘
                         │
                         ▼
      ┌────────────────────────────────────┐
      │ axios.get('/api/product/list', {   │
      │   withCredentials: true            │
      │ })                                 │
      └────────────┬───────────────────────┘
                   │ 浏览器自动添加Cookie
                   ▼
      ┌────────────────────────────────────┐
      │ GET /api/product/list HTTP/1.1     │
      │ Cookie: JSESSIONID=A1B2C3D4...     │
      └────────────┬───────────────────────┘
                   │
┌──────────────────┴─────────────────────────────────────────┐
│ 后端 ProductController.list(HttpSession session)           │
│                                                             │
│ 1. Spring Boot根据JSESSIONID找到Session                     │
│    session = sessionStore.get("A1B2C3D4...")               │
│                                                             │
│ 2. 检查Session中是否有用户信息                               │
│    User user = session.getAttribute("user")                │
│    if (user == null) {                                     │
│      return Result.error("请先登录");                       │
│    }                                                        │
│                                                             │
│ 3. 用户已登录，查询商品                                       │
│    List<Product> products = productService.getAllProducts();│
└────────────────────┬───────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────────┐
│ ProductService.getAllProducts()                             │
│   → ProductMapper.findAll()                                 │
│   → SQL: SELECT * FROM product ORDER BY create_time DESC    │
│   → 返回: List<Product>                                      │
└────────────────────┬────────────────────────────────────────┘
                     │
                     ▼
      ┌────────────────────────────────────┐
      │ Result.success(products)           │
      │ {                                  │
      │   "code": 200,                     │
      │   "message": "success",            │
      │   "data": [...]                    │
      │ }                                  │
      └────────────┬───────────────────────┘
                   │
                   ▼
┌──────────────────────────────────────────────────────────────┐
│ 前端 Home.vue                                                 │
│                                                               │
│ if (response.data.code === 200) {                            │
│   this.products = response.data.data                         │
│   // 渲染商品列表                                              │
│ }                                                             │
└───────────────────────────────────────────────────────────────┘
```

## 5. 退出登录API对接

### 5.1 前端请求实现

**Home.vue - handleLogout方法**：
```javascript
async handleLogout() {
  try {
    // 发送退出登录请求
    const response = await axios.post('/api/user/logout', {}, {
      withCredentials: true
    })
    
    if (response.data.code === 200) {
      // 退出成功，跳转到登录页
      this.$router.push('/login')
    }
  } catch (error) {
    alert('退出登录失败')
  }
}
```

**请求详情**：
```http
POST /api/user/logout HTTP/1.1
Host: localhost:5173
Cookie: JSESSIONID=A1B2C3D4E5F6G7H8
Content-Type: application/json

{}
```

### 5.2 后端接口实现

**UserController.java - logout方法**：
```java
@PostMapping("/logout")
public Result<String> logout(HttpSession session) {
    session.invalidate();  // 销毁Session
    return Result.success("退出成功");
}
```

**session.invalidate()详解**：
```java
session.invalidate();
```
- 从内存中删除Session对象
- 清除Session中的所有数据
- 浏览器的JSESSIONID Cookie仍存在
- 但服务端Session已失效

**响应数据**：
```http
HTTP/1.1 200 OK
Content-Type: application/json

{
  "code": 200,
  "message": "success",
  "data": "退出成功"
}
```

## 6. 检查登录状态API对接

### 6.1 前端请求实现

**router/index.js - 路由守卫**：
```javascript
router.beforeEach(async (to, from, next) => {
    if (to.meta.requiresAuth) {
        try {
            // 检查登录状态
            const response = await axios.get('/api/user/check', {
                withCredentials: true
            })
            if (response.data.code === 200) {
                next()  // 已登录，放行
            } else {
                next('/login')  // 未登录，跳转登录页
            }
        } catch (error) {
            next('/login')
        }
    } else {
        next()
    }
})
```

**请求详情**：
```http
GET /api/user/check HTTP/1.1
Host: localhost:5173
Cookie: JSESSIONID=A1B2C3D4E5F6G7H8
```

### 6.2 后端接口实现

**UserController.java - checkLogin方法**：
```java
@GetMapping("/check")
public Result<User> checkLogin(HttpSession session) {
    // 从Session中获取用户信息
    User user = (User) session.getAttribute("user");
    
    if (user != null) {
        // 已登录，返回用户信息
        user.setPassword(null);
        return Result.success(user);
    } else {
        // 未登录
        return Result.error("未登录");
    }
}
```

**响应数据（已登录）**：
```http
HTTP/1.1 200 OK
Content-Type: application/json

{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "username": "admin",
    "password": null
  }
}
```

**响应数据（未登录）**：
```http
HTTP/1.1 200 OK
Content-Type: application/json

{
  "code": 500,
  "message": "未登录",
  "data": null
}
```

## 7. 统一响应格式

### 7.1 Result类设计

```java
@Data
public class Result<T> {
    private Integer code;     // 200成功, 500失败
    private String message;   // 提示信息
    private T data;          // 返回数据（泛型）
}
```

**为什么使用泛型？**
```java
// 不同接口返回不同类型的数据
Result<String> result1;        // data是String
Result<User> result2;          // data是User对象
Result<List<Product>> result3; // data是Product列表
```

### 7.2 前端统一处理

**响应处理模式**：
```javascript
const response = await axios.post(url, data)

// 统一判断code
if (response.data.code === 200) {
  // 成功处理
  const data = response.data.data
} else {
  // 失败处理
  const errorMsg = response.data.message
}
```

## 8. 跨域配置详解

### 8.1 后端CORS配置

**Controller注解**：
```java
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class UserController {
    // ...
}
```

**配置说明**：
- `origins`：允许的前端域名
- `allowCredentials`：允许携带Cookie（Session必需）

**对应HTTP响应头**：
```http
Access-Control-Allow-Origin: http://localhost:5173
Access-Control-Allow-Credentials: true
```

### 8.2 前端代理配置

**vite.config.js**：
```javascript
export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
})
```

**代理规则**：
```
前端请求: http://localhost:5173/api/user/login
    ↓ (代理转发)
实际请求: http://localhost:8080/api/user/login
```

**为什么需要代理？**
- 开发环境下避免跨域问题
- 简化前端请求路径
- 生产环境可直接配置Nginx反向代理

## 9. API调用时序图总结

```
┌────────┐   ┌────────┐   ┌──────┐   ┌────────┐   ┌────────┐   ┌─────┐
│Register│   │ Login  │   │router│   │  Home  │   │Product │   │User │
│  .vue  │   │  .vue  │   │guard │   │  .vue  │   │Controller│ │Mapper│
└───┬────┘   └───┬────┘   └───┬──┘   └───┬────┘   └───┬────┘   └──┬──┘
    │            │             │          │            │           │
    │ 1.注册      │             │          │            │           │
    │───POST /api/user/register────────────────────────>│           │
    │            │             │          │            │──INSERT──>│
    │<──────────────────────────────────────────────────│           │
    │            │             │          │            │           │
    │            │ 2.登录       │          │            │           │
    │            │──POST /api/user/login──────────────>│           │
    │            │             │          │            │──SELECT──>│
    │            │             │          │            │<──────────│
    │            │             │          │            │ set Session│
    │            │<Set-Cookie: JSESSIONID──────────────│           │
    │            │             │          │            │           │
    │            │             │ 3.访问/home           │           │
    │            │             │<──────────│           │           │
    │            │             │GET /api/user/check────>│           │
    │            │             │ Cookie: JSESSIONID    │           │
    │            │             │<check Session─────────│           │
    │            │             │ 已登录,放行│           │           │
    │            │             │           │           │           │
    │            │             │           │ 4.获取商品 │           │
    │            │             │           │GET /api/product/list──>│
    │            │             │           │ Cookie: JSESSIONID    │
    │            │             │           │<check Session─────────│
    │            │             │           │<SELECT * FROM product─│
    │            │             │           │<──────────────────────│
    │            │             │           │ 渲染页面  │           │
```

## 10. 总结

本项目的前后端API对接特点：

1. **统一响应格式**：Result泛型类封装所有响应
2. **Session认证**：基于Cookie的会话管理
3. **跨域配置**：CORS + Vite代理解决跨域问题
4. **双重验证**：前端路由守卫 + 后端接口验证
5. **RESTful设计**：清晰的API接口规范

这是一套完整的、标准的前后端分离项目API对接方案。
