# 商品展示系统 - 后端MVC架构详解

## 1. MVC架构概述

本项目后端采用经典的MVC三层架构，加入Service业务逻辑层，形成 **Controller → Service → Mapper → Database** 的分层结构。

### 1.1 分层架构图

```
┌─────────────────────────────────────────────────────────────┐
│                      HTTP Request                            │
│              (JSON + Cookie: JSESSIONID)                     │
└────────────────────────┬────────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────────────┐
│                   Controller 层                              │
│  职责: 接收请求、参数校验、调用Service、返回响应                │
│                                                              │
│  UserController.java                                         │
│  ├── @RestController                 返回JSON数据            │
│  ├── @RequestMapping("/api/user")   定义基础路径             │
│  ├── @CrossOrigin                    跨域配置                │
│  └── @Autowired UserService          注入Service            │
│                                                              │
│  方法:                                                        │
│  ├── register(@RequestBody User)     POST /api/user/register│
│  ├── login(@RequestBody, HttpSession) POST /api/user/login  │
│  ├── logout(HttpSession)             POST /api/user/logout  │
│  └── checkLogin(HttpSession)         GET  /api/user/check   │
└────────────────────────┬────────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────────────┐
│                    Service 层                                │
│  职责: 业务逻辑处理、事务管理、数据组装                          │
│                                                              │
│  UserService.java                                            │
│  ├── @Service                        注册为Spring Bean       │
│  └── @Autowired UserMapper           注入Mapper             │
│                                                              │
│  方法:                                                        │
│  ├── login(username, password)       登录验证逻辑            │
│  │   └── 查询用户 → 验证密码 → 返回结果                       │
│  └── register(username, password)    注册业务逻辑            │
│      └── 检查重复 → 创建用户 → 插入数据库                     │
└────────────────────────┬────────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────────────┐
│                    Mapper 层 (DAO)                           │
│  职责: 数据库操作、SQL映射                                     │
│                                                              │
│  UserMapper.java (Interface)                                 │
│  ├── @Mapper                         MyBatis Mapper标记      │
│  ├── @Select("SELECT ...")           查询注解                │
│  ├── @Insert("INSERT ...")           插入注解                │
│  └── @Options(useGeneratedKeys=true) 主键回填                │
│                                                              │
│  方法:                                                        │
│  ├── findByUsername(String)          根据用户名查询          │
│  └── insert(User)                    插入新用户              │
└────────────────────────┬────────────────────────────────────┘
                         │ MyBatis + JDBC
                         ▼
┌─────────────────────────────────────────────────────────────┐
│                    Entity 层 (Model)                         │
│  职责: 数据封装、与数据库表映射                                 │
│                                                              │
│  User.java                           Product.java            │
│  ├── @Data (Lombok)                  ├── @Data              │
│  ├── Long id                         ├── Long id            │
│  ├── String username                 ├── String name        │
│  └── String password                 ├── String imageUrl    │
│                                      └── LocalDateTime time  │
│                                                              │
│  Result.java (统一响应格式)                                   │
│  ├── Integer code       (200成功/500失败)                    │
│  ├── String message     (提示信息)                           │
│  └── T data            (泛型数据)                            │
└────────────────────────┬────────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────────────┐
│                  MySQL Database                              │
│  user表: id, username, password                              │
│  product表: id, name, image_url, create_time                 │
└─────────────────────────────────────────────────────────────┘
```

## 2. Entity层 - 实体类封装

### 2.1 User实体类源码分析

```java
package com.example.entity;

import lombok.Data;

@Data
public class User {
    private Long id;
    private String username;
    private String password;
}
```

**源码分析**：

1. **@Data注解** (Lombok提供)
   - 自动生成`getter`和`setter`方法
   - 自动生成`toString()`方法
   - 自动生成`equals()`和`hashCode()`方法
   - 自动生成`无参构造器`

2. **字段设计**
   ```java
   private Long id;        // 使用Long而非long，可以为null
   private String username; // 用户名
   private String password; // 密码（明文存储，仅供演示）
   ```

