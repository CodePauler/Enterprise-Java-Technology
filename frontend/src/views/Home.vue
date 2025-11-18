<template>
  <div class="home-container">
    <div class="header">
      <h1>商品展示系统</h1>
      <div class="user-info">
        <span>欢迎, {{ username }}</span>
        <button @click="handleLogout" class="btn-logout">退出登录</button>
      </div>
    </div>

    <div class="content">
      <div class="content-header">
        <h2>商品列表</h2>
        <button @click="showUploadDialog = true" class="btn-upload">上传商品</button>
      </div>

      <div v-if="loading" class="loading">加载中...</div>
      <div v-else-if="products.length === 0" class="empty">暂无商品</div>
      <div v-else class="product-list">
        <div v-for="product in products" :key="product.id" class="product-card">
          <img :src="product.imageUrl" :alt="product.name" />
          <div class="product-info">
            <h3>{{ product.name }}</h3>
            <p class="time">创建时间: {{ formatDate(product.createTime) }}</p>
          </div>
        </div>
      </div>
    </div>

    <!-- 上传对话框 -->
    <div v-if="showUploadDialog" class="modal-overlay" @click.self="closeUploadDialog">
      <div class="modal-content">
        <div class="modal-header">
          <h3>上传商品</h3>
          <button @click="closeUploadDialog" class="btn-close">×</button>
        </div>

        <div class="modal-body">
          <div class="form-group">
            <label>商品名称</label>
            <input v-model="uploadForm.name" type="text" placeholder="请输入商品名称" class="form-input" />
          </div>

          <div class="form-group">
            <label>商品图片</label>
            <div class="upload-area" @click="selectFile">
              <input ref="fileInput" type="file" accept="image/*" @change="handleFileSelect" style="display: none" />
              <div v-if="!uploadForm.file" class="upload-placeholder">
                <span class="upload-icon">📷</span>
                <p>点击选择图片</p>
                <p class="upload-hint">支持 JPG、PNG 格式，大小不超过 5MB</p>
              </div>
              <div v-else class="preview-area">
                <img :src="previewUrl" alt="预览" class="preview-image" />
                <p class="file-name">{{ uploadForm.file.name }}</p>
              </div>
            </div>
          </div>

          <div v-if="uploadError" class="error-message">{{ uploadError }}</div>
          <div v-if="uploadSuccess" class="success-message">{{ uploadSuccess }}</div>
        </div>

        <div class="modal-footer">
          <button @click="closeUploadDialog" class="btn-cancel">取消</button>
          <button @click="handleUpload" :disabled="uploading" class="btn-submit">
            {{ uploading ? '上传中...' : '确认上传' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import axios from 'axios'

export default {
  name: 'Home',
  data() {
    return {
      username: '',
      products: [],
      loading: true,
      showUploadDialog: false,
      uploadForm: {
        name: '',
        file: null
      },
      previewUrl: '',
      uploading: false,
      uploadError: '',
      uploadSuccess: ''
    }
  },
  created() {
    this.fetchProducts()
  },
  methods: {
    async fetchProducts() {
      this.loading = true
      try {
        const response = await axios.get('/api/product/list', {
          withCredentials: true
        })

        if (response.data.code === 200) {
          this.products = response.data.data
          // 从session获取用户信息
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
    },

    async handleLogout() {
      try {
        const response = await axios.post('/api/user/logout', {}, {
          withCredentials: true
        })

        if (response.data.code === 200) {
          this.$router.push('/login')
        }
      } catch (error) {
        alert('退出登录失败')
      }
    },

    formatDate(dateStr) {
      const date = new Date(dateStr)
      return date.toLocaleString('zh-CN')
    },

    // 打开文件选择
    selectFile() {
      this.$refs.fileInput.click()
    },

    // 文件选择处理
    handleFileSelect(event) {
      const file = event.target.files[0]
      if (!file) return

      // 验证文件类型
      if (!file.type.startsWith('image/')) {
        this.uploadError = '只能上传图片文件'
        return
      }

      // 验证文件大小
      if (file.size > 5 * 1024 * 1024) {
        this.uploadError = '图片大小不能超过5MB'
        return
      }

      this.uploadForm.file = file
      this.uploadError = ''

      // 生成预览图
      const reader = new FileReader()
      reader.onload = (e) => {
        this.previewUrl = e.target.result
      }
      reader.readAsDataURL(file)
    },

    // 上传商品
    async handleUpload() {
      this.uploadError = ''
      this.uploadSuccess = ''

      // 表单验证
      if (!this.uploadForm.name.trim()) {
        this.uploadError = '请输入商品名称'
        return
      }

      if (!this.uploadForm.file) {
        this.uploadError = '请选择商品图片'
        return
      }

      this.uploading = true

      try {
        // 构造FormData
        const formData = new FormData()
        formData.append('name', this.uploadForm.name)
        formData.append('file', this.uploadForm.file)

        // 发送上传请求
        const response = await axios.post('/api/product/upload', formData, {
          withCredentials: true,
          headers: {
            'Content-Type': 'multipart/form-data'
          }
        })

        if (response.data.code === 200) {
          this.uploadSuccess = '上传成功！'

          // 重置表单
          this.uploadForm.name = ''
          this.uploadForm.file = null
          this.previewUrl = ''
          this.$refs.fileInput.value = ''

          // 2秒后关闭对话框并刷新列表
          setTimeout(() => {
            this.closeUploadDialog()
            this.fetchProducts()
          }, 2000)
        } else {
          this.uploadError = response.data.message
        }
      } catch (error) {
        console.error('上传失败:', error)
        this.uploadError = '上传失败，请重试'
      } finally {
        this.uploading = false
      }
    },

    // 关闭上传对话框
    closeUploadDialog() {
      this.showUploadDialog = false
      this.uploadForm.name = ''
      this.uploadForm.file = null
      this.previewUrl = ''
      this.uploadError = ''
      this.uploadSuccess = ''
      if (this.$refs.fileInput) {
        this.$refs.fileInput.value = ''
      }
    }
  }
}
</script>

<style scoped>
.home-container {
  min-height: 100vh;
  background-color: #f0f2f5;
}

.header {
  background: white;
  padding: 20px 40px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header h1 {
  margin: 0;
  color: #333;
  font-size: 24px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 15px;
}

.user-info span {
  color: #666;
}

.btn-logout {
  padding: 8px 16px;
  background-color: #ff4d4f;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.btn-logout:hover {
  background-color: #ff7875;
}

.content {
  padding: 40px;
  max-width: 1200px;
  margin: 0 auto;
}

.content-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
}

.content-header h2 {
  margin: 0;
  color: #333;
}

.btn-upload {
  padding: 10px 20px;
  background-color: #1890ff;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
}

.btn-upload:hover {
  background-color: #40a9ff;
}

.loading,
.empty {
  text-align: center;
  color: #999;
  padding: 40px;
}

.product-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  gap: 20px;
}

.product-card {
  background: white;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: transform 0.2s;
}

.product-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.product-card img {
  width: 100%;
  height: 200px;
  object-fit: cover;
}

.product-info {
  padding: 15px;
}

.product-info h3 {
  margin: 0 0 10px 0;
  color: #333;
  font-size: 16px;
}

.product-info .time {
  margin: 0;
  color: #999;
  font-size: 12px;
}

/* 模态框样式 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.modal-content {
  background: white;
  border-radius: 8px;
  width: 500px;
  max-width: 90%;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.modal-header {
  padding: 20px;
  border-bottom: 1px solid #e8e8e8;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.modal-header h3 {
  margin: 0;
  color: #333;
}

.btn-close {
  background: none;
  border: none;
  font-size: 24px;
  color: #999;
  cursor: pointer;
  padding: 0;
  width: 30px;
  height: 30px;
  line-height: 1;
}

.btn-close:hover {
  color: #333;
}

.modal-body {
  padding: 20px;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  color: #333;
  font-weight: 500;
}

.form-input {
  width: 100%;
  padding: 10px;
  border: 1px solid #d9d9d9;
  border-radius: 4px;
  font-size: 14px;
  box-sizing: border-box;
}

.form-input:focus {
  outline: none;
  border-color: #1890ff;
}

.upload-area {
  border: 2px dashed #d9d9d9;
  border-radius: 4px;
  padding: 20px;
  text-align: center;
  cursor: pointer;
  transition: border-color 0.3s;
}

.upload-area:hover {
  border-color: #1890ff;
}

.upload-placeholder {
  padding: 20px;
}

.upload-icon {
  font-size: 48px;
  display: block;
  margin-bottom: 10px;
}

.upload-placeholder p {
  margin: 5px 0;
  color: #666;
}

.upload-hint {
  font-size: 12px;
  color: #999;
}

.preview-area {
  padding: 10px;
}

.preview-image {
  max-width: 100%;
  max-height: 200px;
  border-radius: 4px;
  margin-bottom: 10px;
}

.file-name {
  color: #666;
  font-size: 14px;
  margin: 0;
}

.error-message {
  color: #ff4d4f;
  font-size: 14px;
  margin-top: 10px;
  padding: 8px;
  background-color: #fff1f0;
  border-radius: 4px;
}

.success-message {
  color: #52c41a;
  font-size: 14px;
  margin-top: 10px;
  padding: 8px;
  background-color: #f6ffed;
  border-radius: 4px;
}

.modal-footer {
  padding: 15px 20px;
  border-top: 1px solid #e8e8e8;
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.btn-cancel {
  padding: 8px 16px;
  background-color: white;
  color: #666;
  border: 1px solid #d9d9d9;
  border-radius: 4px;
  cursor: pointer;
}

.btn-cancel:hover {
  color: #1890ff;
  border-color: #1890ff;
}

.btn-submit {
  padding: 8px 16px;
  background-color: #1890ff;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.btn-submit:hover {
  background-color: #40a9ff;
}

.btn-submit:disabled {
  background-color: #d9d9d9;
  cursor: not-allowed;
}
</style>
