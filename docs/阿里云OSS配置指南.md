# 阿里云OSS配置指南

## 1. 前置准备

### 1.1 创建阿里云账号并开通OSS服务
1. 访问 [阿里云官网](https://www.aliyun.com/)
2. 注册并登录账号
3. 搜索"对象存储OSS"并开通服务

### 1.2 创建Bucket
1. 进入OSS控制台
2. 点击"创建Bucket"
3. 配置以下信息：
   - **Bucket名称**：例如 `product-images-bucket`
   - **区域**：选择离你最近的区域，例如 `华东1（杭州）`
   - **存储类型**：标准存储
   - **读写权限**：公共读（允许匿名访问图片）
   - **服务端加密**：无

### 1.3 获取访问凭证
1. 点击右上角头像 → AccessKey管理
2. 创建AccessKey
3. 记录下：
   - **AccessKey ID**
   - **AccessKey Secret**（只显示一次，请妥善保存）

## 2. 配置项目

### 2.1 修改 application.yml

打开 `backend/src/main/resources/application.yml`，修改OSS配置：

```yaml
aliyun:
  oss:
    endpoint: oss-cn-hangzhou.aliyuncs.com  # 改为你的Bucket所在区域的endpoint
    access-key-id: LTAI5t**************     # 改为你的AccessKey ID
    access-key-secret: 3dP****************  # 改为你的AccessKey Secret
    bucket-name: product-images-bucket      # 改为你的Bucket名称
```

### 2.2 Endpoint对照表

| 区域 | Endpoint |
|------|----------|
| 华东1（杭州） | oss-cn-hangzhou.aliyuncs.com |
| 华东2（上海） | oss-cn-shanghai.aliyuncs.com |
| 华北1（青岛） | oss-cn-qingdao.aliyuncs.com |
| 华北2（北京） | oss-cn-beijing.aliyuncs.com |
| 华南1（深圳） | oss-cn-shenzhen.aliyuncs.com |
| 西南1（成都） | oss-cn-chengdu.aliyuncs.com |
| 中国（香港） | oss-cn-hongkong.aliyuncs.com |

更多区域请参考：https://help.aliyun.com/document_detail/31837.html

## 3. 测试上传功能

### 3.1 启动项目

**启动后端**：
```bash
cd backend
mvn spring-boot:run
```

**启动前端**：
```bash
cd frontend
npm run dev
```

### 3.2 测试步骤

1. 访问 http://localhost:5173
2. 登录账号
3. 在主页点击"上传商品"按钮
4. 填写商品名称
5. 选择图片文件（支持 JPG、PNG，最大5MB）
6. 点击"确认上传"
7. 等待上传完成，页面会自动刷新显示新商品

## 4. 功能说明

### 4.1 后端实现

**OssConfig.java**：OSS配置类，从application.yml读取配置

**OssUtil.java**：OSS工具类，封装上传逻辑
- 自动生成唯一文件名（使用UUID）
- 按日期分类存储：`product/2025/11/18/uuid.jpg`
- 返回文件访问URL

**ProductController.java**：新增 `/api/product/upload` 接口
- 参数：name（商品名称）、file（图片文件）
- 验证：登录状态、文件类型、文件大小
- 处理：上传到OSS，保存商品信息到数据库

**ProductService.java**：上传业务逻辑
- 调用OssUtil上传图片
- 创建Product对象
- 保存到数据库

### 4.2 前端实现

**Home.vue**：新增上传功能
- "上传商品"按钮：打开上传对话框
- 上传对话框：
  - 商品名称输入框
  - 图片选择区域（点击选择文件）
  - 图片预览功能
  - 表单验证
  - 上传进度提示

### 4.3 上传流程

```
1. 用户点击"上传商品"按钮
   ↓
2. 弹出对话框，输入商品名称，选择图片
   ↓
3. 前端验证：名称非空、文件类型、文件大小
   ↓
4. 构造FormData，包含name和file
   ↓
5. POST请求到 /api/product/upload
   ↓
6. 后端验证：登录状态、参数合法性
   ↓
7. 调用OssUtil上传图片到阿里云OSS
   ↓
8. 保存商品信息（名称、图片URL）到数据库
   ↓
9. 返回成功响应
   ↓
10. 前端显示成功提示，刷新商品列表
```

## 5. 安全建议

### 5.1 生产环境配置

**不要将AccessKey硬编码在代码中**，建议：

1. 使用环境变量：
```yaml
aliyun:
  oss:
    access-key-id: ${ALIYUN_ACCESS_KEY_ID}
    access-key-secret: ${ALIYUN_ACCESS_KEY_SECRET}
```

2. 使用阿里云RAM角色（推荐）

### 5.2 文件上传限制

当前限制：
- 文件类型：只允许图片（image/*）
- 文件大小：最大5MB
- 需要登录才能上传

可根据需求调整限制。

### 5.3 Bucket权限

- **开发/测试环境**：公共读
- **生产环境**：建议使用私有权限+STS临时授权

## 6. 常见问题

### 6.1 上传失败

**问题**：提示"上传失败: Forbidden"

**解决**：
1. 检查AccessKey是否正确
2. 检查Bucket名称是否正确
3. 检查Bucket权限设置

### 6.2 图片无法显示

**问题**：商品上传成功，但图片不显示

**解决**：
1. 检查Bucket读写权限是否为"公共读"
2. 检查图片URL是否正确
3. 检查跨域CORS设置

### 6.3 依赖下载失败

**问题**：Maven无法下载阿里云OSS依赖

**解决**：
```bash
mvn clean install -U
```

或手动添加阿里云Maven仓库：
```xml
<repositories>
    <repository>
        <id>aliyun</id>
        <url>https://maven.aliyun.com/repository/public</url>
    </repository>
</repositories>
```

## 7. 费用说明

阿里云OSS按量计费：
- **存储费用**：约 ¥0.12/GB/月
- **流量费用**：外网流出流量约 ¥0.50/GB
- **请求费用**：PUT请求 ¥0.01/万次，GET请求 ¥0.01/万次

新用户通常有免费额度，具体请查看阿里云官网。

## 8. 进阶功能

### 8.1 图片处理

阿里云OSS支持在URL后添加参数进行图片处理：
- 缩略图：`?x-oss-process=image/resize,w_200`
- 裁剪：`?x-oss-process=image/crop,w_200,h_200`
- 水印：`?x-oss-process=image/watermark,text_xxx`

### 8.2 上传进度显示

可以监听上传进度：
```java
ossClient.putObject(new PutObjectRequest(bucket, key, input)
    .withProgressListener(progressEvent -> {
        // 进度回调
    }));
```

### 8.3 大文件分片上传

对于大文件，使用分片上传：
```java
ossClient.multipartUpload(...)
```

---

配置完成后，你就可以使用完整的商品上传功能了！