3. **与数据库映射关系**
   ```sql
   -- 数据库表结构
   CREATE TABLE `user` (
     `id` BIGINT NOT NULL AUTO_INCREMENT,
     `username` VARCHAR(50) NOT NULL,
     `password` VARCHAR(100) NOT NULL,
     PRIMARY KEY (`id`)
   );
   ```
   
   MyBatis配置了下划线转驼峰：
   ```yaml
   mybatis:
     configuration:
       map-underscore-to-camel-case: true
   ```
   
   因此 `user_name` 会自动映射到 `userName`

### 2.2 Product实体类源码分析

```java
package com.example.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Product {
    private Long id;
    private String name;
    private String imageUrl;
    private LocalDateTime createTime;
}
```

**源码分析**：

1. **LocalDateTime类型**
   ```java
   private LocalDateTime createTime;  // Java 8新日期时间API
   ```
   - 替代旧的`java.util.Date`
   - 线程安全、不可变
   - 自动映射数据库的`DATETIME`类型

2. **字段命名与数据库映射**
   ```
   imageUrl (Java)  ←→  image_url (Database)
   createTime (Java) ←→  create_time (Database)
   ```
   通过MyBatis的驼峰转换自动映射

### 2.3 Result统一响应类源码分析

```java
package com.example.common;

import lombok.Data;

@Data
public class Result<T> {
    private Integer code;     // 状态码
    private String message;   // 提示信息
    private T data;          // 返回数据（泛型）

    // 成功响应（带数据）
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMessage("success");
        result.setData(data);
        return result;
    }

    // 成功响应（无数据）
    public static <T> Result<T> success() {
        return success(null);
    }

    // 失败响应
    public static <T> Result<T> error(String message) {
        Result<T> result = new Result<>();
        result.setCode(500);
        result.setMessage(message);
        return result;
    }
}
```

**源码分析**：

1. **泛型设计**
   ```java
   public class Result<T> {
       private T data;  // 泛型T可以是任意类型
   }
   ```
   
   使用示例：
   ```java
   Result<User> result1;        // data是User对象
   Result<List<Product>> result2; // data是Product列表
   Result<String> result3;      // data是String
   ```

2. **静态工厂方法**
   ```java
   public static <T> Result<T> success(T data)
   ```
   - `static`：可以直接通过类名调用
   - `<T>`：方法级泛型，推断返回类型
   - 简化对象创建过程

3. **使用示例**
   ```java
   // Controller中使用
   return Result.success(user);           // 成功返回用户对象
   return Result.success();               // 成功无数据
   return Result.error("用户名已存在");    // 失败返回错误信息
   ```

4. **响应JSON格式**
   ```json
   // 成功
   {
     "code": 200,
     "message": "success",
     "data": {"id": 1, "username": "admin"}
   }
   
   // 失败
   {
     "code": 500,
     "message": "用户名已存在",
     "data": null
   }
   ```

## 3. Mapper层 - 数据访问层

### 3.1 UserMapper源码分析

```java
package com.example.mapper;

import com.example.entity.User;
import org.apache.ibatis.annotations.*;

@Mapper
public interface UserMapper {

    @Select("SELECT * FROM user WHERE username = #{username}")
    User findByUsername(String username);

    @Insert("INSERT INTO user(username, password) VALUES(#{username}, #{password})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(User user);
}
```

**源码分析**：

1. **@Mapper注解**
   ```java
   @Mapper
   public interface UserMapper
   ```
   - 标记为MyBatis的Mapper接口
   - Spring Boot会自动扫描并创建代理对象
   - 在`Application.java`中配置了扫描路径：
     ```java
     @MapperScan("com.example.mapper")
     ```

2. **@Select查询注解**
   ```java
   @Select("SELECT * FROM user WHERE username = #{username}")
   User findByUsername(String username);
   ```
   - `#{username}`：参数占位符，防止SQL注入
   - 返回值`User`：MyBatis自动将查询结果映射到User对象
   - 如果查询不到，返回`null`

3. **@Insert插入注解**
   ```java
   @Insert("INSERT INTO user(username, password) VALUES(#{username}, #{password})")
   @Options(useGeneratedKeys = true, keyProperty = "id")
   int insert(User user);
   ```
   - `#{username}`、`#{password}`：从User对象中获取属性值
   - `useGeneratedKeys = true`：获取数据库自动生成的主键
   - `keyProperty = "id"`：将生成的主键值回填到User对象的id属性
   - 返回值`int`：受影响的行数

4. **MyBatis参数映射**
   ```java
   // 方法调用
   User user = new User();
   user.setUsername("admin");
   user.setPassword("123456");
   int rows = userMapper.insert(user);
   
   // 执行的SQL
   INSERT INTO user(username, password) VALUES('admin', '123456')
   
   // 执行后user.getId()可以获取到自增主键值
   ```

## 4. Service层 - 业务逻辑层

### 4.1 UserService源码分析

```java
package com.example.service;

import com.example.entity.User;
import com.example.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private UserMapper userMapper;

    public User login(String username, String password) {
        User user = userMapper.findByUsername(username);
        if (user != null && user.getPassword().equals(password)) {
            return user;
        }
        return null;
    }

    public boolean register(String username, String password) {
        // 检查用户名是否已存在
        User existUser = userMapper.findByUsername(username);
        if (existUser != null) {
            return false;
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        return userMapper.insert(user) > 0;
    }
}
```

**源码分析**：

1. **@Service注解**
   ```java
   @Service
   public class UserService
   ```
   - 标记为Spring的Service组件
   - 自动注册到Spring容器
   - 可以被`@Autowired`注入到其他类中

2. **依赖注入**
   ```java
   @Autowired
   private UserMapper userMapper;
   ```
   - Spring自动注入UserMapper的代理对象
   - 不需要手动创建实例

3. **login方法业务逻辑**
   ```java
   public User login(String username, String password) {
       // 步骤1: 根据用户名查询用户
       User user = userMapper.findByUsername(username);
       
       // 步骤2: 判断用户是否存在且密码正确
       if (user != null && user.getPassword().equals(password)) {
           return user;  // 登录成功，返回用户对象
       }
       return null;      // 登录失败，返回null
   }
   ```
   
   **业务流程**：
   ```
   输入: username="admin", password="123456"
     ↓
   查询数据库: SELECT * FROM user WHERE username='admin'
     ↓
   返回: User{id=1, username='admin', password='123456'}
     ↓
   验证密码: "123456".equals("123456") → true
     ↓
   返回: User对象
   ```

4. **register方法业务逻辑**
   ```java
   public boolean register(String username, String password) {
       // 步骤1: 检查用户名是否已存在
       User existUser = userMapper.findByUsername(username);
       if (existUser != null) {
           return false;  // 用户名已存在，注册失败
       }

       // 步骤2: 创建新用户对象
       User user = new User();
       user.setUsername(username);
       user.setPassword(password);
       
       // 步骤3: 插入数据库
       return userMapper.insert(user) > 0;  // 插入成功返回true
   }
   ```
   
   **业务流程**：
   ```
   输入: username="newuser", password="123456"
     ↓
   检查重复: SELECT * FROM user WHERE username='newuser'
     ↓
   结果: null (不存在)
     ↓
   创建对象: User{username='newuser', password='123456'}
     ↓
   插入数据库: INSERT INTO user(username, password) VALUES(...)
     ↓
   返回: true (插入1行，>0为true)
   ```

## 5. Controller层 - 控制器层

### 5.1 UserController源码分析

```java
package com.example.controller;

import com.example.common.Result;
import com.example.entity.User;
import com.example.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public Result<String> register(@RequestBody User user) {
        if (user.getUsername() == null || user.getPassword() == null) {
            return Result.error("用户名和密码不能为空");
        }

        boolean success = userService.register(user.getUsername(), user.getPassword());
        if (success) {
            return Result.success("注册成功");
        } else {
            return Result.error("用户名已存在");
        }
    }

    @PostMapping("/login")
    public Result<User> login(@RequestBody User user, HttpSession session) {
        if (user.getUsername() == null || user.getPassword() == null) {
            return Result.error("用户名和密码不能为空");
        }

        User loginUser = userService.login(user.getUsername(), user.getPassword());
        if (loginUser != null) {
            // 登录成功，保存用户信息到session
            session.setAttribute("user", loginUser);
            // 返回用户信息时不返回密码
            loginUser.setPassword(null);
            return Result.success(loginUser);
        } else {
            return Result.error("用户名或密码错误");
        }
    }

    @PostMapping("/logout")
    public Result<String> logout(HttpSession session) {
        session.invalidate();
        return Result.success("退出成功");
    }

    @GetMapping("/check")
    public Result<User> checkLogin(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user != null) {
            user.setPassword(null);
            return Result.success(user);
        } else {
            return Result.error("未登录");
        }
    }
}
```

**源码分析**：

1. **类级别注解**
   ```java
   @RestController  // = @Controller + @ResponseBody
   @RequestMapping("/api/user")  // 基础路径
   @CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
   ```
   
   - `@RestController`：所有方法返回值自动转为JSON
   - `@RequestMapping`：所有接口路径前缀为`/api/user`
   - `@CrossOrigin`：配置跨域
     - `origins`：允许的前端地址
     - `allowCredentials`：允许携带Cookie（Session必需）

2. **register注册接口**
   ```java
   @PostMapping("/register")  // POST /api/user/register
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
   
   **请求示例**：
   ```http
   POST /api/user/register HTTP/1.1
   Content-Type: application/json
   
   {"username":"newuser","password":"123456"}
   ```
   
   **响应示例**：
   ```json
   {"code":200,"message":"success","data":"注册成功"}
   ```

3. **login登录接口**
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
           
           // 3.2 隐藏密码（安全考虑）
           loginUser.setPassword(null);
           
           // 3.3 返回用户信息
           return Result.success(loginUser);
       } else {
           return Result.error("用户名或密码错误");
       }
   }
   ```
   
   **Session机制详解**：
   ```java
   session.setAttribute("user", loginUser);
   ```
   - 将用户对象存入当前会话
   - Spring Boot自动管理Session
   - 返回`Set-Cookie: JSESSIONID=xxx`给浏览器
   - 浏览器后续请求自动携带此Cookie
   - 服务端通过JSESSIONID识别用户

4. **logout退出接口**
   ```java
   @PostMapping("/logout")
   public Result<String> logout(HttpSession session) {
       session.invalidate();  // 销毁Session
       return Result.success("退出成功");
   }
   ```
   
   - `session.invalidate()`：清除Session中的所有数据
   - 浏览器的JSESSIONID Cookie仍存在，但服务端Session已失效

5. **checkLogin登录检查接口**
   ```java
   @GetMapping("/check")
   public Result<User> checkLogin(HttpSession session) {
       // 从Session获取用户信息
       User user = (User) session.getAttribute("user");
       
       if (user != null) {
           user.setPassword(null);  // 不返回密码
           return Result.success(user);
       } else {
           return Result.error("未登录");
       }
   }
   ```
   
   - 用于前端路由守卫检查登录状态
   - 如果Session中没有user，说明未登录或Session过期

## 6. MVC架构的优势

### 6.1 职责分明
```
Controller  → 只负责接收请求、返回响应
Service     → 只负责业务逻辑处理
Mapper      → 只负责数据库操作
Entity      → 只负责数据封装
```

### 6.2 易于测试
```java
// 可以单独测试Service层
@Test
public void testLogin() {
    UserService service = new UserService();
    User user = service.login("admin", "123456");
    assertNotNull(user);
}
```

### 6.3 易于维护
- 修改业务逻辑：只需修改Service
- 修改数据库操作：只需修改Mapper
- 修改接口格式：只需修改Controller
- 各层解耦，互不影响

### 6.4 可扩展性
```java
// 可以轻松添加事务管理
@Service
public class UserService {
    @Transactional  // 声明式事务
    public void complexOperation() {
        userMapper.insert(user);
        // 如果出错自动回滚
        productMapper.insert(product);
    }
}
```

## 7. 总结

本项目的后端MVC架构特点：

1. **实体类封装**：使用Lombok简化代码，Result类统一响应格式
2. **Mapper层**：MyBatis注解方式，简洁高效
3. **Service层**：业务逻辑清晰，易于维护
4. **Controller层**：RESTful API，跨域配置，Session管理
5. **分层明确**：各层职责单一，解耦合

这种架构是企业级Java开发的标准实践，适合各种规模的项目。
